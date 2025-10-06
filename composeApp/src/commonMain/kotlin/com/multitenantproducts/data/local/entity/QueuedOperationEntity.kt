package com.multitenantproducts.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.multitenantproducts.domain.model.OperationType
import com.multitenantproducts.domain.model.QueueStatus

/**
 * Room entity for Queued Operations
 * Stores operations that need to be synced with the server
 */
@Entity(tableName = "queued_operations")
data class QueuedOperationEntity(
    @PrimaryKey
    val id: String,
    val type: OperationType,
    val productId: Int? = null,
    val localProductId: String? = null,
    val title: String? = null,
    val description: String? = null,
    val timestamp: Long,
    val retryCount: Int = 0,
    val maxRetries: Int = 5,
    val status: QueueStatus = QueueStatus.PENDING,
    val errorMessage: String? = null,
    val errorType: String? = null,
    val nextRetryAt: Long? = null,
    val originalData: String? = null  // JSON backup for rollback
)
