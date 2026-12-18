package com.pocketcode.native.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.pocketcode.native.ui.viewmodel.LinuxViewModel

@Composable
fun LinuxSetupScreen(
    navController: NavHostController,
    linuxViewModel: LinuxViewModel
) {
    val status by linuxViewModel.state.status.collectAsState(initial = "Ready to set up Linux")
    val progress by linuxViewModel.state.progress.collectAsState(initial = 0.0)
    val isSetup by linuxViewModel.state.isSetup.collectAsState(initial = false)

    Surface(modifier = Modifier.fillMaxSize(), padding = 16.dp) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(text = "Set up Linux", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Download and unpack the Alpine Linux rootfs (~5 MB).")
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Status: $status")
            Spacer(modifier = Modifier.height(8.dp))

            CircularProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (!isSetup) {
                TextButton(
                    onClick = { linuxViewModel.setupLinux() },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
                ) {
                    Text(text = "Download & Set Up Linux")
                }
            } else {
                Text(text = "Linux environment ready!", style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = { navController.navigate("editor") },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
                ) {
                    Text(text = "Continue to Editor")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "GPL notice: proot is GPLv2+. Source available on request.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun Spacer(modifier: Modifier) = androidx.compose.foundation.layout.Spacer(modifier = modifier)
