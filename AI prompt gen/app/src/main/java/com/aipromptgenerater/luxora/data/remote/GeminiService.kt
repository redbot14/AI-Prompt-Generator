package com.aipromptgenerater.luxora.data.remote

import com.aipromptgenerater.luxora.BuildConfig
import com.aipromptgenerater.luxora.data.model.PromptType
import com.aipromptgenerater.luxora.utils.Constants
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.generationConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiService @Inject constructor() {

    private val generativeModel by lazy {
        GenerativeModel(
            modelName = Constants.GEMINI_MODEL,
            apiKey = BuildConfig.GEMINI_API_KEY,
            generationConfig = generationConfig {
                temperature = 0.9f
                topK = 40
                topP = 0.95f
                maxOutputTokens = 4096
            }
        )
    }

    suspend fun generatePrompt(
        systemPrompt: String,
        type: PromptType,
        name: String,
        ideaDescription: String,
        techStack: String,
        features: String
    ): Result<String> {
        return try {
            val typeLabel = if (type == PromptType.APP) "Mobile App" else "Website"

            val userPrompt = buildString {
                appendLine("Generate a detailed development prompt for a $typeLabel project.")
                appendLine()
                if (name.isNotBlank()) {
                    appendLine("Project Name: $name")
                }
                appendLine("Project Idea: $ideaDescription")
                if (techStack.isNotBlank()) {
                    appendLine("Preferred Tech Stack: $techStack")
                }
                if (features.isNotBlank()) {
                    appendLine("Key Features: $features")
                }
                appendLine()
                appendLine("IMPORTANT: Format the entire response in clean, plain text. Do NOT use any markdown formatting like **, ##, `, or other special characters. Use plain numbered lists and clear section headers followed by colons.")
            }

            val fullPrompt = "$systemPrompt\n\n$userPrompt"

            val response = generativeModel.generateContent(fullPrompt)
            val text = response.text ?: throw Exception("Empty response from AI")

            // Clean any remaining markdown from the response
            val cleanedText = cleanMarkdownFromResponse(text)
            Result.success(cleanedText)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun cleanMarkdownFromResponse(text: String): String {
        return text
            .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
            .replace(Regex("\\*(.+?)\\*"), "$1")
            .replace(Regex("#{1,6}\\s*"), "")
            .replace(Regex("```[a-z]*\\n?"), "")
            .replace("```", "")
            .replace(Regex("`([^`]+)`"), "$1")
            .lines()
            .joinToString("\n") { line ->
                if (line.trimStart().startsWith("- ")) {
                    line.replaceFirst("- ", "• ")
                } else {
                    line
                }
            }
            .trim()
    }
}
