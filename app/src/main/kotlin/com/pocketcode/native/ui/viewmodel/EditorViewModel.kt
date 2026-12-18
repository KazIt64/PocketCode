package com.pocketcode.native.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pocketcode.native.core.storage.AppDatabase
import com.pocketcode.native.core.storage.RecentProjectsRepository
import com.pocketcode.native.core.storage.RunConfigurationRepository
import com.pocketcode.native.core.model.RecentProject
import com.pocketcode.native.core.model.RunConfiguration
import com.pocketcode.native.core.util.PathUtils
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

class EditorViewModel @Inject constructor(
    private val database: AppDatabase
) : ViewModel() {

    private val recentProjectsRepo = RecentProjectsRepository(database)
    private val runConfigRepo = RunConfigurationRepository(database)

    fun openProject(path: String, name: String) {
        viewModelScope.launch {
            val existing = recentProjectsRepo.getAll().firstOrNull { it.path == path }
            val project = if (existing != null) {
                existing.copy(lastOpened = System.currentTimeMillis())
            } else {
                RecentProject(
                    path = path,
                    name = name,
                    lastOpened = System.currentTimeMillis(),
                    fileCount = File(path).listFiles()?.size ?: 0
                )
            }
            recentProjectsRepo.insert(project)
        }
    }

    fun getRecentProjects(): List<RecentProject> = recentProjectsRepo.getAll()

    fun getRunConfig(projectPath: String): RunConfiguration? = runConfigRepo.getByProjectPath(projectPath)

    fun saveRunConfig(config: RunConfiguration) {
        viewModelScope.launch {
            runConfigRepo.insert(config)
        }
    }

    fun defaultRunCommandFor(extension: String): String = PathUtils.defaultRunCommandFor(extension)
}
