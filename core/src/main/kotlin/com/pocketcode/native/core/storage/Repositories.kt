package com.pocketcode.native.core.storage

import android.content.Context
import com.pocketcode.native.core.model.RecentProject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class RecentProjectsRepository(private val database: AppDatabase) {

    suspend fun insert(project: RecentProject) {
        val existing = database.recentProjectDao().getByPath(project.path)
        if (existing != null) {
            database.recentProjectDao().update(
                existing.copy(lastOpened = project.lastOpened, fileCount = project.fileCount)
            )
        } else {
            database.recentProjectDao().insert(project)
        }
    }

    suspend fun delete(path: String) {
        val project = database.recentProjectDao().getByPath(path)
        if (project != null) {
            database.recentProjectDao().delete(project)
        }
    }

    suspend fun getAll(): List<RecentProject> = database.recentProjectDao().getAll()

    fun getAllFlow(): Flow<List<RecentProject>> = flow {
        emit(database.recentProjectDao().getAll())
    }
}

class RunConfigurationRepository(private val database: AppDatabase) {

    suspend fun insert(config: RunConfiguration) {
        database.runConfigurationDao().insert(config)
    }

    suspend fun delete(projectPath: String) {
        database.runConfigurationDao().delete(projectPath)
    }

    suspend fun getByProjectPath(projectPath: String): RunConfiguration? =
        database.runConfigurationDao().getByProjectPath(projectPath)

    suspend fun getAll(): List<RunConfiguration> = database.runConfigurationDao().getAll()
}
