package com.drag0n.remotecontrollerble.data

import com.drag0n.remotecontrollerble.data.repostitory.SearchBLEDevicesImpl
import com.drag0n.remotecontrollerble.domain.repository.SearchBLEDevicesRepository
import com.drag0n.remotecontrollerble.presentation.MainViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration

expect val moduleAnotherPlatform: Module

val appModule = module {

    viewModelOf(::MainViewModel)
    factory<SearchBLEDevicesRepository> { SearchBLEDevicesImpl() }


}

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(appModule,moduleAnotherPlatform)
    }
}