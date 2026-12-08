package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.BasavashreeCatalog
import com.example.model.AppLanguage
import java.util.Calendar

object ShopActions {

    fun openWhatsApp(
        context: Context,
        message: String,
        phoneRaw: String = BasavashreeCatalog.businessInfo.primaryPhoneRaw
    ) {
        val encoded = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$phoneRaw?text=$encoded")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "WhatsApp / Browser not found. Call +$phoneRaw",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun dialPhone(context: Context, phoneRaw: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+$phoneRaw")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Phone dialer unavailable", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendEmail(context: Context, email: String, subject: String) {
        val uri = Uri.parse("mailto:$email?subject=${Uri.encode(subject)}")
        val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No email app found ($email)", Toast.LENGTH_SHORT).show()
        }
    }

    fun openGoogleMaps(
        context: Context,
        query: String = BasavashreeCatalog.businessInfo.mapsQuery
    ) {
        val encodedQuery = Uri.encode(query)
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encodedQuery")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(geoIntent)
        } catch (_: ActivityNotFoundException) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.google.com/maps/search/?api=1&query=$encodedQuery")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(webIntent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "Unable to open Google Maps", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun isShopCurrentlyOpen(): Boolean {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return hour in 8 until 22
    }

    fun generalWhatsAppGreeting(language: AppLanguage): String =
        if (language == AppLanguage.KN) {
            "ನಮಸ್ಕಾರ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ (ತಾಳಿಕೋಟಿ), ನನಗೆ ನಿಮ್ಮ ಸೇವೆಗಳ ಬಗ್ಗೆ ಮಾಹಿತಿ ಬೇಕಾಗಿದೆ."
        } else {
            "Hello Basavashree Cyber Cafe (Talikoti), I would like to inquire about your services."
        }

    fun serviceWhatsAppMessage(
        serviceName: String,
        readyCount: Int,
        totalCount: Int,
        language: AppLanguage
    ): String =
        if (language == AppLanguage.KN) {
            "ನಮಸ್ಕಾರ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, ನನಗೆ '$serviceName' ಸೇವೆ ಬೇಕಾಗಿದೆ. ನನ್ನ ಬಳಿ $readyCount/$totalCount ದಾಖಲೆಗಳು ಸಿದ್ಧವಾಗಿವೆ."
        } else {
            "Hello Basavashree Cyber Cafe, I would like to visit for '$serviceName'. I have $readyCount of $totalCount checklist items ready."
        }

    fun alertWhatsAppMessage(alertTitle: String, language: AppLanguage): String =
        if (language == AppLanguage.KN) {
            "ನಮಸ್ಕಾರ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, '$alertTitle' ಅರ್ಜಿ ಸಲ್ಲಿಸಲು ನಿಮ್ಮ ಕೇಂದ್ರಕ್ಕೆ ಬರಬೇಕಾಗಿದೆ. ದಯವಿಟ್ಟು ಸಮಯ ಮತ್ತು ಶುಲ್ಕದ ವಿವರ ತಿಳಿಸಿ."
        } else {
            "Hello Basavashree Cyber Cafe, I want to apply for '$alertTitle' at your Talikoti shop. Please guide me on documents & timing."
        }

    fun resumeWhatsAppMessage(
        data: com.example.model.ResumeData,
        language: AppLanguage
    ): String {
        val header = if (language == AppLanguage.KN) {
            "ನಮಸ್ಕಾರ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, ನನ್ನ ರೆಸ್ಯೂಮ್ ಪ್ರಿಂಟ್ ಮಾಡಿಸಬೇಕಾಗಿದೆ:"
        } else {
            "Hello Basavashree Cyber Cafe, please print my Resume with these details:"
        }
        val eduSummary = data.educations
            .filter { it.qualification.isNotBlank() }
            .joinToString("\n") {
                "• ${it.qualification} | ${it.boardOrUniversity} | ${it.year} | ${it.percentage}"
            }
        val skills = data.allSkillsList().joinToString(", ")
        return buildString {
            appendLine(header)
            appendLine()
            appendLine("Template: #${data.selectedTemplate.number} - ${data.selectedTemplate.title.en}")
            appendLine("Name: ${data.fullName.ifBlank { "-" }}")
            appendLine("Father's Name: ${data.fatherName.ifBlank { "-" }}")
            appendLine("DOB: ${data.dateOfBirth.ifBlank { "-" }} | ${data.gender} | ${data.maritalStatus}")
            appendLine("Mobile: ${data.mobileNumber.ifBlank { "-" }}")
            appendLine("Email: ${data.emailId.ifBlank { "-" }}")
            appendLine("Address: ${data.fullAddress.ifBlank { "-" }}")
            appendLine("Languages: ${data.languagesKnown}")
            if (eduSummary.isNotBlank()) {
                appendLine("\nEducation:\n$eduSummary")
            }
            if (skills.isNotBlank()) {
                appendLine("\nSkills: $skills")
            }
            if (data.workExperience.isNotBlank()) {
                appendLine("\nExperience: ${data.workExperience}")
            }
            if (data.achievements.isNotBlank()) {
                appendLine("\nAchievements: ${data.achievements}")
            }
            appendLine("\nPlace: ${data.signaturePlace}")
        }
    }

    fun shareQuoteOnWhatsApp(
        context: Context,
        thought: com.example.data.MotivationalThought,
        language: AppLanguage
    ) {
        val shareText = if (language == AppLanguage.KN) {
            "✨ ಇಂದಿನ ಸ್ಫೂರ್ತಿ (ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, ತಾಳಿಕೋಟಿ)\n\n" +
                "\"${thought.quote.kn}\"\n— ${thought.author.kn}\n\n" +
                "\"${thought.quote.en}\"\n— ${thought.author.en}\n\n" +
                "📍 ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ, ತಾಳಿಕೋಟಿ"
        } else {
            "✨ Today's Inspiration (Basavashree Cyber Cafe, Talikoti)\n\n" +
                "\"${thought.quote.en}\"\n— ${thought.author.en}\n\n" +
                "\"${thought.quote.kn}\"\n— ${thought.author.kn}\n\n" +
                "📍 Basavashree Cyber Cafe, Talikoti"
        }

        val waIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/?text=${Uri.encode(shareText)}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(waIntent)
        } catch (_: ActivityNotFoundException) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(Intent.createChooser(fallback, "Share Thought").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "Unable to share thought", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String, toastMessage: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
        if (clipboard != null) {
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
        }
    }

    fun openWebUrl(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No browser found to open link", Toast.LENGTH_SHORT).show()
        }
    }

    fun openUploadedFile(context: Context, uriString: String, mimeType: String) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse(uriString), mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No viewer app found for this file type", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendPrintJobWhatsApp(
        context: Context,
        job: com.example.model.PrintQueueJob,
        language: AppLanguage
    ) {
        val fileLines = job.files.joinToString("\n") {
            "• ${it.displayName} (${it.pageCount} pg)"
        }
        val msg = buildString {
            if (language == AppLanguage.KN) {
                appendLine("🖨️ ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ — QR ಸೆಲ್ಫ್-ಪ್ರಿಂಟ್ ಆರ್ಡರ್")
            } else {
                appendLine("🖨️ Basavashree Cyber Cafe — QR Self-Print Order")
            }
            appendLine("Token ID: ${job.tokenId}")
            appendLine("Customer: ${job.customerName}")
            appendLine("Mobile: ${job.mobileNumber}")
            appendLine("Print Type: ${job.printType.label.en}")
            appendLine("Paper Size: ${job.paperSize.shortLabel}")
            appendLine("Sides: ${job.sides.label.en}")
            appendLine("Copies: ${job.copies} (${job.totalPagesPerCopy} pg/copy)")
            appendLine("Estimated Total: ₹${job.estimatedTotalInr}")
            if (fileLines.isNotBlank()) {
                appendLine("\nFiles:\n$fileLines")
            }
            if (job.notes.isNotBlank()) {
                appendLine("\nNote: ${job.notes}")
            }
            appendLine("\nPortal: ${com.example.model.SelfPrintConfig.PORTAL_URL}")
        }
        openWhatsApp(context, msg, BasavashreeCatalog.businessInfo.primaryPhoneRaw)
    }
}
