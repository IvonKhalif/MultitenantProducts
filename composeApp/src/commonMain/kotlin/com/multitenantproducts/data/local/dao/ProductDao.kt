package com.multitenantproducts.data.local.dao

import androidx.room.*
import com.multitenantproducts.data.local.entity.ProductEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Product operations
 * All functions are suspend except Flow returns
 */
@Dao
interface ProductDao {
    
    @Query("SELECT * FROM products WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getAllProductsFlow(): Flow<List<ProductEntity>>
    
    @Query("SELECT * FROM products WHERE isDeleted = 0 ORDER BY createdAt DESC")
    suspend fun getAllProducts(): List<ProductEntity>
    
    @Query("SELECT * FROM products WHERE id = :id AND isDeleted = 0")
    suspend fun getProductById(id: Int): ProductEntity?
    
    @Query("SELECT * FROM products WHERE localId = :localId AND isDeleted = 0")
    suspend fun getProductByLocalId(localId: String): ProductEntity?
    
    @Query("SELECT * FROM products WHERE remoteId = :remoteId AND isDeleted = 0")
    suspend fun getProductByRemoteId(remoteId: Int): ProductEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(products: List<ProductEntity>)
    
    @Update
    suspend fun update(product: ProductEntity)
    
    @Delete
    suspend fun delete(product: ProductEntity)
    
    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Int)
    
    @Query("DELETE FROM products")
    suspend fun deleteAll()
    
    @Query("UPDATE products SET isDeleted = 1 WHERE id = :id")
    suspend fun markAsDeleted(id: Int)
    
    @Query("UPDATE products SET isSynced = :isSynced WHERE id = :id")
    suspend fun updateSyncStatus(id: Int, isSynced: Boolean)
    
    @Query("SELECT * FROM products WHERE isSynced = 0 AND isDeleted = 0")
    suspend fun getUnsyncedProducts(): List<ProductEntity>
    
    @Query("SELECT COUNT(*) FROM products WHERE isDeleted = 0")
    suspend fun getProductCount(): Int
    
    @Query("""
        SELECT * FROM products 
        WHERE isDeleted = 0 
        ORDER BY createdAt DESC 
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getProductsPaged(limit: Int, offset: Int): List<ProductEntity>
    
    @Query("SELECT COUNT(*) FROM products WHERE isDeleted = 0")
    suspend fun getTotalCount(): Int

    @Query("""
        SELECT * FROM products 
        WHERE isDeleted = 0 
        AND (title LIKE '%' || :query || '%' 
             OR COALESCE(description, '') LIKE '%' || :query || '%')
        ORDER BY createdAt DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun searchProductsPaged(
        query: String, 
        limit: Int, 
        offset: Int
    ): List<ProductEntity>
    
    @Query("""
        SELECT COUNT(*) FROM products 
        WHERE isDeleted = 0 
        AND (title LIKE '%' || :query || '%' 
             OR COALESCE(description, '') LIKE '%' || :query || '%')
    """)
    suspend fun getSearchResultCount(query: String): Int
}
