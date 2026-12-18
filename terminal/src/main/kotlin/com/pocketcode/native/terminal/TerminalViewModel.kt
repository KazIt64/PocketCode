package com.pocketcode.native.terminal

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pocketcode.native.linux.ProotSessionManager

/**
 * Terminal viewmodel state — manages multiple PTY sessions.
 */
class TerminalViewModel(private val sessionManager: ProotSessionManager) {

    private val _sessionIds = androidx.compose.runtime.mutableStateListOf<String>()
    val sessionIds: androidx.compose.runtime.MutableList<String> = _sessionIds

    private val _activeSessionId = androidx.compose.runtime.mutableStateOf<String?>(null)
    val activeSessionId: androidx.compose.runtime.MutableState<String?> = _activeSessionId

    fun createSession(projectPath: String, manager: com.pocketcode.native.linux.LinuxEnvironmentManager): ProotSession {
        val sessionId = "session_${System.currentTimeMillis()}"
        val session = sessionManager.createSession(sessionId, projectPath)
        _sessionIds.add(sessionId)
        _activeSessionId.value = sessionId
        return session
    }

    fun selectSession(sessionId: String) {
        _activeSessionId.value = sessionId
    }

    fun closeSession(sessionId: String) {
        sessionManager.removeSession(sessionId)
        _sessionIds.remove(sessionId)
        if (_sessionIds.isNotEmpty()) {
            _activeSessionId.value = _sessionIds.first()
        } else {
            _activeSessionId.value = null
        }
    }
}
