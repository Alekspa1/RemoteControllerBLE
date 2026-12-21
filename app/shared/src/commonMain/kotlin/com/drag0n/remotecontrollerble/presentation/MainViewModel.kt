package com.drag0n.remotecontrollerble.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drag0n.remotecontrollerble.data.model.Device
import com.drag0n.remotecontrollerble.data.model.MotorSpeed
import com.drag0n.remotecontrollerble.domain.repository.SearchBLEDevicesRepository
import com.juul.kable.Peripheral
import com.juul.kable.State
import com.juul.kable.WriteType
import com.juul.kable.characteristicOf
import com.juul.kable.peripheral
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

class MainViewModel(
    private val searchBLE: SearchBLEDevicesRepository
) : ViewModel() {


    val listConnectBLE = MutableStateFlow<List<Device>>(emptyList())
    val isScanning = MutableStateFlow(false)
    val isConnected = MutableStateFlow(false)
    private var scanJob: Job? = null
    private val currentSpeed = MutableStateFlow(MotorSpeed(0, 0))
    private var connectionJob: Job? = null
    private var activePeripheral: Peripheral? = null

    private val driveCharacteristic = characteristicOf(
        Uuid.parse("0000ffe0-0000-1000-8000-00805f9b34fb"),
        Uuid.parse(
            "0000ffe1-0000-1000-8000-00805f9b34fb"
        )
    )


    init {
        // Цикл непрерывной отправки скорости (20 раз в секунду)
        viewModelScope.launch {
            while (true) {
                val peripheral = activePeripheral
                if (peripheral != null && isConnected.value) {
                    val speed = currentSpeed.value
                    val payload = byteArrayOf(speed.left, speed.right)
                    try {
                        println("Left: ${speed.left}")
                        peripheral.write(
                            characteristic = driveCharacteristic,
                            data = payload,
                            writeType = WriteType.WithoutResponse
                        )
                    } catch (e: Exception) {

                    }
                }
                delay(500.milliseconds)
            }
        }
    }

    fun startScan() {
        scanJob?.cancel()
        listConnectBLE.value = emptyList()
        scanJob = viewModelScope.launch {
            try {
                isScanning.value = true
                withTimeoutOrNull(10.seconds) {
                    searchBLE.searchBLEDevices().collect { device ->
                        listConnectBLE.update { list ->
                            if (list.none { it.identifier == device.identifier }) list + device else list
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Ошибка сканирования BLE: ${e.message}")
            } finally {
                isScanning.value = false
            }

        }
    }

    fun connectToDevice(device: Device) {
        stopScan()
        connectionJob?.cancel()
        connectionJob = viewModelScope.launch {
            activePeripheral?.disconnect()

            val peripheral = Peripheral(device.advertisement)
            activePeripheral = peripheral
            launch {
                peripheral.state.collect { state ->
                    isConnected.value = state is State.Connected
                    if (state is State.Disconnected) {
                        currentSpeed.value = MotorSpeed(0, 0)
                    }
                }
            }

            try {
                peripheral.connect()
            } catch (e: Exception) {
                isConnected.value = false
            }
        }
    }



    fun stopScan() {
        scanJob?.cancel()
        isScanning.value = false
    }

    fun sendSpeed(left: Byte, right: Byte) {
        val speed = MotorSpeed(left, right)
        currentSpeed.value = speed

    }


}