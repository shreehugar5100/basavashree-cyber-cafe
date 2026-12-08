package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GeminiAiRepository
import com.example.model.AiChatMessage
import com.example.model.AiChatRole
import com.example.model.AiChatUiState
import com.example.model.AppLanguage
import com.example.model.ResumeAiPolishResult
import com.example.model.ResumeAiUiState
import com.example.model.ResumeData
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "AiAssistantViewModel"

class AiAssistantViewModel(
    private val repository: GeminiAiRepository = GeminiAiRepository()
) : ViewModel() {

    private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

    private val _chatUiState = MutableStateFlow<AiChatUiState>(AiChatUiState.Idle)
    val chatUiState: StateFlow<AiChatUiState> = _chatUiState.asStateFlow()

    private val _resumeAiState = MutableStateFlow<ResumeAiUiState>(ResumeAiUiState.Idle)
    val resumeAiState: StateFlow<ResumeAiUiState> = _resumeAiState.asStateFlow()

    // Explicit multi-turn history preserved across primary/fallback models
    private val conversationHistory = mutableListOf<Content>()
    private var lastSubmittedPrompt: String? = null
    private var lastSubmittedImage: Bitmap? = null

    fun sendMessage(
        prompt: String,
        language: AppLanguage,
        attachedImage: Bitmap? = null
    ) {
        val cleanedPrompt = prompt.trim()
        val effectivePrompt = when {
            cleanedPrompt.isNotBlank() -> cleanedPrompt
            attachedImage != null -> if (language == AppLanguage.KN) {
                "ಈ ಚಿತ್ರದಲ್ಲಿರುವ ಮಾಹಿತಿ, ಬೇಕಾದ ದಾಖಲೆಗಳು ಮತ್ತು ಕೊನೆಯ ದಿನಾಂಕವನ್ನು ಕನ್ನಡದಲ್ಲಿ ವಿವರಿಸಿ."
            } else {
                "Please analyze this image and summarize the key details, eligibility, required documents, and deadlines."
            }
            else -> return
        }

        if (_chatUiState.value is AiChatUiState.Loading || _chatUiState.value is AiChatUiState.Streaming) {
            return
        }

        lastSubmittedPrompt = effectivePrompt
        lastSubmittedImage = attachedImage

        val userMsg = AiChatMessage(
            id = "usr_${System.currentTimeMillis()}",
            role = AiChatRole.USER,
            text = effectivePrompt,
            imageBitmap = attachedImage,
            timestampFormatted = formattedTime()
        )
        _messages.update { it + userMsg }

        executeChatTurn(
            prompt = effectivePrompt,
            language = language,
            attachedImage = attachedImage
        )
    }

    fun retryLastMessage(language: AppLanguage) {
        val prompt = lastSubmittedPrompt ?: return
        if (_chatUiState.value is AiChatUiState.Loading || _chatUiState.value is AiChatUiState.Streaming) {
            return
        }
        executeChatTurn(
            prompt = prompt,
            language = language,
            attachedImage = lastSubmittedImage
        )
    }

    private fun executeChatTurn(
        prompt: String,
        language: AppLanguage,
        attachedImage: Bitmap?
    ) {
        viewModelScope.launch {
            _chatUiState.value = AiChatUiState.Loading
            try {
                val replyText = repository.streamAssistantReply(
                    history = conversationHistory.toList(),
                    userPrompt = prompt,
                    language = language,
                    attachedImage = attachedImage,
                    onResetBeforeAttempt = {
                        _chatUiState.value = AiChatUiState.Loading
                    },
                    onTextUpdated = { partial ->
                        _chatUiState.value = AiChatUiState.Streaming(partial)
                    }
                )

                if (replyText.isNotBlank()) {
                    conversationHistory.add(content("user") { text(prompt) })
                    conversationHistory.add(content("model") { text(replyText) })
                    val assistantMsg = AiChatMessage(
                        id = "ai_${System.currentTimeMillis()}",
                        role = AiChatRole.ASSISTANT,
                        text = replyText.trim(),
                        timestampFormatted = formattedTime()
                    )
                    _messages.update { it + assistantMsg }
                    _chatUiState.value = AiChatUiState.Idle
                } else {
                    _chatUiState.value = AiChatUiState.Error(
                        if (language == AppLanguage.KN) {
                            "AI ಇಂದ ಖಾಲಿ ಉತ್ತರ ಬಂದಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೊಮ್ಮೆ ಪ್ರಯತ್ನಿಸಿ."
                        } else {
                            "Model returned an empty response. Please try again."
                        }
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI chat streaming timed out after fallback attempt", e)
                _chatUiState.value = AiChatUiState.Error(
                    if (language == AppLanguage.KN) {
                        "ಸಂಪರ್ಕ ಸಮಯ ಮೀರಿದೆ. ದಯವಿಟ್ಟು ಇಂಟರ್ನೆಟ್ ಪರಿಶೀಲಿಸಿ ಮತ್ತೊಮ್ಮೆ ಪ್ರಯತ್ನಿಸಿ."
                    } else {
                        "Generation timed out. Please check your connection and try again."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI chat generation failed", e)
                _chatUiState.value = AiChatUiState.Error(
                    e.localizedMessage ?: "AI request failed. Please try again."
                )
            }
        }
    }

    fun clearConversation() {
        conversationHistory.clear()
        lastSubmittedPrompt = null
        lastSubmittedImage = null
        _messages.value = emptyList()
        _chatUiState.value = AiChatUiState.Idle
    }

    fun polishResumeWithAi(
        resumeData: ResumeData,
        language: AppLanguage,
        onApplyResult: (ResumeAiPolishResult) -> Unit
    ) {
        if (_resumeAiState.value is ResumeAiUiState.Loading) return

        viewModelScope.launch {
            _resumeAiState.value = ResumeAiUiState.Loading
            try {
                val polished = repository.polishResumeStructured(resumeData)
                onApplyResult(polished)
                _resumeAiState.value = ResumeAiUiState.Success(
                    if (language == AppLanguage.KN) {
                        "AI ನಿಮ್ಮ ವೃತ್ತಿ ಗುರಿ, ಅನುಭವ ಮತ್ತು ಕೌಶಲ್ಯಗಳನ್ನು ವೃತ್ತಿಪರವಾಗಿ ಸುಧಾರಿಸಿದೆ!"
                    } else {
                        "Gemini AI polished your Career Objective, Experience, Achievements & Skills!"
                    }
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Resume AI polish timed out after fallback attempt", e)
                _resumeAiState.value = ResumeAiUiState.Error(
                    if (language == AppLanguage.KN) {
                        "AI ಸಮಯ ಮೀರಿದೆ. ದಯವಿಟ್ಟು ಮತ್ತೊಮ್ಮೆ ಪ್ರಯತ್ನಿಸಿ."
                    } else {
                        "Resume AI timed out. Please try again."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Resume AI polish failed", e)
                _resumeAiState.value = ResumeAiUiState.Error(
                    e.localizedMessage ?: "Failed to polish resume with AI."
                )
            }
        }
    }

    fun dismissResumeAiStatus() {
        _resumeAiState.value = ResumeAiUiState.Idle
    }

    private fun formattedTime(): String =
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
}
