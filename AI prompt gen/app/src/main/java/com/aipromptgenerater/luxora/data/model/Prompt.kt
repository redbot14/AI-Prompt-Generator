package com.aipromptgenerater.luxora.data.model

data class Prompt(
    val id: String = "",
    val userId: String = "",
    val type: PromptType = PromptType.APP,
    val name: String = "",
    val ideaDescription: String = "",
    val techStack: String = "",
    val features: String = "",
    val generatedPrompt: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val creditsUsed: Int = 5
)

enum class PromptType {
    APP, WEBSITE
}
