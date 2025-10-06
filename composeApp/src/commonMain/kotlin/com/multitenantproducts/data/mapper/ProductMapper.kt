@file:OptIn(kotlin.time.ExperimentalTime::class)

package com.multitenantproducts.data.mapper

import com.multitenantproducts.data.local.entity.ProductEntity
import com.multitenantproducts.data.remote.dto.ProductDto
import com.multitenantproducts.domain.model.Product
import kotlin.random.Random
import kotlin.time.Clock

/**
 * Helper function to generate unique IDs (multiplatform compatible)
 */
private fun generateLocalId(): String {
    return "${Clock.System.now().toEpochMilliseconds()}-${Random.nextInt(10000, 99999)}"
}

/**
 * Extension functions to map between different Product representations
 */

fun ProductEntity.toDomain(): Product {
    return Product(
        id = remoteId ?: id,
        title = title,
        description = description,
        userId = userId,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = isSynced,
        localId = localId
    )
}

fun Product.toEntity(): ProductEntity {
    return ProductEntity(
        id = null,
        remoteId = id,
        title = title,
        description = description,
        userId = userId,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = isSynced,
        isDeleted = false,
        localId = localId ?: generateLocalId()
    )
}

fun ProductDto.toDomain(): Product {
    return Product(
        id = id,
        title = title,
        description = description,
        userId = userId,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = true,
        localId = null
    )
}

fun ProductDto.toEntity(): ProductEntity {
    return ProductEntity(
        id = null,
        remoteId = id,
        title = title,
        description = description,
        userId = userId,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = true,
        isDeleted = false,
        localId = generateLocalId()
    )
}
