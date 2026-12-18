package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class WarrantyStatus(
    val expiryIso: String,
    val expiryFormatted: String,
    val daysRemaining: Int,
    val totalDays: Int,
    val percentRemaining: Int,
    val isExpired: Boolean,
    val isExpiringSoon: Boolean
)

object Formatters {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val myFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US)

    fun toIsoDate(date: Date = Date()): String = synchronized(isoFormat) {
        isoFormat.format(date)
    }

    fun formatDateMY(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            val parsed = synchronized(isoFormat) { isoFormat.parse(isoDate) }
            if (parsed != null) synchronized(myFormat) { myFormat.format(parsed) } else isoDate
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatDateMY(date: Date): String = synchronized(myFormat) {
        myFormat.format(date)
    }

    fun parseIsoDate(isoDate: String): Date? = try {
        synchronized(isoFormat) { isoFormat.parse(isoDate) }
    } catch (_: Exception) {
        null
    }

    fun formatRM(value: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "RM ${nf.format(value)}"
    }

    fun formatKm(km: Int): String {
        val nf = NumberFormat.getIntegerInstance(Locale.US)
        return "${nf.format(km)} km"
    }

    fun getWarrantyStatus(serviceDateIso: String, warrantyMonths: Int): WarrantyStatus? {
        if (warrantyMonths <= 0 || serviceDateIso.isBlank()) return null
        val start = parseIsoDate(serviceDateIso) ?: return null

        val startCal = Calendar.getInstance().apply {
            time = start
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val expiryCal = (startCal.clone() as Calendar).apply {
            add(Calendar.MONTH, warrantyMonths)
        }
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val msPerDay = 86_400_000.0
        val totalDays = max(1, ((expiryCal.timeInMillis - startCal.timeInMillis) / msPerDay).roundToInt())
        val daysRemaining = ceil((expiryCal.timeInMillis - todayCal.timeInMillis) / msPerDay).toInt()
        val percent = max(0, min(100, ((daysRemaining.toDouble() / totalDays.toDouble()) * 100.0).roundToInt()))

        return WarrantyStatus(
            expiryIso = toIsoDate(expiryCal.time),
            expiryFormatted = formatDateMY(expiryCal.time),
            daysRemaining = daysRemaining,
            totalDays = totalDays,
            percentRemaining = percent,
            isExpired = daysRemaining < 0,
            isExpiringSoon = daysRemaining in 0..30
        )
    }

    fun getExpiryDateStatus(expiryIso: String?): WarrantyStatus? {
        if (expiryIso.isNullOrBlank()) return null
        val expiryDate = parseIsoDate(expiryIso.trim()) ?: return null

        val expiryCal = Calendar.getInstance().apply {
            time = expiryDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val msPerDay = 86_400_000.0
        val daysRemaining = ceil((expiryCal.timeInMillis - todayCal.timeInMillis) / msPerDay).toInt()
        val totalDays = 365
        val percent = max(0, min(100, ((daysRemaining.toDouble() / totalDays.toDouble()) * 100.0).roundToInt()))

        return WarrantyStatus(
            expiryIso = toIsoDate(expiryCal.time),
            expiryFormatted = formatDateMY(expiryCal.time),
            daysRemaining = daysRemaining,
            totalDays = totalDays,
            percentRemaining = percent,
            isExpired = daysRemaining < 0,
            isExpiringSoon = daysRemaining in 0..30
        )
    }

    fun addMonthsToIso(dateIso: String, months: Int): String {
        val base = parseIsoDate(dateIso) ?: Date()
        val cal = Calendar.getInstance().apply {
            time = base
            add(Calendar.MONTH, months)
        }
        return toIsoDate(cal.time)
    }

    fun compressAndSaveReceipt(context: Context, sourceUri: Uri): String? {
        return try {
            val receiptsDir = File(context.filesDir, "receipts").apply { mkdirs() }
            val input = context.contentResolver.openInputStream(sourceUri) ?: return null
            val originalBitmap = input.use { BitmapFactory.decodeStream(it) } ?: return null

            val maxDim = 1024
            val width = originalBitmap.width
            val height = originalBitmap.height
            val scaledBitmap = if (width > maxDim || height > maxDim) {
                val ratio = min(maxDim.toFloat() / width, maxDim.toFloat() / height)
                Bitmap.createScaledBitmap(
                    originalBitmap,
                    (width * ratio).roundToInt().coerceAtLeast(1),
                    (height * ratio).roundToInt().coerceAtLeast(1),
                    true
                )
            } else {
                originalBitmap
            }

            val outFile = File(receiptsDir, "receipt_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 78, fos)
            }
            if (scaledBitmap !== originalBitmap) {
                scaledBitmap.recycle()
            }
            originalBitmap.recycle()
            outFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
