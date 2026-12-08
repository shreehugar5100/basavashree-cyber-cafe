package com.example.model

enum class AppLanguage {
    EN,
    KN;

    fun toggle(): AppLanguage = if (this == EN) KN else EN
}

enum class AppThemeMode {
    PRO_LIGHT,
    PRO_DARK;

    fun toggle(): AppThemeMode =
        if (this == PRO_LIGHT) PRO_DARK else PRO_LIGHT
}

data class LocalizedText(
    val en: String,
    val kn: String
) {
    fun get(language: AppLanguage): String = if (language == AppLanguage.KN) kn else en
}

enum class AppDestination {
    HOME,
    SERVICES,
    RESUME,
    SELF_PRINT,
    AI_ASSISTANT,
    ALERTS,
    CONTACT
}

enum class ServiceCategory(
    val id: String,
    val title: LocalizedText,
    val shortTitle: LocalizedText,
    val subtitle: LocalizedText
) {
    GOVERNMENT_E_SERVICES(
        id = "govt",
        title = LocalizedText("Government & e-Services", "ಸರ್ಕಾರಿ ಮತ್ತು ಇ-ಸೇವೆಗಳು"),
        shortTitle = LocalizedText("e-Services", "ಇ-ಸೇವೆಗಳು"),
        subtitle = LocalizedText("Seva Sindhu, Nadakacheri, RTC, PAN & more", "ಸೇವಾ ಸಿಂಧು, ನಾಡಕಚೇರಿ, ಪಹಣಿ, ಪ್ಯಾನ್ ಕಾರ್ಡ್")
    ),
    JOB_EXAM_APPLICATIONS(
        id = "exams",
        title = LocalizedText("Job & Exam Applications", "ಉದ್ಯೋಗ ಮತ್ತು ಪರೀಕ್ಷಾ ಅರ್ಜಿಗಳು"),
        shortTitle = LocalizedText("Jobs & Exams", "ಉದ್ಯೋಗ/ಪರೀಕ್ಷೆ"),
        subtitle = LocalizedText("KPSC, Police, Banking, SSC & KEA", "ಕೆಪಿಎಸ್‌ಸಿ, ಪೊಲೀಸ್, ಬ್ಯಾಂಕಿಂಗ್, ಎಸ್‌ಎಸ್‌ಸಿ, ಕೆಇಎ")
    ),
    STUDENT_SCHOLARSHIPS(
        id = "scholarships",
        title = LocalizedText("Student Scholarships", "ವಿದ್ಯಾರ್ಥಿ ವೇತನ (ಸ್ಕಾಲರ್‌ಶಿಪ್)"),
        shortTitle = LocalizedText("Scholarships", "ವಿದ್ಯಾರ್ಥಿವೇತನ"),
        subtitle = LocalizedText("SSP, NSP & Vidyasiri portals", "ಎಸ್‌ಎಸ್‌ಪಿ, ಎನ್‌ಎಸ್‌ಪಿ ಮತ್ತು ವಿದ್ಯಾಸಿರಿ")
    ),
    BOOK_STALL_STATIONERY(
        id = "books",
        title = LocalizedText("Book Stall & Stationery", "ಪುಸ್ತಕ ಮಳಿಗೆ ಮತ್ತು ಸ್ಟೇಷನರಿ"),
        shortTitle = LocalizedText("Books", "ಪುಸ್ತಕಗಳು"),
        subtitle = LocalizedText("Competitive exam books & college stationery", "ಸ್ಪರ್ಧಾತ್ಮಕ ಪುಸ್ತಕಗಳು ಮತ್ತು ಸ್ಟೇಷನರಿ")
    ),
    COMPUTER_TRAINING(
        id = "training",
        title = LocalizedText("Computer Training", "ಕಂಪ್ಯೂಟರ್ ತರಬೇತಿ"),
        shortTitle = LocalizedText("Training", "ತರಬೇತಿ"),
        subtitle = LocalizedText("MS Office, Tally Prime GST, Web & Coding", "ಎಂಎಸ್ ಆಫೀಸ್, ಟ್ಯಾಲಿ ಜಿಎಸ್‌ಟಿ, ವೆಬ್, ಕೋಡಿಂಗ್")
    ),
    PRINTING_DESIGN(
        id = "printing",
        title = LocalizedText("Printing & Design", "ಪ್ರಿಂಟಿಂಗ್ ಮತ್ತು ಡಿಸೈನಿಂಗ್"),
        shortTitle = LocalizedText("Printing", "ಪ್ರಿಂಟಿಂಗ್"),
        subtitle = LocalizedText("PVC/RFID ID cards, Flex, Visiting cards", "ಪಿವಿಸಿ ಐಡಿ ಕಾರ್ಡ್, ಫ್ಲೆಕ್ಸ್, ಆಮಂತ್ರಣ ಪತ್ರಿಕೆ")
    )
}

data class DocumentRequirement(
    val id: String,
    val label: LocalizedText,
    val isMandatory: Boolean = true
)

data class ServiceItem(
    val id: String,
    val category: ServiceCategory,
    val name: LocalizedText,
    val shortDescription: LocalizedText,
    val badge: LocalizedText? = null,
    val visitTip: LocalizedText,
    val documents: List<DocumentRequirement>,
    val isPopular: Boolean = false
)

enum class AlertUrgency {
    CLOSING_SOON,
    OPEN_NOW,
    UPCOMING
}

data class JobScholarshipAlert(
    val id: String,
    val title: LocalizedText,
    val department: LocalizedText,
    val categoryTag: LocalizedText,
    val deadlineLabel: LocalizedText,
    val eligibility: LocalizedText,
    val urgency: AlertUrgency,
    val linkedServiceId: String
)

data class BusinessContactInfo(
    val shopName: LocalizedText,
    val tagline: LocalizedText,
    val founder: LocalizedText,
    val managedBy: LocalizedText,
    val address: LocalizedText,
    val landmark: LocalizedText,
    val timings: LocalizedText,
    val primaryPhoneDisplay: String,
    val primaryPhoneRaw: String,
    val secondaryPhoneDisplay: String,
    val secondaryPhoneRaw: String,
    val primaryEmail: String,
    val secondaryEmail: String,
    val mapsQuery: String
)
