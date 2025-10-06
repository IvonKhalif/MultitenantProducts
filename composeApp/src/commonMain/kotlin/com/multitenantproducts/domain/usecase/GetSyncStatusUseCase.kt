package com.multitenantproducts.domain.usecase

import com.multitenantproducts.domain.model.SyncStatus
import com.multitenantproducts.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow

class GetSyncStatusUseCase(
    private val repository: ProductRepository
) {
    operator fun invoke(): Flow<SyncStatus> {
        return repository.getSyncStatus()
    }
}
