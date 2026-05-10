package com.aipromptgenerater.luxora.data.repository

import com.aipromptgenerater.luxora.data.model.CreditPlan
import com.aipromptgenerater.luxora.data.model.PaymentRecord
import com.aipromptgenerater.luxora.data.model.PaymentStatus
import com.aipromptgenerater.luxora.utils.Constants
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun observeCreditPlans(): Flow<List<CreditPlan>> = callbackFlow {
        val listener = firestore.collection(Constants.CREDIT_PLANS_COLLECTION)
            .whereEqualTo("isActive", true)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(getDefaultPlans())
                    return@addSnapshotListener
                }
                val plans = snapshot?.toObjects(CreditPlan::class.java)
                if (plans.isNullOrEmpty()) {
                    trySend(getDefaultPlans())
                } else {
                    trySend(plans.sortedBy { it.price })
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun createPaymentRecord(record: PaymentRecord): Result<String> {
        return try {
            val docRef = firestore.collection(Constants.PAYMENTS_COLLECTION).document()
            val recordWithId = record.copy(id = docRef.id)
            docRef.set(recordWithId).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePaymentStatus(
        paymentId: String,
        status: PaymentStatus,
        transactionId: String = ""
    ): Result<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status.name
            )
            if (transactionId.isNotEmpty()) {
                updates["transactionId"] = transactionId
            }
            if (status == PaymentStatus.COMPLETED) {
                updates["verifiedAt"] = System.currentTimeMillis()
            }

            firestore.collection(Constants.PAYMENTS_COLLECTION)
                .document(paymentId)
                .update(updates)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyAndCompletePayment(
        paymentId: String,
        userId: String,
        credits: Int,
        transactionId: String
    ): Result<Unit> {
        return try {
            // Use transaction to ensure atomicity
            firestore.runTransaction { transaction ->
                val paymentRef = firestore.collection(Constants.PAYMENTS_COLLECTION).document(paymentId)
                val userRef = firestore.collection(Constants.USERS_COLLECTION).document(userId)

                val paymentDoc = transaction.get(paymentRef)
                val statusStr = paymentDoc.getString("status") ?: ""

                if (statusStr == PaymentStatus.COMPLETED.name) {
                    throw Exception("Payment already processed")
                }

                val userDoc = transaction.get(userRef)
                val currentCredits = userDoc.getLong("credits")?.toInt() ?: 0

                // Update payment status
                transaction.update(paymentRef, mapOf(
                    "status" to PaymentStatus.COMPLETED.name,
                    "transactionId" to transactionId,
                    "verifiedAt" to System.currentTimeMillis()
                ))

                // Add credits to user
                transaction.update(userRef, "credits", currentCredits + credits)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getDefaultPlans(): List<CreditPlan> {
        return listOf(
            CreditPlan(
                id = "basic",
                name = "Basic",
                price = 99.0,
                credits = 499,
                currency = "BDT",
                isPopular = false,
                description = "Perfect for getting started"
            ),
            CreditPlan(
                id = "popular",
                name = "Most Popular",
                price = 299.0,
                credits = 1599,
                currency = "BDT",
                isPopular = true,
                description = "Best value for regular users"
            ),
            CreditPlan(
                id = "premium",
                name = "Premium",
                price = 499.0,
                credits = 2999,
                currency = "BDT",
                isPopular = false,
                description = "Maximum credits at the best rate"
            )
        )
    }
}
