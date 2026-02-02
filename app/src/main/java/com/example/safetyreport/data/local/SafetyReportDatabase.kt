package com.example.safetyreport.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Room Entity for Safety Reports
 * Used for offline caching and queue
 */
@Entity(tableName = "safety_reports")
data class SafetyReportEntity(
    @PrimaryKey
    val id: String,
    val date: String,
    val location: String,
    val incidentType: String,
    val hazardDescription: String,
    val riskCategory: String,
    val department: String,
    val reporterName: String,
    val reporterEmail: String,
    val contactNumber: String,
    val photoUrl: String = "",
    val status: String = "Open",
    val statusComment: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false,
    val lastModified: Long = System.currentTimeMillis()
)

/**
 * Entity for pending reports that need to be synced
 */
@Entity(tableName = "pending_reports")
data class PendingReportEntity(
    @PrimaryKey(autoGenerate = true)
    val localId: Long = 0,
    val date: String,
    val location: String,
    val incidentType: String,
    val hazardDescription: String,
    val riskCategory: String,
    val department: String,
    val reporterName: String,
    val reporterEmail: String,
    val contactNumber: String,
    val photoPath: String = "", // Local file path
    val timestamp: Long = System.currentTimeMillis(),
    val retryCount: Int = 0,
    val lastAttempt: Long = 0
)

/**
 * DAO for Safety Reports
 */
@Dao
interface SafetyReportDao {
    
    @Query("SELECT * FROM safety_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<SafetyReportEntity>>
    
    @Query("SELECT * FROM safety_reports WHERE reporterEmail = :email ORDER BY timestamp DESC")
    fun getReportsByEmail(email: String): Flow<List<SafetyReportEntity>>
    
    @Query("SELECT * FROM safety_reports WHERE id = :reportId")
    suspend fun getReportById(reportId: String): SafetyReportEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: SafetyReportEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReports(reports: List<SafetyReportEntity>)
    
    @Update
    suspend fun updateReport(report: SafetyReportEntity)
    
    @Delete
    suspend fun deleteReport(report: SafetyReportEntity)
    
    @Query("DELETE FROM safety_reports")
    suspend fun deleteAllReports()
    
    @Query("SELECT COUNT(*) FROM safety_reports")
    suspend fun getReportsCount(): Int
    
    @Query("SELECT * FROM safety_reports WHERE riskCategory = :riskCategory")
    fun getReportsByRisk(riskCategory: String): Flow<List<SafetyReportEntity>>
    
    @Query("SELECT * FROM safety_reports WHERE status = :status")
    fun getReportsByStatus(status: String): Flow<List<SafetyReportEntity>>
    
    @Query("SELECT * FROM safety_reports WHERE department = :department")
    fun getReportsByDepartment(department: String): Flow<List<SafetyReportEntity>>
}

/**
 * DAO for Pending Reports
 */
@Dao
interface PendingReportDao {
    
    @Query("SELECT * FROM pending_reports ORDER BY timestamp ASC")
    fun getAllPendingReports(): Flow<List<PendingReportEntity>>
    
    @Query("SELECT * FROM pending_reports WHERE localId = :id")
    suspend fun getPendingReportById(id: Long): PendingReportEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPendingReport(report: PendingReportEntity): Long
    
    @Delete
    suspend fun deletePendingReport(report: PendingReportEntity)
    
    @Query("DELETE FROM pending_reports WHERE localId = :id")
    suspend fun deletePendingReportById(id: Long)
    
    @Query("SELECT COUNT(*) FROM pending_reports")
    suspend fun getPendingCount(): Int
    
    @Update
    suspend fun updatePendingReport(report: PendingReportEntity)
    
    @Query("UPDATE pending_reports SET retryCount = retryCount + 1, lastAttempt = :timestamp WHERE localId = :id")
    suspend fun incrementRetryCount(id: Long, timestamp: Long)
}

/**
 * Room Database
 */
@Database(
    entities = [SafetyReportEntity::class, PendingReportEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SafetyReportDatabase : RoomDatabase() {
    abstract fun safetyReportDao(): SafetyReportDao
    abstract fun pendingReportDao(): PendingReportDao
    
    companion object {
        @Volatile
        private var INSTANCE: SafetyReportDatabase? = null
        
        fun getDatabase(context: android.content.Context): SafetyReportDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SafetyReportDatabase::class.java,
                    "safety_report_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
