package com.pocketcode.native.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Compact
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Expanded
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Medium
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

/**
 * Navigation drawer for compact (phone) size class.
 * Shows project tree, recent projects, and navigation items.
 */
@Composable
fun NavDrawer(
    navController: NavHostController,
    isOpen: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(280.dp)
            .height(androidx.compose.ui.constraints.Constraints.fillMaxDimensions()),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(text = "Pocket Code", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Projects", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            // Project list would go here — populated from RecentProjectsRepository
            TextButton(
                onClick = { },
                modifier = Modifier.fillMaxWidth().align(Alignment.Start)
            ) {
                Text(text = "Open Project")
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = { onClose() },
                modifier = Modifier.fillMaxWidth().align(Alignment.Start)
            ) {
                Text(text = "Close")
            }
        }
    }
}

/**
 * Bottom sheet for terminal on compact size class.
 */
@Composable
fun BottomSheetTerminal(
    isVisible: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) return
    Surface(
        modifier = modifier
            .height(200.dp)
            .fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Text(text = "Terminal (bottom sheet)", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onClose) {
                Text(text = "Close Terminal")
            }
        }
    }
}

/**
 * Responsive shell that selects layout based on window size class.
 * Compact = drawer + bottom bar
 * Medium = rail + collapsible sidebar
 * Expanded = permanent sidebar + side-by-side terminal
 */
@Composable
fun ResponsiveShell(
    windowSizeClass: WindowSizeClass,
    navController: NavHostController,
    content: @Composable () -> Unit,
    terminalContent: @Composable () -> Unit,
    isTerminalOpen: Boolean,
    onToggleTerminal: () -> Unit
) {
    val width = windowSizeClass.widthSizeClass

    when (width) {
        Compact -> {
            // Phone: full-screen content with bottom sheet terminal
            Column(modifier = Modifier.fillMaxSize()) {
                content()
                if (isTerminalOpen) {
                    BottomSheetTerminal(
                        isVisible = true,
                        onClose = onToggleTerminal
                    )
                }
            }
        }
        Medium -> {
            // Tablet portrait / foldable: rail + collapsible sidebar
            Row(modifier = Modifier.fillMaxSize()) {
                // Navigation rail (simplified)
                Column(modifier = Modifier.width(80.dp).fillMaxHeight()) {
                    Text("Nav", modifier = Modifier.padding(8.dp))
                }
                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    content()
                }
                if (isTerminalOpen) {
                    Column(modifier = Modifier.width(300.dp).fillMaxHeight()) {
                        terminalContent()
                    }
                }
            }
        }
        Expanded -> {
            // Tablet landscape / desktop: permanent sidebar + side-by-side terminal
            Row(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.width(240.dp).fillMaxHeight()) {
                    Text("Project", modifier = Modifier.padding(8.dp))
                }
                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    content()
                }
                Column(modifier = Modifier.width(320.dp).fillMaxHeight()) {
                    terminalContent()
                }
            }
        }
        else -> {
            content()
        }
    }
}

/**
 * Draggable splitter between editor and terminal panels.
 */
@Composable
fun Splitter(
    onDragDelta: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .width(4.dp)
            .fillMaxHeight()
            .clickable { onDragDelta(0f) },
    ) {
        // Visual divider
        Spacer(
            modifier = Modifier.fillMaxSize()
        )
    }
}
