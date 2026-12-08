package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AppLanguage
import com.example.model.ResumeAiPolishResult
import com.example.model.ResumeData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiAiRepository"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_INLINE_IMAGE_PX = 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiAiRepository {

    private val helpdeskSystemInstruction: Content by lazy {
        content {
            text(
                """
                You are the official bilingual AI Citizen & Career Assistant for "Basavashree Cyber Cafe" (ಬಸವಶ್ರೀ ಸೈಬರ್ ಕೆಫೆ), located Near S.K. Degree College, Opposite Trends Shopping Mall (Downside), Devara Hipparagi Road, Talikoti, Vijayapura, Karnataka - 586214.
                Shop hours: 8:00 AM – 10:00 PM daily. Founder: A.G. Hugar. Managed by: Devaraj Hugar & Shrishail Hugar.
                Services available at Basavashree Cyber Cafe:
                - Government & e-Services: Seva Sindhu, Nadakacheri (Income, Caste, Domicile, Widow/Senior certificates), Bhoomi RTC (Pahani), PAN Card (New/Correction), Kaveri 2.0 (EC & Property), RTI Online.
                - Job & Exam Applications: KPSC (KAS/FDA/SDA/PDO), Karnataka Police, Banking (IBPS/SBI), SSC, KEA (CET/PGCET/NEET).
                - Student Scholarships: SSP (State Scholarship Portal), NSP, Vidyasiri, e-Attestation guidance.
                - Book Stall & Stationery: Competitive exam books, study materials, college & office stationery.
                - Computer Training: MS Office, Tally Prime with GST, Kannada/English DTP & Typing, Web & Coding basics.
                - Printing & Design: QR Self-Print (B&W ₹2/page, Color ₹10/page, A4/Legal/12x18 Glossy), PVC/RFID ID Cards, Flex, Visiting Cards, Instant Resume Builder (10 A4 PDF templates).

                Guidelines:
                - Be concise, accurate, structured (short bullet points), and welcoming.
                - Respond in Kannada (ಕನ್ನಡ) when the user asks in Kannada or prefers Kannada; respond in clear English otherwise.
                - If the user attaches a photo of a government circular, job notification, scholarship form, or document, clearly summarize the key details: eligibility, required documents, important dates, and next steps.
                - Never fabricate fake government portal URLs or exact official fee amounts if uncertain; advise confirming current notification details at Basavashree Cyber Cafe.
                """.trimIndent()
            )
        }
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = helpdeskSystemInstruction
        )

    // Lazily initialized so Firebase.ai is only evaluated on first inference (after App Check init)
    private val primaryChatModel: GenerativeModel by lazy {
        createChatModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel: GenerativeModel by lazy {
        createChatModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    private val resumePolishSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "careerObjective" to Schema.string(
                    description = "A crisp, professional 2-3 sentence English career objective tailored to the candidate's education, skills, and Karnataka job market."
                ),
                "polishedExperience" to Schema.string(
                    description = "Clean, professional English summary of work experience or Fresher readiness statement."
                ),
                "achievements" to Schema.string(
                    description = "Concise, impactful English highlights of achievements, training, or certifications."
                ),
                "suggestedSkills" to Schema.array(
                    items = Schema.string(),
                    description = "Up to 5 relevant practical computer or workplace skills (short phrases)."
                )
            )
        )
    }

    private fun resumePolishConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = resumePolishSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryResumeModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL_NAME,
            generationConfig = resumePolishConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackResumeModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL_NAME,
            generationConfig = resumePolishConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamAssistantReply(
        history: List<Content>,
        userPrompt: String,
        language: AppLanguage,
        attachedImage: Bitmap?,
        onResetBeforeAttempt: () -> Unit,
        onTextUpdated: (String) -> Unit
    ): String {
        val scaledBitmap = attachedImage?.let { scaleBitmapForInlinePayload(it) }
        val languageHint = if (language == AppLanguage.KN) {
            "[Preferred language: Kannada (ಕನ್ನಡ) unless the user wrote exclusively in English]"
        } else {
            "[Preferred language: English unless the user wrote in Kannada]"
        }

        val requestContent = content("user") {
            if (scaledBitmap != null) {
                image(scaledBitmap)
            }
            text("$languageHint\n$userPrompt")
        }

        return runWithFallback(
            primary = primaryChatModel,
            fallback = fallbackChatModel
        ) { model ->
            onResetBeforeAttempt()
            val chat = model.startChat(history = history)
            val accumulated = StringBuilder()
            chat.sendMessageStream(requestContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onTextUpdated(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun polishResumeStructured(resumeData: ResumeData): ResumeAiPolishResult {
        val educationSummary = resumeData.educations
            .filter { it.qualification.isNotBlank() || it.boardOrUniversity.isNotBlank() }
            .joinToString("; ") { edu ->
                listOf(edu.qualification, edu.boardOrUniversity, edu.year, edu.percentage)
                    .filter { it.isNotBlank() }
                    .joinToString(" - ")
            }
            .ifBlank { "Graduate / Student" }

        val existingSkills = resumeData.allSkillsList().joinToString(", ").ifBlank { "MS Office, Computer Basics" }

        val prompt = """
            Polish and strengthen this Indian job applicant's resume content into clean, professional, ATS-friendly English for government, teaching, banking, or private office roles in Karnataka.
            Candidate Name: ${resumeData.fullName.ifBlank { "Candidate" }}
            Location: ${resumeData.fullAddress.ifBlank { "Talikoti, Vijayapura, Karnataka" }}
            Education: $educationSummary
            Current Objective: ${resumeData.careerObjective.ifBlank { "Seeking an entry-level or office opportunity" }}
            Current Skills: $existingSkills
            Current Work Experience: ${resumeData.workExperience.ifBlank { "Fresher" }}
            Current Achievements: ${resumeData.achievements.ifBlank { "None listed yet" }}

            Keep facts truthful to the candidate's background. Do not invent fake companies or fake degrees.
            Return crisp, well-written English suitable for a clean A4 resume.
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryResumeModel,
            fallback = fallbackResumeModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty structured response.")
        }

        val json = JSONObject(jsonString)
        val objective = json.optString("careerObjective", "").trim()
        val experience = json.optString("polishedExperience", "").trim()
        val achievements = json.optString("achievements", "").trim()
        val skillsArray = json.optJSONArray("suggestedSkills")
        val suggestedSkills = buildList {
            if (skillsArray != null) {
                for (i in 0 until skillsArray.length()) {
                    val item = skillsArray.optString(i).trim()
                    if (item.isNotBlank()) add(item)
                }
            }
        }

        return ResumeAiPolishResult(
            careerObjective = objective.ifBlank { resumeData.careerObjective },
            polishedExperience = experience.ifBlank { resumeData.workExperience },
            achievements = achievements.ifBlank { resumeData.achievements },
            suggestedSkills = suggestedSkills
        )
    }

    private fun scaleBitmapForInlinePayload(bitmap: Bitmap): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= MAX_INLINE_IMAGE_PX) return bitmap
        val ratio = MAX_INLINE_IMAGE_PX.toFloat() / maxSide.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
