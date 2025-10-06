package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.repository.ProductRepository

class CancelOperationUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(operationId: String): Result<Unit> {
        return repository.cancelOperation(operationId)
    }
}
