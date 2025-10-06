package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.repository.ProductRepository

class RevertOperationUseCase(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(operationId: String): Result<Unit> {
        return repository.revertOperation(operationId)
    }
}
