package com.pocketcode.native.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.pocketcode.native.linux.LinuxEnvironmentManager
import com.pocketcode.native.linux.ProotSessionManager
import com.pocketcode.native.project.ProjectManager

@Composable
fun TerminalScreen(
    navController: NavHostController,
    projectManager: ProjectManager,
    linuxManager: LinuxEnvironmentManager,
    sessionManager: ProotSessionManager
) {
    Surface(modifier = Modifier.fillMaxSize(), padding = 16.dp) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(text = "Terminal", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Linux terminal via proot PTY. Multiple sessions, extra-keys row, scrollback.")
            Spacer(modifier = Modifier.height(16.dp))

            val projects = projectManager.listProjects()
            if (projects.isNotEmpty()) {
                TextButton(
                    onClick = {
                        val session = sessionManager.createSession("terminal_main", linuxManager)
                        session.start()
                    },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
                ) {
                    Text(text = "Start Terminal Session")
                }
            } else {
                Text(text = "No projects available. Create a project first.", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(24.dp))
            TextButton(
                onClick = { navController.navigate("editor") },
                modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
            ) {
                Text(text = "Back to Editor")
            }
        }
    }
}

private fun Spacer(modifier: Modifier) = androidx.compose.foundation.layout.Spacer(modifier = modifier)
