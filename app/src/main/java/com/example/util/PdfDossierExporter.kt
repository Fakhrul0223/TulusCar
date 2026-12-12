package com.example.util

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.data.local.ServiceLogEntity
import com.example.data.local.VehicleEntity
import com.example.data.model.CarSpec
import java.io.File
import java.io.FileOutputStream
import java.util.Date

object PdfDossierExporter {

    fun printOrSavePdf(
        context: Context,
        vehicle: VehicleEntity,
        spec: CarSpec?,
        logs: List<ServiceLogEntity>
    ) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "TulusCar_Dossier_${vehicle.plate.replace(" ", "")}"
        val adapter = TulusDossierPrintAdapter(vehicle, spec, logs)
        val attributes = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()
        printManager.print(jobName, adapter, attributes)
    }

    private class TulusDossierPrintAdapter(
        private val vehicle: VehicleEntity,
        private val spec: CarSpec?,
        private val logs: List<ServiceLogEntity>
    ) : PrintDocumentAdapter() {

        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("TulusCar_Dossier_${vehicle.plate.replace(" ", "")}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val pdf = PdfDocument()
            try {
                // A4 at 72 dpi = 595 x 842 pt
                val pageWidth = 595
                val pageHeight = 842
                val margin = 36f

                var pageNumber = 1
                var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                var canvas = page.canvas
                var y = drawHeader(canvas, pageWidth.toFloat(), margin)

                val totalSpend = logs.sumOf { it.costRm }
                y = drawVehicleSummary(canvas, pageWidth.toFloat(), margin, y, totalSpend)
                y = drawMileageProgression(canvas, pageWidth.toFloat(), margin, y)
                y = drawServiceTableHeader(canvas, pageWidth.toFloat(), margin, y)

                val rowTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#1B365D")
                    textSize = 9.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val rowSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#475569")
                    textSize = 8.5f
                }
                val bgAltPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
                val borderPaint = Paint().apply {
                    color = Color.parseColor("#E2E8F0")
                    strokeWidth = 0.8f
                }

                logs.forEachIndexed { idx, log ->
                    if (y > pageHeight - 90f) {
                        pdf.finishPage(page)
                        pageNumber++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                        canvas = page.canvas
                        y = margin + 12f
                        y = drawServiceTableHeader(canvas, pageWidth.toFloat(), margin, y)
                    }

                    val rowHeight = if (log.notes.isNotBlank()) 32f else 22f
                    if (idx % 2 == 1) {
                        canvas.drawRect(margin, y, pageWidth - margin, y + rowHeight, bgAltPaint)
                    }
                    canvas.drawText(Formatters.formatDateMY(log.dateIso), margin + 6f, y + 13f, rowSubPaint)
                    canvas.drawText(log.category.take(26), margin + 74f, y + 13f, rowTitlePaint)
                    canvas.drawText(log.providerType.take(22), margin + 235f, y + 13f, rowSubPaint)

                    val kmPaint = Paint(rowSubPaint).apply { textAlign = Paint.Align.RIGHT }
                    canvas.drawText(Formatters.formatKm(log.mileage), pageWidth - margin - 80f, y + 13f, kmPaint)

                    val costPaint = Paint(rowTitlePaint).apply { textAlign = Paint.Align.RIGHT }
                    canvas.drawText(Formatters.formatRM(log.costRm), pageWidth - margin - 6f, y + 13f, costPaint)

                    if (log.notes.isNotBlank()) {
                        canvas.drawText(log.notes.take(75), margin + 74f, y + 25f, rowSubPaint)
                    }
                    canvas.drawLine(margin, y + rowHeight, pageWidth - margin, y + rowHeight, borderPaint)
                    y += rowHeight
                }

                // Receipt thumbnails if present
                val logsWithReceipts = logs.filter { !it.receiptPath.isNullOrBlank() && File(it.receiptPath).exists() }
                if (logsWithReceipts.isNotEmpty()) {
                    y += 18f
                    if (y > pageHeight - 160f) {
                        pdf.finishPage(page)
                        pageNumber++
                        page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                        canvas = page.canvas
                        y = margin + 12f
                    }

                    val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.parseColor("#1B365D")
                        textSize = 10f
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    }
                    canvas.drawText("ATTACHED OFFICIAL RECEIPTS", margin, y, secPaint)
                    y += 10f

                    var xCursor = margin
                    val thumbW = 115f
                    val thumbH = 130f
                    logsWithReceipts.take(4).forEach { log ->
                        val bmp = BitmapFactory.decodeFile(log.receiptPath)
                        if (bmp != null) {
                            val boxRect = RectF(xCursor, y, xCursor + thumbW, y + thumbH)
                            canvas.drawRect(boxRect, bgAltPaint)
                            canvas.drawBitmap(
                                bmp,
                                Rect(0, 0, bmp.width, bmp.height),
                                RectF(xCursor + 4f, y + 4f, xCursor + thumbW - 4f, y + thumbH - 24f),
                                null
                            )
                            bmp.recycle()
                            canvas.drawText(log.category.take(16), xCursor + 4f, y + thumbH - 12f, rowTitlePaint.apply { textSize = 7.5f })
                            canvas.drawText(Formatters.formatRM(log.costRm), xCursor + 4f, y + thumbH - 3f, rowSubPaint.apply { textSize = 7f })
                            xCursor += thumbW + 12f
                        }
                    }
                }

                // Footer
                val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#64748B")
                    textSize = 8f
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    "Certified offline logbook export generated by TulusCar Malaysia (\"Telus. Adil. Tentu.\").",
                    pageWidth / 2f,
                    pageHeight - 24f,
                    footerPaint
                )

                pdf.finishPage(page)
                FileOutputStream(destination.fileDescriptor).use { out ->
                    pdf.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            } finally {
                pdf.close()
            }
        }

        private fun drawHeader(canvas: Canvas, pageWidth: Float, margin: Float): Float {
            var y = margin + 18f
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1B365D")
                textSize = 20f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0D9488")
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#334155")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            canvas.drawText("TulusCar", margin, y, brandPaint)
            canvas.drawText("Telus. Adil. Tentu.", margin, y + 14f, taglinePaint)
            canvas.drawText("VEHICLE HEALTH & SERVICE DOSSIER", margin, y + 34f, subPaint)

            val badgeRect = RectF(pageWidth - margin - 130f, margin, pageWidth - margin, margin + 22f)
            val badgeBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#ECFDF5") }
            val badgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0D9488")
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
            canvas.drawRoundRect(badgeRect, 11f, 11f, badgeBg)
            canvas.drawRoundRect(badgeRect, 11f, 11f, badgeBorder)
            val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0D9488")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("VERIFIED LOGBOOK", badgeRect.centerX(), badgeRect.centerY() + 3f, badgeText)

            val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 8.5f
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText("Generated: ${Formatters.formatDateMY(Date())}", pageWidth - margin, margin + 36f, datePaint)

            y += 46f
            val divider = Paint().apply {
                color = Color.parseColor("#1B365D")
                strokeWidth = 2f
            }
            canvas.drawLine(margin, y, pageWidth - margin, y, divider)
            return y + 16f
        }

        private fun drawVehicleSummary(
            canvas: Canvas,
            pageWidth: Float,
            margin: Float,
            startY: Float,
            totalSpend: Double
        ): Float {
            val boxRect = RectF(margin, startY, pageWidth - margin, startY + 62f)
            val boxPaint = Paint().apply { color = Color.parseColor("#F8FAFC") }
            val borderPaint = Paint().apply {
                color = Color.parseColor("#CBD5E1")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRoundRect(boxRect, 8f, 8f, boxPaint)
            canvas.drawRoundRect(boxRect, 8f, 8f, borderPaint)

            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 8f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1B365D")
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            val colWidth = (pageWidth - margin * 2) / 4f
            canvas.drawText("VEHICLE MODEL", margin + 10f, startY + 18f, lblPaint)
            canvas.drawText(vehicle.model.take(20), margin + 10f, startY + 34f, valPaint)

            canvas.drawText("PLATE / YEAR", margin + colWidth + 10f, startY + 18f, lblPaint)
            canvas.drawText("${vehicle.plate} (${vehicle.year})", margin + colWidth + 10f, startY + 34f, valPaint)

            canvas.drawText("ODOMETER", margin + colWidth * 2 + 10f, startY + 18f, lblPaint)
            canvas.drawText(Formatters.formatKm(vehicle.odometer), margin + colWidth * 2 + 10f, startY + 34f, valPaint)

            canvas.drawText("LOGGED SPEND", margin + colWidth * 3 + 10f, startY + 18f, lblPaint)
            canvas.drawText(Formatters.formatRM(totalSpend), margin + colWidth * 3 + 10f, startY + 34f, valPaint)

            if (spec != null) {
                val specPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#475569")
                    textSize = 8f
                }
                canvas.drawText(
                    "OEM Baseline: ${spec.engineCode} • ${spec.components.firstOrNull()?.value ?: ""}",
                    margin + 10f,
                    startY + 52f,
                    specPaint
                )
            }
            return startY + 78f
        }

        private fun drawMileageProgression(
            canvas: Canvas,
            pageWidth: Float,
            margin: Float,
            startY: Float
        ): Float {
            val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1B365D")
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("VERIFIED MILEAGE PROGRESSION", margin, startY, secPaint)

            val sorted = logs.sortedBy { it.mileage }
            val trailText = buildString {
                sorted.forEach {
                    append("${Formatters.formatKm(it.mileage)} (${Formatters.formatDateMY(it.dateIso)})  →  ")
                }
                append("${Formatters.formatKm(vehicle.odometer)} (Current)")
            }
            val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0D9488")
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText(trailText.take(96), margin, startY + 14f, trailPaint)
            return startY + 30f
        }

        private fun drawServiceTableHeader(
            canvas: Canvas,
            pageWidth: Float,
            margin: Float,
            startY: Float
        ): Float {
            val headerRect = RectF(margin, startY, pageWidth - margin, startY + 22f)
            val headerBg = Paint().apply { color = Color.parseColor("#1B365D") }
            canvas.drawRect(headerRect, headerBg)

            val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 8.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText("DATE", margin + 6f, startY + 14f, hPaint)
            canvas.drawText("CATEGORY & DETAILS", margin + 74f, startY + 14f, hPaint)
            canvas.drawText("PROVIDER", margin + 235f, startY + 14f, hPaint)
            val rPaint = Paint(hPaint).apply { textAlign = Paint.Align.RIGHT }
            canvas.drawText("MILEAGE", pageWidth - margin - 80f, startY + 14f, rPaint)
            canvas.drawText("COST", pageWidth - margin - 6f, startY + 14f, rPaint)
            return startY + 22f
        }
    }
}
