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
 * ViewModel for Profile data management
 * Replaces ProfileDataCache global object
 */
class ProfileViewModel : ViewModel() {
    
    // User reports
    private val _userReports = MutableStateFlow<List<SafetyReport>>(emptyList())
    val userReports: StateFlow<List<SafetyReport>> = _userReports.asStateFlow()
    
    // Loading state
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // User email for filtering
    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail.asStateFlow()
    
    /**
     * Load user's reports
     */
    fun loadUserReports(email: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _userEmail.value = email
                
                // Fetch all reports and filter by user email
                val result = GoogleSheetsManager.fetchReportsFromSheet()
                
                if (result.isSuccess) {
                    val allReports = result.getOrNull() ?: emptyList()
                    _userReports.value = allReports.filter { it.reporterEmail == email }
                }
                
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    /**
     * Get statistics for user's reports
     */
    fun getUserStats(): UserStats {
        val reports = _userReports.value
        return UserStats(
            totalReports = reports.size,
            openReports = reports.count { it.status.equals("Open", ignoreCase = true) },
            closedReports = reports.count { it.status.equals("Closed", ignoreCase = true) },
            highRiskReports = reports.count { it.riskCategory.equals("High", ignoreCase = true) },
            mediumRiskReports = reports.count { it.riskCategory.equals("Medium", ignoreCase = true) },
            lowRiskReports = reports.count { it.riskCategory.equals("Low", ignoreCase = true) }
        )
    }
}

data class UserStats(
    val totalReports: Int,
    val openReports: Int,
    val closedReports: Int,
    val highRiskReports: Int,
    val mediumRiskReports: Int,
    val lowRiskReports: Int
)
