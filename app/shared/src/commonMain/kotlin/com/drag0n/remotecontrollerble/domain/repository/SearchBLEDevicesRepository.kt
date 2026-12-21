package com.drag0n.remotecontrollerble.domain.repository

import com.drag0n.remotecontrollerble.data.model.Device
import kotlinx.coroutines.flow.Flow

interface SearchBLEDevicesRepository {

    fun searchBLEDevices() : Flow<Device>
}