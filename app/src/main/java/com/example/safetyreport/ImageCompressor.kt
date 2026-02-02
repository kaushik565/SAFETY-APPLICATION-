package com.example.safetyreport

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object ImageCompressor {
    
    /**
     * Compress image to reduce file size
     * Target: Under 1MB for fast upload
     */
    suspend fun compressImage(
        context: Context,
        uri: Uri,
        maxWidth: Int = 1920,
        maxHeight: Int = 1080,
        quality: Int = 80
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw Exception("Unable to open image")
            
            // Decode image
            var bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            
            // Fix orientation
            bitmap = fixOrientation(context, uri, bitmap)
            
            // Resize if needed
            bitmap = resizeBitmap(bitmap, maxWidth, maxHeight)
            
            // Compress to JPEG
            val outputFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(outputFile)
            
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            outputStream.flush()
            outputStream.close()
            bitmap.recycle()
            
            android.util.Log.d("ImageCompressor", "Original size: ${File(uri.path ?: "").length()} bytes")
            android.util.Log.d("ImageCompressor", "Compressed size: ${outputFile.length()} bytes")
            android.util.Log.d("ImageCompressor", "Compression ratio: ${(1 - outputFile.length().toFloat() / (File(uri.path ?: "").length() + 1)) * 100}%")
            
            outputFile
        }
    }
    
    /**
     * Convert to Base64 with size check
     */
    suspend fun compressToBase64(
        context: Context,
        uri: Uri,
        maxSizeBytes: Int = 5 * 1024 * 1024 // 5MB max
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            var quality = 80
            var compressedFile: File
            var base64: String
            
            do {
                compressedFile = compressImage(context, uri, quality = quality).getOrThrow()
                val bytes = compressedFile.readBytes()
                base64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                
                if (base64.length > maxSizeBytes && quality > 20) {
                    quality -= 10
                    android.util.Log.d("ImageCompressor", "Size too large, reducing quality to $quality")
                } else {
                    break
                }
            } while (quality > 20)
            
            compressedFile.delete() // Clean up temp file
            
            android.util.Log.d("ImageCompressor", "Final base64 size: ${base64.length} chars")
            base64
        }
    }
    
    private fun resizeBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxWidth && height <= maxHeight) {
            return bitmap
        }
        
        val ratio = minOf(
            maxWidth.toFloat() / width,
            maxHeight.toFloat() / height
        )
        
        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
    
    private fun fixOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return bitmap
            val exif = ExifInterface(inputStream)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            inputStream.close()
            
            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            }
            
            if (!matrix.isIdentity) {
                return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
        } catch (e: Exception) {
            android.util.Log.e("ImageCompressor", "Error fixing orientation", e)
        }
        
        return bitmap
    }
}
