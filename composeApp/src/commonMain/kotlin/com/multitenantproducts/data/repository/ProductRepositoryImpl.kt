@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.multitenantproducts.data.repository

import com.multitenantproducts.data.local.dao.ProductDao
import com.multitenantproducts.data.local.dao.QueueDao
import com.multitenantproducts.data.mapper.toDomain
import com.multitenantproducts.data.mapper.toEntity
import com.multitenantproducts.data.network.NetworkMonitor
import com.multitenantproducts.data.remote.ApiService
import com.multitenantproducts.data.remote.dto.CreateProductRequest
import com.multitenantproducts.data.remote.dto.UpdateProductRequest
import com.multitenantproducts.data.sync.SyncQueueProcessor
import com.multitenantproducts.domain.model.*
import com.multitenantproducts.domain.repository.ProductRepository
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Instant

/**
 * Implementation of ProductRepository
 * Handles offline-first architecture with queue-based sync
 */
class ProductRepositoryImpl(
    private val apiService: ApiService,
    private val productDao: ProductDao,
    private val queueDao: QueueDao,
    private val networkMonitor: NetworkMonitor,
    private val syncQueueProcessor: SyncQueueProcessor
) : ProductRepository {
    
    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    private val json = Json { ignoreUnknownKeys = true }
    
    private var idCounter = 0
    
    private fun generateLocalId(): String {
        val timestamp = Clock.System.now().toEpochMilliseconds()
        val random = Random.nextInt(10000, 99999)
        val counter = synchronized(this) { idCounter++ }
        return "$timestamp-$random-$counter"
    }
    
    private fun currentTimestamp(): String = Clock.System.now().toString()
    private fun currentEpochMillis(): Long = Clock.System.now().toEpochMilliseconds()
    
    override fun getAllProducts(): Flow<List<Product>> {
        return productDao.getAllProductsFlow()
            .map { entities -> entities.map { it.toDomain() } }
    }
    
    override suspend fun getProductById(id: Int): Result<Product> {
        return try {
            val product = productDao.getProductById(id)
                ?: productDao.getProductByRemoteId(id)
            
            if (product != null) {
                Result.success(product.toDomain())
            } else {
                Result.failure(Exception("Product not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createProduct(title: String, description: String?): Result<Product> {
        return try {
            val localId = generateLocalId()
            
            val productEntity = com.multitenantproducts.data.local.entity.ProductEntity(
                remoteId = null,
                title = title,
                description = description,
                userId = com.multitenantproducts.data.remote.ApiConfig.USER_ID,
                createdAt = Clock.System.now().toString(),
                updatedAt = Clock.System.now().toString(),
                isSynced = false,
                isDeleted = false,
                localId = localId
            )
            
            val generatedId = productDao.insert(productEntity)
            
            if (networkMonitor.checkConnectivity()) {
                try {
                    val request = CreateProductRequest(title, description)
                    val result = apiService.createProduct(request)
                    
                    if (result.isSuccess) {
                        val remoteProduct = result.getOrThrow()
                        val updatedEntity = productEntity.copy(
                            id = generatedId.toInt(),
                            remoteId = remoteProduct.id,
                            isSynced = true
                        )
                        productDao.update(updatedEntity)
                        Result.success(updatedEntity.toDomain())
                    } else {
                        queueOperation(OperationType.CREATE, null, localId, title, description)
                        Result.success(productEntity.toDomain())
                    }
                } catch (e: Exception) {
                    queueOperation(OperationType.CREATE, null, localId, title, description)
                    Result.success(productEntity.toDomain())
                }
            } else {
                queueOperation(OperationType.CREATE, null, localId, title, description)
                Result.success(productEntity.toDomain())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateProduct(id: Int, title: String, description: String?): Result<Product> {
        return try {
            val existingProduct = productDao.getProductById(id)
                ?: productDao.getProductByRemoteId(id)
                ?: return Result.failure(Exception("Product not found"))
            
            val updatedEntity = existingProduct.copy(
                title = title,
                description = description,
                updatedAt = Clock.System.now().toString(),
                isSynced = false
            )
            
            productDao.update(updatedEntity)
            
            if (networkMonitor.checkConnectivity()) {
                try {
                    val remoteId = existingProduct.remoteId
                    if (remoteId != null) {
                        val request = UpdateProductRequest(title, description)
                        val result = apiService.updateProduct(remoteId, request)
                        
                        if (result.isSuccess) {
                            val syncedEntity = updatedEntity.copy(isSynced = true)
                            productDao.update(syncedEntity)
                            Result.success(syncedEntity.toDomain())
                        } else {
                            queueOperation(OperationType.UPDATE, remoteId, existingProduct.localId, title, description, existingProduct)
                            Result.success(updatedEntity.toDomain())
                        }
                    } else {
                        queueOperation(OperationType.UPDATE, null, existingProduct.localId, title, description, existingProduct)
                        Result.success(updatedEntity.toDomain())
                    }
                } catch (e: Exception) {
                    queueOperation(OperationType.UPDATE, existingProduct.remoteId, existingProduct.localId, title, description, existingProduct)
                    Result.success(updatedEntity.toDomain())
                }
            } else {
                queueOperation(OperationType.UPDATE, existingProduct.remoteId, existingProduct.localId, title, description, existingProduct)
                Result.success(updatedEntity.toDomain())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteProduct(id: Int): Result<Unit> {
        return try {
            val product = productDao.getProductById(id)
                ?: productDao.getProductByRemoteId(id)
                ?: return Result.failure(Exception("Product not found"))
            
            val dbId = product.id ?: return Result.failure(Exception("Invalid product ID"))
            productDao.markAsDeleted(dbId)
            
            if (networkMonitor.checkConnectivity()) {
                try {
                    val remoteId = product.remoteId
                    if (remoteId != null) {
                        val result = apiService.deleteProduct(remoteId)
                        if (result.isSuccess) {
                            productDao.deleteById(dbId)
                        } else {
                            queueOperation(OperationType.DELETE, remoteId, product.localId, null, null, product)
                        }
                    }
                    Result.success(Unit)
                } catch (e: Exception) {
                    if (product.remoteId != null) {
                        queueOperation(OperationType.DELETE, product.remoteId, product.localId, null, null, product)
                    }
                    Result.success(Unit)
                }
            } else {
                if (product.remoteId != null) {
                    queueOperation(OperationType.DELETE, product.remoteId, product.localId, null, null, product)
                }
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteProductByLocalId(localId: String): Result<Unit> {
        return try {
            val product = productDao.getProductByLocalId(localId)
                ?: return Result.failure(Exception("Product not found"))
            
            val dbId = product.id ?: return Result.failure(Exception("Invalid product ID"))
            
            productDao.markAsDeleted(dbId)
            
            if (networkMonitor.checkConnectivity()) {
                try {
                    val remoteId = product.remoteId
                    if (remoteId != null) {
                        val result = apiService.deleteProduct(remoteId)
                        if (result.isSuccess) {
                            productDao.deleteById(dbId)
                        } else {
                            queueOperation(OperationType.DELETE, remoteId, product.localId, null, null, product)
                        }
                    }
                    Result.success(Unit)
                } catch (e: Exception) {
                    if (product.remoteId != null) {
                        queueOperation(OperationType.DELETE, product.remoteId, product.localId, null, null, product)
                    }
                    Result.success(Unit)
                }
            } else {
                if (product.remoteId != null) {
                    queueOperation(OperationType.DELETE, product.remoteId, product.localId, null, null, product)
                }
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun syncProducts(): Result<Unit> {
        println("🔄 syncProducts() called")
        
        if (!networkMonitor.checkConnectivity()) {
            println("❌ No internet connection")
            return Result.failure(Exception("No internet connection"))
        }
        
        return try {
            println("🔄 Setting status to Syncing...")
            _syncStatus.value = SyncStatus.Syncing
            
            // Fetch from server
            println("🌐 Fetching products from API...")
            val result = apiService.getAllProducts(page = 1, limit = 1000)
            
            if (result.isSuccess) {
                val response = result.getOrThrow()
                val remoteProducts = response.data.map { it.toEntity() }
                
                println("✅ Fetched ${remoteProducts.size} products from server")
                
                productDao.deleteAll()
                productDao.insertAll(remoteProducts)
                
                _syncStatus.value = SyncStatus.Success(Clock.System.now().toEpochMilliseconds())
                println("✅ Sync completed successfully")
                Result.success(Unit)
            } else {
                val error = result.exceptionOrNull()?.message ?: "Unknown error"
                println("❌ Sync failed: $error")
                _syncStatus.value = SyncStatus.Error(error)
                Result.failure(result.exceptionOrNull() ?: Exception(error))
            }
        } catch (e: Exception) {
            println("❌ Sync exception: ${e.message}")
            _syncStatus.value = SyncStatus.Error(e.message ?: "Sync failed")
            Result.failure(e)
        }
    }
    
    override suspend fun processQueue(): Result<Unit> {
        return syncQueueProcessor.processQueue()
    }
    
    override fun getQueueCount(): Flow<Int> {
        return queueDao.getPendingCountFlow()
    }
    
    override suspend fun getPendingOperationsCount(): Int {
        return queueDao.getPendingCount()
    }
    
    override fun getConnectionStatus(): Flow<ConnectionStatus> {
        return networkMonitor.isOnline.map { isOnline ->
            if (isOnline) ConnectionStatus.Online else ConnectionStatus.Offline
        }
    }
    
    override suspend fun isOnline(): Boolean {
        return networkMonitor.checkConnectivity()
    }
    
    override fun getSyncStatus(): Flow<SyncStatus> {
        return _syncStatus.asStateFlow()
    }
    
    private suspend fun queueOperation(
        type: OperationType,
        productId: Int?,
        localProductId: String?,
        title: String?,
        description: String?,
        originalProduct: com.multitenantproducts.data.local.entity.ProductEntity? = null
    ) {
        val originalData = originalProduct?.let {
            json.encodeToString(it) 
        }
        
        val operation = com.multitenantproducts.data.local.entity.QueuedOperationEntity(
            id = generateLocalId(),
            type = type,
            productId = productId,
            localProductId = localProductId,
            title = title,
            description = description,
            timestamp = Clock.System.now().toEpochMilliseconds(),
            retryCount = 0,
            maxRetries = 5,
            status = QueueStatus.PENDING,
            originalData = originalData
        )
        queueDao.insert(operation)
    }
    
    override fun getAllQueueOperations(): Flow<List<QueuedOperation>> {
        return queueDao.getAllActiveOperationsFlow().map { entities ->
            entities.map { entity ->
                QueuedOperation(
                    id = entity.id,
                    type = entity.type,
                    productId = entity.productId,
                    localProductId = entity.localProductId,
                    title = entity.title,
                    description = entity.description,
                    timestamp = entity.timestamp,
                    retryCount = entity.retryCount,
                    maxRetries = entity.maxRetries,
                    status = entity.status,
                    errorMessage = entity.errorMessage,
                    errorType = entity.errorType,
                    nextRetryAt = entity.nextRetryAt,
                    originalData = entity.originalData
                )
            }
        }
    }
    
    override suspend fun retryOperation(operationId: String): Result<Unit> {
        return try {
            queueDao.resetForRetry(operationId)
            processQueue()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun cancelOperation(operationId: String): Result<Unit> {
        return try {
            queueDao.deleteById(operationId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun revertOperation(operationId: String): Result<Unit> {
        return try {
            val operation = queueDao.getOperationById(operationId)
                ?: return Result.failure(Exception("Operation not found"))
            
            when (operation.type) {
                OperationType.CREATE -> {
                    operation.localProductId?.let { localId ->
                        val product = productDao.getProductByLocalId(localId)
                        product?.let { productDao.deleteById(it.id!!) }
                    }
                }
                
                OperationType.UPDATE -> {
                    operation.originalData?.let { originalJson ->
                        val originalProduct = json.decodeFromString<com.multitenantproducts.data.local.entity.ProductEntity>(originalJson)
                        productDao.update(originalProduct)
                    }
                }
                
                OperationType.DELETE -> {
                    operation.originalData?.let { originalJson ->
                        val originalProduct = json.decodeFromString<com.multitenantproducts.data.local.entity.ProductEntity>(originalJson)
                        productDao.insert(originalProduct.copy(isDeleted = false))
                    }
                }
            }
            
            queueDao.deleteById(operationId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProductsPaged(page: Int, pageSize: Int): Result<List<Product>> {
        return try {
            val offset = (page - 1) * pageSize
            val entities = productDao.getProductsPaged(limit = pageSize, offset = offset)
            Result.success(entities.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getTotalPages(pageSize: Int): Int {
        val total = productDao.getTotalCount()
        return if (total == 0) 1 else (total + pageSize - 1) / pageSize
    }
    
    override suspend fun searchProducts(query: String, page: Int, pageSize: Int): Result<List<Product>> {
        return try {
            if (query.isBlank()) {
                return getProductsPaged(page, pageSize)
            }
            val offset = (page - 1) * pageSize
            val entities = productDao.searchProductsPaged(query, limit = pageSize, offset = offset)
            Result.success(entities.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getSearchTotalPages(query: String, pageSize: Int): Int {
        val total = if (query.isBlank()) {
            productDao.getTotalCount()
        } else {
            productDao.getSearchResultCount(query)
        }
        return if (total == 0) 1 else (total + pageSize - 1) / pageSize
    }
}
