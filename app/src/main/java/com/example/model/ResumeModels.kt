package com.example.model

enum class ResumeTemplateType(
    val number: Int,
    val title: LocalizedText,
    val description: LocalizedText,
    val accentHex: Long
) {
    CLASSIC_GOVT_BIODATA(
        number = 1,
        title = LocalizedText("Classic Govt & Private Bio-Data", "ಸಾಂಪ್ರದಾಯಿಕ ಸರ್ಕಾರಿ ಮತ್ತು ಖಾಸಗಿ ಬಯೋ-ಡೇಟಾ"),
        description = LocalizedText("Traditional bordered format popular in Karnataka", "ಕರ್ನಾಟಕದಲ್ಲಿ ಜನಪ್ರಿಯವಾದ ಸಾಂಪ್ರದಾಯಿಕ ಬಾರ್ಡರ್ ವಿನ್ಯಾಸ"),
        accentHex = 0xFF1E3A5F
    ),
    MODERN_EXECUTIVE_BLUE(
        number = 2,
        title = LocalizedText("Modern Executive Blue", "ಮಾಡರ್ನ್ ಎಕ್ಸಿಕ್ಯೂಟಿವ್ ಬ್ಲೂ"),
        description = LocalizedText("Clean two-column header with sharp blue accent bar", "ನೀಲಿ ಬಣ್ಣದ ಆಧುನಿಕ ಎರಡು-ಕಾಲಂ ಹೆಡರ್ ವಿನ್ಯಾಸ"),
        accentHex = 0xFF1D4ED8
    ),
    MINIMALIST_CORPORATE_WHITE(
        number = 3,
        title = LocalizedText("Minimalist Corporate White", "ಮಿನಿಮಲಿಸ್ಟ್ ಕಾರ್ಪೊರೇಟ್ ವೈಟ್"),
        description = LocalizedText("Crisp black-and-white ATS-friendly layout", "ಕಪ್ಪು-ಬಿಳುಪು ATS ಸ್ನೇಹಿ ಸರಳ ಕಾರ್ಪೊರೇಟ್ ವಿನ್ಯಾಸ"),
        accentHex = 0xFF111827
    ),
    ACADEMIC_TEACHER_PROFILE(
        number = 4,
        title = LocalizedText("Academic & Teacher Profile", "ಶಿಕ್ಷಕರು ಮತ್ತು ಉಪನ್ಯಾಸಕರ ವಿನ್ಯಾಸ"),
        description = LocalizedText("Ideal for B.Ed, Lecturer & School Teacher roles", "B.Ed, ಉಪನ್ಯಾಸಕರು ಮತ್ತು ಶಾಲಾ ಶಿಕ್ಷಕರ ಹುದ್ದೆಗಳಿಗೆ ಸೂಕ್ತ"),
        accentHex = 0xFF7C1D2E
    ),
    CREATIVE_DESIGNER_IT(
        number = 5,
        title = LocalizedText("Creative Designer & IT", "ಕ್ರಿಯೇಟಿವ್ ಡಿಸೈನರ್ ಮತ್ತು IT"),
        description = LocalizedText("Sidebar layout with skill progress badges", "ಸ್ಕಿಲ್ ಬಾರ್‌ಗಳೊಂದಿಗೆ ಆಕರ್ಷಕ ಸೈಡ್‌ಬಾರ್ ವಿನ್ಯಾಸ"),
        accentHex = 0xFF0F766E
    ),
    COMPACT_ONE_PAGE_FRESHER(
        number = 6,
        title = LocalizedText("Compact One-Page Fresher", "ಕಾಂಪ್ಯಾಕ್ಟ್ ಒನ್-ಪೇಜ್ ಫ್ರೆಶರ್"),
        description = LocalizedText("Best for Degree, PUC & Diploma freshers", "ಪದವಿ ಮತ್ತು ಡಿಪ್ಲೊಮಾ ಫ್ರೆಶರ್‌ಗಳಿಗೆ ಅತ್ಯುತ್ತಮ ವಿನ್ಯಾಸ"),
        accentHex = 0xFFEA580C
    ),
    ROYAL_GOLD_NAVY_FORMAL(
        number = 7,
        title = LocalizedText("Royal Gold & Navy Formal", "ರಾಯಲ್ ಗೋಲ್ಡ್ ಮತ್ತು ನೇವಿ ಫಾರ್ಮಲ್"),
        description = LocalizedText("High-contrast formal header with structured tables", "ಚಿನ್ನದ ಮತ್ತು ನೇವಿ ಬಣ್ಣದ ಭವ್ಯ ಔಪಚಾರಿಕ ವಿನ್ಯಾಸ"),
        accentHex = 0xFF0F2547
    ),
    TWO_COLUMN_LEFT_SIDEBAR(
        number = 8,
        title = LocalizedText("Two-Column Left Sidebar", "ಎರಡು-ಕಾಲಂ ಎಡ ಸೈಡ್‌ಬಾರ್"),
        description = LocalizedText("Photo & Contact on left, Education & Skills on right", "ಎಡಭಾಗದಲ್ಲಿ ಫೋಟೋ/ಸಂಪರ್ಕ, ಬಲಭಾಗದಲ್ಲಿ ಶಿಕ್ಷಣ/ಕೌಶಲ್ಯ"),
        accentHex = 0xFF334155
    ),
    BANKING_FINANCE_PRO(
        number = 9,
        title = LocalizedText("Banking & Finance Professional", "ಬ್ಯಾಂಕಿಂಗ್ ಮತ್ತು ಫೈನಾನ್ಸ್ ಪ್ರೊಫೆಷನಲ್"),
        description = LocalizedText("Clean structured grid for IBPS, Clerk & Office roles", "ಬ್ಯಾಂಕಿಂಗ್, ಕ್ಲರ್ಕ್ ಮತ್ತು ಅಕೌಂಟ್ಸ್ ಹುದ್ದೆಗಳಿಗೆ ಸೂಕ್ತ"),
        accentHex = 0xFF1E40AF
    ),
    ELEGANT_MONOCHROME_PRINT(
        number = 10,
        title = LocalizedText("Elegant Monochrome Print-Ready", "ಮೊನೊಕ್ರೋಮ್ ಲೇಸರ್ ಪ್ರಿಂಟ್ ವಿನ್ಯಾಸ"),
        description = LocalizedText("Ink-saving crisp layout optimized for B&W laser printing", "ಕಪ್ಪು-ಬಿಳುಪು ಲೇಸರ್ ಪ್ರಿಂಟ್‌ಗೆ ಅತ್ಯಂತ ಸ್ಪಷ್ಟ ವಿನ್ಯಾಸ"),
        accentHex = 0xFF000000
    )
}

data class EducationEntry(
    val id: String,
    val qualification: String,
    val boardOrUniversity: String,
    val year: String,
    val percentage: String
)

data class ObjectivePreset(
    val id: String,
    val label: LocalizedText,
    val text: String
)

data class ResumeData(
    val fullName: String = "",
    val fatherName: String = "",
    val dateOfBirth: String = "",
    val gender: String = "Male",
    val maritalStatus: String = "Single",
    val languagesKnown: String = "Kannada, English, Hindi",
    val mobileNumber: String = "",
    val emailId: String = "",
    val fullAddress: String = "Talikoti, Vijayapura, Karnataka - 586214",
    val careerObjective: String = ResumePresets.objectivePresets.first().text,
    val educations: List<EducationEntry> = listOf(
        EducationEntry("edu_1", "SSLC (10th)", "KSEAB / KSEEB", "", ""),
        EducationEntry("edu_2", "PUC (12th)", "Dept. of Pre-University Education, Karnataka", "", ""),
        EducationEntry("edu_3", "Degree (B.A. / B.Com / B.Sc)", "Rani Channamma University", "", "")
    ),
    val computerSkills: List<String> = listOf("MS Office (Word, Excel, PowerPoint)", "Internet & Online Applications"),
    val customSkillsText: String = "",
    val workExperience: String = "Fresher (Eager to learn and contribute effectively)",
    val achievements: String = "",
    val declaration: String = "I hereby declare that all the information furnished above is true and correct to the best of my knowledge and belief.",
    val signaturePlace: String = "Talikoti",
    val signatureDate: String = "",
    val photoUriString: String? = null,
    val selectedTemplate: ResumeTemplateType = ResumeTemplateType.CLASSIC_GOVT_BIODATA
) {
    fun allSkillsList(): List<String> {
        val extras = customSkillsText
            .split(",", "\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return (computerSkills + extras).distinct()
    }

    fun sanitizedPdfFileName(): String {
        val cleanName = fullName.trim()
            .replace(Regex("[^A-Za-z0-9\\s_-]"), "")
            .replace(Regex("\\s+"), "_")
            .take(40)
        return if (cleanName.isBlank()) "Basavashree_Cyber_Cafe_Resume.pdf" else "${cleanName}_Resume.pdf"
    }
}

object ResumePresets {

    val objectivePresets: List<ObjectivePreset> = listOf(
        ObjectivePreset(
            id = "fresher",
            label = LocalizedText("Fresher", "ಫ್ರೆಶರ್"),
            text = "To secure a challenging entry-level position in a reputable organization where I can apply my academic knowledge, learn new skills, and contribute meaningfully to organizational growth."
        ),
        ObjectivePreset(
            id = "teacher",
            label = LocalizedText("Teacher / B.Ed", "ಶಿಕ್ಷಕರು / B.Ed"),
            text = "Dedicated and passionate educator seeking a teaching position to inspire students, foster academic excellence, and contribute to holistic student development through effective pedagogy."
        ),
        ObjectivePreset(
            id = "govt",
            label = LocalizedText("Govt Job Aspirant", "ಸರ್ಕಾರಿ ಉದ್ಯೋಗ"),
            text = "Disciplined and committed candidate aiming to serve in the public sector with integrity, efficiency, and strong administrative skills for community welfare and institutional excellence."
        ),
        ObjectivePreset(
            id = "office",
            label = LocalizedText("Office / Computer", "ಆಫೀಸ್ / ಕಂಪ್ಯೂಟರ್"),
            text = "Detail-oriented computer operator and office assistant proficient in MS Office, Tally Prime, and documentation workflows, seeking to streamline daily operations and data accuracy."
        )
    )

    val quickComputerSkills: List<String> = listOf(
        "MS Office (Word, Excel, PowerPoint)",
        "Tally Prime with GST",
        "Kannada Nudi & Baraha Typing",
        "English Typing (40+ WPM)",
        "DTP (Photoshop & CorelDRAW)",
        "Internet & Online Applications",
        "C / C++ / Python Programming",
        "HTML, CSS & Web Design",
        "Data Entry & Documentation"
    )

    val quickQualificationNames: List<String> = listOf(
        "SSLC (10th)",
        "PUC (12th)",
        "B.A.",
        "B.Com",
        "B.Sc",
        "BCA",
        "B.Ed",
        "M.A. / M.Com / M.Sc",
        "Diploma / ITI"
    )

    val genderOptions: List<LocalizedText> = listOf(
        LocalizedText("Male", "ಪುರುಷ"),
        LocalizedText("Female", "ಮಹಿಳೆ"),
        LocalizedText("Other", "ಇತರೆ")
    )

    val maritalStatusOptions: List<LocalizedText> = listOf(
        LocalizedText("Single", "ಅವಿವಾಹಿತ"),
        LocalizedText("Married", "ವಿವಾಹಿತ")
    )

    fun sampleProfile(todayDate: String): ResumeData = ResumeData(
        fullName = "Ramesh A. Hugar",
        fatherName = "Basavaraj Hugar",
        dateOfBirth = "15/06/2001",
        gender = "Male",
        maritalStatus = "Single",
        languagesKnown = "Kannada, English, Hindi",
        mobileNumber = "+91 88848 96371",
        emailId = "ramesh.hugar@example.com",
        fullAddress = "Near S.K. Degree College, Devara Hipparagi Road, Talikoti, Vijayapura, Karnataka - 586214",
        careerObjective = objectivePresets[3].text,
        educations = listOf(
            EducationEntry("s1", "B.Com", "Rani Channamma University, Belagavi", "2023", "76.4%"),
            EducationEntry("s2", "PUC (Commerce)", "Dept. of Pre-University Education, Karnataka", "2020", "82.0%"),
            EducationEntry("s3", "SSLC (10th)", "KSEEB, Bengaluru", "2018", "84.8%")
        ),
        computerSkills = listOf(
            "MS Office (Word, Excel, PowerPoint)",
            "Tally Prime with GST",
            "Kannada Nudi & Baraha Typing",
            "Internet & Online Applications"
        ),
        customSkillsText = "GST Billing, Office Documentation",
        workExperience = "1 Year experience as Accounts & Computer Operator handling GST invoices, Excel reports, and online government portal submissions.",
        achievements = "Certified in Tally Prime with GST from Basavashree Cyber Cafe; College NSS Volunteer.",
        signaturePlace = "Talikoti",
        signatureDate = todayDate
    )
}
