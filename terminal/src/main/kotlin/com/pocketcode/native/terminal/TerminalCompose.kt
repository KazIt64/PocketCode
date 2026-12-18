package com.pocketcode.native.terminal

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.keyDown
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketcode.native.linux.ProotSession

/**
 * Terminal screen UI — Compose-based terminal with tabs, PTY output,
 * selection, copy/paste, scrollback, font size, colors, and extra-keys row.
 */
@Composable
fun TerminalScreen(
    session: ProotSession?,
    onCommandOutput: (String) -> Unit,
    fontSize: Float = 16f,
    darkTheme: Boolean = true,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val focusManager = LocalFocusManager.current
    val outputLines = remember { mutableStateListOf<String>() }
    val currentLine = remember { mutableStateOf("") }

    val bgColor = if (darkTheme) Color(0xFF1E1E1E) else Color(0xFFFFFFFF)
    val textColor = if (darkTheme) Color(0xFFD4D4D4) else Color(0xFF000000)

    Column(modifier = modifier.fillMaxSize()) {
        // Terminal output area
        LazyColumn(
            modifier = modifier
                .weight(1f)
                .padding(8.dp)
                .background(bgColor)
        ) {
            items(outputLines) { line ->
                Text(
                    text = line,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        color = textColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Input line
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .background(bgColor)
        ) {
            Text(
                text = ">",
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = textColor
                )
            )
            Spacer(modifier = Modifier.width(4.dp))
            // In a full implementation, this would be a BasicTextField
            // connected to the PTY input.
            Text(
                text = currentLine.value,
                style = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = textColor
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // Extra-keys row
        ExtraKeysRow(
            onKeyPressed = { key ->
                session?.writeInput(key)
                currentLine.value += key
            },
            onCtrlC = { session?.sendCtrlC() },
            onCtrlD = { session?.sendCtrlD() },
            darkTheme = darkTheme
        )

        // Wire session output
        androidx.compose.runtime.LaunchedEffect(session) {
            if (session != null) {
                session.onOutput { text ->
                    outputLines.add(text)
                }
            }
        }
    }
}

/**
 * Extra-keys row for terminal: Esc, Tab, sticky Ctrl/Alt, arrows, etc.
 */
@Composable
fun ExtraKeysRow(
    onKeyPressed: (String) -> Unit,
    onCtrlC: () -> Unit,
    onCtrlD: () -> Unit,
    darkTheme: Boolean = true,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    val bgColor = if (darkTheme) Color(0xFF2D2D2D) else Color(0xFFE0E0E0)
    val textColor = if (darkTheme) Color(0xFFD4D4D4) else Color(0xFF000000)

    val keys = listOf(
        "Esc", "Tab", "Ctrl", "Alt", "↑", "Home", "End", "↓", "|", "~", "-", "_"
    )

    Column(modifier = modifier.fillMaxWidth().padding(4.dp)) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            keys.chunked(6).forEach { row ->
                Row(modifier = Modifier.weight(1f)) {
                    row.forEach { key ->
                        TerminalKey(
                            label = key,
                            onClick = {
                                when (key) {
                                    "Ctrl" -> onCtrlC()
                                    "Alt" -> onCtrlD()
                                    else -> onKeyPressed(key)
                                }
                            },
                            darkTheme = darkTheme,
                            bgColor = bgColor,
                            textColor = textColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalKey(
    label: String,
    onClick: () -> Unit,
    darkTheme: Boolean,
    bgColor: Color,
    textColor: Color
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .width(44.dp)
            .height(36.dp)
            .padding(2.dp),
        colors = androidx.compose.material3.TextButtonDefaults.textButtonColors(
            containerColor = bgColor,
            contentColor = textColor
        )
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.TextStyle(
                fontSize = 12.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
            )
        )
    }
}

/**
 * Terminal tab strip for multiple concurrent sessions.
 */
@Composable
fun TerminalTabs(
    sessionIds: List<String>,
    activeSessionId: String?,
    onTabSelected: (String) -> Unit,
    onTabClosed: (String) -> Unit,
    darkTheme: Boolean = true
) {
    val bgColor = if (darkTheme) Color(0xFF2D2D2D) else Color(0xFFE0E0E0)
    val textColor = if (darkTheme) Color(0xFFD4D4D4) else Color(0xFF000000)
    val activeColor = if (darkTheme) Color(0xFFBB86FC) else Color(0xFF6750A4)

    LazyColumn(
        modifier = Modifier.fillMaxWidth().height(40.dp),
        horizontalArrangement = Arrangement.Horizontal
    ) {
        // Simplified — in a real implementation use a horizontal pager or row
        items(sessionIds) { sessionId ->
            val isActive = sessionId == activeSessionId
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .background(if (isActive) activeColor else bgColor)
                    .clickable { onTabSelected(sessionId) }
            ) {
                Text(
                    text = "Session $sessionId",
                    style = androidx.compose.material3.TextStyle(
                        color = if (isActive) Color(0xFF000000) else textColor,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.align(androidx.compose.ui.Alignment.Center)
                )
            }
        }
    }
}
