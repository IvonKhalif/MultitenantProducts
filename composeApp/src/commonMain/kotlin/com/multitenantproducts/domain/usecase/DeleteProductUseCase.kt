package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.repository.ProductRepository

class DeleteProductUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(id: Int): Result<Unit> {
        if (id <= 0) {
            return Result.failure(IllegalArgumentException("Invalid product ID"))
        }
        
        return repository.deleteProduct(id)
    }
}
