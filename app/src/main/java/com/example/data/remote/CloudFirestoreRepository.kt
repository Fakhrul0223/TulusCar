package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.local.ServiceLogEntity
import com.example.data.local.VehicleEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.google.firebase.Firebase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class CloudFirestoreRepository(private val context: Context) {

    private val db: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    private val auth: FirebaseAuth by lazy { Firebase.auth }

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("TulusCar account sign-in required for cloud sync")

    fun observeVehicles(uid: String): Flow<List<VehicleEntity>> {
        val path = "users/$uid/vehicles"
        return db.collection("users")
            .document(uid)
            .collection("vehicles")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudVehicle::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toEntity()
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                handleFirestoreError(error, OperationType.LIST, path)
            }
    }

    fun observeServiceLogs(uid: String): Flow<List<ServiceLogEntity>> {
        val path = "users/$uid/service_logs"
        return db.collection("users")
            .document(uid)
            .collection("service_logs")
            .orderBy("dateIso", Query.Direction.DESCENDING)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.toObject(
                        CloudServiceLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )?.toEntity()
                }
            }
            .catch { error ->
                if (error is CancellationException) throw error
                handleFirestoreError(error, OperationType.LIST, path)
            }
    }

    fun observeUserPlanTier(uid: String): Flow<String?> {
        val path = "users/$uid"
        return db.collection("users")
            .document(uid)
            .snapshots(MetadataChanges.EXCLUDE)
            .map { snapshot ->
                snapshot.toObject(
                    CloudUserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )?.planTier
            }
            .catch { error ->
                if (error is CancellationException) throw error
                handleFirestoreError(error, OperationType.GET, path)
                emit(null)
            }
    }

    suspend fun ensureUserProfile(user: FirebaseUser, localIsPro: Boolean): Result<String> {
        val path = "users/${user.uid}"
        val localTier = if (localIsPro) "pro" else "free"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            val cleanName = (user.displayName ?: user.email?.substringBefore("@") ?: "TulusCar Driver")
                .ifBlank { "TulusCar Driver" }
                .take(100)
            if (!snap.exists()) {
                val profile = CloudUserProfile(
                    userId = user.uid,
                    displayName = cleanName,
                    email = user.email,
                    planTier = localTier
                )
                docRef.set(profile.toCreateMap()).await()
                Result.success(localTier)
            } else {
                val cloudTier = snap.getString("planTier")?.takeIf { it in listOf("free", "pro") } ?: "free"
                val effectiveTier = if (localIsPro || cloudTier == "pro") "pro" else "free"
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "planTier" to effectiveTier,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                user.email?.let { updates["email"] = it.take(160) }
                docRef.update(updates).await()
                Result.success(effectiveTier)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlanTier(planTier: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val path = "users/$uid"
        return try {
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "planTier" to planTier,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val user = auth.currentUser
                if (user != null) {
                    ensureUserProfile(user, planTier == "pro").getOrThrow()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addVehicle(vehicle: VehicleEntity): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/vehicles/${vehicle.id}"
        return try {
            db.collection("users")
                .document(uid)
                .collection("vehicles")
                .document(vehicle.id)
                .set(CloudVehicle.fromEntity(uid, vehicle))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVehicle(vehicleId: String): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/vehicles/$vehicleId"
        return try {
            val userRef = db.collection("users").document(uid)
            val logsSnap = userRef.collection("service_logs")
                .whereEqualTo("vehicleId", vehicleId)
                .get()
                .await()

            logsSnap.documents.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }

            userRef.collection("vehicles").document(vehicleId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOdometer(vehicleId: String, newOdometer: Int): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/vehicles/$vehicleId"
        return try {
            db.collection("users")
                .document(uid)
                .collection("vehicles")
                .document(vehicleId)
                .update(
                    mapOf(
                        "odometer" to newOdometer.coerceIn(0, 2000000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateComplianceDates(
        vehicleId: String,
        roadTaxExpiryIso: String,
        insuranceExpiryIso: String
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/vehicles/$vehicleId"
        return try {
            db.collection("users")
                .document(uid)
                .collection("vehicles")
                .document(vehicleId)
                .update(
                    mapOf(
                        "roadTaxExpiryIso" to roadTaxExpiryIso.take(20),
                        "insuranceExpiryIso" to insuranceExpiryIso.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addServiceLog(
        log: ServiceLogEntity,
        updatedVehicle: VehicleEntity?
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid/service_logs/${log.id}"
        return try {
            val userRef = db.collection("users").document(uid)
            // Ensure parent vehicle exists in Firestore before committing service log (`exists()` rule)
            if (updatedVehicle != null) {
                val vehRef = userRef.collection("vehicles").document(updatedVehicle.id)
                val vehSnap = vehRef.get().await()
                if (!vehSnap.exists()) {
                    vehRef.set(CloudVehicle.fromEntity(uid, updatedVehicle)).await()
                }
            }

            val batch = db.batch()
            val logRef = userRef.collection("service_logs").document(log.id)
            batch.set(logRef, CloudServiceLog.fromEntity(uid, log))

            if (updatedVehicle != null) {
                val vehRef = userRef.collection("vehicles").document(updatedVehicle.id)
                batch.update(
                    vehRef,
                    mapOf(
                        "odometer" to updatedVehicle.odometer.coerceIn(0, 2000000),
                        "nextOilDueKm" to updatedVehicle.nextOilDueKm.coerceIn(0, 2500000),
                        "nextOilDueDate" to updatedVehicle.nextOilDueDate.take(20),
                        "aircondLastKm" to updatedVehicle.aircondLastKm.coerceIn(0, 2000000),
                        "roadTaxExpiryIso" to updatedVehicle.roadTaxExpiryIso.take(20),
                        "insuranceExpiryIso" to updatedVehicle.insuranceExpiryIso.take(20),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun fetchCloudSnapshot(uid: String): Result<Pair<List<VehicleEntity>, List<ServiceLogEntity>>> {
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val vehicles = userRef.collection("vehicles")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .await()
                .documents
                .mapNotNull {
                    it.toObject(CloudVehicle::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toEntity()
                }
            val logs = userRef.collection("service_logs")
                .orderBy("dateIso", Query.Direction.DESCENDING)
                .get()
                .await()
                .documents
                .mapNotNull {
                    it.toObject(CloudServiceLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toEntity()
                }
            Result.success(vehicles to logs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    /**
     * Merges offline/local Room vehicles and logs into Cloud Firestore whenever user is signed in
     * and internet is available. Vehicles are committed BEFORE service_logs to satisfy `exists()` rule.
     */
    suspend fun syncLocalGarageToCloud(
        localVehicles: List<VehicleEntity>,
        localLogs: List<ServiceLogEntity>
    ): Result<Int> {
        val uid = requireUserId()
        val path = "users/$uid/vehicles"
        return try {
            val userRef = db.collection("users").document(uid)
            val existingVehicleDocs = userRef.collection("vehicles").get().await()
            val existingVehicleIds = existingVehicleDocs.documents.map { it.id }.toSet()
            val existingLogDocs = userRef.collection("service_logs").get().await()
            val existingLogIds = existingLogDocs.documents.map { it.id }.toSet()

            var uploadedVehicles = 0
            if (localVehicles.isNotEmpty()) {
                val vehBatch = db.batch()
                localVehicles.forEach { v ->
                    val docRef = userRef.collection("vehicles").document(v.id)
                    if (v.id !in existingVehicleIds) {
                        vehBatch.set(docRef, CloudVehicle.fromEntity(uid, v))
                        uploadedVehicles++
                    } else {
                        vehBatch.update(
                            docRef,
                            mapOf(
                                "odometer" to v.odometer.coerceIn(0, 2000000),
                                "nextOilDueKm" to v.nextOilDueKm.coerceIn(0, 2500000),
                                "nextOilDueDate" to v.nextOilDueDate.take(20),
                                "aircondLastKm" to v.aircondLastKm.coerceIn(0, 2000000),
                                "roadTaxExpiryIso" to v.roadTaxExpiryIso.take(20),
                                "insuranceExpiryIso" to v.insuranceExpiryIso.take(20),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }
                vehBatch.commit().await()
            }

            val allValidVehicleIds = existingVehicleIds + localVehicles.map { it.id }
            val logsToUpload = localLogs.filter { it.vehicleId in allValidVehicleIds && it.id !in existingLogIds }
            if (logsToUpload.isNotEmpty()) {
                val logBatch = db.batch()
                logsToUpload.forEach { l ->
                    logBatch.set(
                        userRef.collection("service_logs").document(l.id),
                        CloudServiceLog.fromEntity(uid, l)
                    )
                }
                logBatch.commit().await()
            }
            Result.success(uploadedVehicles + logsToUpload.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun resetCloudDemoData(
        demoVehicles: List<VehicleEntity>,
        demoLogs: List<ServiceLogEntity>
    ): Result<Unit> {
        val uid = requireUserId()
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val oldLogs = userRef.collection("service_logs").get().await()
            val oldVehs = userRef.collection("vehicles").get().await()

            if (!oldLogs.isEmpty || !oldVehs.isEmpty) {
                val delBatch = db.batch()
                oldLogs.documents.forEach { delBatch.delete(it.reference) }
                oldVehs.documents.forEach { delBatch.delete(it.reference) }
                delBatch.commit().await()
            }

            if (demoVehicles.isNotEmpty()) {
                val vehBatch = db.batch()
                demoVehicles.forEach { v ->
                    vehBatch.set(userRef.collection("vehicles").document(v.id), CloudVehicle.fromEntity(uid, v))
                }
                vehBatch.commit().await()
            }

            if (demoLogs.isNotEmpty()) {
                val logBatch = db.batch()
                demoLogs.forEach { l ->
                    logBatch.set(userRef.collection("service_logs").document(l.id), CloudServiceLog.fromEntity(uid, l))
                }
                logBatch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun buildCloudJsonBackup(): String {
        val uid = requireUserId()
        val userRef = db.collection("users").document(uid)
        val vehicles = userRef.collection("vehicles").orderBy("createdAt").get().await()
            .documents.mapNotNull { it.toObject(CloudVehicle::class.java)?.toEntity() }
        val logs = userRef.collection("service_logs").orderBy("dateIso", Query.Direction.DESCENDING).get().await()
            .documents.mapNotNull { it.toObject(CloudServiceLog::class.java)?.toEntity() }

        val root = JSONObject().apply {
            put("app", "TulusCar")
            put("tagline", "Telus. Adil. Tentu.")
            put("storage", "cloud_firestore")
            put("exportedAtMillis", System.currentTimeMillis())

            val vArray = JSONArray()
            vehicles.forEach { v ->
                vArray.put(JSONObject().apply {
                    put("id", v.id)
                    put("specId", v.specId)
                    put("model", v.model)
                    put("year", v.year)
                    put("plate", v.plate)
                    put("odometer", v.odometer)
                    put("nextOilDueKm", v.nextOilDueKm)
                    put("nextOilDueDate", v.nextOilDueDate)
                    put("roadTaxExpiryIso", v.roadTaxExpiryIso)
                    put("insuranceExpiryIso", v.insuranceExpiryIso)
                })
            }
            put("vehicles", vArray)

            val lArray = JSONArray()
            logs.forEach { l ->
                lArray.put(JSONObject().apply {
                    put("id", l.id)
                    put("vehicleId", l.vehicleId)
                    put("category", l.category)
                    put("providerType", l.providerType)
                    put("providerName", l.providerName)
                    put("dateIso", l.dateIso)
                    put("mileage", l.mileage)
                    put("nextDueMileage", l.nextDueMileage)
                    put("costRm", l.costRm)
                    put("warrantyMonths", l.warrantyMonths)
                    put("notes", l.notes)
                })
            }
            put("serviceLogs", lArray)
        }
        return root.toString(2)
    }
}
