package com.aipromptgenerater.luxora.data.model

data class PaymentRecord(
    val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val amount: Double = 0.0,
    val currency: String = "BDT",
    val credits: Int = 0,
    val paymentMethod: String = "", // "bkash" or "nagad"
    val transactionId: String = "",
    val status: PaymentStatus = PaymentStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis(),
    val verifiedAt: Long = 0
)

enum class PaymentStatus {
    PENDING, COMPLETED, FAILED, CANCELLED
}
