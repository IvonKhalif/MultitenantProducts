package com.multitenantproducts.di

import com.multitenantproducts.data.network.NetworkMonitor
import com.multitenantproducts.data.network.NetworkMonitorImpl
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val networkModule = module {
    singleOf(::NetworkMonitorImpl) bind NetworkMonitor::class
}
