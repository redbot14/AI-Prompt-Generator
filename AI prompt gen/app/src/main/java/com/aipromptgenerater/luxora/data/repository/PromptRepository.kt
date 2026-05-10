package com.aipromptgenerater.luxora.data.repository

import com.aipromptgenerater.luxora.data.model.Prompt
import com.aipromptgenerater.luxora.data.model.PromptType
import com.aipromptgenerater.luxora.data.model.SystemPrompt
import com.aipromptgenerater.luxora.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromptRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun savePrompt(prompt: Prompt): Result<String> {
        return try {
            val docRef = firestore.collection(Constants.PROMPTS_COLLECTION).document()
            val promptWithId = prompt.copy(id = docRef.id)
            docRef.set(promptWithId).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPrompt(promptId: String): Result<Prompt> {
        return try {
            val doc = firestore.collection(Constants.PROMPTS_COLLECTION)
                .document(promptId)
                .get()
                .await()
            val prompt = doc.toObject(Prompt::class.java) ?: throw Exception("Prompt not found")
            Result.success(prompt)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeUserPrompts(userId: String): Flow<List<Prompt>> = callbackFlow {
        val listener = firestore.collection(Constants.PROMPTS_COLLECTION)
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val prompts = snapshot?.toObjects(Prompt::class.java) ?: emptyList()
                trySend(prompts)
            }
        awaitClose { listener.remove() }
    }

    suspend fun getRecentPrompts(userId: String, limit: Int = 5): Result<List<Prompt>> {
        return try {
            val docs = firestore.collection(Constants.PROMPTS_COLLECTION)
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit.toLong())
                .get()
                .await()
            val prompts = docs.toObjects(Prompt::class.java)
            Result.success(prompts)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSystemPrompt(type: PromptType): Result<String> {
        return try {
            val typeStr = if (type == PromptType.APP) "app" else "website"
            val doc = firestore.collection(Constants.SYSTEM_PROMPTS_COLLECTION)
                .document(typeStr)
                .get()
                .await()
            val systemPrompt = doc.toObject(SystemPrompt::class.java)
            val content = systemPrompt?.content ?: getDefaultSystemPrompt(type)
            Result.success(content)
        } catch (e: Exception) {
            // Fallback to default prompt
            Result.success(getDefaultSystemPrompt(type))
        }
    }

    private fun getDefaultSystemPrompt(type: PromptType): String {
        return when (type) {
            PromptType.APP -> Constants.DEFAULT_APP_SYSTEM_PROMPT
            PromptType.WEBSITE -> Constants.DEFAULT_WEBSITE_SYSTEM_PROMPT
        }
    }

    suspend fun deletePrompt(promptId: String): Result<Unit> {
        return try {
            firestore.collection(Constants.PROMPTS_COLLECTION)
                .document(promptId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
