package com.aipromptgenerater.luxora.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipromptgenerater.luxora.data.model.Prompt
import com.aipromptgenerater.luxora.data.repository.AuthRepository
import com.aipromptgenerater.luxora.data.repository.PromptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val prompts: List<Prompt> = emptyList(),
    val selectedPrompt: Prompt? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val promptRepository: PromptRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        val uid = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            promptRepository.observeUserPrompts(uid).collect { prompts ->
                _uiState.update {
                    it.copy(prompts = prompts, isLoading = false)
                }
            }
        }
    }

    fun selectPrompt(prompt: Prompt) {
        _uiState.update { it.copy(selectedPrompt = prompt) }
    }

    fun clearSelectedPrompt() {
        _uiState.update { it.copy(selectedPrompt = null) }
    }

    fun deletePrompt(promptId: String) {
        viewModelScope.launch {
            promptRepository.deletePrompt(promptId)
                .onFailure { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
