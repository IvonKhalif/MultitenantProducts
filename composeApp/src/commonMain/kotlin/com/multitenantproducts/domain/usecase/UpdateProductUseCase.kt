package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.model.Product
import com.multitenantproducts.domain.repository.ProductRepository

class UpdateProductUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(
        id: Int,
        title: String,
        description: String?
    ): Result<Product> {
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title cannot be empty"))
        }
        
        if (title.length > 255) {
            return Result.failure(IllegalArgumentException("Title must be less than 255 characters"))
        }
        
        if (description != null && description.length > 1000) {
            return Result.failure(IllegalArgumentException("Description must be less than 1000 characters"))
        }
        
        return repository.updateProduct(id, title.trim(), description?.trim())
    }
}
