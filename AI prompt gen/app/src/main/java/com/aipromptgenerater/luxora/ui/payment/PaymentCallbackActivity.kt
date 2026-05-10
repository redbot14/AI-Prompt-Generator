package com.aipromptgenerater.luxora.ui.payment

import android.os.Bundle
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Handles deep link callbacks from BKash/Nagad payment flows.
 * Scheme: luxora://payment-callback
 */
@AndroidEntryPoint
class PaymentCallbackActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Handle the payment callback intent
        val data = intent?.data
        if (data != null) {
            val status = data.getQueryParameter("status")
            val transactionId = data.getQueryParameter("transactionId")

            // Payment result is handled by returning to the main app
            // The WalletViewModel will handle verification
        }

        // Close this activity and return to the main app
        finish()
    }
}
