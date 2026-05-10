package com.aipromptgenerater.luxora.data.model

data class User(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val credits: Int = 15,
    val totalCreditsUsed: Int = 0,
    val totalPromptsGenerated: Int = 0,
    val isNewUser: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = System.currentTimeMillis()
)
