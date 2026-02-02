package com.example.safetyreport.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.safetyreport.SafetyReport
import com.example.safetyreport.GoogleSheetsManager

/**
 * ViewModel for Dashboard data management
 * Replaces DashboardDataCache global object for proper lifecycle management
 */
class DashboardViewModel : ViewModel() {
    
    // UI State
    private val _dashboardState = MutableStateFlow<DashboardState>(DashboardState.Loading)
    val dashboardState: StateFlow<DashboardState> = _dashboardState.asStateFlow()
    
    // Reports data
    private val _reports = MutableStateFlow<List<SafetyReport>>(emptyList())
    val reports: StateFlow<List<SafetyReport>> = _reports.asStateFlow()
    
    // Loading states
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _isBackgroundRefreshing = MutableStateFlow(false)
    val isBackgroundRefreshing: StateFlow<Boolean> = _isBackgroundRefreshing.asStateFlow()
    
    // Error state
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // Last refresh timestamp
    private val _lastRefreshTime = MutableStateFlow(0L)
    val lastRefreshTime: StateFlow<Long> = _lastRefreshTime.asStateFlow()
    
    // Network state
    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline.asStateFlow()
    
    /**
     * Load reports from Google Sheets
     */
    fun loadReports(isBackgroundRefresh: Boolean = false) {
        viewModelScope.launch {
            try {
                if (!isBackgroundRefresh) {
                    _isLoading.value = true
                    _dashboardState.value = DashboardState.Loading
                } else {
                    _isBackgroundRefreshing.value = true
                }
                
                _errorMessage.value = null
                
                // Fetch from Google Sheets
                val result = GoogleSheetsManager.fetchReportsFromSheet()
                
                if (result.isSuccess) {
                    val newReports = result.getOrNull() ?: emptyList()
                    _reports.value = newReports
                    _lastRefreshTime.value = System.currentTimeMillis()
                    _isOffline.value = false
                    _dashboardState.value = if (newReports.isEmpty()) {
                        DashboardState.Empty
                    } else {
                        DashboardState.Success(newReports)
                    }
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message 
                        ?: "Failed to load reports"
                    _dashboardState.value = DashboardState.Error(_errorMessage.value!!)
                }
                
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Unknown error occurred"
                _isOffline.value = true
                _dashboardState.value = DashboardState.Error(_errorMessage.value!!)
            } finally {
                _isLoading.value = false
                _isBackgroundRefreshing.value = false
            }
        }
    }
    
    /**
     * Refresh reports (pull-to-refresh)
     */
    fun refreshReports() {
        loadReports(isBackgroundRefresh = true)
    }
    
    /**
     * Check if refresh is needed (15 minutes since last refresh)
     */
    fun shouldAutoRefresh(): Boolean {
        return System.currentTimeMillis() - _lastRefreshTime.value >= 900_000 // 15 minutes
    }
    
    /**
     * Mark report as viewed
     */
    fun markReportAsViewed(reportId: String) {
        // Implementation for viewed reports tracking
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Update offline status
     */
    fun updateOfflineStatus(isOffline: Boolean) {
        _isOffline.value = isOffline
    }
}

/**
 * Sealed class representing Dashboard UI states
 */
sealed class DashboardState {
    object Loading : DashboardState()
    object Empty : DashboardState()
    data class Success(val reports: List<SafetyReport>) : DashboardState()
    data class Error(val message: String) : DashboardState()
}
