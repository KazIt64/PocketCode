package com.pocketcode.native.linux

import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets

/**
 * Manages a single proot-based terminal session with its own PTY.
 * Provides methods to write input, read output, resize, send signals, and kill.
 */
class ProotSession(
    val sessionId: String,
    private val manager: LinuxEnvironmentManager,
    private val projectPath: String
) {

    private var process: Process? = null
    private var inputWriter: OutputStream? = null
    private var outputReader: InputStream? = null
    private var errorReader: InputStream? = null

    private val outputListener = MutableList<(String) -> Unit>()
    private val exitListener = MutableList<(Int) -> Unit>()

    private var isRunning = false
    private var exitCode: Int? = null

    fun start(env: Map<String, String> = emptyMap()) {
        val pb = manager.launchShell(projectPath, env)
        process = pb.start()
        inputWriter = process.outputStream
        outputReader = process.inputStream
        errorReader = process.errorStream

        isRunning = true

        // Read stdout in background
        java.lang.Thread {
            try {
                val buffer = ByteArray(4096)
                while (isRunning) {
                    val read = outputReader?.read(buffer) ?: -1
                    if (read == -1) break
                    val text = String(buffer.copyOfRange(0, read), StandardCharsets.UTF_8)
                    outputListener.forEach { it(text) }
                }
            } catch (e: Exception) {
                // stream closed
            } finally {
                isRunning = false
                exitCode = process?.waitFor()
                exitListener.forEach { it(exitCode ?: -1) }
            }
        }.start()

        // Read stderr in background
        java.lang.Thread {
            try {
                val buffer = ByteArray(4096)
                while (isRunning) {
                    val read = errorReader?.read(buffer) ?: -1
                    if (read == -1) break
                    val text = String(buffer.copyOfRange(0, read), StandardCharsets.UTF_8)
                    outputListener.forEach { it("[stderr] $text") }
                }
            } catch (e: Exception) {
                // stream closed
            }
        }.start()
    }

    fun writeInput(text: String) {
        inputWriter?.write(text.toByteArray(StandardCharsets.UTF_8))
        inputWriter?.flush()
    }

    fun writeLine(text: String) {
        writeInput(text + "\n")
    }

    fun resize(columns: Int, rows: Int) {
        // PTY resize would be handled via ioctl on the master fd.
        // With ProcessBuilder, we can't directly resize the PTY.
        // This is a placeholder — full PTY support requires a native PTY wrapper.
    }

    fun sendCtrlC() {
        writeInput("\u0003") // ETX / Ctrl+C
    }

    fun sendCtrlD() {
        writeInput("\u0004") // EOT / Ctrl+D
    }

    fun kill() {
        process?.destroyForcibly()
        isRunning = false
    }

    fun destroy() {
        kill()
    }

    fun isSessionRunning(): Boolean = isRunning

    fun getExitCode(): Int? = exitCode

    fun onOutput(listener: (String) -> Unit) {
        outputListener.add(listener)
    }

    fun onExit(listener: (Int) -> Unit) {
        exitListener.add(listener)
    }
}

/**
 * Manages multiple proot terminal sessions.
 */
class ProotSessionManager(private val manager: LinuxEnvironmentManager) {

    private val sessions = mutableMapOf<String, ProotSession>()

    fun createSession(sessionId: String, projectPath: String): ProotSession {
        sessions.remove(sessionId)?.destroy()
        val session = ProotSession(sessionId, manager, projectPath)
        sessions[sessionId] = session
        return session
    }

    fun getSession(sessionId: String): ProotSession? = sessions[sessionId]

    fun removeSession(sessionId: String) {
        sessions.remove(sessionId)?.destroy()
    }

    fun destroyAll() {
        sessions.values.forEach { it.destroy() }
        sessions.clear()
    }

    fun getActiveSessionCount(): Int = sessions.size
}
