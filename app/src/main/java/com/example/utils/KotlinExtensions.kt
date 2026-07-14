package com.example.utils

import java.util.Locale

/**
 * Common Kotlin extensions to simplify and clean up UI/ViewModel code.
 */

fun Double.format(digits: Int): String {
    return String.format(Locale.getDefault(), "%.${digits}f", this)
}

fun Float.format(digits: Int): String {
    return String.format(Locale.getDefault(), "%.${digits}f", this)
}

fun String.capitalizeFirst(): String {
    return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
}

fun Long.toDisplayTime(): String {
    return DateTimeUtils.formatTimestampToTime(this)
}
