package com.aipromptgenerater.luxora.data.model

data class SystemPrompt(
    val id: String = "",
    val type: String = "", // "app" or "website"
    val content: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedBy: String = ""
)
