package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.OpenableColumns
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.BasavashreeCatalog
import com.example.model.PrintQueueJob
import com.example.model.SelfPrintConfig
import com.example.model.UploadedPrintFile
import java.io.FileOutputStream
import java.io.OutputStream

object SelfPrintEngine {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    /**
     * Reads display name, size, and PDF page count (if PDF) from a SAF document URI.
     */
    fun inspectDocumentUri(context: Context, uri: Uri): UploadedPrintFile {
        var displayName = "Document"
        var sizeBytes = 0L
        val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"

        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    displayName = cursor.getString(nameIdx) ?: displayName
                }
                if (sizeIdx >= 0) {
                    sizeBytes = cursor.getLong(sizeIdx)
                }
            }
        }

        val detectedPages = if (mimeType == "application/pdf" || displayName.endsWith(".pdf", ignoreCase = true)) {
            detectPdfPageCount(context, uri)
        } else {
            1
        }

        return UploadedPrintFile(
            id = "file_${System.currentTimeMillis()}_${uri.hashCode()}",
            uriString = uri.toString(),
            displayName = displayName,
            mimeType = mimeType,
            sizeBytes = sizeBytes,
            pageCount = detectedPages.coerceAtLeast(1)
        )
    }

    private fun detectPdfPageCount(context: Context, uri: Uri): Int {
        return try {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            } ?: 1
        } catch (_: Exception) {
            1
        }
    }

    fun formatFileSize(bytes: Long): String = when {
        bytes <= 0L -> "File ready"
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
        else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    }

    /**
     * Draws a crisp A4 Shop Counter QR Poster for Basavashree Cyber Cafe.
     */
    fun drawShopQrPoster(canvas: Canvas, qrBitmap: Bitmap) {
        val navyDark = Color.parseColor("#0F172A")
        val navyHeader = Color.parseColor("#1E3A8A")
        val royalBlue = Color.parseColor("#2563EB")
        val skyAccent = Color.parseColor("#93C5FD")
        val pureWhite = Color.parseColor("#FFFFFF")

        // White print-safe outer margin with crisp executive navy framed poster
        canvas.drawColor(Color.WHITE)

        // Header banner
        canvas.drawRect(24f, 24f, PAGE_WIDTH - 24f, 168f, Paint().apply { color = navyDark })
        canvas.drawRect(24f, 168f, PAGE_WIDTH - 24f, 176f, Paint().apply { color = royalBlue })

        val centerTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = pureWhite
            textSize = 27f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("BASAVASHREE CYBER CAFE", PAGE_WIDTH / 2f, 84f, centerTitle)

        val subtitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = skyAccent
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("INSTANT QR SELF-PRINT COUNTER", PAGE_WIDTH / 2f, 120f, subtitle)

        val loc = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Near S.K. Degree College, Opp. Trends Mall, Talikoti - 586214", PAGE_WIDTH / 2f, 148f, loc)

        // Outer Frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyDark
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(24f, 24f, PAGE_WIDTH - 24f, PAGE_HEIGHT - 24f, framePaint)

        // Instruction Headline
        val scanHeadline = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyHeader
            textSize = 21f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SCAN TO UPLOAD & PRINT INSTANTLY", PAGE_WIDTH / 2f, 218f, scanHeadline)

        // Framed QR Code Box
        val qrBoxSize = 290f
        val qrLeft = (PAGE_WIDTH - qrBoxSize) / 2f
        val qrTop = 238f
        val qrRect = RectF(qrLeft, qrTop, qrLeft + qrBoxSize, qrTop + qrBoxSize)
        canvas.drawRoundRect(
            RectF(qrLeft - 14f, qrTop - 14f, qrLeft + qrBoxSize + 14f, qrTop + qrBoxSize + 14f),
            18f,
            18f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = royalBlue
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
        )
        canvas.drawBitmap(qrBitmap, Rect(0, 0, qrBitmap.width, qrBitmap.height), qrRect, Paint(Paint.FILTER_BITMAP_FLAG))

        // Portal URL Pill
        val pillRect = RectF(78f, 558f, PAGE_WIDTH - 78f, 594f)
        canvas.drawRoundRect(pillRect, 12f, 12f, Paint().apply { color = navyDark })
        val urlPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = skyAccent
            textSize = 13.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(SelfPrintConfig.PORTAL_URL, PAGE_WIDTH / 2f, 581f, urlPaint)

        // 3 Easy Steps
        val stepTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyDark
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("1. Scan QR Code   •   2. Upload PDF / Photo   •   3. Collect Print", PAGE_WIDTH / 2f, 632f, stepTitle)

        // Pricing Strip
        val priceBox = RectF(54f, 654f, PAGE_WIDTH - 54f, 720f)
        canvas.drawRoundRect(priceBox, 14f, 14f, Paint().apply { color = Color.parseColor("#EFF6FF") })
        canvas.drawRoundRect(
            priceBox,
            14f,
            14f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = royalBlue
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
        )
        val pricePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyHeader
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("B&W Print: ₹2 / page    |    Color Print: ₹10 / page", PAGE_WIDTH / 2f, 682f, pricePaint)
        val paperPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyDark
            textSize = 11.5f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("A4  •  Legal  •  12×18 Glossy  •  Single & Front-Back Duplex", PAGE_WIDTH / 2f, 706f, paperPaint)

        // Footer Contact
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = navyDark
            textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val info = BasavashreeCatalog.businessInfo
        canvas.drawText(
            "WhatsApp / Call: ${info.primaryPhoneDisplay}  |  ${info.secondaryPhoneDisplay}",
            PAGE_WIDTH / 2f,
            760f,
            footerPaint
        )
        val emailPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "Email: ${info.primaryEmail}  •  Open Daily: 8:00 AM – 10:00 PM",
            PAGE_WIDTH / 2f,
            782f,
            emailPaint
        )
    }

    fun writeShopQrPosterPdf(qrBitmap: Bitmap, outputStream: OutputStream) {
        val doc = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            drawShopQrPoster(page.canvas, qrBitmap)
            doc.finishPage(page)
            doc.writeTo(outputStream)
            outputStream.flush()
        } finally {
            doc.close()
        }
    }

    /**
     * Triggers Android native PrintManager to print the A4 Shop QR Counter Poster.
     */
    fun printShopQrPoster(context: Context, qrBitmap: Bitmap) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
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
                val info = PrintDocumentInfo.Builder("Basavashree_Cyber_Cafe_QR_Poster.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        writeShopQrPosterPdf(qrBitmap, out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print("Basavashree Cyber Cafe QR Poster", adapter, PrintAttributes.Builder().build())
    }

    /**
     * Triggers Android native PrintManager for a submitted PrintQueueJob:
     * If the job has a PDF file, streams the actual PDF directly to the printer;
     * If image(s), renders the images onto crisp A4 pages;
     * Otherwise prints a clean formatted Shop Print Job Slip for the operator.
     */
    fun printQueueJob(context: Context, job: PrintQueueJob) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val primaryPdf = job.files.firstOrNull {
            it.mimeType == "application/pdf" || it.displayName.endsWith(".pdf", ignoreCase = true)
        }

        val adapter = object : PrintDocumentAdapter() {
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
                val info = PrintDocumentInfo.Builder("Basavashree_${job.tokenId.replace("#", "")}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    if (primaryPdf != null) {
                        context.contentResolver.openInputStream(Uri.parse(primaryPdf.uriString))?.use { input ->
                            FileOutputStream(destination.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        } ?: writeJobTicketPdf(context, job, destination)
                    } else {
                        writeJobTicketPdf(context, job, destination)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        printManager.print("Print Job ${job.tokenId} - ${job.customerName}", adapter, PrintAttributes.Builder().build())
    }

    private fun writeJobTicketPdf(context: Context, job: PrintQueueJob, destination: ParcelFileDescriptor) {
        val doc = PdfDocument()
        try {
            val imageFiles = job.files.filter { it.mimeType.startsWith("image/") }
            if (imageFiles.isNotEmpty()) {
                imageFiles.forEachIndexed { index, file ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, index + 1).create()
                    val page = doc.startPage(pageInfo)
                    page.canvas.drawColor(Color.WHITE)
                    val bmp = try {
                        context.contentResolver.openInputStream(Uri.parse(file.uriString))?.use {
                            BitmapFactory.decodeStream(it)
                        }
                    } catch (_: Exception) {
                        null
                    }
                    if (bmp != null) {
                        val margin = 28f
                        val availW = PAGE_WIDTH - margin * 2
                        val availH = PAGE_HEIGHT - margin * 2
                        val ratio = minOf(availW / bmp.width, availH / bmp.height)
                        val drawW = bmp.width * ratio
                        val drawH = bmp.height * ratio
                        val left = (PAGE_WIDTH - drawW) / 2f
                        val top = (PAGE_HEIGHT - drawH) / 2f
                        page.canvas.drawBitmap(
                            bmp,
                            Rect(0, 0, bmp.width, bmp.height),
                            RectF(left, top, left + drawW, top + drawH),
                            Paint(Paint.FILTER_BITMAP_FLAG)
                        )
                        bmp.recycle()
                    }
                    doc.finishPage(page)
                }
            } else {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
                val page = doc.startPage(pageInfo)
                drawPrintSlip(page.canvas, job)
                doc.finishPage(page)
            }
            FileOutputStream(destination.fileDescriptor).use { out ->
                doc.writeTo(out)
                out.flush()
            }
        } finally {
            doc.close()
        }
    }

    private fun drawPrintSlip(canvas: Canvas, job: PrintQueueJob) {
        canvas.drawColor(Color.WHITE)
        val title = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 13f
        }
        canvas.drawText("BASAVASHREE CYBER CAFE — PRINT SLIP", 40f, 60f, title)
        val details = buildString {
            appendLine("Token ID: ${job.tokenId}")
            appendLine("Customer: ${job.customerName}")
            appendLine("Mobile: ${job.mobileNumber}")
            appendLine("Submitted: ${job.submittedAtFormatted}")
            appendLine("Print Type: ${job.printType.label.en}")
            appendLine("Paper Size: ${job.paperSize.label.en}")
            appendLine("Sides: ${job.sides.label.en}")
            appendLine("Copies: ${job.copies}  |  Total Pages/Copy: ${job.totalPagesPerCopy}")
            appendLine("Estimated Total: ₹${job.estimatedTotalInr}")
            appendLine()
            appendLine("Files:")
            job.files.forEach { appendLine("• ${it.displayName} (${it.pageCount} pg)") }
            if (job.notes.isNotBlank()) {
                appendLine("\nNotes: ${job.notes}")
            }
        }
        val layout = StaticLayout.Builder.obtain(details, 0, details.length, body, PAGE_WIDTH - 80).build()
        canvas.save()
        canvas.translate(40f, 90f)
        layout.draw(canvas)
        canvas.restore()
    }
}
