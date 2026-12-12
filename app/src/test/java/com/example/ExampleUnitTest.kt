package com.example

import com.example.data.local.AppLanguage
import com.example.data.local.ServiceLogEntity
import com.example.data.local.ThemeMode
import com.example.data.local.VehicleEntity
import com.example.data.model.MalaysiaCarSpecs
import com.example.data.remote.CloudServiceLog
import com.example.data.remote.CloudVehicle
import com.example.ui.StorageMode
import com.example.ui.TulusUiState
import com.example.ui.i18n.EnStrings
import com.example.ui.i18n.MsStrings
import com.example.ui.i18n.stringsFor
import com.example.util.Formatters
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {

    @Test
    fun formattersFormatMalaysianDateAndRinggit() {
        assertEquals("15/01/2027", Formatters.formatDateMY("2027-01-15"))
        assertEquals("RM 168.00", Formatters.formatRM(168.0))
        assertEquals("78,450 km", Formatters.formatKm(78450))
    }

    @Test
    fun malaysianCarSpecsLoadAll15BrandsAnd174ModelsFromAssetJson() {
        val assetCandidates = listOf(
            java.io.File("src/main/assets/${MalaysiaCarSpecs.ASSET_FILE_NAME}"),
            java.io.File("app/src/main/assets/${MalaysiaCarSpecs.ASSET_FILE_NAME}")
        )
        val assetFile = assetCandidates.firstOrNull { it.exists() }
        assertNotNull("Bundled JSON asset file should exist", assetFile)

        assetFile!!.inputStream().use { stream ->
            MalaysiaCarSpecs.loadFromStream(stream)
        }

        assertEquals(15, MalaysiaCarSpecs.brands.size)
        assertEquals(174, MalaysiaCarSpecs.all.size)

        // Legacy ID resolution for existing callers & saved Garage cars
        val myvi = MalaysiaCarSpecs.findById("myvi-g3")
        assertTrue(myvi.name.contains("Perodua Myvi"))
        val exora = MalaysiaCarSpecs.findById("exora-turbo")
        assertTrue(exora.name.contains("Proton Exora"))
        val vios = MalaysiaCarSpecs.findById("vios-ncp93")
        assertTrue(vios.name.contains("Toyota Vios"))
        assertTrue(vios.components.any { it.key == "transmissionFluid" && it.value.contains("Type T-IV") })
        assertTrue(vios.components.any { it.key == "coolant" && it.value.contains("SLLC") })

        // Continental BMW brake sensor + null wiper handling
        val bmwE46 = MalaysiaCarSpecs.forBrand("BMW").first()
        assertTrue(bmwE46.components.any { it.key == "frontBrakePad" && it.note.contains("34351164371") })
        assertFalse(bmwE46.components.any { it.key == "wipers" })

        // EV entry handling (Proton e.MAS 7 / Hyundai Ioniq 5)
        val evModels = MalaysiaCarSpecs.all.filter { it.isEv }
        assertTrue(evModels.isNotEmpty())
        assertTrue(evModels.all { ev -> ev.shoppableComponents.isNotEmpty() })

        // Brand & part-number search
        val nismoOrFilter = MalaysiaCarSpecs.search("15209-00Q0F", "Nissan")
        assertTrue(nismoOrFilter.isNotEmpty())
    }

    @Test
    fun warrantyStatusDetectsExpiringSoonAndExpired() {
        val soonExpiry = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 24) }
        val soonStart = (soonExpiry.clone() as Calendar).apply { add(Calendar.YEAR, -1) }
        val soonStatus = Formatters.getWarrantyStatus(Formatters.toIsoDate(soonStart.time), 12)
        assertNotNull(soonStatus)
        assertTrue(soonStatus!!.isExpiringSoon)
        assertTrue(soonStatus.daysRemaining in 23..25)

        val twoYearsAgo = Calendar.getInstance().apply { add(Calendar.YEAR, -2) }
        val expiredStatus = Formatters.getWarrantyStatus(Formatters.toIsoDate(twoYearsAgo.time), 12)
        assertNotNull(expiredStatus)
        assertTrue(expiredStatus!!.isExpired)
        assertEquals(0, expiredStatus.percentRemaining)
    }

    @Test
    fun languageAndThemeEnumsRoundTrip() {
        assertEquals(AppLanguage.EN, AppLanguage.fromCode("en"))
        assertEquals(AppLanguage.MS, AppLanguage.fromCode("ms"))
        assertEquals(AppLanguage.EN, AppLanguage.fromCode(null))

        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromCode("system"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromCode("light"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromCode("dark"))
        assertEquals(ThemeMode.SYSTEM, ThemeMode.fromCode("unknown"))

        assertEquals("Garaj", stringsFor(AppLanguage.MS).tabGarage)
        assertEquals("Garage", stringsFor(AppLanguage.EN).tabGarage)
        assertEquals("Minyak Enjin & Penapis", MsStrings.categoryLabel("Engine Oil & Filter"))
        assertEquals("Engine Oil & Filter", EnStrings.categoryLabel("Engine Oil & Filter"))
    }

    @Test
    fun storageModeRoutesFreeAndProGuestToLocalOnly() {
        val defaultState = TulusUiState()
        assertTrue(defaultState.isAuthenticatedOrGuest)
        assertFalse(defaultState.isPro)
        assertTrue(defaultState.vehicles.isEmpty())
        assertEquals(null, defaultState.activeVehicle)
        assertEquals("", defaultState.activeVehicleId)
        assertEquals(StorageMode.LOCAL_GUEST, defaultState.storageMode)
        assertEquals("MY GARAGE (0/1 FREE TIER)", EnStrings.myGarageFreeHeader(0))
        assertEquals("GARAJ SAYA (0/1 PERCUMA)", MsStrings.myGarageFreeHeader(0))

        val guestProState = TulusUiState(
            currentUser = null,
            isGuestMode = true,
            isPro = true
        )
        assertTrue(guestProState.isAuthenticatedOrGuest)
        assertTrue(guestProState.isPro)
        assertEquals(StorageMode.LOCAL_PRO_TESTING, guestProState.storageMode)
    }

    @Test
    fun cloudPayloadMapsMatchRulesWithoutIdField() {
        val vehicle = VehicleEntity(
            id = "veh-myvi-1",
            specId = "myvi-g3",
            model = "Perodua Myvi",
            year = 2019,
            plate = "VJB 5912",
            odometer = 78450,
            nextOilDueKm = 80000,
            nextOilDueDate = "2027-01-15",
            aircondLastKm = 65000,
            aircondIntervalKm = 10000
        )
        val vMap = CloudVehicle.fromEntity("alice_123", vehicle)
        assertFalse(vMap.containsKey("id"))
        assertEquals("alice_123", vMap["userId"])

        val log = ServiceLogEntity(
            id = "log-1",
            vehicleId = "veh-myvi-1",
            category = "Engine Oil & Filter",
            providerType = "Independent Workshop",
            providerName = "Bengkel Maju",
            dateIso = "2026-12-01",
            mileage = 78450,
            nextDueMileage = 88450,
            costRm = 168.0,
            warrantyMonths = 0,
            notes = "0W-20 FS",
            receiptPath = null
        )
        val lMap = CloudServiceLog.fromEntity("alice_123", log)
        assertFalse(lMap.containsKey("id"))
        assertFalse(lMap.containsKey("receiptPath"))
        assertEquals("alice_123", lMap["userId"])
    }

    @Test
    fun dummyCheckoutStringsAreLocalized() {
        assertEquals("Pay RM 59.90 Now (Demo)", EnStrings.checkoutPayButton("RM 59.90"))
        assertEquals("Bayar RM 59.90 Sekarang (Demo)", MsStrings.checkoutPayButton("RM 59.90"))
        assertTrue(EnStrings.checkoutMethodFpx.contains("FPX"))
        assertTrue(MsStrings.checkoutMethodTng.contains("Touch 'n Go"))
    }
}
