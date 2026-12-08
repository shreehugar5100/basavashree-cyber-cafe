package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.ResumeData
import com.example.model.ResumeTemplateType
import java.io.OutputStream
import kotlin.math.min

object ResumePdfEngine {

    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    fun renderPreviewBitmap(
        data: ResumeData,
        photoBitmap: Bitmap?,
        scale: Float = 2f
    ): Bitmap {
        val widthPx = (PAGE_WIDTH * scale).toInt()
        val heightPx = (PAGE_HEIGHT * scale).toInt()
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)
        drawResumePage(canvas, data, photoBitmap)
        return bitmap
    }

    fun writePdfToStream(
        data: ResumeData,
        photoBitmap: Bitmap?,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawResumePage(page.canvas, data, photoBitmap)
            document.finishPage(page)
            document.writeTo(outputStream)
            outputStream.flush()
        } finally {
            document.close()
        }
    }

    fun loadScaledPhotoBitmap(context: Context, uri: Uri, maxDim: Int = 320): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > maxDim * 2 ||
                boundsOpts.outHeight / sampleSize > maxDim * 2
            ) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val squareSize = min(raw.width, raw.height)
            val xOff = (raw.width - squareSize) / 2
            val yOff = (raw.height - squareSize) / 2
            val cropped = Bitmap.createBitmap(raw, xOff, yOff, squareSize, squareSize)
            if (cropped != raw) raw.recycle()
            val scaled = Bitmap.createScaledBitmap(cropped, maxDim, maxDim, true)
            if (scaled != cropped) cropped.recycle()
            scaled
        } catch (_: Exception) {
            null
        }
    }

    fun drawResumePage(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        // Pure white A4 page base
        val bgPaint = Paint().apply { color = Color.WHITE; style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        when (data.selectedTemplate) {
            ResumeTemplateType.CLASSIC_GOVT_BIODATA -> drawClassicGovtBiodata(canvas, data, photo)
            ResumeTemplateType.MODERN_EXECUTIVE_BLUE -> drawModernExecutiveBlue(canvas, data, photo)
            ResumeTemplateType.MINIMALIST_CORPORATE_WHITE -> drawMinimalistCorporate(canvas, data, photo)
            ResumeTemplateType.ACADEMIC_TEACHER_PROFILE -> drawAcademicTeacher(canvas, data, photo)
            ResumeTemplateType.CREATIVE_DESIGNER_IT -> drawSidebarLayout(
                canvas = canvas,
                data = data,
                photo = photo,
                sidebarColor = Color.parseColor("#0F5257"),
                accentColor = Color.parseColor("#0D9488"),
                showSkillBars = true
            )
            ResumeTemplateType.COMPACT_ONE_PAGE_FRESHER -> drawCompactFresher(canvas, data, photo)
            ResumeTemplateType.ROYAL_GOLD_NAVY_FORMAL -> drawRoyalGoldNavy(canvas, data, photo)
            ResumeTemplateType.TWO_COLUMN_LEFT_SIDEBAR -> drawSidebarLayout(
                canvas = canvas,
                data = data,
                photo = photo,
                sidebarColor = Color.parseColor("#1E293B"),
                accentColor = Color.parseColor("#2563EB"),
                showSkillBars = false
            )
            ResumeTemplateType.BANKING_FINANCE_PRO -> drawBankingFinance(canvas, data, photo)
            ResumeTemplateType.ELEGANT_MONOCHROME_PRINT -> drawMonochromePrint(canvas, data, photo)
        }
    }

    // -------------------------------------------------------------------------
    // Template 1: Classic Govt & Private Job Bio-Data (Karnataka bordered style)
    // -------------------------------------------------------------------------
    private fun drawClassicGovtBiodata(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val primary = Color.parseColor("#1E3A5F")
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primary
            style = Paint.Style.STROKE
            strokeWidth = 2.0f
        }
        canvas.drawRect(22f, 22f, PAGE_WIDTH - 22f, PAGE_HEIGHT - 22f, borderPaint)
        borderPaint.strokeWidth = 0.8f
        canvas.drawRect(26f, 26f, PAGE_WIDTH - 26f, PAGE_HEIGHT - 26f, borderPaint)

        val left = 40f
        val right = PAGE_WIDTH - 40f
        var y = 44f

        // Centered Title
        val titlePaint = makeTextPaint(16f, primary, bold = true, serif = true).apply {
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("CURRICULUM VITAE / BIO-DATA", PAGE_WIDTH / 2f, y + 12f, titlePaint)
        y += 22f
        drawRule(canvas, left, right, y, primary, 1.4f)
        y += 12f

        // Header block with optional photo box on right
        val photoSize = 72f
        val headerTextWidth = if (photo != null) (right - left - photoSize - 14f) else (right - left)
        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize, y, right, y + photoSize), circle = false, borderColor = primary)
        }

        val nameDisplay = data.fullName.ifBlank { "YOUR FULL NAME" }.uppercase()
        y = drawWrappedText(canvas, nameDisplay, left, y, headerTextWidth, makeTextPaint(15f, Color.BLACK, bold = true))
        y += 3f
        val contactLines = buildList {
            if (data.mobileNumber.isNotBlank()) add("Mobile: ${data.mobileNumber}")
            if (data.emailId.isNotBlank()) add("Email: ${data.emailId}")
            if (data.fullAddress.isNotBlank()) add("Address: ${data.fullAddress}")
        }.joinToString("\n")
        y = drawWrappedText(canvas, contactLines.ifBlank { "Mobile: +91 XXXXX XXXXX  |  Talikoti, Karnataka" }, left, y, headerTextWidth, makeTextPaint(9.5f, Color.parseColor("#334155")))
        if (photo != null && y < 44f + 22f + 12f + photoSize + 6f) {
            y = 44f + 22f + 12f + photoSize + 6f
        } else {
            y += 10f
        }

        // Career Objective
        y = drawSectionBar(canvas, "CAREER OBJECTIVE", left, right, y, Color.parseColor("#E8EEF5"), primary)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1E293B"))) + 10f

        // Educational Qualifications Table
        y = drawSectionBar(canvas, "EDUCATIONAL QUALIFICATIONS", left, right, y, Color.parseColor("#E8EEF5"), primary)
        y = drawEducationTable(canvas, data, left, right, y, primary, Color.parseColor("#F1F5F9")) + 10f

        // Computer Skills
        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawSectionBar(canvas, "COMPUTER & TECHNICAL SKILLS", left, right, y, Color.parseColor("#E8EEF5"), primary)
            y = drawBulletList(canvas, skills, left, right, y, 9.5f, Color.parseColor("#1E293B")) + 8f
        }

        // Experience & Achievements
        if (data.workExperience.isNotBlank()) {
            y = drawSectionBar(canvas, "WORK EXPERIENCE", left, right, y, Color.parseColor("#E8EEF5"), primary)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1E293B"))) + 8f
        }
        if (data.achievements.isNotBlank()) {
            y = drawSectionBar(canvas, "ACHIEVEMENTS & ACTIVITIES", left, right, y, Color.parseColor("#E8EEF5"), primary)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1E293B"))) + 8f
        }

        // Personal Details Bio Table
        y = drawSectionBar(canvas, "PERSONAL DETAILS", left, right, y, Color.parseColor("#E8EEF5"), primary)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9.5f) + 10f

        // Declaration & Signature
        drawDeclarationAndSignature(canvas, data, left, right, y, primary)
    }

    // -------------------------------------------------------------------------
    // Template 2: Modern Executive Blue
    // -------------------------------------------------------------------------
    private fun drawModernExecutiveBlue(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val accent = Color.parseColor("#1D4ED8")
        val headerBg = Color.parseColor("#0F295C")
        val fill = Paint().apply { color = headerBg; style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 118f, fill)

        val accentBar = Paint().apply { color = Color.parseColor("#3B82F6"); style = Paint.Style.FILL }
        canvas.drawRect(0f, 118f, PAGE_WIDTH.toFloat(), 123f, accentBar)

        val left = 36f
        val right = PAGE_WIDTH - 36f
        val photoSize = 74f
        val textMaxW = if (photo != null) (right - left - photoSize - 16f) else (right - left)

        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize, 22f, right, 22f + photoSize), circle = true, borderColor = Color.WHITE)
        }

        var hy = 24f
        hy = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }, left, hy, textMaxW, makeTextPaint(20f, Color.WHITE, bold = true))
        hy += 4f
        val subtitle = buildList {
            if (data.mobileNumber.isNotBlank()) add(data.mobileNumber)
            if (data.emailId.isNotBlank()) add(data.emailId)
        }.joinToString("  •  ")
        hy = drawWrappedText(canvas, subtitle.ifBlank { "+91 XXXXX XXXXX  •  email@example.com" }, left, hy, textMaxW, makeTextPaint(10f, Color.parseColor("#BFDBFE")))
        hy += 3f
        drawWrappedText(canvas, data.fullAddress, left, hy, textMaxW, makeTextPaint(9f, Color.parseColor("#E2E8F0")))

        var y = 140f
        y = drawAccentHeading(canvas, "CAREER OBJECTIVE", left, right, y, accent)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1E293B"))) + 12f

        y = drawAccentHeading(canvas, "EDUCATION", left, right, y, accent)
        y = drawEducationTable(canvas, data, left, right, y, accent, Color.parseColor("#EFF6FF")) + 12f

        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawAccentHeading(canvas, "TECHNICAL & COMPUTER SKILLS", left, right, y, accent)
            y = drawSkillChips(canvas, skills, left, right, y, Color.parseColor("#DBEAFE"), accent) + 12f
        }

        if (data.workExperience.isNotBlank()) {
            y = drawAccentHeading(canvas, "WORK EXPERIENCE", left, right, y, accent)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1E293B"))) + 10f
        }

        if (data.achievements.isNotBlank()) {
            y = drawAccentHeading(canvas, "ACHIEVEMENTS", left, right, y, accent)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1E293B"))) + 10f
        }

        y = drawAccentHeading(canvas, "PERSONAL PROFILE", left, right, y, accent)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9.2f) + 10f

        drawDeclarationAndSignature(canvas, data, left, right, y, accent)
    }

    // -------------------------------------------------------------------------
    // Template 3: Minimalist Corporate White (ATS-Friendly B&W)
    // -------------------------------------------------------------------------
    private fun drawMinimalistCorporate(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val left = 42f
        val right = PAGE_WIDTH - 42f
        val black = Color.parseColor("#111827")
        val muted = Color.parseColor("#4B5563")
        var y = 38f

        val photoSize = 64f
        val nameW = if (photo != null) (right - left - photoSize - 12f) else (right - left)
        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize, y, right, y + photoSize), circle = false, borderColor = black)
        }

        y = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }.uppercase(), left, y, nameW, makeTextPaint(20f, black, bold = true))
        y += 3f
        val contact = listOfNotNull(
            data.mobileNumber.takeIf { it.isNotBlank() },
            data.emailId.takeIf { it.isNotBlank() },
            data.fullAddress.takeIf { it.isNotBlank() }
        ).joinToString(" | ")
        y = drawWrappedText(canvas, contact.ifBlank { "Talikoti, Vijayapura, Karnataka" }, left, y, nameW, makeTextPaint(9f, muted))
        if (photo != null && y < 38f + photoSize + 6f) y = 38f + photoSize + 6f else y += 10f

        drawRule(canvas, left, right, y, black, 1.8f)
        y += 14f

        y = drawMinimalHeading(canvas, "SUMMARY / CAREER OBJECTIVE", left, right, y, black)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.5f, black)) + 12f

        y = drawMinimalHeading(canvas, "EDUCATION", left, right, y, black)
        y = drawEducationTable(canvas, data, left, right, y, black, Color.parseColor("#F9FAFB")) + 12f

        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawMinimalHeading(canvas, "SKILLS", left, right, y, black)
            y = drawWrappedText(canvas, skills.joinToString("  •  "), left, y, right - left, makeTextPaint(9.5f, black)) + 12f
        }

        if (data.workExperience.isNotBlank()) {
            y = drawMinimalHeading(canvas, "EXPERIENCE", left, right, y, black)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.5f, black)) + 12f
        }

        if (data.achievements.isNotBlank()) {
            y = drawMinimalHeading(canvas, "ACHIEVEMENTS", left, right, y, black)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.5f, black)) + 12f
        }

        y = drawMinimalHeading(canvas, "PERSONAL INFORMATION", left, right, y, black)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9.2f) + 10f

        drawDeclarationAndSignature(canvas, data, left, right, y, black)
    }

    // -------------------------------------------------------------------------
    // Template 4: Academic & Teacher Profile (B.Ed / Lecturer / School Teacher)
    // -------------------------------------------------------------------------
    private fun drawAcademicTeacher(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val burgundy = Color.parseColor("#7C1D2E")
        val creamTint = Color.parseColor("#FDF2F4")
        val left = 38f
        val right = PAGE_WIDTH - 38f

        // Top scholarly ribbon
        val topPaint = Paint().apply { color = burgundy; style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 14f, topPaint)

        var y = 30f
        val photoSize = 70f
        val headerW = if (photo != null) (right - left - photoSize - 14f) else (right - left)
        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize, y, right, y + photoSize), circle = false, borderColor = burgundy)
        }

        y = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }, left, y, headerW, makeTextPaint(19f, burgundy, bold = true, serif = true))
        y += 2f
        y = drawWrappedText(canvas, "Academic & Teaching Profile", left, y, headerW, makeTextPaint(10f, Color.parseColor("#9F1239"), bold = true, serif = true))
        y += 4f
        val contact = listOfNotNull(
            data.mobileNumber.takeIf { it.isNotBlank() },
            data.emailId.takeIf { it.isNotBlank() },
            data.fullAddress.takeIf { it.isNotBlank() }
        ).joinToString("  •  ")
        y = drawWrappedText(canvas, contact.ifBlank { "Talikoti, Vijayapura, Karnataka" }, left, y, headerW, makeTextPaint(9f, Color.parseColor("#374151")))
        if (photo != null && y < 30f + photoSize + 6f) y = 30f + photoSize + 6f else y += 10f

        drawRule(canvas, left, right, y, burgundy, 1.8f)
        drawRule(canvas, left, right, y + 3.5f, Color.parseColor("#D97706"), 0.8f)
        y += 14f

        y = drawSectionBar(canvas, "TEACHING OBJECTIVE", left, right, y, creamTint, burgundy)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1F2937"), serif = true)) + 10f

        y = drawSectionBar(canvas, "ACADEMIC QUALIFICATIONS", left, right, y, creamTint, burgundy)
        y = drawEducationTable(canvas, data, left, right, y, burgundy, creamTint) + 10f

        if (data.workExperience.isNotBlank()) {
            y = drawSectionBar(canvas, "TEACHING / WORK EXPERIENCE", left, right, y, creamTint, burgundy)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1F2937"))) + 10f
        }

        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawSectionBar(canvas, "COMPUTER & PEDAGOGICAL SKILLS", left, right, y, creamTint, burgundy)
            y = drawBulletList(canvas, skills, left, right, y, 9.3f, Color.parseColor("#1F2937")) + 8f
        }

        if (data.achievements.isNotBlank()) {
            y = drawSectionBar(canvas, "CERTIFICATIONS & ACHIEVEMENTS", left, right, y, creamTint, burgundy)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1F2937"))) + 8f
        }

        y = drawSectionBar(canvas, "PERSONAL BIO-DATA", left, right, y, creamTint, burgundy)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9.2f) + 10f

        drawDeclarationAndSignature(canvas, data, left, right, y, burgundy)
    }

    // -------------------------------------------------------------------------
    // Template 5 (Creative Designer & IT) & Template 8 (Two-Column Left Sidebar)
    // -------------------------------------------------------------------------
    private fun drawSidebarLayout(
        canvas: Canvas,
        data: ResumeData,
        photo: Bitmap?,
        sidebarColor: Int,
        accentColor: Int,
        showSkillBars: Boolean
    ) {
        val sidebarW = 192f
        val sideBg = Paint().apply { color = sidebarColor; style = Paint.Style.FILL }
        canvas.drawRect(0f, 0f, sidebarW, PAGE_HEIGHT.toFloat(), sideBg)

        // Sidebar content
        val sLeft = 18f
        val sWidth = sidebarW - 36f
        var sy = 30f

        if (photo != null) {
            val photoSize = 86f
            val px = (sidebarW - photoSize) / 2f
            drawPhoto(canvas, photo, RectF(px, sy, px + photoSize, sy + photoSize), circle = showSkillBars, borderColor = Color.WHITE)
            sy += photoSize + 16f
        } else {
            // Monogram initials circle
            val initials = data.fullName.trim().split(" ").filter { it.isNotEmpty() }.take(2)
                .joinToString("") { it.first().uppercase() }.ifBlank { "CV" }
            val circleR = 34f
            val cx = sidebarW / 2f
            val cy = sy + circleR
            canvas.drawCircle(cx, cy, circleR, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor })
            val initPaint = makeTextPaint(20f, Color.WHITE, bold = true).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText(initials, cx, cy + 7f, initPaint)
            sy += circleR * 2 + 16f
        }

        // Contact in sidebar
        sy = drawSidebarSectionHeader(canvas, "CONTACT", sLeft, sWidth, sy)
        if (data.mobileNumber.isNotBlank()) {
            sy = drawWrappedText(canvas, "Phone: ${data.mobileNumber}", sLeft, sy, sWidth, makeTextPaint(8.8f, Color.WHITE)) + 5f
        }
        if (data.emailId.isNotBlank()) {
            sy = drawWrappedText(canvas, "Email: ${data.emailId}", sLeft, sy, sWidth, makeTextPaint(8.8f, Color.WHITE)) + 5f
        }
        if (data.fullAddress.isNotBlank()) {
            sy = drawWrappedText(canvas, "Address:\n${data.fullAddress}", sLeft, sy, sWidth, makeTextPaint(8.5f, Color.parseColor("#E2E8F0"))) + 12f
        }

        // Personal info in sidebar
        sy = drawSidebarSectionHeader(canvas, "PERSONAL INFO", sLeft, sWidth, sy)
        val personalPairs = listOfNotNull(
            data.fatherName.takeIf { it.isNotBlank() }?.let { "Father: $it" },
            data.dateOfBirth.takeIf { it.isNotBlank() }?.let { "DOB: $it" },
            "Gender: ${data.gender}",
            "Status: ${data.maritalStatus}"
        )
        personalPairs.forEach { line ->
            sy = drawWrappedText(canvas, line, sLeft, sy, sWidth, makeTextPaint(8.8f, Color.parseColor("#E2E8F0"))) + 4f
        }
        sy += 10f

        // Languages in sidebar
        if (data.languagesKnown.isNotBlank()) {
            sy = drawSidebarSectionHeader(canvas, "LANGUAGES", sLeft, sWidth, sy)
            sy = drawWrappedText(canvas, data.languagesKnown, sLeft, sy, sWidth, makeTextPaint(8.8f, Color.WHITE)) + 12f
        }

        // Skill bars inside sidebar for Template 5 (Creative Designer & IT)
        val skills = data.allSkillsList()
        if (showSkillBars && skills.isNotEmpty()) {
            sy = drawSidebarSectionHeader(canvas, "KEY SKILLS", sLeft, sWidth, sy)
            skills.take(7).forEachIndexed { idx, skill ->
                if (sy < PAGE_HEIGHT - 36f) {
                    sy = drawWrappedText(canvas, skill, sLeft, sy, sWidth, makeTextPaint(8.5f, Color.WHITE, bold = true)) + 3f
                    val trackPaint = Paint().apply { color = Color.parseColor("#33FFFFFF") }
                    val fillPaint = Paint().apply { color = Color.parseColor("#FBBF24") }
                    val ratio = (0.92f - (idx * 0.05f)).coerceAtLeast(0.65f)
                    canvas.drawRoundRect(RectF(sLeft, sy, sLeft + sWidth, sy + 5f), 2.5f, 2.5f, trackPaint)
                    canvas.drawRoundRect(RectF(sLeft, sy, sLeft + sWidth * ratio, sy + 5f), 2.5f, 2.5f, fillPaint)
                    sy += 12f
                }
            }
        }

        // Right Main Column
        val mLeft = sidebarW + 22f
        val mRight = PAGE_WIDTH - 24f
        val mWidth = mRight - mLeft
        var my = 32f

        my = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }.uppercase(), mLeft, my, mWidth, makeTextPaint(19f, sidebarColor, bold = true))
        my += 4f
        drawRule(canvas, mLeft, mRight, my, accentColor, 2.4f)
        my += 14f

        my = drawAccentHeading(canvas, "CAREER OBJECTIVE", mLeft, mRight, my, accentColor)
        my = drawWrappedText(canvas, data.careerObjective, mLeft, my, mWidth, makeTextPaint(9.2f, Color.parseColor("#1E293B"))) + 12f

        my = drawAccentHeading(canvas, "EDUCATION", mLeft, mRight, my, accentColor)
        my = drawEducationTable(canvas, data, mLeft, mRight, my, sidebarColor, Color.parseColor("#F1F5F9")) + 12f

        if (!showSkillBars && skills.isNotEmpty()) {
            my = drawAccentHeading(canvas, "COMPUTER SKILLS", mLeft, mRight, my, accentColor)
            my = drawSkillChips(canvas, skills, mLeft, mRight, my, Color.parseColor("#E0E7FF"), sidebarColor) + 12f
        }

        if (data.workExperience.isNotBlank()) {
            my = drawAccentHeading(canvas, "WORK EXPERIENCE", mLeft, mRight, my, accentColor)
            my = drawWrappedText(canvas, data.workExperience, mLeft, my, mWidth, makeTextPaint(9.2f, Color.parseColor("#1E293B"))) + 10f
        }

        if (data.achievements.isNotBlank()) {
            my = drawAccentHeading(canvas, "ACHIEVEMENTS", mLeft, mRight, my, accentColor)
            my = drawWrappedText(canvas, data.achievements, mLeft, my, mWidth, makeTextPaint(9.2f, Color.parseColor("#1E293B"))) + 10f
        }

        drawDeclarationAndSignature(canvas, data, mLeft, mRight, my, sidebarColor)
    }

    // -------------------------------------------------------------------------
    // Template 6: Compact One-Page Fresher
    // -------------------------------------------------------------------------
    private fun drawCompactFresher(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val orange = Color.parseColor("#EA580C")
        val warmTint = Color.parseColor("#FFF7ED")
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 8f, Paint().apply { color = orange })

        val left = 34f
        val right = PAGE_WIDTH - 34f
        var y = 24f

        val photoSize = 62f
        val nameW = if (photo != null) (right - left - photoSize - 12f) else (right - left)
        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize, y, right, y + photoSize), circle = true, borderColor = orange)
        }

        y = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }, left, y, nameW, makeTextPaint(18f, Color.parseColor("#1C1917"), bold = true))
        y += 3f
        val line = listOfNotNull(
            data.mobileNumber.takeIf { it.isNotBlank() },
            data.emailId.takeIf { it.isNotBlank() }
        ).joinToString("  |  ")
        y = drawWrappedText(canvas, line.ifBlank { "+91 XXXXX XXXXX  |  email@example.com" }, left, y, nameW, makeTextPaint(9.5f, orange, bold = true))
        y += 2f
        y = drawWrappedText(canvas, data.fullAddress, left, y, nameW, makeTextPaint(8.8f, Color.parseColor("#57534E")))
        if (photo != null && y < 24f + photoSize + 6f) y = 24f + photoSize + 6f else y += 8f

        drawRule(canvas, left, right, y, orange, 1.4f)
        y += 12f

        y = drawSectionBar(canvas, "OBJECTIVE", left, right, y, warmTint, orange)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.2f, Color.parseColor("#1C1917"))) + 9f

        y = drawSectionBar(canvas, "ACADEMIC RECORD", left, right, y, warmTint, orange)
        y = drawEducationTable(canvas, data, left, right, y, orange, warmTint) + 9f

        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawSectionBar(canvas, "COMPUTER & TECHNICAL SKILLS", left, right, y, warmTint, orange)
            y = drawSkillChips(canvas, skills, left, right, y, warmTint, orange) + 9f
        }

        if (data.workExperience.isNotBlank()) {
            y = drawSectionBar(canvas, "PROJECTS / EXPERIENCE", left, right, y, warmTint, orange)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.2f, Color.parseColor("#1C1917"))) + 9f
        }

        if (data.achievements.isNotBlank()) {
            y = drawSectionBar(canvas, "ACHIEVEMENTS", left, right, y, warmTint, orange)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.2f, Color.parseColor("#1C1917"))) + 9f
        }

        y = drawSectionBar(canvas, "PERSONAL DETAILS", left, right, y, warmTint, orange)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9f) + 8f

        drawDeclarationAndSignature(canvas, data, left, right, y, orange)
    }

    // -------------------------------------------------------------------------
    // Template 7: Royal Gold & Navy Formal
    // -------------------------------------------------------------------------
    private fun drawRoyalGoldNavy(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val navy = Color.parseColor("#0F2547")
        val gold = Color.parseColor("#C27803")
        val goldTint = Color.parseColor("#FEF9E7")

        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 112f, Paint().apply { color = navy })
        canvas.drawRect(0f, 112f, PAGE_WIDTH.toFloat(), 118f, Paint().apply { color = gold })

        val left = 36f
        val right = PAGE_WIDTH - 36f
        val photoSize = 72f
        val headerW = if (photo != null) (right - left - photoSize - 16f) else (right - left)

        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize, 20f, right, 20f + photoSize), circle = false, borderColor = gold)
        }

        var hy = 22f
        hy = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }.uppercase(), left, hy, headerW, makeTextPaint(19f, Color.WHITE, bold = true, serif = true))
        hy += 4f
        val contact = listOfNotNull(
            data.mobileNumber.takeIf { it.isNotBlank() },
            data.emailId.takeIf { it.isNotBlank() }
        ).joinToString("  •  ")
        hy = drawWrappedText(canvas, contact.ifBlank { "+91 XXXXX XXXXX  •  email@example.com" }, left, hy, headerW, makeTextPaint(9.5f, Color.parseColor("#FDE68A"), bold = true))
        hy += 3f
        drawWrappedText(canvas, data.fullAddress, left, hy, headerW, makeTextPaint(8.8f, Color.parseColor("#CBD5E1")))

        var y = 134f
        y = drawSectionBar(canvas, "CAREER OBJECTIVE", left, right, y, goldTint, navy)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.5f, Color.parseColor("#1E293B"))) + 10f

        y = drawSectionBar(canvas, "EDUCATIONAL QUALIFICATIONS", left, right, y, goldTint, navy)
        y = drawEducationTable(canvas, data, left, right, y, navy, goldTint) + 10f

        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawSectionBar(canvas, "TECHNICAL & COMPUTER PROFICIENCY", left, right, y, goldTint, navy)
            y = drawBulletList(canvas, skills, left, right, y, 9.3f, Color.parseColor("#1E293B")) + 8f
        }

        if (data.workExperience.isNotBlank()) {
            y = drawSectionBar(canvas, "EXPERIENCE", left, right, y, goldTint, navy)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.3f, Color.parseColor("#1E293B"))) + 8f
        }

        if (data.achievements.isNotBlank()) {
            y = drawSectionBar(canvas, "ACHIEVEMENTS", left, right, y, goldTint, navy)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.3f, Color.parseColor("#1E293B"))) + 8f
        }

        y = drawSectionBar(canvas, "PERSONAL BIO-DATA", left, right, y, goldTint, navy)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9.2f) + 10f

        drawDeclarationAndSignature(canvas, data, left, right, y, navy)
    }

    // -------------------------------------------------------------------------
    // Template 9: Banking & Finance Professional
    // -------------------------------------------------------------------------
    private fun drawBankingFinance(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val bankBlue = Color.parseColor("#1E40AF")
        val lightBlue = Color.parseColor("#EFF6FF")
        val left = 36f
        val right = PAGE_WIDTH - 36f
        var y = 30f

        // Structured header box
        val boxRect = RectF(left, y, right, y + 84f)
        canvas.drawRect(boxRect, Paint().apply { color = lightBlue; style = Paint.Style.FILL })
        canvas.drawRect(boxRect, Paint().apply { color = bankBlue; style = Paint.Style.STROKE; strokeWidth = 1.5f })

        val photoSize = 64f
        val innerLeft = left + 12f
        val innerW = if (photo != null) (right - innerLeft - photoSize - 20f) else (right - innerLeft - 12f)
        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize - 10f, y + 10f, right - 10f, y + 10f + photoSize), circle = false, borderColor = bankBlue)
        }

        var hy = y + 10f
        hy = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }.uppercase(), innerLeft, hy, innerW, makeTextPaint(16.5f, bankBlue, bold = true))
        hy += 3f
        val contact = listOfNotNull(
            data.mobileNumber.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
            data.emailId.takeIf { it.isNotBlank() }?.let { "Email: $it" }
        ).joinToString("  |  ")
        hy = drawWrappedText(canvas, contact.ifBlank { "Ph: +91 XXXXX XXXXX" }, innerLeft, hy, innerW, makeTextPaint(9.2f, Color.parseColor("#1E293B"), bold = true))
        hy += 3f
        drawWrappedText(canvas, data.fullAddress, innerLeft, hy, innerW, makeTextPaint(8.8f, Color.parseColor("#334155")))

        y += 98f

        y = drawSectionBar(canvas, "PROFESSIONAL OBJECTIVE", left, right, y, lightBlue, bankBlue)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.4f, Color.parseColor("#0F172A"))) + 10f

        y = drawSectionBar(canvas, "ACADEMIC & FINANCE CREDENTIALS", left, right, y, lightBlue, bankBlue)
        y = drawEducationTable(canvas, data, left, right, y, bankBlue, lightBlue) + 10f

        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawSectionBar(canvas, "ACCOUNTING, BANKING & COMPUTER SKILLS", left, right, y, lightBlue, bankBlue)
            y = drawBulletList(canvas, skills, left, right, y, 9.3f, Color.parseColor("#0F172A")) + 8f
        }

        if (data.workExperience.isNotBlank()) {
            y = drawSectionBar(canvas, "EXPERIENCE SUMMARY", left, right, y, lightBlue, bankBlue)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.3f, Color.parseColor("#0F172A"))) + 8f
        }

        if (data.achievements.isNotBlank()) {
            y = drawSectionBar(canvas, "CERTIFICATIONS & ACHIEVEMENTS", left, right, y, lightBlue, bankBlue)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.3f, Color.parseColor("#0F172A"))) + 8f
        }

        y = drawSectionBar(canvas, "PERSONAL DOSSIER", left, right, y, lightBlue, bankBlue)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9.2f) + 10f

        drawDeclarationAndSignature(canvas, data, left, right, y, bankBlue)
    }

    // -------------------------------------------------------------------------
    // Template 10: Elegant Monochrome Print-Ready (Ink-saving B&W Laser)
    // -------------------------------------------------------------------------
    private fun drawMonochromePrint(canvas: Canvas, data: ResumeData, photo: Bitmap?) {
        val ink = Color.BLACK
        val left = 40f
        val right = PAGE_WIDTH - 40f
        var y = 34f

        val titlePaint = makeTextPaint(12f, ink, bold = true).apply { textAlign = Paint.Align.CENTER }
        canvas.drawText("RESUME", PAGE_WIDTH / 2f, y + 10f, titlePaint)
        y += 18f
        drawRule(canvas, left, right, y, ink, 1.5f)
        drawRule(canvas, left, right, y + 3f, ink, 0.6f)
        y += 12f

        val photoSize = 66f
        val nameW = if (photo != null) (right - left - photoSize - 14f) else (right - left)
        if (photo != null) {
            drawPhoto(canvas, photo, RectF(right - photoSize, y, right, y + photoSize), circle = false, borderColor = ink)
        }

        y = drawWrappedText(canvas, data.fullName.ifBlank { "YOUR FULL NAME" }.uppercase(), left, y, nameW, makeTextPaint(17f, ink, bold = true))
        y += 4f
        if (data.mobileNumber.isNotBlank()) {
            y = drawWrappedText(canvas, "Mobile: ${data.mobileNumber}", left, y, nameW, makeTextPaint(9.5f, ink)) + 2f
        }
        if (data.emailId.isNotBlank()) {
            y = drawWrappedText(canvas, "Email: ${data.emailId}", left, y, nameW, makeTextPaint(9.5f, ink)) + 2f
        }
        if (data.fullAddress.isNotBlank()) {
            y = drawWrappedText(canvas, "Address: ${data.fullAddress}", left, y, nameW, makeTextPaint(9.2f, ink))
        }
        if (photo != null && y < 34f + 18f + 12f + photoSize + 6f) {
            y = 34f + 18f + 12f + photoSize + 6f
        } else {
            y += 10f
        }

        y = drawMinimalHeading(canvas, "CAREER OBJECTIVE", left, right, y, ink)
        y = drawWrappedText(canvas, data.careerObjective, left, y, right - left, makeTextPaint(9.5f, ink)) + 10f

        y = drawMinimalHeading(canvas, "EDUCATIONAL QUALIFICATIONS", left, right, y, ink)
        y = drawEducationTable(canvas, data, left, right, y, ink, Color.WHITE) + 10f

        val skills = data.allSkillsList()
        if (skills.isNotEmpty()) {
            y = drawMinimalHeading(canvas, "COMPUTER SKILLS", left, right, y, ink)
            y = drawBulletList(canvas, skills, left, right, y, 9.5f, ink) + 8f
        }

        if (data.workExperience.isNotBlank()) {
            y = drawMinimalHeading(canvas, "WORK EXPERIENCE", left, right, y, ink)
            y = drawWrappedText(canvas, data.workExperience, left, y, right - left, makeTextPaint(9.5f, ink)) + 8f
        }

        if (data.achievements.isNotBlank()) {
            y = drawMinimalHeading(canvas, "ACHIEVEMENTS", left, right, y, ink)
            y = drawWrappedText(canvas, data.achievements, left, y, right - left, makeTextPaint(9.5f, ink)) + 8f
        }

        y = drawMinimalHeading(canvas, "PERSONAL DETAILS", left, right, y, ink)
        y = drawPersonalDetailsTable(canvas, data, left, right, y, 9.5f) + 10f

        drawDeclarationAndSignature(canvas, data, left, right, y, ink)
    }

    // -------------------------------------------------------------------------
    // Shared High-Precision Drawing Primitives
    // -------------------------------------------------------------------------

    private fun makeTextPaint(
        size: Float,
        color: Int,
        bold: Boolean = false,
        serif: Boolean = false
    ): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.color = color
        val base = if (serif) Typeface.SERIF else Typeface.SANS_SERIF
        typeface = Typeface.create(base, if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        maxWidth: Float,
        paint: TextPaint
    ): Float {
        if (text.isBlank()) return y
        val safeW = maxWidth.toInt().coerceAtLeast(40)
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, safeW)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.05f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }

    private fun drawRule(canvas: Canvas, left: Float, right: Float, y: Float, color: Int, width: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = width
        }
        canvas.drawLine(left, y, right, y, p)
    }

    private fun drawSectionBar(
        canvas: Canvas,
        title: String,
        left: Float,
        right: Float,
        y: Float,
        bgColor: Int,
        textColor: Int
    ): Float {
        val barH = 19f
        canvas.drawRect(left, y, right, y + barH, Paint().apply { color = bgColor })
        canvas.drawRect(left, y, left + 3.5f, y + barH, Paint().apply { color = textColor })
        val tp = makeTextPaint(10f, textColor, bold = true)
        canvas.drawText(title, left + 9f, y + 13.5f, tp)
        return y + barH + 6f
    }

    private fun drawAccentHeading(
        canvas: Canvas,
        title: String,
        left: Float,
        right: Float,
        y: Float,
        accent: Int
    ): Float {
        canvas.drawRect(left, y + 1f, left + 3.5f, y + 13f, Paint().apply { color = accent })
        canvas.drawText(title, left + 9f, y + 11.5f, makeTextPaint(10.5f, accent, bold = true))
        drawRule(canvas, left, right, y + 16f, Color.parseColor("#CBD5E1"), 0.8f)
        return y + 22f
    }

    private fun drawMinimalHeading(
        canvas: Canvas,
        title: String,
        left: Float,
        right: Float,
        y: Float,
        ink: Int
    ): Float {
        canvas.drawText(title, left, y + 10.5f, makeTextPaint(10f, ink, bold = true))
        drawRule(canvas, left, right, y + 14.5f, ink, 0.9f)
        return y + 20f
    }

    private fun drawSidebarSectionHeader(
        canvas: Canvas,
        title: String,
        left: Float,
        width: Float,
        y: Float
    ): Float {
        canvas.drawText(title, left, y + 10f, makeTextPaint(9.5f, Color.parseColor("#FDE68A"), bold = true))
        drawRule(canvas, left, left + width, y + 14f, Color.parseColor("#55FFFFFF"), 0.8f)
        return y + 20f
    }

    private fun drawEducationTable(
        canvas: Canvas,
        data: ResumeData,
        left: Float,
        right: Float,
        startY: Float,
        borderColor: Int,
        headerBg: Int
    ): Float {
        val validEntries = data.educations.filter {
            it.qualification.isNotBlank() || it.boardOrUniversity.isNotBlank() ||
                it.year.isNotBlank() || it.percentage.isNotBlank()
        }
        if (validEntries.isEmpty()) return startY

        val totalW = right - left
        val c1 = left + totalW * 0.27f
        val c2 = left + totalW * 0.68f
        val c3 = left + totalW * 0.83f
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }

        var y = startY
        val headerH = 18f
        canvas.drawRect(left, y, right, y + headerH, Paint().apply { color = headerBg })
        canvas.drawRect(left, y, right, y + headerH, stroke)

        val hPaint = makeTextPaint(8.8f, borderColor, bold = true)
        canvas.drawText("Qualification", left + 5f, y + 12.5f, hPaint)
        canvas.drawText("Board / University", c1 + 5f, y + 12.5f, hPaint)
        canvas.drawText("Year", c2 + 5f, y + 12.5f, hPaint)
        canvas.drawText("% / Grade", c3 + 5f, y + 12.5f, hPaint)

        canvas.drawLine(c1, y, c1, y + headerH, stroke)
        canvas.drawLine(c2, y, c2, y + headerH, stroke)
        canvas.drawLine(c3, y, c3, y + headerH, stroke)
        y += headerH

        val cellPaint = makeTextPaint(8.6f, Color.parseColor("#1E293B"))
        validEntries.forEach { edu ->
            val qW = (c1 - left - 8f).toInt().coerceAtLeast(30)
            val bW = (c2 - c1 - 8f).toInt().coerceAtLeast(30)
            val qLayout = StaticLayout.Builder.obtain(edu.qualification, 0, edu.qualification.length, cellPaint, qW).setIncludePad(false).build()
            val bLayout = StaticLayout.Builder.obtain(edu.boardOrUniversity, 0, edu.boardOrUniversity.length, cellPaint, bW).setIncludePad(false).build()
            val rowH = maxOf(qLayout.height, bLayout.height).toFloat().coerceAtLeast(12f) + 8f

            canvas.drawRect(left, y, right, y + rowH, stroke)
            canvas.drawLine(c1, y, c1, y + rowH, stroke)
            canvas.drawLine(c2, y, c2, y + rowH, stroke)
            canvas.drawLine(c3, y, c3, y + rowH, stroke)

            canvas.save(); canvas.translate(left + 4f, y + 4f); qLayout.draw(canvas); canvas.restore()
            canvas.save(); canvas.translate(c1 + 4f, y + 4f); bLayout.draw(canvas); canvas.restore()
            canvas.drawText(edu.year.ifBlank { "-" }, c2 + 5f, y + 13f, cellPaint)
            canvas.drawText(edu.percentage.ifBlank { "-" }, c3 + 5f, y + 13f, cellPaint)
            y += rowH
        }
        return y
    }

    private fun drawBulletList(
        canvas: Canvas,
        items: List<String>,
        left: Float,
        right: Float,
        startY: Float,
        textSize: Float,
        color: Int
    ): Float {
        var y = startY
        val paint = makeTextPaint(textSize, color)
        val colWidth = (right - left) / 2f - 6f
        val rows = items.chunked(2)
        rows.forEach { pair ->
            val y1 = drawWrappedText(canvas, "•  ${pair[0]}", left, y, colWidth, paint)
            val y2 = if (pair.size > 1) {
                drawWrappedText(canvas, "•  ${pair[1]}", left + colWidth + 12f, y, colWidth, paint)
            } else y1
            y = maxOf(y1, y2) + 3f
        }
        return y
    }

    private fun drawSkillChips(
        canvas: Canvas,
        items: List<String>,
        left: Float,
        right: Float,
        startY: Float,
        bgColor: Int,
        textColor: Int
    ): Float {
        val textPaint = makeTextPaint(8.5f, textColor, bold = true)
        val chipBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
        var x = left
        var y = startY
        val chipH = 16f
        val hGap = 6f
        val vGap = 5f

        items.forEach { skill ->
            val textW = textPaint.measureText(skill)
            val chipW = (textW + 14f).coerceAtMost(right - left)
            if (x + chipW > right) {
                x = left
                y += chipH + vGap
            }
            canvas.drawRoundRect(RectF(x, y, x + chipW, y + chipH), 4f, 4f, chipBg)
            canvas.drawText(skill, x + 7f, y + 11.5f, textPaint)
            x += chipW + hGap
        }
        return y + chipH + 2f
    }

    private fun drawPersonalDetailsTable(
        canvas: Canvas,
        data: ResumeData,
        left: Float,
        right: Float,
        startY: Float,
        textSize: Float
    ): Float {
        val labelPaint = makeTextPaint(textSize, Color.parseColor("#334155"), bold = true)
        val valuePaint = makeTextPaint(textSize, Color.parseColor("#0F172A"))
        val rows = listOf(
            "Father's Name" to data.fatherName.ifBlank { "-" },
            "Date of Birth" to data.dateOfBirth.ifBlank { "-" },
            "Gender" to data.gender,
            "Marital Status" to data.maritalStatus,
            "Languages Known" to data.languagesKnown.ifBlank { "Kannada, English, Hindi" }
        )
        var y = startY
        val labelW = 128f
        val valX = left + labelW + 12f
        val valW = (right - valX).coerceAtLeast(80f)

        rows.forEach { (label, value) ->
            canvas.drawText(label, left, y + 10.5f, labelPaint)
            canvas.drawText(":", left + labelW, y + 10.5f, labelPaint)
            val nextY = drawWrappedText(canvas, value, valX, y, valW, valuePaint)
            y = maxOf(y + 14f, nextY + 3f)
        }
        return y
    }

    private fun drawDeclarationAndSignature(
        canvas: Canvas,
        data: ResumeData,
        left: Float,
        right: Float,
        startY: Float,
        accent: Int
    ) {
        val safeY = startY.coerceAtMost(PAGE_HEIGHT - 96f)
        var y = safeY
        canvas.drawText("DECLARATION", left, y + 10f, makeTextPaint(9.5f, accent, bold = true))
        y += 14f
        y = drawWrappedText(canvas, data.declaration, left, y, right - left, makeTextPaint(8.8f, Color.parseColor("#334155")))
        y += 14f

        val footerY = y.coerceAtMost(PAGE_HEIGHT - 44f)
        val infoPaint = makeTextPaint(9.2f, Color.parseColor("#1E293B"))
        canvas.drawText("Place: ${data.signaturePlace.ifBlank { "Talikoti" }}", left, footerY, infoPaint)
        if (data.signatureDate.isNotBlank()) {
            canvas.drawText("Date: ${data.signatureDate}", left, footerY + 14f, infoPaint)
        } else {
            canvas.drawText("Date: _______________", left, footerY + 14f, infoPaint)
        }

        val sigPaint = makeTextPaint(9.5f, Color.BLACK, bold = true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("(${data.fullName.ifBlank { "Applicant Signature" }})", right, footerY + 14f, sigPaint)
        val labelPaint = makeTextPaint(8.5f, Color.parseColor("#475569")).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Signature", right, footerY, labelPaint)
    }

    private fun drawPhoto(
        canvas: Canvas,
        photo: Bitmap,
        dest: RectF,
        circle: Boolean,
        borderColor: Int
    ) {
        canvas.save()
        if (circle) {
            val clipPath = Path().apply {
                addOval(dest, Path.Direction.CW)
            }
            canvas.clipPath(clipPath)
        }
        canvas.drawBitmap(photo, Rect(0, 0, photo.width, photo.height), dest, Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.restore()

        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        if (circle) {
            canvas.drawOval(dest, stroke)
        } else {
            canvas.drawRect(dest, stroke)
        }
    }
}
