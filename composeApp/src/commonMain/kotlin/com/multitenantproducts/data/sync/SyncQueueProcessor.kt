package com.multitenantproducts.data.sync

import com.multitenantproducts.data.local.dao.ProductDao
import com.multitenantproducts.data.local.dao.QueueDao
import com.multitenantproducts.data.local.entity.QueuedOperationEntity
import com.multitenantproducts.data.network.NetworkMonitor
import com.multitenantproducts.data.remote.ApiService
import com.multitenantproducts.data.remote.dto.CreateProductRequest
import com.multitenantproducts.data.remote.dto.UpdateProductRequest
import com.multitenantproducts.domain.model.*
import io.ktor.client.plugins.*
import io.ktor.http.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

/**
 * Processes sync queue with retry strategy
 * Handles temporary errors with auto-retry and permanent errors with user notification
 */
class SyncQueueProcessor(
    private val apiService: ApiService,
    private val productDao: ProductDao,
    private val queueDao: QueueDao,
    private val networkMonitor: NetworkMonitor,
    private val retryStrategy: RetryStrategy = RetryStrategy()
) {
    
    private val json = Json { ignoreUnknownKeys = true }
    
    /**
     * Process all pending operations in queue
     */
    suspend fun processQueue(): Result<Unit> {
        if (!networkMonitor.checkConnectivity()) {
            return Result.failure(Exception("No internet connection"))
        }
        
        return try {
            val pendingOperations = queueDao.getPendingOperations()
            val currentTime = System.currentTimeMillis()
            
            val readyToProcess = pendingOperations.filter { operation ->
                retryStrategy.isTimeToRetry(operation.nextRetryAt, currentTime)
            }
            
            readyToProcess.forEach { operation ->
                processSingleOperation(operation)
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Process a single queued operation
     */
    private suspend fun processSingleOperation(operation: QueuedOperationEntity) {
        queueDao.updateStatus(operation.id, QueueStatus.PROCESSING)
        
        try {
            when (operation.type) {
                OperationType.CREATE -> syncCreate(operation)
                OperationType.UPDATE -> syncUpdate(operation)
                OperationType.DELETE -> syncDelete(operation)
            }
            
            queueDao.updateStatus(operation.id, QueueStatus.COMPLETED)
            queueDao.deleteById(operation.id)
            
        } catch (e: Exception) {
            handleSyncError(operation, e)
        }
    }
    
    /**
     * Sync CREATE operation
     */
    private suspend fun syncCreate(operation: QueuedOperationEntity) {
        val request = CreateProductRequest(
            title = operation.title ?: "",
            description = operation.description
        )
        
        val result = apiService.createProduct(request)
        if (result.isSuccess) {
            val remoteProduct = result.getOrThrow()
            operation.localProductId?.let { localId ->
                val localProduct = productDao.getProductByLocalId(localId)
                localProduct?.let {
                    productDao.update(it.copy(
                        remoteId = remoteProduct.id,
                        isSynced = true
                    ))
                }
            }
        } else {
            throw result.exceptionOrNull() ?: Exception("Failed to create")
        }
    }
    
    /**
     * Sync UPDATE operation
     */
    private suspend fun syncUpdate(operation: QueuedOperationEntity) {
        val productId = operation.productId 
            ?: throw Exception("Product ID is required for update")
        
        val request = UpdateProductRequest(
            title = operation.title ?: "",
            description = operation.description
        )
        
        val result = apiService.updateProduct(productId, request)
        if (result.isFailure) {
            throw result.exceptionOrNull() ?: Exception("Failed to update")
        }
    }
    
    /**
     * Sync DELETE operation
     */
    private suspend fun syncDelete(operation: QueuedOperationEntity) {
        val productId = operation.productId 
            ?: throw Exception("Product ID is required for delete")
        
        val result = apiService.deleteProduct(productId)
        if (result.isSuccess) {
            operation.localProductId?.let { localId ->
                val localProduct = productDao.getProductByLocalId(localId)
                localProduct?.let { productDao.deleteById(it.id!!) }
            }
        } else {
            throw result.exceptionOrNull() ?: Exception("Failed to delete")
        }
    }
    
    /**
     * Handle sync error with intelligent retry strategy
     */
    private suspend fun handleSyncError(operation: QueuedOperationEntity, error: Exception) {
        val syncError = when (error) {
            is ResponseException -> {
                val statusCode = error.response.status.value
                mapHttpError(statusCode, error.message ?: "Unknown error")
            }
            else -> mapExceptionToSyncError(error)
        }
        
        when {
            syncError.isTemporary() -> {
                if (retryStrategy.shouldRetry(operation.retryCount)) {
                    //  RETRY: Calculate next retry time
                    val nextRetryTime = retryStrategy.calculateNextRetryTime(operation.retryCount)
                    
                    queueDao.update(operation.copy(
                        status = QueueStatus.PENDING,
                        retryCount = operation.retryCount + 1,
                        nextRetryAt = nextRetryTime,
                        errorMessage = syncError.message,
                        errorType = syncError::class.simpleName
                    ))
                } else {
                    //  MAX RETRIES REACHED
                    queueDao.update(operation.copy(
                        status = QueueStatus.FAILED,
                        errorMessage = "Max retries (${operation.maxRetries}) reached: ${syncError.message}",
                        errorType = syncError::class.simpleName
                    ))
                }
            }

            syncError.isRateLimit() -> {
                val rateLimitError = syncError as SyncError.RateLimitError
                val retryAfterMs = rateLimitError.retryAfterSeconds * 1000L
                val nextRetryTime = System.currentTimeMillis() + retryAfterMs
                
                queueDao.update(operation.copy(
                    status = QueueStatus.RATE_LIMITED,
                    nextRetryAt = nextRetryTime,
                    errorMessage = syncError.message,
                    errorType = "RATE_LIMIT"
                ))
            }

            syncError.isPermanent() -> {
                queueDao.update(operation.copy(
                    status = QueueStatus.PERMANENT_ERROR,
                    errorMessage = syncError.message,
                    errorType = syncError::class.simpleName
                ))
            }

            else -> {
                if (retryStrategy.shouldRetry(operation.retryCount)) {
                    val nextRetryTime = retryStrategy.calculateNextRetryTime(operation.retryCount)
                    queueDao.update(operation.copy(
                        status = QueueStatus.PENDING,
                        retryCount = operation.retryCount + 1,
                        nextRetryAt = nextRetryTime,
                        errorMessage = syncError.message,
                        errorType = "UNKNOWN"
                    ))
                } else {
                    queueDao.update(operation.copy(
                        status = QueueStatus.FAILED,
                        errorMessage = "Max retries reached: ${syncError.message}",
                        errorType = "UNKNOWN"
                    ))
                }
            }
        }
    }
}
