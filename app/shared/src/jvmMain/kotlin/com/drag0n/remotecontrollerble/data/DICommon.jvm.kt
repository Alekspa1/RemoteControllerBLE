package com.drag0n.remotecontrollerble.data

import com.drag0n.remotecontrollerble.data.repository.DesctopSearchBLEDevisecImpl
import com.drag0n.remotecontrollerble.domain.repository.SearchBLEDevicesRepository
import org.koin.core.module.Module
import org.koin.dsl.module

actual val moduleAnotherPlatform: Module = module {
    factory<SearchBLEDevicesRepository> { DesctopSearchBLEDevisecImpl() }
}
