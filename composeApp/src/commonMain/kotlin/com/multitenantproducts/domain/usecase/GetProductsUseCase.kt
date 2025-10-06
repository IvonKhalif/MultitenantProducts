package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.model.Product
import com.multitenantproducts.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

class GetProductsUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<List<Product>> {
        return repository.getAllProducts()
    }
}
