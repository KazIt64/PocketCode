package com.pocketcode.native.linux

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * ViewModel-like state holder for the Linux environment.
 * Observed by the UI to show setup progress, distro selection, and status.
 */
class LinuxEnvironmentState(
    context: Context,
    private val manager: LinuxEnvironmentManager,
    private val downloader: RootfsDownloader,
    private val sessionManager: ProotSessionManager
) {

    private val _status = MutableSharedFlow<String>(replay = 1)
    val status: SharedFlow<String> = _status.asSharedFlow()

    private val _progress = MutableSharedFlow<Double>(replay = 1)
    val progress: SharedFlow<Double> = _progress.asSharedFlow()

    private val _isSetup = MutableSharedFlow<Boolean>(replay = 1)
    val isSetup: SharedFlow<Boolean> = _isSetup.asSharedFlow()

    private val _distro = MutableSharedFlow<String>(replay = 1)
    val distro: SharedFlow<String> = _distro.asSharedFlow()

    private val scope = CoroutineScope(Dispatchers.Default + Job())

    init {
        _isSetup.value = downloader.isRootfsUnpacked()
        _distro.value = "alpine"
    }

    fun setDistro(distro: Distro) {
        manager.setDistro(distro)
        _distro.value = distro.name.lowercase()
    }

    fun setupLinux(onComplete: () -> Unit = {}) {
        val info = manager.rootfsInfo()
        scope.launch {
            try {
                _status.value = "Downloading rootfs…"
                downloader.downloadAndUnpack(info) { progress, status ->
                    _progress.value = progress
                    _status.value = status
                }
                _isSetup.value = true
                _status.value = "Linux environment ready"
                onComplete()
            } catch (e: Exception) {
                _status.value = "Error: ${e.message}"
                _progress.value = 0.0
            }
        }
    }

    fun launchShell(projectPath: String): ProotSession {
        val sessionId = "session_${System.currentTimeMillis()}"
        val session = sessionManager.createSession(sessionId, projectPath)
        val env = mapOf(
            "HOME" to "/root",
            "PATH" to "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
            "TERM" to "xterm-256color",
            "LANG" to "C.UTF-8",
            "TMPDIR" to "/tmp",
            "WORKSPACE" to "/workspace"
        )
        session.start(env)
        return session
    }

    fun destroyAllSessions() {
        sessionManager.destroyAll()
    }

    fun getProotPath(): String = manager.getProotPath()
    fun isProotAvailable(): Boolean = manager.isProotAvailable()
}

enum class SetupStep {
    WELCOME, DOWNLOADING, VERIFYING, UNPACKING, COMPLETE, ERROR
}
