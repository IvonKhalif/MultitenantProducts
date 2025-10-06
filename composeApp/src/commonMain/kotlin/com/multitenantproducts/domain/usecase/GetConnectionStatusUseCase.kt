package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.model.ConnectionStatus
import com.multitenantproducts.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use Case: Get connection status
 * Returns a Flow that emits updated connection status
 */
class GetConnectionStatusUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<ConnectionStatus> {
        return repository.getConnectionStatus()
    }
}
