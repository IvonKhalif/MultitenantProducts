package com.multitenantproducts.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * DTO for Product from API
 */
@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val description: String? = null,
    val userId: String,
    val createdAt: String,
    val updatedAt: String,
    val user: UserDto? = null
)

@Serializable
data class UserDto(
    val userId: String,
    val createdAt: String
)
