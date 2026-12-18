package com.pocketcode.native.core.storage

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pocketcode.native.core.model.RecentProject
import com.pocketcode.native.core.model.RunConfiguration

@Dao
interface RecentProjectDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: RecentProject)

    @Update
    suspend fun update(project: RecentProject)

    @Delete
    suspend fun delete(project: RecentProject)

    @Query("SELECT * FROM recent_projects ORDER BY last_opened DESC")
    suspend fun getAll(): List<RecentProject>

    @Query("SELECT * FROM recent_projects WHERE path = :path")
    suspend fun getByPath(path: String): RecentProject?
}

@Dao
interface RunConfigurationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(config: RunConfiguration)

    @Update
    suspend fun update(config: RunConfiguration)

    @Query("DELETE FROM run_configurations WHERE projectPath = :projectPath")
    suspend fun delete(projectPath: String)

    @Query("SELECT * FROM run_configurations WHERE projectPath = :projectPath")
    suspend fun getByProjectPath(projectPath: String): RunConfiguration?

    @Query("SELECT * FROM run_configurations")
    suspend fun getAll(): List<RunConfiguration>
}

@Database(
    entities = [RecentProject::class, RunConfiguration::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recentProjectDao(): RecentProjectDao
    abstract fun runConfigurationDao(): RunConfigurationDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pocketcode_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
