package com.multitenantproducts.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for Product
 * This is the database representation of a Product
 */
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int? = null,
    val remoteId: Int? = null,
    val title: String,
    val description: String?,
    val userId: String,
    val createdAt: String?,
    val updatedAt: String?,
    val isSynced: Boolean = false,
    val isDeleted: Boolean = false,
    val localId: String  // UUID for local tracking
)
