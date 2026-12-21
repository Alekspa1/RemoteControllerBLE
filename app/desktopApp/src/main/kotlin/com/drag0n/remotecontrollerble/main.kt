package com.drag0n.remotecontrollerble

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.drag0n.remotecontrollerble.presentation.App

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "RemoteControllerBLE",
    ) {
        App()
    }
}
