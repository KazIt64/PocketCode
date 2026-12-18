package com.pocketcode.native.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.pocketcode.native.linux.ProotSessionManager
import javax.inject.Inject

class TerminalViewModelWrapper @Inject constructor(
    private val sessionManager: ProotSessionManager
) : ViewModel() {

    fun destroyAllSessions() {
        sessionManager.destroyAll()
    }
}
