package com.aipromptgenerater.luxora.ui.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aipromptgenerater.luxora.data.model.CreditPlan
import com.aipromptgenerater.luxora.data.model.PaymentRecord
import com.aipromptgenerater.luxora.data.model.PaymentStatus
import com.aipromptgenerater.luxora.data.repository.AuthRepository
import com.aipromptgenerater.luxora.data.repository.CreditRepository
import com.aipromptgenerater.luxora.data.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletUiState(
    val credits: Int = 0,
    val plans: List<CreditPlan> = emptyList(),
    val selectedPlan: CreditPlan? = null,
    val selectedPaymentMethod: String = "",
    val isProcessingPayment: Boolean = false,
    val paymentSuccess: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val showPaymentDialog: Boolean = false,
    val showPaymentMethodDialog: Boolean = false
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val creditRepository: CreditRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val uid = authRepository.currentUser?.uid ?: return

        // Observe credits
        viewModelScope.launch {
            authRepository.observeUserData(uid).collect { user ->
                _uiState.update {
                    it.copy(credits = user?.credits ?: 0, isLoading = false)
                }
            }
        }

        // Load plans
        viewModelScope.launch {
            paymentRepository.observeCreditPlans().collect { plans ->
                _uiState.update { it.copy(plans = plans) }
            }
        }
    }

    fun selectPlan(plan: CreditPlan) {
        _uiState.update {
            it.copy(selectedPlan = plan, showPaymentMethodDialog = true)
        }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update {
            it.copy(
                selectedPaymentMethod = method,
                showPaymentMethodDialog = false,
                showPaymentDialog = true
            )
        }
    }

    fun processPayment(transactionId: String) {
        val plan = _uiState.value.selectedPlan ?: return
        val uid = authRepository.currentUser?.uid ?: return
        val method = _uiState.value.selectedPaymentMethod

        if (transactionId.isBlank()) {
            _uiState.update { it.copy(error = "Please enter the transaction ID") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isProcessingPayment = true, error = null) }

            // Create payment record
            val record = PaymentRecord(
                userId = uid,
                planId = plan.id,
                amount = plan.price,
                currency = plan.currency,
                credits = plan.credits,
                paymentMethod = method,
                transactionId = transactionId,
                status = PaymentStatus.PENDING
            )

            val createResult = paymentRepository.createPaymentRecord(record)
            if (createResult.isFailure) {
                _uiState.update {
                    it.copy(
                        isProcessingPayment = false,
                        error = "Failed to create payment record"
                    )
                }
                return@launch
            }

            val paymentId = createResult.getOrDefault("")

            // Verify and complete payment (add credits atomically)
            val verifyResult = paymentRepository.verifyAndCompletePayment(
                paymentId = paymentId,
                userId = uid,
                credits = plan.credits,
                transactionId = transactionId
            )

            verifyResult.onSuccess {
                _uiState.update {
                    it.copy(
                        isProcessingPayment = false,
                        paymentSuccess = true,
                        showPaymentDialog = false
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isProcessingPayment = false,
                        error = "Payment verification failed: ${e.message}"
                    )
                }
            }
        }
    }

    fun dismissPaymentDialog() {
        _uiState.update {
            it.copy(
                showPaymentDialog = false,
                showPaymentMethodDialog = false,
                selectedPlan = null,
                selectedPaymentMethod = "",
                paymentSuccess = false
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun clearPaymentSuccess() {
        _uiState.update { it.copy(paymentSuccess = false) }
    }
}
