package com.example.safetyreport

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object GoogleSheetsManager {
    // Google Apps Script Web App URL - configured for Google Sheets integration
    private const val SCRIPT_URL = "https://script.google.com/macros/s/AKfycbzSUmCpN6irQ3Vwd3DwfIPNoACa8z8p9AhDTqjicgyoIjXu9nGXbxSwCDZ-xhm_OIy3HA/exec"
    
    // Google Drive folder ID for photo storage - SAFETY folder
    // Folder: https://drive.google.com/drive/folders/1eBcDm_tXKIu2u2oRivzKewhIe7HQYzLX
    private const val DRIVE_FOLDER_ID = "1eBcDm_tXKIu2u2oRivzKewhIe7HQYzLX"
    
    // Create OkHttpClient with timeout
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    data class ClosureDetails(
        val actionsTaken: String = "",
        val remarks: String = "",
        val closureImageUri: String = "",
        val dateOfClosure: String = "",
        val personWhoClosed: String = ""
    )
    
    suspend fun uploadPhotoToDrive(photoBase64: String, fileName: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            android.util.Log.d("GoogleSheetsManager", "Starting photo upload to Drive...")
            android.util.Log.d("GoogleSheetsManager", "Folder ID: $DRIVE_FOLDER_ID")
            android.util.Log.d("GoogleSheetsManager", "File name: $fileName")
            android.util.Log.d("GoogleSheetsManager", "Base64 size: ${photoBase64.length} chars")
            
            val jsonData = JSONObject().apply {
                put("action", "uploadPhoto")
                put("fileName", fileName)
                put("fileData", photoBase64)
                put("folderId", DRIVE_FOLDER_ID)
            }
            
            android.util.Log.d("GoogleSheetsManager", "Sending request to Apps Script...")
            val body = jsonData.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(SCRIPT_URL)
                .post(body)
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            android.util.Log.d("GoogleSheetsManager", "Response code: ${response.code}")
            android.util.Log.d("GoogleSheetsManager", "Response body: $responseBody")
            
            if (response.isSuccessful) {
                val jsonResponse = JSONObject(responseBody)
                val fileUrl = jsonResponse.optString("fileUrl", "")
                android.util.Log.d("GoogleSheetsManager", "Photo uploaded successfully. URL: $fileUrl")
                fileUrl
            } else {
                android.util.Log.e("GoogleSheetsManager", "Upload failed with code ${response.code}: $responseBody")
                throw Exception("Failed to upload photo to Drive: ${response.message} - $responseBody")
            }
        }
    }
    
    suspend fun appendReportToSheet(report: SafetyReport): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            android.util.Log.d("GoogleSheetsManager", "Preparing to append report to sheet...")
            android.util.Log.d("GoogleSheetsManager", "Report ID: ${report.id}")
            android.util.Log.d("GoogleSheetsManager", "Photo URL to save: ${report.photoUrl}")
            
            val rowData = JSONArray().apply {
                put(report.id)  // Report ID (NEW - Column A)
                put(formatDate(report.createdAt))  // Date
                put(report.reporterName)  // Reported by name
                put(report.reporterEmail)  // Email id
                put(report.findingType)  // Finding type
                put(report.riskCategory)  // Category of risk
                put(report.siteDepartment)  // site Department
                put(report.siteLocation)  // site location
                put(report.agencyContractor)  // agency/contractor
                put(report.responsibleDept)  // Responsible Department
                put(report.findingDescription)  // Finding Description
                put(report.actionRecommended)  // Action Recommended
                put(report.photoUrl)  // Images URL
                put(report.status)  // Status
            }
            
            val jsonData = JSONObject().apply {
                put("action", "append")
                put("sheetName", "DATA")  // Specify the DATA sheet
                put("data", JSONArray().apply {
                    put(rowData)
                })
            }
            
            android.util.Log.d("GoogleSheetsManager", "Sending data to Google Sheets...")
            val body = jsonData.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(SCRIPT_URL)
                .post(body)
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            android.util.Log.d("GoogleSheetsManager", "Sheet response code: ${response.code}")
            android.util.Log.d("GoogleSheetsManager", "Sheet response body: $responseBody")
            
            if (response.isSuccessful) {
                android.util.Log.d("GoogleSheetsManager", "Data saved to Google Sheets successfully")
                "Data saved to Google Sheets"
            } else {
                android.util.Log.e("GoogleSheetsManager", "Sheet save failed: ${response.code} - $responseBody")
                throw Exception("Failed to save to Google Sheets: ${response.message} - $responseBody")
            }
        }
    }
    
    suspend fun fetchReportsFromSheet(): Result<List<SafetyReport>> = withContext(Dispatchers.IO) {
        runCatching {
            android.util.Log.d("GoogleSheetsManager", "Fetching reports from Google Sheets...")
            
            val jsonData = JSONObject().apply {
                put("action", "fetch")
                put("sheetName", "DATA")
            }
            
            val body = jsonData.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(SCRIPT_URL)
                .post(body)
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            android.util.Log.d("GoogleSheetsManager", "Fetch response code: ${response.code}")
            android.util.Log.d("GoogleSheetsManager", "Fetch response body: $responseBody")
            
            if (response.isSuccessful) {
                val jsonResponse = JSONObject(responseBody)
                val dataArray = jsonResponse.optJSONArray("data") ?: JSONArray()
                
                val reports = mutableListOf<SafetyReport>()
                for (i in 0 until dataArray.length()) {
                    val row = dataArray.getJSONArray(i)

                    // Skip header row or completely empty rows
                    val reportIdCell = row.optString(0, "").trim()
                    // Skip header and any row with empty Report ID
                    if (reportIdCell.equals("Report ID", ignoreCase = true)) continue
                    if (reportIdCell.isEmpty()) continue

                    val dateCell = row.optString(1, "").trim()
                    if (dateCell.isEmpty() || dateCell.equals("Date", ignoreCase = true)) continue

                    val report = SafetyReport(
                        id = reportIdCell,  // Column A: Report ID
                        reporterUid = "",
                        reporterName = row.optString(2, ""),  // Column C: Reported by name
                        reporterEmail = row.optString(3, ""),  // Column D: Email id
                        findingType = row.optString(4, ""),  // Column E: Finding type
                        riskCategory = row.optString(5, ""),  // Column F: Category of risk
                        siteDepartment = row.optString(6, ""),  // Column G: site Department
                        siteLocation = row.optString(7, ""),  // Column H: site location
                        agencyContractor = row.optString(8, ""),  // Column I: agency/contractor
                        responsibleDept = row.optString(9, ""),  // Column J: Responsible Department
                        findingDescription = row.optString(10, ""),  // Column K: Finding Description
                        actionRecommended = row.optString(11, ""),  // Column L: Action Recommended
                        photoUrl = row.optString(12, ""),  // Column M: Images URL
                        status = row.optString(13, "Open"),  // Column N: Status (default Open)
                        createdAt = parseDate(dateCell)
                    )
                    reports.add(report)
                }
                
                android.util.Log.d("GoogleSheetsManager", "Fetched ${reports.size} reports from sheet")
                reports
            } else {
                android.util.Log.e("GoogleSheetsManager", "Fetch failed: ${response.code} - $responseBody")
                throw Exception("Failed to fetch from Google Sheets: ${response.message}")
            }
        }
    }

    suspend fun getClosureDetails(reportId: String): Result<ClosureDetails?> = withContext(Dispatchers.IO) {
        runCatching {
            android.util.Log.d("GoogleSheetsManager", "Fetching closure details for reportId=$reportId")

            val jsonData = JSONObject().apply {
                put("action", "fetch")
                put("sheetName", "DATA")
            }

            val body = jsonData.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(SCRIPT_URL)
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            android.util.Log.d("GoogleSheetsManager", "Closure fetch code: ${response.code}")
            android.util.Log.d("GoogleSheetsManager", "Closure fetch body: $responseBody")

            if (!response.isSuccessful) {
                throw Exception("Failed to fetch closure details: ${response.message}")
            }

            val jsonResponse = JSONObject(responseBody)
            val dataArray = jsonResponse.optJSONArray("data") ?: JSONArray()

            for (i in 0 until dataArray.length()) {
                val row = dataArray.getJSONArray(i)
                val idCell = row.optString(0, "").trim()
                if (idCell.isEmpty() || idCell.equals("Report ID", ignoreCase = true)) continue
                if (idCell == reportId) {
                    // Columns mapping: A=0 ... N=13 (Status), O=14 (actions), P=15 (remarks),
                    // Q=16 (closurePhotoUrl), R=17 (dateOfClosure), S=18 (personWhoClosed)
                    val status = row.optString(13, "")
                    if (!status.equals("Closed", ignoreCase = true)) {
                        return@runCatching null
                    }
                    return@runCatching ClosureDetails(
                        actionsTaken = row.optString(14, ""),
                        remarks = row.optString(15, ""),
                        closureImageUri = row.optString(16, ""),
                        dateOfClosure = row.optString(17, ""),
                        personWhoClosed = row.optString(18, "")
                    )
                }
            }
            null
        }
    }
    
    private fun parseDate(dateString: String): Long {
        return try {
            // Try parsing with time first (for backward compatibility)
            val sdf1 = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
            var parsedDate = sdf1.parse(dateString)
            
            // If that fails, try without time (the standard format from Google Sheets)
            if (parsedDate == null) {
                val sdf2 = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                parsedDate = sdf2.parse(dateString)
            }
            
            parsedDate?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            android.util.Log.d("GoogleSheetsManager", "Failed to parse date: $dateString, error: ${e.message}")
            // Try alternative format as last resort
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                sdf.parse(dateString)?.time ?: System.currentTimeMillis()
            } catch (e2: Exception) {
                android.util.Log.e("GoogleSheetsManager", "Could not parse date in any format: $dateString")
                System.currentTimeMillis()
            }
        }
    }
    
    private fun formatDate(timeMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        return sdf.format(Date(timeMillis))
    }

    suspend fun updateReportStatus(reportId: String, newStatus: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            android.util.Log.d("GoogleSheetsManager", "Updating report status: $reportId to $newStatus")
            
            val jsonData = JSONObject().apply {
                put("action", "updateStatus")
                put("reportId", reportId)
                put("status", newStatus)
                put("sheetName", "DATA")
            }
            
            val body = jsonData.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(SCRIPT_URL)
                .post(body)
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            android.util.Log.d("GoogleSheetsManager", "Update response code: ${response.code}")
            android.util.Log.d("GoogleSheetsManager", "Update response body: $responseBody")
            
            if (response.isSuccessful) {
                val jsonResponse = JSONObject(responseBody)
                val message = jsonResponse.optString("message", "Status updated successfully")
                android.util.Log.d("GoogleSheetsManager", "Report status updated: $message")
                message
            } else {
                android.util.Log.e("GoogleSheetsManager", "Update failed: ${response.code} - $responseBody")
                throw Exception("Failed to update report status: ${response.message}")
            }
        }
    }
    
    suspend fun closeReportWithDetails(reportId: String, closureData: Map<String, String>): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            android.util.Log.d("GoogleSheetsManager", "Closing report with details: $reportId")
            
            val jsonData = JSONObject().apply {
                put("action", "closeReportWithDetails")
                put("reportId", reportId)
                put("actionsTaken", closureData["actionsTaken"] ?: "")
                put("remarks", closureData["remarks"] ?: "")
                put("closureImageUri", closureData["closureImageUri"] ?: "")
                put("dateOfClosure", closureData["dateOfClosure"] ?: "")
                put("personWhoClosed", closureData["personWhoClosed"] ?: "")
                put("sheetName", "DATA")
            }
            android.util.Log.d("GoogleSheetsManager", "Sent personWhoClosed: ${closureData["personWhoClosed"]}")
            
            val body = jsonData.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(SCRIPT_URL)
                .post(body)
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string() ?: ""
            android.util.Log.d("GoogleSheetsManager", "Close response code: ${response.code}")
            android.util.Log.d("GoogleSheetsManager", "Close response body: $responseBody")
            
            if (response.isSuccessful) {
                val jsonResponse = JSONObject(responseBody)
                val status = jsonResponse.optString("status", "")
                val message = jsonResponse.optString("message", "Report closed successfully")
                
                if (status == "error") {
                    android.util.Log.e("GoogleSheetsManager", "Apps Script error: $message")
                    throw Exception("Apps Script error: $message")
                }
                
                android.util.Log.d("GoogleSheetsManager", "Report closed: $message")
                message
            } else {
                android.util.Log.e("GoogleSheetsManager", "Close failed: ${response.code} - $responseBody")
                throw Exception("Failed to close report: ${response.message}")
            }
        }
    }
}

/**
 * SETUP INSTRUCTIONS:
 * 
 * 1. Open your Google Sheet: https://docs.google.com/spreadsheets/d/1EZuplfiWafP_iN0db2jeXiuWB1XBUubnBFg-PitOQhk/edit
 * 
 * 2. Make sure you have a sheet tab called "DATA"
 * 
 * 3. Go to Extensions → Apps Script
 * 
 * 4. Replace the default code with this:
 * 
 * ```javascript
 * function doPost(e) {
 *   try {
 *     var data = JSON.parse(e.postData.contents);
 *     
 *     // Handle photo upload to Drive
 *     if (data.action === 'uploadPhoto') {
 *       var folderId = data.folderId || 'YOUR_SAFETY_FOLDER_ID_HERE';
 *       var folder = DriveApp.getFolderById(folderId);
 *       var fileName = data.fileName || 'photo_' + new Date().getTime() + '.jpg';
 *       var fileData = data.fileData;
 *       
 *       // Decode base64 and create file
 *       var blob = Utilities.newBlob(Utilities.base64Decode(fileData), 'image/jpeg', fileName);
 *       var file = folder.createFile(blob);
 *       
 *       // Make file publicly accessible
 *       file.setSharing(DriveApp.Access.ANYONE_WITH_LINK, DriveApp.Permission.VIEW);
 *       
 *       return ContentService.createTextOutput(JSON.stringify({
 *         status: 'success',
 *         fileUrl: file.getUrl(),
 *         fileId: file.getId()
 *       })).setMimeType(ContentService.MimeType.JSON);
 *     }
 *     
 *     // Handle sheet append
 *     if (data.action === 'append') {
 *       var ss = SpreadsheetApp.getActiveSpreadsheet();
 *       var sheetName = data.sheetName || "DATA";
 *       var sheet = ss.getSheetByName(sheetName);
 *       
 *       if (!sheet) {
 *         sheet = ss.insertSheet(sheetName);
 *       }
 *       
 *       // Check if headers exist, if not create them
 *       if (sheet.getLastRow() === 0) {
 *         sheet.appendRow([
 *           'Date',
 *           'Reported by name',
 *           'Email id',
 *           'Finding type',
 *           'Category of risk',
 *           'site Department',
 *           'site location',
 *           'agency/contractor',
 *           'Responsible Department',
 *           'Finding Description',
 *           'Action Recommended',
 *           'Images URL',
 *           'Status'
 *         ]);
 *       }
 *       
 *       // Append the data rows
 *       data.data.forEach(function(row) {
 *         sheet.appendRow(row);
 *       });
 *       
 *       return ContentService.createTextOutput(JSON.stringify({
 *         status: 'success',
 *         message: 'Data appended successfully'
 *       })).setMimeType(ContentService.MimeType.JSON);
 *     }
 *     
 *     return ContentService.createTextOutput(JSON.stringify({
 *       status: 'error',
 *       message: 'Invalid action'
 *     })).setMimeType(ContentService.MimeType.JSON);
 *     
 *   } catch (error) {
 *     return ContentService.createTextOutput(JSON.stringify({
 *       status: 'error',
 *       message: error.toString()
 *     })).setMimeType(ContentService.MimeType.JSON);
 *   }
 * }
 * 
 * function doGet(e) {
 *   return ContentService.createTextOutput("Apps Script is running!");
 * }
 * ```
 * 
 * 5. Click "Deploy" → "New deployment"
 * 
 * 6. Select type: "Web app"
 * 
 * 7. Configuration:
 *    - Execute as: Me (your email)
 *    - Who has access: Anyone
 * 
 * 8. Click "Deploy"
 * 
 * 9. Copy the Web App URL (it looks like: https://script.google.com/macros/s/ABC.../exec)
 * 
 * 10. Replace SCRIPT_URL constant above with your Web App URL
 * 
 * 11. Rebuild the app
 * 
 * IMPORTANT: The user email is automatically captured from Firebase Authentication
 * The date is automatically set to the current date/time when the report is submitted
 */
