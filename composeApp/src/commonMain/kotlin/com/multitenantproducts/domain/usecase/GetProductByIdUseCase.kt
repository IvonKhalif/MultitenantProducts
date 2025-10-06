package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.model.Product
import com.multitenantproducts.domain.repository.ProductRepository

class GetProductByIdUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(id: Int): Result<Product> {
        return repository.getProductById(id)
    }
}
