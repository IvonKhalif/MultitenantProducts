package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow


class GetQueueCountUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<Int> {
        return repository.getQueueCount()
    }
}
