package com.example.data.repository

import android.content.Context
import com.example.data.local.AppLanguage
import com.example.data.local.DemoDataGenerator
import com.example.data.local.PreferencesManager
import com.example.data.local.ServiceLogEntity
import com.example.data.local.ThemeMode
import com.example.data.local.TulusDao
import com.example.data.local.VehicleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class TulusRepository(
    private val context: Context,
    private val dao: TulusDao,
    private val prefs: PreferencesManager
) {
    val vehiclesFlow: Flow<List<VehicleEntity>> = dao.observeVehicles()
    val logsFlow: Flow<List<ServiceLogEntity>> = dao.observeServiceLogs()
    val isProFlow: Flow<Boolean> = prefs.isProFlow
    val isGuestModeFlow: Flow<Boolean> = prefs.isGuestModeFlow
    val activeVehicleIdFlow: Flow<String> = prefs.activeVehicleIdFlow
    val languageFlow: Flow<AppLanguage> = prefs.languageFlow
    val themeModeFlow: Flow<ThemeMode> = prefs.themeModeFlow
    val pendingCloudSyncFlow: Flow<Boolean> = prefs.pendingCloudSyncFlow

    suspend fun getLastSyncedUid(): String = prefs.getLastSyncedUid()
    suspend fun setLastSyncedUid(uid: String) = prefs.setLastSyncedUid(uid)
    suspend fun hasPendingCloudSync(): Boolean = prefs.hasPendingCloudSync()
    suspend fun setPendingCloudSync(pending: Boolean) = prefs.setPendingCloudSync(pending)
    suspend fun isPro(): Boolean = prefs.isPro()
    suspend fun getLanguage(): AppLanguage = prefs.getLanguage()
    suspend fun getPendingDeletedVehicleIds(): Set<String> = prefs.getPendingDeletedVehicleIds()
    suspend fun addPendingDeletedVehicleId(vehicleId: String) = prefs.addPendingDeletedVehicleId(vehicleId)
    suspend fun removePendingDeletedVehicleId(vehicleId: String) = prefs.removePendingDeletedVehicleId(vehicleId)
    suspend fun clearPendingDeletedVehicleIds() = prefs.clearPendingDeletedVehicleIds()

    suspend fun ensureInitialDemoData() = withContext(Dispatchers.IO) {
        if (!prefs.hasClearedLegacyPreseed()) {
            val existing = dao.getVehiclesSnapshot()
            val legacyIds = setOf("veh-myvi-1", "veh-exora-2")
            if (existing.isNotEmpty() && existing.all { it.id in legacyIds }) {
                val receiptsDir = File(context.filesDir, "receipts")
                receiptsDir.listFiles()?.forEach { it.delete() }
                dao.clearServiceLogs()
                dao.clearVehicles()
                prefs.setActiveVehicleId("")
            }
            prefs.markClearedLegacyPreseed(true)
        }
    }

    suspend fun resetDemoData() = withContext(Dispatchers.IO) {
        val receiptsDir = File(context.filesDir, "receipts")
        receiptsDir.listFiles()?.forEach { it.delete() }

        dao.clearServiceLogs()
        dao.clearVehicles()
        prefs.setActiveVehicleId("")
        prefs.setPendingCloudSync(false)
        prefs.clearPendingDeletedVehicleIds()
    }

    suspend fun removeVehicle(vehicleId: String) = withContext(Dispatchers.IO) {
        val logsToDelete = dao.getServiceLogsSnapshot().filter { it.vehicleId == vehicleId }
        logsToDelete.forEach { log ->
            val path = log.receiptPath
            if (!path.isNullOrBlank()) {
                runCatching { File(path).delete() }
            }
        }
        dao.deleteServiceLogsForVehicle(vehicleId)
        dao.deleteVehicleById(vehicleId)

        val remaining = dao.getVehiclesSnapshot()
        prefs.setActiveVehicleId(remaining.firstOrNull()?.id ?: "")
    }

    suspend fun mergeCloudIntoLocal(
        cloudVehicles: List<VehicleEntity>,
        cloudLogs: List<ServiceLogEntity>,
        replaceExisting: Boolean,
        preserveReceiptPaths: Boolean = !replaceExisting
    ) = withContext(Dispatchers.IO) {
        val existingLogs = dao.getServiceLogsSnapshot()
        val existingReceiptPaths = if (preserveReceiptPaths) {
            existingLogs
                .mapNotNull { log -> log.receiptPath?.takeIf { it.isNotBlank() }?.let { log.id to it } }
                .toMap()
        } else {
            emptyMap()
        }
        if (replaceExisting) {
            val cloudVehIds = cloudVehicles.map { it.id }.toSet()
            val cloudLogIds = cloudLogs.map { it.id }.toSet()

            existingLogs.forEach { localLog ->
                if (localLog.id !in cloudLogIds) {
                    if (!preserveReceiptPaths && !localLog.receiptPath.isNullOrBlank()) {
                        runCatching { File(localLog.receiptPath).delete() }
                    }
                    dao.deleteServiceLog(localLog.id)
                }
            }
            dao.getVehiclesSnapshot().forEach { localVeh ->
                if (localVeh.id !in cloudVehIds) {
                    dao.deleteVehicleById(localVeh.id)
                }
            }
        }
        if (cloudVehicles.isNotEmpty()) {
            dao.insertVehicles(cloudVehicles)
        }
        if (cloudLogs.isNotEmpty()) {
            val mergedLogs = cloudLogs.map { log ->
                val localPath = existingReceiptPaths[log.id]
                if (log.receiptPath.isNullOrBlank() && !localPath.isNullOrBlank()) {
                    log.copy(receiptPath = localPath)
                } else {
                    log
                }
            }
            dao.insertServiceLogs(mergedLogs)
        }
    }

    suspend fun getLocalSnapshot(): Pair<List<VehicleEntity>, List<ServiceLogEntity>> =
        withContext(Dispatchers.IO) {
            dao.getVehiclesSnapshot() to dao.getServiceLogsSnapshot()
        }

    suspend fun updateOdometer(vehicleId: String, newOdometer: Int) {
        dao.updateOdometer(vehicleId, newOdometer)
    }

    suspend fun updateComplianceDates(
        vehicleId: String,
        roadTaxExpiryIso: String,
        insuranceExpiryIso: String
    ) {
        dao.updateComplianceDates(vehicleId, roadTaxExpiryIso, insuranceExpiryIso)
    }

    suspend fun addVehicle(vehicle: VehicleEntity) {
        dao.insertVehicle(vehicle)
        prefs.setActiveVehicleId(vehicle.id)
    }

    suspend fun addServiceLog(
        log: ServiceLogEntity,
        newRoadTaxExpiryIso: String? = null,
        newInsuranceExpiryIso: String? = null
    ): VehicleEntity? {
        dao.insertServiceLog(log)
        val currentVehicles = dao.getVehiclesSnapshot()
        val target = currentVehicles.firstOrNull { it.id == log.vehicleId } ?: return null
        val updated = computeUpdatedVehicleAfterLog(
            target = target,
            log = log,
            newRoadTaxExpiryIso = newRoadTaxExpiryIso,
            newInsuranceExpiryIso = newInsuranceExpiryIso
        )
        dao.insertVehicle(updated)
        return updated
    }

    fun computeUpdatedVehicleAfterLog(
        target: VehicleEntity,
        log: ServiceLogEntity,
        newRoadTaxExpiryIso: String? = null,
        newInsuranceExpiryIso: String? = null
    ): VehicleEntity {
        val updatedOdo = maxOf(target.odometer, log.mileage)
        val updatedOilDue = if (log.category == "Engine Oil & Filter" && log.nextDueMileage > 0) {
            log.nextDueMileage
        } else {
            target.nextOilDueKm
        }
        val updatedAircond = if (log.category == "Tyres & Alignment") {
            log.mileage
        } else {
            target.aircondLastKm
        }
        val updatedRoadTax = if (!newRoadTaxExpiryIso.isNullOrBlank()) {
            newRoadTaxExpiryIso
        } else {
            target.roadTaxExpiryIso
        }
        val updatedInsurance = if (!newInsuranceExpiryIso.isNullOrBlank()) {
            newInsuranceExpiryIso
        } else {
            target.insuranceExpiryIso
        }
        return target.copy(
            odometer = updatedOdo,
            nextOilDueKm = updatedOilDue,
            aircondLastKm = updatedAircond,
            roadTaxExpiryIso = updatedRoadTax,
            insuranceExpiryIso = updatedInsurance
        )
    }

    suspend fun setProMode(enabled: Boolean) {
        prefs.setProMode(enabled)
    }

    suspend fun setGuestMode(enabled: Boolean) {
        prefs.setGuestMode(enabled)
    }

    suspend fun setActiveVehicleId(vehicleId: String) {
        prefs.setActiveVehicleId(vehicleId)
    }

    suspend fun setLanguage(language: AppLanguage) {
        prefs.setLanguage(language)
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        prefs.setThemeMode(themeMode)
    }

    suspend fun calculateLocalStorageBytes(): Long = withContext(Dispatchers.IO) {
        var total = 0L
        val dbFile = context.getDatabasePath("tuluscar_db")
        if (dbFile.exists()) total += dbFile.length()
        val receiptsDir = File(context.filesDir, "receipts")
        receiptsDir.listFiles()?.forEach { total += it.length() }
        total
    }

    suspend fun buildJsonBackup(): String = withContext(Dispatchers.IO) {
        val vehicles = dao.getVehiclesSnapshot()
        val logs = dao.getServiceLogsSnapshot()

        val root = JSONObject().apply {
            put("app", "TulusCar")
            put("tagline", "Telus. Adil. Tentu.")
            put("storage", "local_room")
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
        root.toString(2)
    }
}
