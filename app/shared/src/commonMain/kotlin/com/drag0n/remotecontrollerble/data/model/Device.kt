package com.drag0n.remotecontrollerble.data.model

import com.juul.kable.PlatformAdvertisement

data class Device(
    val name: String,
    val identifier: String,
    val advertisement: PlatformAdvertisement
)
