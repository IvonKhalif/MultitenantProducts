package com.multitenantproducts.di

import com.multitenantproducts.domain.usecase.*
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

/**
 * Koin module for Domain layer
 * Contains all Use Cases
 */
val domainModule = module {
    
    // Product Use Cases
    factoryOf(::GetProductsUseCase)
    factoryOf(::GetProductByIdUseCase)
    factoryOf(::CreateProductUseCase)
    factoryOf(::UpdateProductUseCase)
    factoryOf(::DeleteProductUseCase)
    
    // Sync Use Cases
    factoryOf(::SyncProductsUseCase)
    factoryOf(::ProcessQueueUseCase)
    factoryOf(::GetQueueCountUseCase)
    factoryOf(::GetConnectionStatusUseCase)
    factoryOf(::GetSyncStatusUseCase)
    
    // Queue Management Use Cases
    factoryOf(::GetQueueOperationsUseCase)
    factoryOf(::RetryOperationUseCase)
    factoryOf(::CancelOperationUseCase)
    factoryOf(::RevertOperationUseCase)
}
