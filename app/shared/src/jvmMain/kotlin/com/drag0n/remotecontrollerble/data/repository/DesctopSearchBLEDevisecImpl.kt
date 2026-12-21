package com.drag0n.remotecontrollerble.data.repository

import com.drag0n.remotecontrollerble.data.model.Device
import com.drag0n.remotecontrollerble.domain.repository.SearchBLEDevicesRepository
import kotlinx.coroutines.flow.Flow

class DesctopSearchBLEDevisecImpl : SearchBLEDevicesRepository {
    override fun searchBLEDevices(): Flow<Device> {
        TODO("Not yet implemented")
    }
}