package com.pocketcode.native.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CheckedTextItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import com.pocketcode.native.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel
) {
    var themeMode by remember { mutableIntStateOf(settingsViewModel.getThemeMode()) }
    var networkEnabled by remember { mutableStateOf(settingsViewModel.isNetworkEnabled()) }
    var wordWrap by remember { mutableStateOf(settingsViewModel.getWordWrap()) }
    var lineNumbers by remember { mutableStateOf(settingsViewModel.getLineNumbers()) }
    var autoSave by remember { mutableStateOf(settingsViewModel.getAutoSave()) }

    Surface(modifier = Modifier.fillMaxSize(), padding = 16.dp) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Theme mode: $themeMode", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            CheckedTextItem(
                text = "System default",
                checked = themeMode == 0,
                onClick = {
                    themeMode = 0
                    settingsViewModel.setThemeMode(0)
                }
            )
            CheckedTextItem(
                text = "Light",
                checked = themeMode == 1,
                onClick = {
                    themeMode = 1
                    settingsViewModel.setThemeMode(1)
                }
            )
            CheckedTextItem(
                text = "Dark",
                checked = themeMode == 2,
                onClick = {
                    themeMode = 2
                    settingsViewModel.setThemeMode(2)
                }
            )
            CheckedTextItem(
                text = "Darcula",
                checked = themeMode == 3,
                onClick = {
                    themeMode = 3
                    settingsViewModel.setThemeMode(3)
                }
            )
            CheckedTextItem(
                text = "IntelliJ Light",
                checked = themeMode == 4,
                onClick = {
                    themeMode = 4
                    settingsViewModel.setThemeMode(4)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Editor", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            CheckedTextItem(
                text = "Word wrap",
                checked = wordWrap,
                onClick = {
                    wordWrap = !wordWrap
                    settingsViewModel.setWordWrap(wordWrap)
                }
            )
            CheckedTextItem(
                text = "Line numbers",
                checked = lineNumbers,
                onClick = {
                    lineNumbers = !lineNumbers
                    settingsViewModel.setLineNumbers(lineNumbers)
                }
            )
            CheckedTextItem(
                text = "Auto save",
                checked = autoSave,
                onClick = {
                    autoSave = !autoSave
                    settingsViewModel.setAutoSave(autoSave)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Network", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            CheckedTextItem(
                text = "Network enabled",
                checked = networkEnabled,
                onClick = {
                    networkEnabled = !networkEnabled
                    settingsViewModel.setNetworkEnabled(networkEnabled)
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "GPL notice: proot is GPLv2+. Source available on request.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun Spacer(modifier: Modifier) = androidx.compose.foundation.layout.Spacer(modifier = modifier)
