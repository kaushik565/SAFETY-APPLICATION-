package com.example.safetyreport

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirestoreManager {
    private val db = FirebaseFirestore.getInstance()

    suspend fun createUserProfile(
        uid: String,
        email: String,
        displayName: String = "",
        department: String = "",
        role: String = "user"
    ): Result<Unit> {
        return try {
            val data = mapOf(
                "email" to email,
                "displayName" to displayName,
                "department" to department,
                "role" to role,
                "createdAt" to System.currentTimeMillis()
            )
            db.collection("users").document(uid).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        uid: String,
        displayName: String? = null,
        department: String? = null
    ): Result<Unit> {
        return try {
            val data = mutableMapOf<String, Any>(
                "updatedAt" to System.currentTimeMillis()
            )
            displayName?.let { data["displayName"] = it }
            department?.let { data["department"] = it }
            
            db.collection("users").document(uid)
                .update(data)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(uid: String): Result<Map<String, Any>> {
        return try {
            val document = db.collection("users").document(uid).get().await()
            val data = document.data ?: emptyMap()
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Verify user identity by email and name for password reset
     * Returns the user ID if email and name match
     */
    suspend fun verifyUserIdentity(email: String, displayName: String): Result<String> {
        return try {
            val snapshot = db.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()
            
            if (snapshot.isEmpty) {
                return Result.failure(Exception("No account found with this email"))
            }
            
            val userDoc = snapshot.documents.firstOrNull()
            val userData = userDoc?.data
            
            if (userData == null) {
                return Result.failure(Exception("User data not found"))
            }
            
            val storedName = userData["displayName"] as? String ?: ""
            
            // Case-insensitive name comparison
            if (storedName.trim().equals(displayName.trim(), ignoreCase = true)) {
                Result.success(userDoc.id)
            } else {
                Result.failure(Exception("Name does not match our records"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllReports(): Result<List<Map<String, Any>>> {
        return try {
            val snapshot = db.collection("reports")
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            val reports = snapshot.documents.mapNotNull { it.data }
            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getReportsByStatus(status: String): Result<List<Map<String, Any>>> {
        return try {
            val snapshot = db.collection("reports")
                .whereEqualTo("status", status)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            val reports = snapshot.documents.mapNotNull { it.data }
            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getReportsLastNDays(days: Int): Result<List<Map<String, Any>>> {
        return try {
            val nDaysAgo = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000)
            val snapshot = db.collection("reports")
                .whereGreaterThanOrEqualTo("createdAt", nDaysAgo)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()
            val reports = snapshot.documents.mapNotNull { it.data }
            Result.success(reports)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateReportStatus(reportId: String, newStatus: String): Result<Unit> {
        return try {
            db.collection("reports").document(reportId)
                .update(mapOf("status" to newStatus, "updatedAt" to System.currentTimeMillis()))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
