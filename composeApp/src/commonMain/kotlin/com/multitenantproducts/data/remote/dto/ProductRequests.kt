package com.multitenantproducts.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Request body for creating a new product
 */
@Serializable
data class CreateProductRequest(
    val title: String,
    val description: String? = null
)

/**
 * Request body for updating a product
 */
@Serializable
data class UpdateProductRequest(
    val title: String,
    val description: String? = null
)
