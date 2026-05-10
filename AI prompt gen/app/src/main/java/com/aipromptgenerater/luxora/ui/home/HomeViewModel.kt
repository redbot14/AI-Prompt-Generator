package com.aipromptgenerater.luxora.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipromptgenerater.luxora.data.model.Prompt
import com.aipromptgenerater.luxora.data.model.User
import com.aipromptgenerater.luxora.data.repository.AuthRepository
import com.aipromptgenerater.luxora.data.repository.PromptRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val user: User? = null,
    val credits: Int = 0,
    val recentPrompts: List<Prompt> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val promptRepository: PromptRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val uid = authRepository.currentUser?.uid ?: return

        // Observe user data for real-time credit updates
        viewModelScope.launch {
            authRepository.observeUserData(uid).collect { user ->
                _uiState.update {
                    it.copy(
                        user = user,
                        credits = user?.credits ?: 0,
                        isLoading = false
                    )
                }
            }
        }

        // Load recent prompts
        viewModelScope.launch {
            promptRepository.getRecentPrompts(uid, 5)
                .onSuccess { prompts ->
                    _uiState.update { it.copy(recentPrompts = prompts) }
                }
        }
    }

    fun refreshData() {
        _uiState.update { it.copy(isLoading = true) }
        loadData()
    }
}
