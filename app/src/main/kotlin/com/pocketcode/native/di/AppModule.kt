package com.pocketcode.native.di

import android.app.Application
import android.content.Context
import com.pocketcode.native.core.storage.AppDatabase
import com.pocketcode.native.linux.LinuxEnvironmentManager
import com.pocketcode.native.linux.ProotSessionManager
import com.pocketcode.native.linux.RootfsDownloader
import com.pocketcode.native.project.ProjectManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @ApplicationContext
    fun provideContext(app: Application): Context = app

    @Provides
    fun provideProjectManager(@ApplicationContext context: Context): ProjectManager {
        return ProjectManager(context)
    }

    @Provides
    fun provideLinuxManager(@ApplicationContext context: Context): LinuxEnvironmentManager {
        return LinuxEnvironmentManager(context)
    }

    @Provides
    fun provideRootfsDownloader(@ApplicationContext context: Context): RootfsDownloader {
        return RootfsDownloader(context)
    }

    @Provides
    fun provideSessionManager(manager: LinuxEnvironmentManager): ProotSessionManager {
        return ProotSessionManager(manager)
    }

    @Provides
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }
}
