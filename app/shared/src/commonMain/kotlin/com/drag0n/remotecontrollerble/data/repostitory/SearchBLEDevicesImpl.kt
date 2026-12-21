package com.drag0n.remotecontrollerble.data.repostitory

import com.drag0n.remotecontrollerble.data.model.Device
import com.drag0n.remotecontrollerble.domain.repository.SearchBLEDevicesRepository
import com.juul.kable.Scanner
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlin.time.Duration.Companion.milliseconds

class SearchBLEDevicesImpl : SearchBLEDevicesRepository {

    private val scanner = Scanner { }

    override fun searchBLEDevices(): Flow<Device> {
        return scanner.advertisements
            .filter { advertisement ->
                // Отсеиваем безымянные устройства вокруг
                !advertisement.name.isNullOrBlank()
            }
            .map { advertisement ->
                Device(
                    name = advertisement.name ?: "Unknown",
                    identifier = advertisement.identifier.toString(),
                    advertisement = advertisement
                )
            }
    }
}