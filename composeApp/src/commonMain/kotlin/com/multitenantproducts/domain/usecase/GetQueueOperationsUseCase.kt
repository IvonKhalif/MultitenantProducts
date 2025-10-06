package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.model.QueuedOperation
import com.multitenantproducts.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

class GetQueueOperationsUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<List<QueuedOperation>> {
        return repository.getAllQueueOperations()
    }
}
