package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TulusDao {
    @Query("SELECT * FROM vehicles ORDER BY createdAt ASC")
    fun observeVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles ORDER BY createdAt ASC")
    suspend fun getVehiclesSnapshot(): List<VehicleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicles(vehicles: List<VehicleEntity>)

    @Query("UPDATE vehicles SET odometer = :newOdometer WHERE id = :vehicleId")
    suspend fun updateOdometer(vehicleId: String, newOdometer: Int)

    @Query("UPDATE vehicles SET roadTaxExpiryIso = :roadTaxExpiryIso, insuranceExpiryIso = :insuranceExpiryIso WHERE id = :vehicleId")
    suspend fun updateComplianceDates(vehicleId: String, roadTaxExpiryIso: String, insuranceExpiryIso: String)

    @Query("DELETE FROM vehicles WHERE id = :vehicleId")
    suspend fun deleteVehicleById(vehicleId: String)

    @Query("DELETE FROM vehicles")
    suspend fun clearVehicles()

    @Query("SELECT * FROM service_logs ORDER BY dateIso DESC, createdAt DESC")
    fun observeServiceLogs(): Flow<List<ServiceLogEntity>>

    @Query("SELECT * FROM service_logs ORDER BY dateIso DESC, createdAt DESC")
    suspend fun getServiceLogsSnapshot(): List<ServiceLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceLog(log: ServiceLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceLogs(logs: List<ServiceLogEntity>)

    @Query("DELETE FROM service_logs WHERE id = :logId")
    suspend fun deleteServiceLog(logId: String)

    @Query("DELETE FROM service_logs WHERE vehicleId = :vehicleId")
    suspend fun deleteServiceLogsForVehicle(vehicleId: String)

    @Query("DELETE FROM service_logs")
    suspend fun clearServiceLogs()
}
