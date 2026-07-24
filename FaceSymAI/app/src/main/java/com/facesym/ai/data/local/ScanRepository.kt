package com.facesym.ai.data.local

import com.facesym.ai.data.model.ScanResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScanRepository @Inject constructor(
    private val scanDao: ScanDao
) {
    fun getAllScans(): Flow<List<ScanResult>> = scanDao.getAllScans()

    fun getRecentScans(limit: Int = 10): Flow<List<ScanResult>> = scanDao.getRecentScans(limit)

    suspend fun getScanById(id: Long): ScanResult? = scanDao.getScanById(id)

    suspend fun saveScan(scan: ScanResult): Long = scanDao.insertScan(scan)

    suspend fun deleteScan(scan: ScanResult) = scanDao.deleteScan(scan)

    suspend fun clearAll() = scanDao.deleteAllScans()

    suspend fun getStats(): Triple<Int, Float, Float> {
        val count = scanDao.getScanCount()
        val avg = scanDao.getAverageScore() ?: 0f
        val best = scanDao.getBestScore() ?: 0f
        return Triple(count, avg, best)
    }
}
