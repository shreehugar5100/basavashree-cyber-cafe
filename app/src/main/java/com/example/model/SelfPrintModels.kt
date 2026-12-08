package com.example.model

enum class PrintType(
    val label: LocalizedText,
    val baseRateInr: Int
) {
    BLACK_AND_WHITE(
        label = LocalizedText("Black & White (₹2/pg)", "ಕಪ್ಪು-ಬಿಳುಪು (₹2/ಪುಟ)"),
        baseRateInr = 2
    ),
    COLOR(
        label = LocalizedText("Color Print (₹10/pg)", "ಕಲರ್ ಪ್ರಿಂಟ್ (₹10/ಪುಟ)"),
        baseRateInr = 10
    )
}

enum class PaperSizeOption(
    val label: LocalizedText,
    val shortLabel: String
) {
    A4(LocalizedText("A4 Standard", "A4 ಸ್ಟ್ಯಾಂಡರ್ಡ್"), "A4"),
    LEGAL(LocalizedText("Legal Size", "ಲೀಗಲ್ ಸೈಜ್"), "Legal"),
    GLOSSY_12X18(LocalizedText("12×18 Glossy", "12×18 ಗ್ಲಾಸಿ"), "12×18 Glossy")
}

enum class PrintSides(val label: LocalizedText) {
    SINGLE_SIDED(LocalizedText("Single-Sided", "ಒಂದು ಬದಿ (Single)")),
    FRONT_AND_BACK(LocalizedText("Front & Back", "ಎರಡು ಬದಿ (Duplex)"))
}

enum class PrintJobStatus(val label: LocalizedText) {
    PENDING(LocalizedText("Pending", "ಬಾಕಿ ಇದೆ")),
    PRINTED(LocalizedText("Printed", "ಪ್ರಿಂಟ್ ಆಗಿದೆ"))
}

data class UploadedPrintFile(
    val id: String,
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val pageCount: Int = 1
)

data class SelfPrintDraft(
    val customerName: String = "",
    val mobileNumber: String = "",
    val files: List<UploadedPrintFile> = emptyList(),
    val printType: PrintType = PrintType.BLACK_AND_WHITE,
    val paperSize: PaperSizeOption = PaperSizeOption.A4,
    val sides: PrintSides = PrintSides.SINGLE_SIDED,
    val copies: Int = 1,
    val notes: String = ""
) {
    val totalPagesPerCopy: Int
        get() = if (files.isEmpty()) 1 else files.sumOf { it.pageCount.coerceAtLeast(1) }

    val ratePerPageInr: Int
        get() = when (paperSize) {
            PaperSizeOption.GLOSSY_12X18 -> if (printType == PrintType.COLOR) 30 else 15
            PaperSizeOption.A4, PaperSizeOption.LEGAL -> printType.baseRateInr
        }

    val estimatedTotalInr: Int
        get() = totalPagesPerCopy * ratePerPageInr * copies.coerceAtLeast(1)
}

data class PrintQueueJob(
    val tokenId: String,
    val customerName: String,
    val mobileNumber: String,
    val files: List<UploadedPrintFile>,
    val printType: PrintType,
    val paperSize: PaperSizeOption,
    val sides: PrintSides,
    val copies: Int,
    val totalPagesPerCopy: Int,
    val estimatedTotalInr: Int,
    val notes: String,
    val submittedAtFormatted: String,
    val status: PrintJobStatus = PrintJobStatus.PENDING
)

object SelfPrintConfig {
    const val PORTAL_URL = "https://qrseprint.in/print/SHOP_2B081C6F"
    const val SHOP_CODE = "SHOP_2B081C6F"
}
