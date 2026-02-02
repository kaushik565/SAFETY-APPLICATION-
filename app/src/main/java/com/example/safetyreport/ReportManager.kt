package com.example.safetyreport

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SafetyReport(
    val id: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val reporterEmail: String = "",
    val findingType: String = "",
    val riskCategory: String = "",
    val siteDepartment: String = "",
    val siteLocation: String = "",
    val agencyContractor: String = "",
    val responsibleDept: String = "",
    val findingDescription: String = "",
    val actionRecommended: String = "",
    val photoUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "Open",
    val department: String = "", // Alias for siteDepartment for compatibility
    val location: String = "", // Alias for siteLocation for compatibility
    val severity: String = "" // Alias for riskCategory for compatibility
) {
    val timestamp: Long get() = createdAt
}

object ReportManager {
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    suspend fun uploadPhoto(photoUri: Uri): Result<String> = runCatching {
        val currentUser = auth.currentUser ?: throw Exception("User not logged in")
        val fileName = "reports/${currentUser.uid}/${System.currentTimeMillis()}.jpg"
        val storageRef = storage.reference.child(fileName)
        
        storageRef.putFile(photoUri).await()
        val downloadUrl = storageRef.downloadUrl.await()
        downloadUrl.toString()
    }

    suspend fun saveReport(
        context: Context,
        findingType: String,
        riskCategory: String,
        siteDepartment: String,
        siteLocation: String,
        agencyContractor: String,
        responsibleDept: String,
        findingDescription: String,
        actionRecommended: String,
        photoUri: Uri?
    ): Result<SafetyReport> = runCatching {
        // Check network connectivity first
        if (!NetworkUtils.isNetworkAvailable(context)) {
            throw Exception("No internet connection. Please check your network and try again.")
        }
        
        val currentUser = auth.currentUser ?: throw Exception("User not logged in")
        
        android.util.Log.d("ReportManager", "Starting saveReport for user: ${currentUser.email}")
        android.util.Log.d("ReportManager", "Network type: ${NetworkUtils.getNetworkType(context)}")
        
        // Fetch user profile to get display name
        var reporterName = currentUser.displayName ?: ""
        try {
            android.util.Log.d("ReportManager", "Fetching user profile from Firestore...")
            val userDoc = firestore.collection("users").document(currentUser.uid).get().await()
            reporterName = userDoc.getString("displayName") ?: reporterName
            android.util.Log.d("ReportManager", "User profile fetched: name=$reporterName")
        } catch (e: Exception) {
            android.util.Log.e("ReportManager", "Failed to fetch user profile, using default", e)
        }
        
        var photoUrl = ""
        var drivePhotoUrl = ""
        var firebasePhotoUrl = ""
        
        if (photoUri != null) {
            android.util.Log.d("ReportManager", "Compressing image...")
            // Compress image first to reduce upload size
            val photoBase64 = ImageCompressor.compressToBase64(context, photoUri).getOrElse {
                android.util.Log.e("ReportManager", "Image compression failed, using original", it)
                convertUriToBase64(context, photoUri)
            }
            android.util.Log.d("ReportManager", "Compressed photo base64 size: ${photoBase64.length} bytes")
            
            // Upload to Google Drive via Apps Script
            try {
                val fileName = "safety_report_${System.currentTimeMillis()}.jpg"
                android.util.Log.d("ReportManager", "Uploading to Google Drive...")
                drivePhotoUrl = GoogleSheetsManager.uploadPhotoToDrive(photoBase64, fileName).getOrNull() ?: ""
                android.util.Log.d("ReportManager", "Google Drive URL: $drivePhotoUrl")
            } catch (e: Exception) {
                android.util.Log.e("ReportManager", "Failed to upload to Drive", e)
                throw Exception("Failed to upload photo. Please try again.")
            }

            // Upload to Firebase Storage (used for in-app display + sharing)
            try {
                firebasePhotoUrl = uploadPhoto(photoUri).getOrElse {
                    android.util.Log.e("ReportManager", "Firebase upload failed", it)
                    ""
                }
                if (firebasePhotoUrl.isNotBlank()) {
                    android.util.Log.d("ReportManager", "Firebase photo URL: $firebasePhotoUrl")
                }
            } catch (e: Exception) {
                android.util.Log.e("ReportManager", "Exception uploading to Firebase", e)
            }
        } else {
            android.util.Log.d("ReportManager", "No photo provided")
        }

        // Prefer Firebase URL for in-app display; fallback to Drive, then nothing
        val finalPhotoUrl = firebasePhotoUrl.ifBlank { drivePhotoUrl.ifBlank { photoUrl } }

        val report = SafetyReport(
            reporterUid = currentUser.uid,
            reporterName = reporterName,
            reporterEmail = currentUser.email ?: "",
            findingType = findingType,
            riskCategory = riskCategory,
            siteDepartment = siteDepartment,
            siteLocation = siteLocation,
            agencyContractor = agencyContractor,
            responsibleDept = responsibleDept,
            findingDescription = findingDescription,
            actionRecommended = actionRecommended,
            photoUrl = finalPhotoUrl,
            createdAt = System.currentTimeMillis(),
            status = "Open"
        )

        android.util.Log.d("ReportManager", "Saving report to Firestore...")
        val docRef = firestore.collection("reports").add(report).await()
        val reportId = docRef.id
        android.util.Log.d("ReportManager", "Report saved to Firestore with ID: $reportId")
        
        // Update report with its ID
        val updatedReport = report.copy(id = reportId)
        docRef.update("id", reportId).await()
        android.util.Log.d("ReportManager", "Report ID updated in Firestore")
        
        // Add notification
        com.example.safetyreport.utils.NotificationManager.addNotification(
            reportId = reportId,
            type = com.example.safetyreport.data.model.NotificationType.REPORT_LOGGED,
            title = "New Report: $findingType",
            description = "Location: $siteLocation | Risk: $riskCategory"
        )
        
        // Save to Google Sheets in background (non-blocking)
        // Use structured IO scope to avoid leaks
        ioScope.launch {
            try {
                android.util.Log.d("ReportManager", "Saving to Google Sheets in background...")
                val sheetResult = GoogleSheetsManager.appendReportToSheet(updatedReport)
                if (sheetResult.isSuccess) {
                    android.util.Log.d("ReportManager", "Google Sheets save successful: ${sheetResult.getOrNull()}")
                } else {
                    android.util.Log.e("ReportManager", "Google Sheets save failed: ${sheetResult.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                android.util.Log.e("ReportManager", "Exception saving to Google Sheets", e)
            }
        }
        
        android.util.Log.d("ReportManager", "Report save complete - Google Sheets save in progress")
        updatedReport
    }
    
    private suspend fun convertUriToBase64(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri)
        val bytes = inputStream?.readBytes() ?: byteArrayOf()
        inputStream?.close()
        android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
    }

    suspend fun getReports(): Result<List<SafetyReport>> = runCatching {
        val currentUser = auth.currentUser ?: throw Exception("User not logged in")
        
        firestore.collection("reports")
            .whereEqualTo("reporterUid", currentUser.uid)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(50)
            .get()
            .await()
            .toObjects(SafetyReport::class.java)
    }

    suspend fun getAllReports(): Result<List<SafetyReport>> = runCatching {
        firestore.collection("reports")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(100)
            .get()
            .await()
            .toObjects(SafetyReport::class.java)
    }

    suspend fun updateReportStatus(reportId: String, status: String): Result<Unit> = runCatching {
        firestore.collection("reports").document(reportId)
            .update("status", status)
            .await()
    }

    fun formatDate(timeMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date(timeMillis))
    }

    fun generateReportSummary(report: SafetyReport): String {
        return """
            SAFETY REPORT
            ============================================
            Report ID: ${report.id}
            Date: ${formatDate(report.createdAt)}
            Reporter: ${report.reporterEmail}
            Status: ${report.status}
            
            FINDING DETAILS
            ============================================
            Type: ${report.findingType}
            Risk Category: ${report.riskCategory}
            
            LOCATION & DEPARTMENT
            ============================================
            Site Department: ${report.siteDepartment}
            Site Location: ${report.siteLocation}
            Agency/Contractor: ${report.agencyContractor}
            Responsible Dept: ${report.responsibleDept}
            
            OBSERVATION
            ============================================
            Description:
            ${report.findingDescription}
            
            Recommended Action:
            ${report.actionRecommended}
            
            ============================================
            Report generated from Safety Report App
        """.trimIndent()
    }

    suspend fun getReportById(reportId: String): SafetyReport? = withContext(Dispatchers.IO) {
        return@withContext try {
            val doc = firestore.collection("reports").document(reportId).get().await()
            if (doc.exists()) {
                SafetyReport(
                    id = doc.id,
                    reporterUid = doc.getString("reporterUid") ?: "",
                    reporterName = doc.getString("reporterName") ?: "",
                    reporterEmail = doc.getString("reporterEmail") ?: "",
                    findingType = doc.getString("findingType") ?: "",
                    riskCategory = doc.getString("riskCategory") ?: "",
                    siteDepartment = doc.getString("siteDepartment") ?: "",
                    siteLocation = doc.getString("siteLocation") ?: "",
                    agencyContractor = doc.getString("agencyContractor") ?: "",
                    responsibleDept = doc.getString("responsibleDept") ?: "",
                    findingDescription = doc.getString("findingDescription") ?: "",
                    actionRecommended = doc.getString("actionRecommended") ?: "",
                    photoUrl = doc.getString("photoUrl") ?: "",
                    createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                    status = doc.getString("status") ?: "Open"
                )
            } else {
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("ReportManager", "Error fetching report", e)
            null
        }
    }
}
