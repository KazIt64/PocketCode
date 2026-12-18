package com.pocketcode.native.project

import android.content.Context
import java.io.File
import java.io.FileFilter
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.scheduleAtFixedRate
import kotlin.concurrent.thread

/**
 * Manages project folders in app-private storage.
 * Provides file tree operations: create, rename, move, delete, read, write.
 */
class ProjectManager(private val context: Context) {

    private val projectsDir: File
        get() = File(context.filesDir, "projects")

    init {
        projectsDir.mkdirs()
    }

    fun getProjectsDir(): File = projectsDir

    fun listProjects(): List<File> {
        return projectsDir.listFiles { f -> f.isDirectory }?.sortedBy { it.name } ?: emptyList()
    }

    fun createProject(name: String): File {
        val projectDir = File(projectsDir, name)
        projectDir.mkdirs()
        return projectDir
    }

    fun deleteProject(projectDir: File): Boolean {
        return deleteRecursively(projectDir)
    }

    fun renameProject(projectDir: File, newName: String): Boolean {
        val newDir = File(projectsDir, newName)
        return projectDir.renameTo(newDir)
    }

    /**
     * Lists files in a directory, sorted with folders first.
     */
    fun listDirectory(dir: File): List<FileItem> {
        val files = dir.listFiles(FileFilter { f -> true }) ?: return emptyList()
        return files.map { f ->
            FileItem(
                path = f.absolutePath,
                name = f.name,
                isDirectory = f.isDirectory,
                size = if (f.isDirectory) 0 else f.length(),
                lastModified = f.lastModified()
            )
        }.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
    }

    fun readFile(file: File): String {
        return file.readText()
    }

    fun writeFile(file: File, content: String) {
        file.parentFile.mkdirs()
        file.writeText(content)
    }

    fun createFile(parent: File, name: String): File {
        val file = File(parent, name)
        file.createNewFile()
        return file
    }

    fun createFolder(parent: File, name: String): File {
        val folder = File(parent, name)
        folder.mkdirs()
        return folder
    }

    fun renameFile(file: File, newName: String): Boolean {
        val newFile = File(file.parentFile, newName)
        return file.renameTo(newFile)
    }

    fun deleteFile(file: File): Boolean {
        return if (file.isDirectory) deleteRecursively(file) else file.delete()
    }

    fun moveFile(file: File, destinationDir: File): Boolean {
        val newFile = File(destinationDir, file.name)
        return file.renameTo(newFile)
    }

    private fun deleteRecursively(file: File): Boolean {
        val files = file.listFiles() ?: emptyList()
        for (child in files) {
            if (child.isDirectory) {
                deleteRecursively(child)
            } else {
                child.delete()
            }
        }
        return file.delete()
    }

    fun getWorkspaceDir(projectPath: String): File {
        return File(projectPath)
    }
}

/**
 * Watches a directory for changes and notifies listeners.
 * Uses polling on Android since FileObserver can be unreliable across API levels.
 */
class FileWatcher(
    private val directory: File,
    private val intervalMs: Long = 2000
) {

    private val listeners = ConcurrentHashMap<String, (changedFile: File) -> Unit>()
    private var lastModifiedMap = ConcurrentHashMap<String, Long>()
    private var job: java.util.concurrent.ScheduledFuture<?>? = null

    fun addListener(id: String, listener: (changedFile: File) -> Unit) {
        listeners[id] = listener
    }

    fun removeListener(id: String) {
        listeners.remove(id)
    }

    fun start() {
        stop()
        job = java.util.concurrent.Executors.newSingleThreadScheduledExecutor()
            .scheduleAtFixedRate({ poll() }, 0, intervalMs, java.util.concurrent.TimeUnit.MILLISECONDS)
    }

    fun stop() {
        job?.cancel(false)
        job = null
    }

    private fun poll() {
        val files = directory.listFiles() ?: return
        for (file in files) {
            val currentModified = file.lastModified()
            val previous = lastModifiedMap.put(file.absolutePath, currentModified)
            if (previous != null && previous != currentModified) {
                listeners.values.forEach { it(file) }
            }
        }
        // Handle deletions
        val currentPaths = files.map { it.absolutePath }.toSet()
        lastModifiedMap.keys.filter { it !in currentPaths }.forEach {
            lastModifiedMap.remove(it)
        }
    }
}
