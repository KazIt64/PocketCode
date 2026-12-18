package com.pocketcode.native.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo
import java.time.Instant

@Entity(tableName = "recent_projects")
data class RecentProject(
    @PrimaryKey val path: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "last_opened") val lastOpened: Long = Instant.now().toEpochMilli(),
    @ColumnInfo(name = "file_count") val fileCount: Int = 0
)

@Entity(tableName = "run_configurations")
data class RunConfiguration(
    @PrimaryKey val projectPath: String,
    @ColumnInfo(name = "file_extension") val fileExtension: String,
    @ColumnInfo(name = "command") val command: String,
    @ColumnInfo(name = "working_dir") val workingDir: String = "/workspace"
)

data class LanguagePack(
    val id: String,
    val name: String,
    val packageName: String,
    val installCommand: String,
    val checkCommand: String,
    val runCommandTemplate: String,
    val extensions: List<String>,
    val isInstalled: Boolean = false
)

data class RootfsInfo(
    val distro: String,
    val url: String,
    val sha256: String,
    val sizeBytes: Long,
    val arch: String
)

/** Represents a file or folder in the project tree. */
data class FileItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long = 0,
    val lastModified: Long = 0,
    val children: List<FileItem> = emptyList(),
    val isExpanded: Boolean = false
)

/** The result of running a command in the terminal. */
data class RunResult(
    val exitCode: Int?,
    val output: String,
    val error: String,
    val finished: Boolean
)
