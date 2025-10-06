package com.multitenantproducts.di

import com.multitenantproducts.ui.component.viewmodel.ProductViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel {
        ProductViewModel(
            getProductsUseCase = get(),
            createProductUseCase = get(),
            updateProductUseCase = get(),
            deleteProductUseCase = get(),
            syncProductsUseCase = get(),
            processQueueUseCase = get(),
            getQueueCountUseCase = get(),
            getConnectionStatusUseCase = get(),
            getSyncStatusUseCase = get(),
            productRepository = get()
        )
    }
}
