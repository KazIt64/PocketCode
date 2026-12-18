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
import com.pocketcode.native.ui.viewmodel.LinuxViewModel

@Composable
fun LanguagePacksScreen(
    navController: NavHostController,
    linuxViewModel: LinuxViewModel
) {
    val packs = listOf(
        "Python" to "python3",
        "Node.js" to "node",
        "OpenJDK" to "javac",
        "GCC/G++" to "gcc",
        "Go" to "go",
        "Rust" to "rustc",
        "PHP" to "php",
        "git" to "git",
        "make" to "make",
        "cmake" to "cmake"
    )

    Surface(modifier = Modifier.fillMaxSize(), padding = 16.dp) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(text = "Language Packs", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Install development tools through apk (Alpine) or apt (Debian):")
            Spacer(modifier = Modifier.height(16.dp))

            packs.forEachIndexed { index, (name, command) ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(text = name, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = command, style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        ))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            TextButton(
                onClick = { navController.navigate("settings") },
                modifier = Modifier.align(androidx.compose.ui.Alignment.Start)
            ) {
                Text(text = "Back to Settings")
            }
        }
    }
}

private fun Spacer(modifier: Modifier) = androidx.compose.foundation.layout.Spacer(modifier = modifier)
