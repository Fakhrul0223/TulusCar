package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey val id: String,
    val specId: String,
    val model: String,
    val year: Int,
    val plate: String,
    val odometer: Int,
    val nextOilDueKm: Int,
    val nextOilDueDate: String, // YYYY-MM-DD
    val aircondLastKm: Int,
    val aircondIntervalKm: Int,
    val roadTaxExpiryIso: String = "", // YYYY-MM-DD
    val insuranceExpiryIso: String = "", // YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_logs")
data class ServiceLogEntity(
    @PrimaryKey val id: String,
    val vehicleId: String,
    val category: String,
    val providerType: String,
    val providerName: String,
    val dateIso: String, // YYYY-MM-DD
    val mileage: Int,
    val nextDueMileage: Int,
    val costRm: Double,
    val warrantyMonths: Int,
    val notes: String,
    val receiptPath: String?,
    val createdAt: Long = System.currentTimeMillis()
)
