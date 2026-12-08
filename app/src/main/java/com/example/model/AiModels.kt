package com.example.model

import android.graphics.Bitmap

enum class AiChatRole {
    USER,
    ASSISTANT
}

data class AiChatMessage(
    val id: String,
    val role: AiChatRole,
    val text: String,
    val imageBitmap: Bitmap? = null,
    val timestampFormatted: String
)

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Streaming(val partialText: String) : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

data class ResumeAiPolishResult(
    val careerObjective: String,
    val polishedExperience: String,
    val achievements: String,
    val suggestedSkills: List<String>
)

sealed interface ResumeAiUiState {
    data object Idle : ResumeAiUiState
    data object Loading : ResumeAiUiState
    data class Success(val message: String) : ResumeAiUiState
    data class Error(val message: String) : ResumeAiUiState
}

data class AiQuickPrompt(
    val id: String,
    val label: LocalizedText,
    val prompt: LocalizedText
)

object AiAssistantPresets {
    val quickPrompts: List<AiQuickPrompt> = listOf(
        AiQuickPrompt(
            id = "nadakacheri_docs",
            label = LocalizedText(
                en = "Income & Caste Docs",
                kn = "ಆದಾಯ ಮತ್ತು ಜಾತಿ ದಾಖಲೆಗಳು"
            ),
            prompt = LocalizedText(
                en = "What documents are required to apply for Income and Caste Certificate via Nadakacheri in Karnataka, and how can Basavashree Cyber Cafe help?",
                kn = "ಕರ್ನಾಟಕದಲ್ಲಿ ನಾಡಕಚೇರಿ ಮೂಲಕ ಆದಾಯ ಮತ್ತು ಜಾತಿ ಪ್ರಮಾಣ ಪತ್ರಕ್ಕೆ ಅರ್ಜಿ ಸಲ್ಲಿಸಲು ಯಾವ ದಾಖಲೆಗಳು ಬೇಕು? ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆಯಲ್ಲಿ ಹೇಗೆ ಸಹಾಯ ಸಿಗುತ್ತದೆ?"
            )
        ),
        AiQuickPrompt(
            id = "ssp_scholarship",
            label = LocalizedText(
                en = "SSP Scholarship Guide",
                kn = "SSP ವಿದ್ಯಾರ್ಥಿವೇತನ ಮಾರ್ಗದರ್ಶಿ"
            ),
            prompt = LocalizedText(
                en = "Explain the Karnataka SSP Post-Matric Scholarship eligibility, Aadhaar seeding, e-Attestation steps, and required documents clearly.",
                kn = "ಕರ್ನಾಟಕ SSP ವಿದ್ಯಾರ್ಥಿವೇತನದ ಅರ್ಹತೆ, ಆಧಾರ್ ಸೀಡಿಂಗ್, ಇ-ಅಟೆಸ್ಟೇಷನ್ ಮತ್ತು ಬೇಕಾದ ದಾಖಲೆಗಳನ್ನು ಸರಳವಾಗಿ ವಿವರಿಸಿ."
            )
        ),
        AiQuickPrompt(
            id = "kpsc_police_prep",
            label = LocalizedText(
                en = "KPSC / Police Exam Plan",
                kn = "KPSC / ಪೊಲೀಸ್ ಪರೀಕ್ಷಾ ಯೋಜನೆ"
            ),
            prompt = LocalizedText(
                en = "Create a focused 30-day study plan and recommended book categories for KPSC FDA/SDA and Karnataka Police Constable exams.",
                kn = "KPSC FDA/SDA ಮತ್ತು ಕರ್ನಾಟಕ ಪೊಲೀಸ್ ಕಾನ್‌ಸ್ಟೇಬಲ್ ಪರೀಕ್ಷೆಗೆ 30 ದಿನಗಳ ಅಧ್ಯಯನ ಯೋಜನೆ ಮತ್ತು ಉಪಯುಕ್ತ ಪುಸ್ತಕಗಳ ಮಾಹಿತಿ ನೀಡಿ."
            )
        ),
        AiQuickPrompt(
            id = "bhoomi_pan_guide",
            label = LocalizedText(
                en = "Bhoomi RTC & PAN Card",
                kn = "ಭೂಮಿ ಪಹಣಿ & ಪ್ಯಾನ್ ಕಾರ್ಡ್"
            ),
            prompt = LocalizedText(
                en = "How do I get a digitally signed Bhoomi RTC (Pahani) and apply for a new PAN card or correction at Basavashree Cyber Cafe?",
                kn = "ಡಿಜಿಟಲ್ ಸಹಿ ಇರುವ ಭೂಮಿ ಪಹಣಿ (RTC) ಪಡೆಯುವುದು ಮತ್ತು ಹೊಸ ಪ್ಯಾನ್ ಕಾರ್ಡ್ ಅಥವಾ ತಿದ್ದುಪಡಿ ಮಾಡಿಸುವ ವಿಧಾನ ತಿಳಿಸಿ."
            )
        )
    )
}
