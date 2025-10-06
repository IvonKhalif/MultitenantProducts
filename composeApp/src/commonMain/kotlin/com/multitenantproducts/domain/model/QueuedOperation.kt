package com.multitenantproducts.domain.model

import kotlinx.serialization.Serializable

/**
 * Represents an operation queued for sync when offline
 */
@Serializable
data class QueuedOperation(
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
    val originalData: String? = null
)

@Serializable
enum class OperationType {
    CREATE,
    UPDATE,
    DELETE
}

@Serializable
enum class QueueStatus {
    PENDING,           // Waiting to be processed
    PROCESSING,        // Currently being synced
    COMPLETED,         // Successfully synced
    FAILED,            // Failed after max retries (temporary error)
    PERMANENT_ERROR,   // Failed with permanent error (needs user decision)
    RATE_LIMITED       // Rate limited by server (waiting)
}
