package com.aipromptgenerater.luxora.utils

object Constants {
    // Firebase Collections
    const val USERS_COLLECTION = "users"
    const val PROMPTS_COLLECTION = "prompts"
    const val SYSTEM_PROMPTS_COLLECTION = "system_prompts"
    const val PAYMENTS_COLLECTION = "payments"
    const val CREDIT_PLANS_COLLECTION = "credit_plans"
    const val CONFIG_COLLECTION = "config"

    // Credits
    const val INITIAL_CREDITS = 15
    const val CREDITS_PER_GENERATION = 5

    // Gemini
    const val GEMINI_MODEL = "gemini-2.5-flash-lite"

    // Payment
    const val CURRENCY_BDT = "BDT"
    const val PAYMENT_BKASH = "bkash"
    const val PAYMENT_NAGAD = "nagad"

    // Deep link
    const val PAYMENT_CALLBACK_SCHEME = "luxora"
    const val PAYMENT_CALLBACK_HOST = "payment-callback"

    // Default System Prompts
    const val DEFAULT_APP_SYSTEM_PROMPT = """You are an expert mobile app developer and prompt engineer. 
Generate a comprehensive, well-structured development prompt for building a mobile application based on the user's requirements.

The prompt should include:
1. App Overview and Purpose
2. Core Features (detailed list)
3. Technical Architecture
4. UI/UX Design Guidelines
5. Database Schema (if applicable)
6. API Endpoints (if applicable)
7. Security Considerations
8. Deployment Notes

Format the response in clean, readable plain text without any markdown symbols like **, ##, or other formatting characters.
Use numbered lists and clear section headers with colons.
Make the prompt production-ready and detailed enough for a developer to start building immediately."""

    const val DEFAULT_WEBSITE_SYSTEM_PROMPT = """You are an expert web developer and prompt engineer.
Generate a comprehensive, well-structured development prompt for building a website based on the user's requirements.

The prompt should include:
1. Website Overview and Purpose
2. Core Features and Pages (detailed list)
3. Technical Stack Recommendation
4. UI/UX Design Guidelines
5. Database Schema (if applicable)
6. API Structure (if applicable)
7. SEO Considerations
8. Performance Optimization Tips
9. Hosting and Deployment Notes

Format the response in clean, readable plain text without any markdown symbols like **, ##, or other formatting characters.
Use numbered lists and clear section headers with colons.
Make the prompt production-ready and detailed enough for a developer to start building immediately."""
}
