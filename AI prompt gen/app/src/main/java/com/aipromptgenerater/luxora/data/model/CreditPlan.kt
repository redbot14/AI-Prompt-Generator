package com.aipromptgenerater.luxora.data.model

data class CreditPlan(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val credits: Int = 0,
    val currency: String = "BDT",
    val isPopular: Boolean = false,
    val description: String = "",
    val isActive: Boolean = true
)
