package com.multitenantproducts.domain.repository

import com.multitenantproducts.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    
    // Product
    fun getAllProducts(): Flow<List<Product>>
    suspend fun getProductById(id: Int): Result<Product>
    suspend fun createProduct(title: String, description: String?): Result<Product>
    suspend fun updateProduct(id: Int, title: String, description: String?): Result<Product>
    suspend fun deleteProduct(id: Int): Result<Unit>
    suspend fun deleteProductByLocalId(localId: String): Result<Unit>
    
    // Pagination & Search
    suspend fun getProductsPaged(page: Int, pageSize: Int): Result<List<Product>>
    suspend fun getTotalPages(pageSize: Int): Int
    suspend fun searchProducts(query: String, page: Int, pageSize: Int): Result<List<Product>>
    suspend fun getSearchTotalPages(query: String, pageSize: Int): Int
    
    // Sync Operations
    suspend fun syncProducts(): Result<Unit>
    suspend fun processQueue(): Result<Unit>
    
    // Queue Management
    fun getAllQueueOperations(): Flow<List<QueuedOperation>>
    suspend fun retryOperation(operationId: String): Result<Unit>
    suspend fun cancelOperation(operationId: String): Result<Unit>
    suspend fun revertOperation(operationId: String): Result<Unit>
    
    // Queue Status
    fun getQueueCount(): Flow<Int>
    suspend fun getPendingOperationsCount(): Int
    
    // Network Status
    fun getConnectionStatus(): Flow<ConnectionStatus>
    suspend fun isOnline(): Boolean
    
    // Sync Status
    fun getSyncStatus(): Flow<SyncStatus>
}
