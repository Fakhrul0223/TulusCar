const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: cannot read or write user profile, vehicles, or logs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("vehicles").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-1").set({
      userId: ALICE_UID,
      specId: "myvi-g3",
      model: "Perodua Myvi 1.5 AV",
      year: 2019,
      plate: "VJB 5912",
      odometer: 78450,
      nextOilDueKm: 80000,
      nextOilDueDate: "2027-01-15",
      aircondLastKm: 65000,
      aircondIntervalKm: 10000,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner: valid UserProfile, Vehicle, and ServiceLog creates & updates succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Create profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Azizi",
      email: "azizi@example.com",
      planTier: "pro",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Create vehicle (no @DocumentId `id` field in payload)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-myvi-1").set({
      userId: ALICE_UID,
      specId: "myvi-g3",
      model: "Perodua Myvi 1.5 AV",
      year: 2019,
      plate: "VJB 5912",
      odometer: 78450,
      nextOilDueKm: 80000,
      nextOilDueDate: "2027-01-15",
      aircondLastKm: 65000,
      aircondIntervalKm: 10000,
      roadTaxExpiryIso: "2027-06-15",
      insuranceExpiryIso: "2027-06-15",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial odometer update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-myvi-1").update({
      odometer: 78950,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial road tax & insurance compliance date update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-myvi-1").update({
      roadTaxExpiryIso: "2028-06-15",
      insuranceExpiryIso: "2028-06-15",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Create service log referencing existing parent vehicle
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("service_logs").doc("log-101").set({
      userId: ALICE_UID,
      vehicleId: "veh-myvi-1",
      category: "Engine Oil & Filter",
      providerType: "Independent Workshop",
      providerName: "Bengkel Maju",
      dateIso: "2026-12-01",
      mileage: 78950,
      nextDueMileage: 88950,
      costRm: 168.0,
      warrantyMonths: 0,
      notes: "0W-20 FS + 15601-P2A12",
      createdAt: past,
      updatedAt: past,
    })
  );

  // List queries succeed on own subcollections (even when empty or populated)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("service_logs").get());
});

test("Security bounds: cross-user access, ghost fields, orphan logs, and tampered timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-1").set({
      userId: ALICE_UID,
      specId: "myvi-g3",
      model: "Perodua Myvi 1.5 AV",
      year: 2019,
      plate: "VJB 5912",
      odometer: 78450,
      nextOilDueKm: 80000,
      nextOilDueDate: "2027-01-15",
      aircondLastKm: 65000,
      aircondIntervalKm: 10000,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot read, list, or modify Alice's vehicles
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("vehicles").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-1").update({
      odometer: 99999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow/Ghost field `id` or `isAdmin` rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-2").set({
      id: "veh-2",
      userId: ALICE_UID,
      specId: "myvi-g3",
      model: "Perodua Myvi",
      year: 2019,
      plate: "VJB 5912",
      odometer: 78450,
      nextOilDueKm: 80000,
      nextOilDueDate: "2027-01-15",
      aircondLastKm: 65000,
      aircondIntervalKm: 10000,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Orphan service log referencing non-existent vehicle rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("service_logs").doc("log-orphan").set({
      userId: ALICE_UID,
      vehicleId: "veh-missing",
      category: "Battery",
      providerType: "DIY / Online Purchase",
      providerName: "Shopee Mall",
      dateIso: "2026-12-01",
      mileage: 78450,
      nextDueMileage: 98450,
      costRm: 250.0,
      warrantyMonths: 12,
      notes: "Orphan check",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("vehicles").doc("veh-future").set({
      userId: ALICE_UID,
      specId: "myvi-g3",
      model: "Perodua Myvi",
      year: 2019,
      plate: "VJB 5912",
      odometer: 78450,
      nextOilDueKm: 80000,
      nextOilDueDate: "2027-01-15",
      aircondLastKm: 65000,
      aircondIntervalKm: 10000,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Username lookup: exact get allowed, collection list blocked, duplicate/hijack rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 5000);

  // Alice claims her username
  await assertSucceeds(
    aliceDb.collection("usernames").doc("azizi_myvi").set({
      userId: ALICE_UID,
      username: "azizi_myvi",
      email: "azizi@gmail.com",
      createdAt: past,
    })
  );

  // Exact single-doc lookup works for unauthenticated sign-in resolution
  await assertSucceeds(unauthDb.collection("usernames").doc("azizi_myvi").get());

  // Listing / scraping all usernames is strictly denied
  await assertFails(unauthDb.collection("usernames").get());
  await assertFails(bobDb.collection("usernames").get());

  // Bob cannot overwrite, update, or delete Alice's username claim
  await assertFails(
    bobDb.collection("usernames").doc("azizi_myvi").set({
      userId: BOB_UID,
      username: "azizi_myvi",
      email: "bob@gmail.com",
      createdAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("usernames").doc("azizi_myvi").update({
      email: "other@gmail.com",
    })
  );
  await assertFails(bobDb.collection("usernames").doc("azizi_myvi").delete());
});
