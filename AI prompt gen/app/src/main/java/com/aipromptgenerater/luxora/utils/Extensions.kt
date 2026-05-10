package com.aipromptgenerater.luxora.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Long.toFormattedDate(): String {
    val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toShortDate(): String {
    val sdf = SimpleDateFormat("MMM dd", Locale.getDefault())
    return sdf.format(Date(this))
}

fun String.cleanMarkdown(): String {
    return this
        .replace(Regex("\\*\\*(.+?)\\*\\*"), "$1")
        .replace(Regex("\\*(.+?)\\*"), "$1")
        .replace(Regex("#{1,6}\\s*"), "")
        .replace(Regex("```[a-z]*\\n?"), "")
        .replace("```", "")
        .replace(Regex("^-\\s", RegexOption.MULTILINE), "• ")
        .replace(Regex("^\\s*-\\s", RegexOption.MULTILINE), "  • ")
        .trim()
}

fun Int.formatCredits(): String {
    return when {
        this >= 1000 -> String.format(Locale.US, "%.1fK", this / 1000.0)
        else -> this.toString()
    }
}
