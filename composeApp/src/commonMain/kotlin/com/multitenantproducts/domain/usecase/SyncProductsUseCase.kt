package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.repository.ProductRepository

class SyncProductsUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.syncProducts()
    }
}
