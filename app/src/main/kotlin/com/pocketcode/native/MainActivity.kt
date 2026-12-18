package com.pocketcode.native

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.pocketcode.native.theme.PocketCodeTheme
import com.pocketcode.native.theme.ThemeMode
import com.pocketcode.native.ui.navigation.PocketCodeNavigator
import com.pocketcode.native.ui.navigation.rememberPocketCodeNavigator
import com.pocketcode.native.linux.LinuxEnvironmentManager
import com.pocketcode.native.linux.ProotSessionManager
import com.pocketcode.native.project.ProjectManager
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberPocketCodeNavigator()
            val projectManager = ProjectManager(this)
            val linuxManager = LinuxEnvironmentManager(this)
            val sessionManager = ProotSessionManager(linuxManager)

            PocketCodeTheme(
                themeMode = ThemeMode.SYSTEM,
                content = {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        PocketCodeNavigator(
                            navController = navController,
                            projectManager = projectManager,
                            linuxManager = linuxManager,
                            sessionManager = sessionManager
                        )
                    }
                }
            )
        }
    }
}
