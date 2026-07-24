package com.facesym.ai.data.local

import androidx.room.*
import com.facesym.ai.data.model.ScanResult
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {
    @Query("SELECT * FROM scan_results ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanResult>>

    @Query("SELECT * FROM scan_results ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentScans(limit: Int): Flow<List<ScanResult>>

    @Query("SELECT * FROM scan_results WHERE id = :id")
    suspend fun getScanById(id: Long): ScanResult?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(scan: ScanResult): Long

    @Delete
    suspend fun deleteScan(scan: ScanResult)

    @Query("DELETE FROM scan_results")
    suspend fun deleteAllScans()

    @Query("SELECT COUNT(*) FROM scan_results")
    suspend fun getScanCount(): Int

    @Query("SELECT AVG(asymmetryScore) FROM scan_results")
    suspend fun getAverageScore(): Float?

    @Query("SELECT MIN(asymmetryScore) FROM scan_results")
    suspend fun getBestScore(): Float?
}

@Database(
    entities = [ScanResult::class],
    version = 1,
    exportSchema = false
)
abstract class FaceSymDatabase : RoomDatabase() {
    abstract fun scanDao(): ScanDao

    companion object {
        const val DATABASE_NAME = "facesym_db"
    }
}
