package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * App-wide utilities for parsing, formatting, and working with dates and times.
 */
object DateTimeUtils {
    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val DISPLAY_DATE_FORMAT = "EEE, dd MMM yyyy"
    private const val TIME_FORMAT = "hh:mm a"

    fun getCurrentDateString(): String {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatDisplayDate(dateString: String): String {
        return try {
            val parser = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val formatter = SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.getDefault())
            val date = parser.parse(dateString)
            if (date != null) formatter.format(date) else dateString
        } catch (e: Exception) {
            dateString
        }
    }

    fun getCurrentTimeString(): String {
        val sdf = SimpleDateFormat(TIME_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatTimestampToTime(timestamp: Long): String {
        val sdf = SimpleDateFormat(TIME_FORMAT, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun getDayOfWeek(dateString: String): String {
        return try {
            val parser = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val date = parser.parse(dateString) ?: return ""
            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault()) ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}
