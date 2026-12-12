package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.example.util.Formatters
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

data class DemoBundle(
    val vehicles: List<VehicleEntity>,
    val logs: List<ServiceLogEntity>
)

object DemoDataGenerator {

    fun createDemoBundle(context: Context): DemoBundle {
        val receiptsDir = File(context.filesDir, "receipts").apply { mkdirs() }

        // Anchor Battery replacement so its 12-month warranty expires in exactly 24 days
        val batteryExpiry = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 24) }
        val batteryServiceDate = (batteryExpiry.clone() as Calendar).apply { add(Calendar.YEAR, -1) }

        // Recent engine oil service (38 days ago)
        val oilServiceDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -38) }
        // Alignment / Cabin filter older service (7 months ago -> overdue reminder)
        val alignmentOldDate = Calendar.getInstance().apply {
            add(Calendar.MONTH, -7)
            set(Calendar.DAY_OF_MONTH, 12)
        }
        // Road tax & insurance (3 months ago)
        val insuranceDate = Calendar.getInstance().apply {
            add(Calendar.MONTH, -3)
            set(Calendar.DAY_OF_MONTH, 5)
        }
        // Exora recent service (18 days ago)
        val exoraOilDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -18) }
        val exoraBrakesDate = Calendar.getInstance().apply {
            add(Calendar.MONTH, -2)
            set(Calendar.DAY_OF_MONTH, 19)
        }

        val myviOilReceipt = renderDemoReceiptPng(
            File(receiptsDir, "demo_myvi_oil.png"),
            workshop = "BENGKEL AUTOMOTIF MAJU",
            plate = "VJB 5912",
            item = "0W-20 FS + Filter 15601-P2A12",
            amountRm = 168.00,
            dateMY = Formatters.formatDateMY(oilServiceDate.time)
        )

        val myviBatteryReceipt = renderDemoReceiptPng(
            File(receiptsDir, "demo_myvi_battery.png"),
            workshop = "ASTRA OFFICIAL STORE",
            plate = "VJB 5912",
            item = "Astra EFB M42L Battery (12M)",
            amountRm = 285.00,
            dateMY = Formatters.formatDateMY(batteryServiceDate.time)
        )

        val exoraOilReceipt = renderDemoReceiptPng(
            File(receiptsDir, "demo_exora_oil.png"),
            workshop = "PROTON EDAR GLENMARIE",
            plate = "SAA 2606 W",
            item = "5W-30 FS + PW811577 Filter",
            amountRm = 295.00,
            dateMY = Formatters.formatDateMY(exoraOilDate.time)
        )

        val baseTime = System.currentTimeMillis()
        val vehicles = listOf(
            VehicleEntity(
                id = "veh-myvi-1",
                specId = "myvi-g3",
                model = "Perodua Myvi 1.5 AV",
                year = 2019,
                plate = "VJB 5912",
                odometer = 78450,
                nextOilDueKm = 80000,
                nextOilDueDate = "2027-01-15",
                aircondLastKm = 65000,
                aircondIntervalKm = 10000, // 78,450 >= 75,000 -> Red Overdue check
                createdAt = baseTime
            ),
            VehicleEntity(
                id = "veh-exora-2",
                specId = "exora-turbo",
                model = "Proton Exora 1.6 Turbo",
                year = 2017,
                plate = "SAA 2606 W",
                odometer = 112300,
                nextOilDueKm = 118000,
                nextOilDueDate = "2027-03-20",
                aircondLastKm = 108000,
                aircondIntervalKm = 10000,
                createdAt = baseTime + 1000L
            )
        )

        val logs = listOf(
            ServiceLogEntity(
                id = "log-101",
                vehicleId = "veh-myvi-1",
                category = "Engine Oil & Filter",
                providerType = "Independent Workshop",
                providerName = "Bengkel Automotif Maju, Shah Alam",
                dateIso = Formatters.toIsoDate(oilServiceDate.time),
                mileage = 70000,
                nextDueMileage = 80000,
                costRm = 168.00,
                warrantyMonths = 0,
                notes = "Perodua 0W-20 FS + OEM Oil Filter 15601-P2A12 + drain plug washer.",
                receiptPath = myviOilReceipt,
                createdAt = baseTime + 100L
            ),
            ServiceLogEntity(
                id = "log-102",
                vehicleId = "veh-myvi-1",
                category = "Battery",
                providerType = "DIY / Online Purchase",
                providerName = "Bateriku / LazMall Official Store",
                dateIso = Formatters.toIsoDate(batteryServiceDate.time),
                mileage = 64200,
                nextDueMileage = 95000,
                costRm = 285.00,
                warrantyMonths = 12,
                notes = "Astra EFB M42L Battery (Eco Idle compatible). Registered e-warranty.",
                receiptPath = myviBatteryReceipt,
                createdAt = baseTime + 200L
            ),
            ServiceLogEntity(
                id = "log-103",
                vehicleId = "veh-myvi-1",
                category = "Tyres & Alignment",
                providerType = "Independent Workshop",
                providerName = "Lim Tayar & Alignment Subang",
                dateIso = Formatters.toIsoDate(alignmentOldDate.time),
                mileage = 65000,
                nextDueMileage = 75000,
                costRm = 115.00,
                warrantyMonths = 0,
                notes = "4-wheel alignment, balancing + Cabin Aircond Filter swap.",
                receiptPath = null,
                createdAt = baseTime + 300L
            ),
            ServiceLogEntity(
                id = "log-104",
                vehicleId = "veh-myvi-1",
                category = "Road Tax & Insurance",
                providerType = "DIY / Online Purchase",
                providerName = "Etiqa Takaful / MyJPJ",
                dateIso = Formatters.toIsoDate(insuranceDate.time),
                mileage = 72100,
                nextDueMileage = 0,
                costRm = 790.00,
                warrantyMonths = 12,
                notes = "Comprehensive Takaful + LKM Road Tax Renewal (RM90).",
                receiptPath = null,
                createdAt = baseTime + 400L
            ),
            ServiceLogEntity(
                id = "log-201",
                vehicleId = "veh-exora-2",
                category = "Engine Oil & Filter",
                providerType = "Authorized Service Centre",
                providerName = "Proton Edar Service Glenmarie",
                dateIso = Formatters.toIsoDate(exoraOilDate.time),
                mileage = 108000,
                nextDueMileage = 118000,
                costRm = 295.00,
                warrantyMonths = 6,
                notes = "Petronas Syntium 5W-30 FS + PW811577 + CFE Turbo inspection.",
                receiptPath = exoraOilReceipt,
                createdAt = baseTime + 500L
            ),
            ServiceLogEntity(
                id = "log-202",
                vehicleId = "veh-exora-2",
                category = "Brake Pads",
                providerType = "Independent Workshop",
                providerName = "Ah Chong Service Centre PJ",
                dateIso = Formatters.toIsoDate(exoraBrakesDate.time),
                mileage = 105400,
                nextDueMileage = 145000,
                costRm = 210.00,
                warrantyMonths = 6,
                notes = "Front ceramic brake pads (Bendix General CT) + brake fluid flush.",
                receiptPath = null,
                createdAt = baseTime + 600L
            )
        )

        return DemoBundle(vehicles = vehicles, logs = logs)
    }

    private fun renderDemoReceiptPng(
        outFile: File,
        workshop: String,
        plate: String,
        item: String,
        amountRm: Double,
        dateMY: String
    ): String {
        val width = 640
        val height = 820
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val bgPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 3f
            pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
        }
        canvas.drawRect(24f, 24f, width - 24f, height - 24f, bgPaint)
        canvas.drawRect(24f, 24f, width - 24f, height - 24f, borderPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B365D")
            textSize = 30f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(workshop, width / 2f, 96f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 18f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("OFFICIAL TAX INVOICE / RESIT RASMI", width / 2f, 134f, subPaint)

        val linePaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 2f
        }
        canvas.drawLine(52f, 165f, width - 52f, 165f, linePaint)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 21f
            typeface = Typeface.MONOSPACE
        }
        canvas.drawText("TARIKH / DATE : $dateMY", 58f, 215f, bodyPaint)
        canvas.drawText("NO. PLAT      : $plate", 58f, 255f, bodyPaint)
        canvas.drawText("STATUS        : LUNAS / PAID", 58f, 295f, bodyPaint)

        canvas.drawLine(52f, 330f, width - 52f, 330f, linePaint)

        val itemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("ITEM / SERVIS:", 58f, 382f, itemTitlePaint)
        canvas.drawText("1x $item", 58f, 424f, bodyPaint)
        canvas.drawText("   Inspection & OEM Fitment Checked", 58f, 464f, subPaint.apply {
            textAlign = Paint.Align.LEFT
        })

        canvas.drawLine(52f, 525f, width - 52f, 525f, linePaint)

        val totalLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B365D")
            textSize = 26f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText("JUMLAH / TOTAL:", 58f, 588f, totalLabelPaint)

        val totalAmountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D9488")
            textSize = 30f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(Formatters.formatRM(amountRm), width - 58f, 588f, totalAmountPaint)

        val stampBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F0D9488")
        }
        val stampBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D9488")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val stampRect = RectF(165f, 650f, width - 165f, 725f)
        canvas.drawRoundRect(stampRect, 14f, 14f, stampBg)
        canvas.drawRoundRect(stampRect, 14f, 14f, stampBorder)

        val stampText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D9488")
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("TULUSCAR VERIFIED", width / 2f, 696f, stampText)

        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, fos)
        }
        bitmap.recycle()
        return outFile.absolutePath
    }
}
