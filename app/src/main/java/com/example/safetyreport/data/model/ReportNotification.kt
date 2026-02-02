package com.example.safetyreport.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Data class for report notifications
 */
data class ReportNotification(
    val id: String = "",
    val reportId: String = "",
    val type: NotificationType = NotificationType.REPORT_LOGGED,
    val title: String = "",
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

enum class NotificationType {
    REPORT_LOGGED,
    REPORT_CLOSED
}

/**
 * Extension function to format notification timestamp
 */
fun ReportNotification.getFormattedTime(): String {
    val calendar = Calendar.getInstance().apply {
        timeInMillis = timestamp
    }
    val currentCalendar = Calendar.getInstance()
    
    val diffMs = currentCalendar.timeInMillis - timestamp
    val diffDays = diffMs / (24 * 60 * 60 * 1000)
    
    return when {
        diffDays == 0L -> {
            val diffHours = diffMs / (60 * 60 * 1000)
            when {
                diffHours == 0L -> {
                    val diffMinutes = diffMs / (60 * 1000)
                    "$diffMinutes min ago"
                }
                diffHours == 1L -> "1 hour ago"
                else -> "$diffHours hours ago"
            }
        }
        diffDays == 1L -> "Yesterday"
        diffDays < 3 -> "$diffDays days ago"
        else -> {
            val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
            dateFormat.format(calendar.time)
        }
    }
}

/**
 * Extension function to get notification icon text
 */
fun NotificationType.getLabel(): String = when (this) {
    NotificationType.REPORT_LOGGED -> "New Report"
    NotificationType.REPORT_CLOSED -> "Report Closed"
}
