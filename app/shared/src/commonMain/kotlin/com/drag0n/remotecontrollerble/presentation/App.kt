package com.drag0n.remotecontrollerble.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.drag0n.remotecontrollerble.presentation.screens.ControllerScreen
import com.drag0n.remotecontrollerble.presentation.screens.ScanScreen
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

import remotecontrollerble.app.shared.generated.resources.Res
import remotecontrollerble.app.shared.generated.resources.compose_multiplatform




@Composable

fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        // Получаем общую ViewModel для обоих экранов через Koin
        val viewModel: MainViewModel = koinViewModel()

        NavHost(
            navController = navController,
            startDestination = "controller"
        ) {
            composable("controller") {
                ControllerScreen(
                    onNavigateToScan = { navController.navigate("scan") },
                    sendSpeed = {left, right ->  viewModel.sendSpeed(left, right)}
                )
            }
            composable("scan") {
                ScanScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}




