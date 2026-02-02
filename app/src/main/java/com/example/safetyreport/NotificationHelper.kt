package com.example.safetyreport

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.safetyreport.MainActivity
import kotlin.random.Random

object NotificationManager {
    private const val REPORT_CHANNEL_ID = "report_notifications"
    private const val SYNC_CHANNEL_ID = "sync_notifications"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager

            // Report notifications channel
            val reportChannel = NotificationChannel(
                REPORT_CHANNEL_ID,
                "Report Notifications",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for new safety reports"
                enableVibration(true)
                setShowBadge(true)
            }

            // Sync notifications channel
            val syncChannel = NotificationChannel(
                SYNC_CHANNEL_ID,
                "Sync Notifications",
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for background sync"
                enableVibration(true)
            }

            notificationManager.createNotificationChannel(reportChannel)
            notificationManager.createNotificationChannel(syncChannel)
        }
    }

    fun showReportNotification(
        context: Context,
        title: String,
        message: String,
        reportId: String? = null
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (reportId != null) {
                putExtra("report_id", reportId)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            Random.nextInt(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, REPORT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVibrate(longArrayOf(0, 500, 250, 500))
            .setLights(0xFF4CAF50.toInt(), 1000, 1000)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.notify(Random.nextInt(1000, 9999), notification)
    }

    fun showSyncNotification(
        context: Context,
        title: String,
        message: String
    ) {
        val notification = NotificationCompat.Builder(context, SYNC_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVibrate(longArrayOf(0, 250))
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        notificationManager.notify(Random.nextInt(10000, 99999), notification)
    }
}
