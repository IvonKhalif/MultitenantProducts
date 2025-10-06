package com.multitenantproducts.di

import com.multitenantproducts.data.local.AppDatabase
import com.multitenantproducts.data.local.DatabaseBuilder
import com.multitenantproducts.data.remote.ApiService
import com.multitenantproducts.data.remote.HttpClientFactory
import com.multitenantproducts.data.repository.ProductRepositoryImpl
import com.multitenantproducts.data.sync.RetryStrategy
import com.multitenantproducts.data.sync.SyncQueueProcessor
import com.multitenantproducts.domain.repository.ProductRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

/**
 * Koin module for Data layer
 * Contains Database, API, Repository, and Sync components
 */
val dataModule = module {
    
    single<AppDatabase> {
        DatabaseBuilder.build()
    }
    
    // DAOs
    single { get<AppDatabase>().productDao() }
    single { get<AppDatabase>().queueDao() }
    
    // HTTP Client
    single { HttpClientFactory.create() }
    
    // API Service
    singleOf(::ApiService)
    
    // Sync Strategy
    single { RetryStrategy() }

    // Sync Queue Processor
    singleOf(::SyncQueueProcessor)
    
    // Repository
    singleOf(::ProductRepositoryImpl) bind ProductRepository::class
}
