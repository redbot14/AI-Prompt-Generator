package com.aipromptgenerater.luxora.ui.generate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipromptgenerater.luxora.data.model.Prompt
import com.aipromptgenerater.luxora.data.model.PromptType
import com.aipromptgenerater.luxora.data.remote.GeminiService
import com.aipromptgenerater.luxora.data.repository.AuthRepository
import com.aipromptgenerater.luxora.data.repository.CreditRepository
import com.aipromptgenerater.luxora.data.repository.PromptRepository
import com.aipromptgenerater.luxora.utils.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GenerateUiState(
    val promptType: PromptType = PromptType.APP,
    val name: String = "",
    val ideaDescription: String = "",
    val techStack: String = "",
    val features: String = "",
    val showAdvancedFields: Boolean = false,
    val isGenerating: Boolean = false,
    val generatedPrompt: String = "",
    val currentPromptId: String = "",
    val error: String? = null,
    val credits: Int = 0,
    val insufficientCredits: Boolean = false
)

@HiltViewModel
class GenerateViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val creditRepository: CreditRepository,
    private val promptRepository: PromptRepository,
    private val geminiService: GeminiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(GenerateUiState())
    val uiState: StateFlow<GenerateUiState> = _uiState.asStateFlow()

    init {
        loadCredits()
    }

    private fun loadCredits() {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            authRepository.observeUserData(uid).collect { user ->
                _uiState.update { it.copy(credits = user?.credits ?: 0) }
            }
        }
    }

    fun updateName(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun updateIdeaDescription(desc: String) {
        _uiState.update { it.copy(ideaDescription = desc) }
    }

    fun updateTechStack(tech: String) {
        _uiState.update { it.copy(techStack = tech) }
    }

    fun updateFeatures(features: String) {
        _uiState.update { it.copy(features = features) }
    }

    fun toggleAdvancedFields() {
        _uiState.update { it.copy(showAdvancedFields = !it.showAdvancedFields) }
    }

    fun setPromptType(type: PromptType) {
        _uiState.update { it.copy(promptType = type) }
    }

    fun generatePrompt() {
        val state = _uiState.value
        if (state.ideaDescription.isBlank()) {
            _uiState.update { it.copy(error = "Please describe your idea") }
            return
        }

        if (state.credits < Constants.CREDITS_PER_GENERATION) {
            _uiState.update { it.copy(insufficientCredits = true) }
            return
        }

        val uid = authRepository.currentUser?.uid ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, error = null, generatedPrompt = "") }

            // First deduct credits (backend validation)
            val creditResult = creditRepository.deductCredits(uid)
            if (creditResult.isFailure) {
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        error = creditResult.exceptionOrNull()?.message ?: "Credit deduction failed"
                    )
                }
                return@launch
            }

            // Get system prompt from Firebase
            val systemPromptResult = promptRepository.getSystemPrompt(state.promptType)
            val systemPrompt = systemPromptResult.getOrDefault(
                if (state.promptType == PromptType.APP)
                    Constants.DEFAULT_APP_SYSTEM_PROMPT
                else
                    Constants.DEFAULT_WEBSITE_SYSTEM_PROMPT
            )

            // Generate with Gemini
            val result = geminiService.generatePrompt(
                systemPrompt = systemPrompt,
                type = state.promptType,
                name = state.name,
                ideaDescription = state.ideaDescription,
                techStack = state.techStack,
                features = state.features
            )

            result.onSuccess { response ->
                // Save to Firestore
                val prompt = Prompt(
                    userId = uid,
                    type = state.promptType,
                    name = state.name,
                    ideaDescription = state.ideaDescription,
                    techStack = state.techStack,
                    features = state.features,
                    generatedPrompt = response,
                    creditsUsed = Constants.CREDITS_PER_GENERATION
                )
                val saveResult = promptRepository.savePrompt(prompt)
                val promptId = saveResult.getOrDefault("")

                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        generatedPrompt = response,
                        currentPromptId = promptId,
                        credits = it.credits - Constants.CREDITS_PER_GENERATION
                    )
                }
            }.onFailure { e ->
                // Refund credits on AI failure
                creditRepository.addCredits(uid, Constants.CREDITS_PER_GENERATION)
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        error = "Generation failed: ${e.message}. Credits have been refunded."
                    )
                }
            }
        }
    }

    fun regeneratePrompt() {
        // Clear previous result and regenerate
        _uiState.update { it.copy(generatedPrompt = "", currentPromptId = "") }
        generatePrompt()
    }

    fun clearResult() {
        _uiState.update {
            it.copy(
                generatedPrompt = "",
                currentPromptId = "",
                name = "",
                ideaDescription = "",
                techStack = "",
                features = ""
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null, insufficientCredits = false) }
    }
}
