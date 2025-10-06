package com.multitenantproducts.domain.model

data class Product(
    val id: Int? = null,
    val title: String,
    val description: String? = null,
    val userId: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val isSynced: Boolean = true,
    val localId: String? = null  // For offline tracking
)
