package com.pocketcode.native.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.pocketcode.native.linux.LinuxEnvironmentManager
import com.pocketcode.native.linux.ProotSessionManager
import com.pocketcode.native.linux.LinuxEnvironmentState
import com.pocketcode.native.linux.RootfsDownloader
import javax.inject.Inject

class LinuxViewModel @Inject constructor(
    private val context: Context,
    private val manager: LinuxEnvironmentManager,
    private val downloader: RootfsDownloader,
    private val sessionManager: ProotSessionManager
) : ViewModel() {

    val state = LinuxEnvironmentState(
        context = context,
        manager = manager,
        downloader = downloader,
        sessionManager = sessionManager
    )

    fun setupLinux() {
        state.setupLinux()
    }

    fun launchShell(projectPath: String) = state.launchShell(projectPath)
}
