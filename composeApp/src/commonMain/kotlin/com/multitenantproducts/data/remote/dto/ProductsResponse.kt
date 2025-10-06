package com.multitenantproducts.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Response wrapper for paginated product list
 */
@Serializable
data class ProductsResponse(
    val data: List<ProductDto>,
    val pagination: PaginationDto
)

@Serializable
data class PaginationDto(
    val page: Int,
    val limit: Int,
    val total: Int,
    val pages: Int
)
