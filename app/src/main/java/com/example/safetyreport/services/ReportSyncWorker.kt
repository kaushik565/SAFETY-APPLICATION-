package com.example.safetyreport.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.safetyreport.GoogleSheetsManager
import com.example.safetyreport.R
import kotlinx.coroutines.delay
import kotlin.random.Random

class ReportSyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            // Fetch latest reports from Google Sheets
            val result = GoogleSheetsManager.fetchReportsFromSheet()
            
            if (result.isSuccess) {
                val reports = result.getOrNull() ?: emptyList()
                
                // Check if there are new reports
                val lastSyncTime = applicationContext.getSharedPreferences("SYNC_PREFS", Context.MODE_PRIVATE)
                    .getLong("last_sync_time", 0)
                
                val newReports = reports.filter { it.createdAt > lastSyncTime }
                
                if (newReports.isNotEmpty()) {
                    // Send notification for new reports
                    sendSyncNotification(
                        "New Reports",
                        "${newReports.size} new safety report(s) logged"
                    )
                    
                    // Update last sync time
                    applicationContext.getSharedPreferences("SYNC_PREFS", Context.MODE_PRIVATE)
                        .edit()
                        .putLong("last_sync_time", System.currentTimeMillis())
                        .apply()
                }
                
                Result.success()
            } else {
                // Retry if failed
                Result.retry()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }

    private fun sendSyncNotification(title: String, message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "sync_notifications"
        
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVibrate(longArrayOf(0, 250))
            .build()
        
        // Create notification channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Report Sync Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for report synchronization"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        val notificationId = Random.nextInt(10000, 99999)
        notificationManager.notify(notificationId, notification)
    }
}
