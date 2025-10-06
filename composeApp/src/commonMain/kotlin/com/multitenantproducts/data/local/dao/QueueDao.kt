package com.multitenantproducts.data.local.dao

import androidx.room.*
import com.multitenantproducts.data.local.entity.QueuedOperationEntity
import com.multitenantproducts.domain.model.QueueStatus
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Queued Operations
 */
@Dao
interface QueueDao {
    
    @Query("SELECT * FROM queued_operations WHERE status = 'PENDING' ORDER BY timestamp ASC")
    fun getPendingOperationsFlow(): Flow<List<QueuedOperationEntity>>
    
    @Query("SELECT * FROM queued_operations WHERE status = 'PENDING' ORDER BY timestamp ASC")
    suspend fun getPendingOperations(): List<QueuedOperationEntity>
    
    @Query("SELECT * FROM queued_operations WHERE id = :id")
    suspend fun getOperationById(id: String): QueuedOperationEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(operation: QueuedOperationEntity)
    
    @Update
    suspend fun update(operation: QueuedOperationEntity)
    
    @Delete
    suspend fun delete(operation: QueuedOperationEntity)
    
    @Query("DELETE FROM queued_operations WHERE id = :id")
    suspend fun deleteById(id: String)
    
    @Query("UPDATE queued_operations SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: QueueStatus)
    
    @Query("UPDATE queued_operations SET status = :status, errorMessage = :error, retryCount = retryCount + 1 WHERE id = :id")
    suspend fun markAsFailed(id: String, status: QueueStatus, error: String)
    
    @Query("SELECT COUNT(*) FROM queued_operations WHERE status = 'PENDING'")
    suspend fun getPendingCount(): Int
    
    @Query("SELECT COUNT(*) FROM queued_operations WHERE status = 'PENDING'")
    fun getPendingCountFlow(): Flow<Int>
    
    @Query("DELETE FROM queued_operations WHERE status = 'COMPLETED'")
    suspend fun deleteCompleted()
    
    @Query("DELETE FROM queued_operations")
    suspend fun deleteAll()

    @Query("SELECT * FROM queued_operations WHERE status = :status ORDER BY timestamp ASC")
    suspend fun getOperationsByStatus(status: QueueStatus): List<QueuedOperationEntity>
    
    @Query("SELECT * FROM queued_operations WHERE status = 'PENDING' AND (nextRetryAt IS NULL OR nextRetryAt <= :currentTimeMs) ORDER BY timestamp ASC")
    suspend fun getReadyToRetryOperations(currentTimeMs: Long): List<QueuedOperationEntity>
    
    @Query("SELECT * FROM queued_operations WHERE status = 'FAILED' ORDER BY timestamp DESC")
    suspend fun getFailedOperations(): List<QueuedOperationEntity>
    
    @Query("SELECT * FROM queued_operations WHERE status = 'PERMANENT_ERROR' ORDER BY timestamp DESC")
    suspend fun getPermanentErrorOperations(): List<QueuedOperationEntity>
    
    @Query("SELECT * FROM queued_operations WHERE status != 'COMPLETED' ORDER BY timestamp DESC")
    fun getAllActiveOperationsFlow(): Flow<List<QueuedOperationEntity>>
    
    @Query("SELECT COUNT(*) FROM queued_operations WHERE status = :status")
    suspend fun getCountByStatus(status: QueueStatus): Int
    
    @Query("UPDATE queued_operations SET status = 'PENDING', retryCount = 0, nextRetryAt = NULL, errorMessage = NULL WHERE id = :id")
    suspend fun resetForRetry(id: String)
}
