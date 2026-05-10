package com.aipromptgenerater.luxora.data.repository

import com.aipromptgenerater.luxora.utils.Constants
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CreditRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    /**
     * Server-side credit deduction using Firestore transaction.
     * Ensures atomicity - credits are only deducted if user has enough.
     */
    suspend fun deductCredits(userId: String, amount: Int = Constants.CREDITS_PER_GENERATION): Result<Int> {
        return try {
            val userRef = firestore.collection(Constants.USERS_COLLECTION).document(userId)

            val newCredits = firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentCredits = snapshot.getLong("credits")?.toInt() ?: 0

                if (currentCredits < amount) {
                    throw Exception("Insufficient credits. You have $currentCredits credits but need $amount.")
                }

                val updatedCredits = currentCredits - amount
                transaction.update(userRef, mapOf(
                    "credits" to updatedCredits,
                    "totalCreditsUsed" to FieldValue.increment(amount.toLong()),
                    "totalPromptsGenerated" to FieldValue.increment(1)
                ))
                updatedCredits
            }.await()

            Result.success(newCredits)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Add credits after successful payment verification.
     * Uses Firestore transaction for safety.
     */
    suspend fun addCredits(userId: String, amount: Int): Result<Int> {
        return try {
            val userRef = firestore.collection(Constants.USERS_COLLECTION).document(userId)

            val newCredits = firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val currentCredits = snapshot.getLong("credits")?.toInt() ?: 0
                val updatedCredits = currentCredits + amount
                transaction.update(userRef, "credits", updatedCredits)
                updatedCredits
            }.await()

            Result.success(newCredits)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCredits(userId: String): Result<Int> {
        return try {
            val doc = firestore.collection(Constants.USERS_COLLECTION)
                .document(userId)
                .get()
                .await()
            val credits = doc.getLong("credits")?.toInt() ?: 0
            Result.success(credits)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
