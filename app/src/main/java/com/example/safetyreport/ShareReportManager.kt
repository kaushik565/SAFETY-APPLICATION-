package com.example.safetyreport

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.net.URL

object ShareReportManager {
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    /**
     * Upload proof image to Firebase Storage
     */
    suspend fun uploadProofImageToFirebase(
        bitmap: Bitmap,
        reportId: String
    ): Result<String> = runCatching {
        val currentUser = auth.currentUser ?: throw Exception("User not logged in")
        val fileName = "reports/${currentUser.uid}/$reportId-proof-${System.currentTimeMillis()}.jpg"
        val storageRef = storage.reference.child(fileName)
        
        val baos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        val imageBytes = baos.toByteArray()
        
        storageRef.putBytes(imageBytes).await()
        val downloadUrl = storageRef.downloadUrl.await()
        downloadUrl.toString()
    }
    
    /**
     * Wrap text to fit within a maximum width with a maximum number of lines
     */
    private fun wrapText(text: String, paint: Paint, maxWidth: Float, maxLines: Int = 5): List<String> {
        val lines = mutableListOf<String>()
        val words = text.split(" ")
        var currentLine = ""
        var lineCount = 0
        
        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val textWidth = paint.measureText(testLine)
            
            if (textWidth > maxWidth && currentLine.isNotEmpty()) {
                lines.add(currentLine)
                currentLine = word
                lineCount++
                
                if (lineCount >= maxLines - 1) {
                    // For the last line, truncate with ellipsis if needed
                    if (words.indexOf(word) < words.size - 1) {
                        currentLine = (currentLine + " " + words.drop(words.indexOf(word) + 1).joinToString(" ")).take(100) + "..."
                    }
                    lines.add(currentLine)
                    break
                }
            } else {
                currentLine = testLine
            }
        }
        
        if (currentLine.isNotEmpty() && lineCount < maxLines) {
            lines.add(currentLine)
        }
        
        return lines
    }
    
    /**
     * Generate a simple image with only the proof photo and description text
     */
    suspend fun generateSimpleReportImage(
        context: Context,
        report: SafetyReport? = null,
        proofImageBitmap: Bitmap? = null
    ): Bitmap = withContext(Dispatchers.Default) {
        return@withContext try {
            val width = 1080
            val hasProof = proofImageBitmap != null
            
            // If no proof image, create a simple text image with description
            if (!hasProof) {
                val bitmap = Bitmap.createBitmap(1080, 400, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                
                // White background
                canvas.drawColor(0xFFFFFFFF.toInt())
                
                // Draw description text
                val description = report?.findingDescription?.ifEmpty { "Safety Observation" } ?: "Safety Observation"
                val textPaint = Paint().apply {
                    color = 0xFF212121.toInt()
                    textSize = 40f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                }
                val lines = wrapText(description, textPaint, 1000f, maxLines = 3)
                var textY = 80f
                for (line in lines) {
                    canvas.drawText(line, 540f, textY, textPaint)
                    textY += 50f
                }
                
                return@withContext bitmap
            }
            
            // Image height at top
            val imageHeight = 900
            val footerHeight = 200
            val height = imageHeight + footerHeight
            
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            
            // White background
            canvas.drawColor(0xFFFFFFFF.toInt())
            
            // Draw image at top
            if (proofImageBitmap != null) {
                // Black background for image section
                val imageBgPaint = Paint().apply {
                    color = 0xFF000000.toInt()
                }
                canvas.drawRect(0f, 0f, width.toFloat(), imageHeight.toFloat(), imageBgPaint)
                
                // Fit image within the fixed section maintaining aspect ratio
                val imgWidth = proofImageBitmap.width.toFloat()
                val imgHeight = proofImageBitmap.height.toFloat()
                val imgRatio = imgWidth / imgHeight
                val sectionRatio = width.toFloat() / imageHeight
                
                val scaledWidth: Float
                val scaledHeight: Float
                val left: Float
                val top: Float
                
                if (imgRatio > sectionRatio) {
                    // Image is wider - fit to width
                    scaledWidth = width.toFloat()
                    scaledHeight = width / imgRatio
                    left = 0f
                    top = (imageHeight - scaledHeight) / 2
                } else {
                    // Image is taller - fit to height
                    scaledHeight = imageHeight.toFloat()
                    scaledWidth = imageHeight * imgRatio
                    left = (width - scaledWidth) / 2
                    top = 0f
                }
                
                canvas.drawBitmap(
                    Bitmap.createScaledBitmap(proofImageBitmap, scaledWidth.toInt(), scaledHeight.toInt(), true),
                    left,
                    top,
                    null
                )
            }
            
            // Footer with description text
            val footerPaint = Paint().apply {
                color = 0xFFFFFFFF.toInt()
                isAntiAlias = true
            }
            canvas.drawRect(0f, imageHeight.toFloat(), width.toFloat(), height.toFloat(), footerPaint)
            
            // Draw description text in footer
            val description = report?.findingDescription?.ifEmpty { "Safety Observation" } ?: "Safety Observation"
            val descriptionPaint = Paint().apply {
                color = 0xFF212121.toInt()
                textSize = 32f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
            
            // Wrap text if needed
            val lines = wrapText(description, descriptionPaint, width - 40f, maxLines = 3)
            var textY = imageHeight + 40f
            for (line in lines) {
                canvas.drawText(line, width / 2f, textY, descriptionPaint)
                textY += 40f
            }
            
            bitmap
        } catch (e: Exception) {
            android.util.Log.e("ShareReportManager", "Error generating simple bitmap", e)
            // Return a blank bitmap if generation fails
            Bitmap.createBitmap(1080, 1100, Bitmap.Config.ARGB_8888)
        }
    }
    
    /**
     * Generate a simple formatted bitmap image of the report with text
     */
    suspend fun generateReportImage(
        context: Context,
        report: SafetyReport,
        proofImageBitmap: Bitmap? = null
    ): Bitmap = withContext(Dispatchers.Default) {
        return@withContext try {
            val width = 1080
            val hasProof = proofImageBitmap != null
            
            // Fixed image section height at top (increased for better visibility)
            val imageHeight = if (hasProof) 900 else 0
            val contentHeight = 1100
            val height = imageHeight + contentHeight
            
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            
            // White background
            canvas.drawColor(0xFFFFFFFF.toInt())
            
            var yPos = 0f
            
            // Draw image at top if available
            if (hasProof && proofImageBitmap != null) {
                // Black background for image section
                val imageBgPaint = Paint().apply {
                    color = 0xFF000000.toInt()
                }
                canvas.drawRect(0f, 0f, width.toFloat(), imageHeight.toFloat(), imageBgPaint)
                
                // Fit image within the fixed section maintaining aspect ratio
                val imgWidth = proofImageBitmap.width.toFloat()
                val imgHeight = proofImageBitmap.height.toFloat()
                val imgRatio = imgWidth / imgHeight
                val sectionRatio = width.toFloat() / imageHeight
                
                val scaledWidth: Float
                val scaledHeight: Float
                val left: Float
                val top: Float
                
                if (imgRatio > sectionRatio) {
                    // Image is wider - fit to width
                    scaledWidth = width.toFloat()
                    scaledHeight = width / imgRatio
                    left = 0f
                    top = (imageHeight - scaledHeight) / 2
                } else {
                    // Image is taller - fit to height
                    scaledHeight = imageHeight.toFloat()
                    scaledWidth = imageHeight * imgRatio
                    left = (width - scaledWidth) / 2
                    top = 0f
                }
                
                canvas.drawBitmap(
                    Bitmap.createScaledBitmap(proofImageBitmap, scaledWidth.toInt(), scaledHeight.toInt(), true),
                    left,
                    top,
                    null
                )
                
                yPos = imageHeight.toFloat()
            }
            
            // Header section
            val headerPaint = Paint().apply {
                color = 0xFF1976D2.toInt()
                isAntiAlias = true
            }
            canvas.drawRect(0f, yPos, width.toFloat(), yPos + 120f, headerPaint)
            
            val headerTextPaint = Paint().apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 48f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            canvas.drawText("SAFETY OBSERVATION REPORT", 30f, yPos + 80f, headerTextPaint)
            
            yPos += 170f
            
            // Content text
            val labelPaint = Paint().apply {
                color = 0xFF212121.toInt()
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            
            val valuePaint = Paint().apply {
                color = 0xFF424242.toInt()
                textSize = 24f
                typeface = Typeface.DEFAULT
                isAntiAlias = true
            }
            
            val dividerPaint = Paint().apply {
                color = 0xFFDDDDDD.toInt()
                strokeWidth = 2f
            }
            
            val leftMargin = 40f
            val columnWidth = (width - (leftMargin * 3)) / 2
            var leftColumnY = yPos
            var rightColumnY = yPos
            
            // Draw report details in two columns
            fun drawFieldInColumn(label: String, value: String, isLeftColumn: Boolean) {
                val xPos = if (isLeftColumn) leftMargin else (leftMargin * 2 + columnWidth)
                val currentY = if (isLeftColumn) leftColumnY else rightColumnY
                
                canvas.drawText("$label:", xPos, currentY, labelPaint)
                var fieldY = currentY + 40f
                
                // Wrap value text if needed
                val lines = wrapText(value, valuePaint, columnWidth, maxLines = 2)
                for (line in lines) {
                    canvas.drawText(line, xPos + 10f, fieldY, valuePaint)
                    fieldY += 32f
                }
                fieldY += 12f
                
                if (isLeftColumn) {
                    leftColumnY = fieldY
                } else {
                    rightColumnY = fieldY
                }
            }
            
            // Report fields - distributed across two columns
            drawFieldInColumn("Report ID", report.id.take(10), true)
            drawFieldInColumn("Date", SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(report.createdAt)), false)
            drawFieldInColumn("Finding Type", report.findingType, true)
            drawFieldInColumn("Severity", report.riskCategory, false)
            drawFieldInColumn("Responsible Dept", report.responsibleDept, true)
            drawFieldInColumn("Status", report.status, false)
            
            // Description spans full width
            yPos = Math.max(leftColumnY, rightColumnY) + 20f
            canvas.drawText("Description:", leftMargin, yPos, labelPaint)
            yPos += 40f
            val descLines = wrapText(report.findingDescription, valuePaint, width - (leftMargin * 2), maxLines = 3)
            for (line in descLines) {
                canvas.drawText(line, leftMargin + 10f, yPos, valuePaint)
                yPos += 32f
            }
            yPos += 12f
            
            // Action Recommended spans full width
            canvas.drawText("Action Recommended:", leftMargin, yPos, labelPaint)
            yPos += 40f
            val actionLines = wrapText(report.actionRecommended, valuePaint, width - (leftMargin * 2), maxLines = 3)
            for (line in actionLines) {
                canvas.drawText(line, leftMargin + 10f, yPos, valuePaint)
                yPos += 32f
            }
            
            // Draw footer line
            val footerY = height - 80f
            canvas.drawLine(leftMargin, footerY, width - leftMargin, footerY, dividerPaint)
            
            // Draw footer text
            val footerPaint = Paint().apply {
                color = 0xFF999999.toInt()
                textSize = 20f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("© Designed and Developed by NKora - 2026", width / 2f, footerY + 45f, footerPaint)
            
            bitmap
        } catch (e: Exception) {
            android.util.Log.e("ShareReportManager", "Error generating bitmap", e)
            // Return a blank bitmap if generation fails
            Bitmap.createBitmap(1080, 1400, Bitmap.Config.ARGB_8888)
        }
    }

    suspend fun loadProofImage(context: Context, report: SafetyReport, localPhotoUri: Uri?): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                android.util.Log.d("ShareReportManager", "loadProofImage called for report: ${report.id}")
                
                // 1) Prefer local photo URI when provided
                localPhotoUri?.let { uri ->
                    android.util.Log.d("ShareReportManager", "Loading from local URI: $uri")
                    @Suppress("DEPRECATION")
                    return@runCatching MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }

                // 2) Fallback to remote photo URL (http/https) or content/file URI
                val photoUrl = report.photoUrl
                android.util.Log.d("ShareReportManager", "Photo URL from report: $photoUrl")
                if (photoUrl.isNullOrBlank()) {
                    android.util.Log.d("ShareReportManager", "Photo URL is empty/blank")
                    return@runCatching null
                }

                if (photoUrl.startsWith("http", ignoreCase = true)) {
                    // Convert Google Drive share URL to direct download URL
                    var finalUrl = photoUrl
                    if (photoUrl.contains("drive.google.com", ignoreCase = true)) {
                        android.util.Log.d("ShareReportManager", "Detected Google Drive URL, converting to direct download")
                        // Extract file ID from various Google Drive URL formats
                        val fileIdMatch = "(?:/d/|id=)([a-zA-Z0-9-_]+)".toRegex().find(photoUrl)
                        if (fileIdMatch != null) {
                            val fileId = fileIdMatch.groupValues[1]
                            finalUrl = "https://drive.google.com/uc?export=download&id=$fileId"
                            android.util.Log.d("ShareReportManager", "Converted Drive URL with ID: $fileId")
                        }
                    }
                    
                    android.util.Log.d("ShareReportManager", "Downloading proof image from URL: $finalUrl")
                    val connection = java.net.URL(finalUrl).openConnection()
                    connection.connectTimeout = 15000  // 15 seconds
                    connection.readTimeout = 15000
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0")
                    connection.connect()
                    android.util.Log.d("ShareReportManager", "Connected, response code: ${(connection as? java.net.HttpURLConnection)?.responseCode}")
                    connection.getInputStream().use { stream ->
                        val bitmap = android.graphics.BitmapFactory.decodeStream(stream)
                        if (bitmap == null) {
                            android.util.Log.e("ShareReportManager", "BitmapFactory returned null for URL: $finalUrl (original: $photoUrl)")
                        } else {
                            android.util.Log.d("ShareReportManager", "Successfully decoded bitmap: ${bitmap.width}x${bitmap.height}")
                        }
                        return@runCatching bitmap
                    }
                } else {
                    android.util.Log.d("ShareReportManager", "Loading from content/file URI: $photoUrl")
                    val uri = Uri.parse(photoUrl)
                    @Suppress("DEPRECATION")
                    return@runCatching MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            }.onFailure {
                android.util.Log.e("ShareReportManager", "Failed to load proof image: ${it.message}", it)
            }.getOrNull()
        }
    
    /**
     * Save bitmap to file and get URI
     */
    suspend fun saveBitmapToFile(context: Context, bitmap: Bitmap, fileName: String): Uri? = 
        withContext(Dispatchers.IO) {
            try {
                val storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)?.apply {
                    if (!exists()) {
                        mkdirs()
                    }
                } ?: return@withContext null
                val imageFile = File(storageDir, fileName)
                
                FileOutputStream(imageFile).use { fos ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
                }
                
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", imageFile)
                uri
            } catch (e: Exception) {
                android.util.Log.e("ShareReportManager", "Error saving bitmap", e)
                null
            }
        }
    
    /**
     * Share report image via WhatsApp with complete details
     */
    fun shareViaWhatsApp(context: Context, imageUri: Uri, reportId: String, report: SafetyReport? = null) {
        try {
            android.util.Log.d("ShareReportManager", "Sharing via WhatsApp: $imageUri")
            
            // Build detailed report text
            val detailedText = buildDetailedReportText(report, reportId)
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra(Intent.EXTRA_TEXT, detailedText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                `package` = "com.whatsapp"
            }
            
            try {
                context.startActivity(intent)
            } catch (e: Exception) {
                android.util.Log.e("ShareReportManager", "WhatsApp not installed, showing chooser", e)
                // Fallback to generic share without package restriction
                val genericIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, imageUri)
                    putExtra(Intent.EXTRA_TEXT, detailedText)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooserIntent = Intent.createChooser(genericIntent, "Share Safety Report")
                context.startActivity(chooserIntent)
            }
        } catch (e: Exception) {
            android.util.Log.e("ShareReportManager", "Error sharing via WhatsApp", e)
        }
    }
    
    /**
     * Build detailed report text with all information
     */
    private fun buildDetailedReportText(report: SafetyReport?, reportId: String): String {
        return buildString {
            if (report != null) {
                appendLine("*SAFETY OBSERVATION REPORT*")
                appendLine()
                
                appendLine("*LOCATION & DEPARTMENT*")
                appendLine("Location: ${report.siteLocation.ifEmpty { "N/A" }}")
                appendLine("Department: ${report.siteDepartment.ifEmpty { "N/A" }}")
                appendLine("Responsible: ${report.responsibleDept.ifEmpty { "N/A" }}")
                appendLine("Agency: ${report.agencyContractor.ifEmpty { "N/A" }}")
                appendLine()
                
                appendLine("*REPORTER DETAILS*")
                appendLine("Reporter: ${report.reporterName.ifEmpty { "N/A" }}")
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                appendLine("Date: ${dateFormat.format(Date(report.createdAt))}")
                appendLine()
                
                appendLine("*FINDING INFORMATION*")
                appendLine("Type: ${report.findingType.ifEmpty { "N/A" }}")
                appendLine("Severity: ${report.riskCategory.ifEmpty { "N/A" }}")
                appendLine()
                
                appendLine("*DESCRIPTION*")
                appendLine(report.findingDescription.ifEmpty { "N/A" })
                appendLine()
                
                appendLine("*RECOMMENDATIONS*")
                appendLine(report.actionRecommended.ifEmpty { "N/A" })
                appendLine()
                
                appendLine("*STATUS*")
                appendLine(report.status.ifEmpty { "Open" })
            }
        }
    }
    
    /**
     * Share report image via Email
     */
    fun shareViaEmail(context: Context, imageUri: Uri, reportId: String, reportDetails: String) {
        try {
            android.util.Log.d("ShareReportManager", "Sharing via Email: $imageUri")
            
            val emailText = "Safety Report #$reportId\n\n$reportDetails\n\nPlease see the attached image for visual evidence.\n\n---\nSent from Safety Report App"
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra(Intent.EXTRA_SUBJECT, "Safety Report #$reportId")
                putExtra(Intent.EXTRA_TEXT, emailText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, "Send Email"))
        } catch (e: Exception) {
            android.util.Log.e("ShareReportManager", "Error sharing via Email", e)
        }
    }
    
    /**
     * Share report image via SMS
     */
    fun shareViaSMS(context: Context, imageUri: Uri, reportId: String) {
        try {
            android.util.Log.d("ShareReportManager", "Sharing via SMS: $imageUri")
            
            val smsText = "Safety Report #$reportId has been submitted. Check attachment for details."
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra("sms_body", smsText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, "Share via SMS"))
        } catch (e: Exception) {
            android.util.Log.e("ShareReportManager", "Error sharing via SMS", e)
        }
    }
    
    /**
     * Generic share to any app
     */
    fun shareGeneric(context: Context, imageUri: Uri, reportId: String) {
        try {
            android.util.Log.d("ShareReportManager", "Sharing generically: $imageUri")
            
            val shareText = "Safety Report #$reportId - Check the attached image for details."
            
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, imageUri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            
            context.startActivity(Intent.createChooser(intent, "Share Report"))
        } catch (e: Exception) {
            android.util.Log.e("ShareReportManager", "Error in generic share", e)
        }
    }
}
