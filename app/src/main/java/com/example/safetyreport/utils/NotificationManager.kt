package com.example.safetyreport.utils

import com.example.safetyreport.data.model.ReportNotification
import com.example.safetyreport.data.model.NotificationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Calendar

/**
 * Singleton object to manage report notifications
 * Tracks and stores notifications for the last 3 days
 */
object NotificationManager {
    private val _notifications = MutableStateFlow<List<ReportNotification>>(emptyList())
    val notifications: StateFlow<List<ReportNotification>> = _notifications
    
    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount
    
    init {
        loadNotifications()
    }
    
    /**
     * Add a new notification to the list
     */
    fun addNotification(
        reportId: String,
        type: NotificationType,
        title: String,
        description: String
    ) {
        val notification = ReportNotification(
            id = "${System.currentTimeMillis()}_${reportId}",
            reportId = reportId,
            type = type,
            title = title,
            description = description,
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        
        val currentNotifications = _notifications.value.toMutableList()
        currentNotifications.add(0, notification) // Add to top of list
        
        // Keep only last 3 days notifications
        val threeDaysAgo = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000)
        val filteredNotifications = currentNotifications.filter { it.timestamp >= threeDaysAgo }
        
        _notifications.value = filteredNotifications
        updateUnreadCount()
        saveNotifications()
    }
    
    /**
     * Mark a notification as read
     */
    fun markAsRead(notificationId: String) {
        val updated = _notifications.value.map { notification ->
            if (notification.id == notificationId) {
                notification.copy(isRead = true)
            } else {
                notification
            }
        }
        _notifications.value = updated
        updateUnreadCount()
        saveNotifications()
    }
    
    /**
     * Mark all notifications as read
     */
    fun markAllAsRead() {
        val updated = _notifications.value.map { it.copy(isRead = true) }
        _notifications.value = updated
        updateUnreadCount()
        saveNotifications()
    }
    
    /**
     * Get notifications from last 3 days
     */
    fun getRecentNotifications(): List<ReportNotification> {
        val threeDaysAgo = System.currentTimeMillis() - (3 * 24 * 60 * 60 * 1000)
        return _notifications.value.filter { it.timestamp >= threeDaysAgo }
    }
    
    /**
     * Clear all notifications
     */
    fun clearAllNotifications() {
        _notifications.value = emptyList()
        updateUnreadCount()
        saveNotifications()
    }
    
    /**
     * Update unread count
     */
    private fun updateUnreadCount() {
        _unreadCount.value = _notifications.value.count { !it.isRead }
    }
    
    /**
     * Save notifications to SharedPreferences (persistence)
     */
    private fun saveNotifications() {
        // In a real app, you would save this to SharedPreferences or a database
        // For now, we keep it in memory during app session
    }
    
    /**
     * Load notifications from SharedPreferences
     */
    private fun loadNotifications() {
        // In a real app, you would load from SharedPreferences or database
        // For now, start with empty list
        _notifications.value = emptyList()
    }
}
