package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.repository.ProductRepository

class ProcessQueueUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return repository.processQueue()
    }
}
