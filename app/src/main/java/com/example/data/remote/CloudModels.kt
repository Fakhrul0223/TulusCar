package com.example.data.remote

import androidx.annotation.Keep
import com.example.data.local.ServiceLogEntity
import com.example.data.local.VehicleEntity
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val planTier: String = "free",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "displayName" to displayName.take(100),
        "email" to email?.take(160),
        "planTier" to planTier,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    ).filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CloudVehicle(
    @DocumentId val id: String = "",
    val userId: String = "",
    val specId: String = "",
    val model: String = "",
    val year: Int = 2024,
    val plate: String = "",
    val odometer: Int = 0,
    val nextOilDueKm: Int = 10000,
    val nextOilDueDate: String = "2027-01-15",
    val aircondLastKm: Int = 0,
    val aircondIntervalKm: Int = 10000,
    val roadTaxExpiryIso: String = "",
    val insuranceExpiryIso: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): VehicleEntity = VehicleEntity(
        id = id,
        specId = specId,
        model = model,
        year = year,
        plate = plate,
        odometer = odometer,
        nextOilDueKm = nextOilDueKm,
        nextOilDueDate = nextOilDueDate,
        aircondLastKm = aircondLastKm,
        aircondIntervalKm = aircondIntervalKm,
        roadTaxExpiryIso = roadTaxExpiryIso,
        insuranceExpiryIso = insuranceExpiryIso,
        createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )

    companion object {
        fun fromEntity(uid: String, entity: VehicleEntity): Map<String, Any> = mapOf(
            "userId" to uid,
            "specId" to entity.specId.take(64),
            "model" to entity.model.take(100),
            "year" to entity.year.coerceIn(1980, 2035),
            "plate" to entity.plate.take(24),
            "odometer" to entity.odometer.coerceIn(0, 2000000),
            "nextOilDueKm" to entity.nextOilDueKm.coerceIn(0, 2500000),
            "nextOilDueDate" to entity.nextOilDueDate.take(20),
            "aircondLastKm" to entity.aircondLastKm.coerceIn(0, 2000000),
            "aircondIntervalKm" to entity.aircondIntervalKm.coerceIn(1000, 100000),
            "roadTaxExpiryIso" to entity.roadTaxExpiryIso.take(20),
            "insuranceExpiryIso" to entity.insuranceExpiryIso.take(20),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class CloudServiceLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleId: String = "",
    val category: String = "",
    val providerType: String = "",
    val providerName: String = "",
    val dateIso: String = "",
    val mileage: Int = 0,
    val nextDueMileage: Int = 0,
    val costRm: Double = 0.0,
    val warrantyMonths: Int = 0,
    val notes: String = "",
    val receiptPath: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toEntity(): ServiceLogEntity = ServiceLogEntity(
        id = id,
        vehicleId = vehicleId,
        category = category,
        providerType = providerType,
        providerName = providerName,
        dateIso = dateIso,
        mileage = mileage,
        nextDueMileage = nextDueMileage,
        costRm = costRm,
        warrantyMonths = warrantyMonths,
        notes = notes,
        receiptPath = receiptPath,
        createdAt = createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )

    companion object {
        fun fromEntity(uid: String, entity: ServiceLogEntity): Map<String, Any> = mapOf(
            "userId" to uid,
            "vehicleId" to entity.vehicleId,
            "category" to entity.category.take(80),
            "providerType" to entity.providerType.take(80),
            "providerName" to entity.providerName.take(140),
            "dateIso" to entity.dateIso.take(20),
            "mileage" to entity.mileage.coerceIn(0, 2000000),
            "nextDueMileage" to entity.nextDueMileage.coerceIn(0, 2500000),
            "costRm" to entity.costRm.coerceIn(0.0, 500000.0),
            "warrantyMonths" to entity.warrantyMonths.coerceIn(0, 120),
            "notes" to entity.notes.take(600),
            "receiptPath" to entity.receiptPath?.take(500),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null }.mapValues { it.value!! }
    }
}
