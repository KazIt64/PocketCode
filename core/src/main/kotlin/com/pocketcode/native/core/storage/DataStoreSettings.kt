package com.pocketcode.native.core.storage

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.context.createDataStore
import androidx.datastore.preferences.core.SharedPreferencesMigration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object DataStoreSettings {
    private const val FILE_NAME = "pocketcode_settings"

    private val Context.dataStore by createDataStore(
        name = FILE_NAME,
        produceMigrations = { context ->
            listOf(SharedPreferencesMigration(context, listOf(FILE_NAME)))
        }
    )

    private val Context.themeMode by preferencesKey<Int>("theme_mode") // 0=system,1=light,2=dark
    private val Context.distribution by preferencesKey<String>("distribution") // "alpine","debian"
    private val Context.rootfsSize by preferencesKey<Long>("rootfs_size")
    private val Context.networkEnabled by preferencesKey<Boolean>("network_enabled") ?: true
    private val Context.fontSize by preferencesKey<Float>("font_size") ?: 16f
    private val Context.wordWrap by preferencesKey<Boolean>("word_wrap") ?: true
    private val Context.lineNumbers by preferencesKey<Boolean>("line_numbers") ?: true
    private val Context.autoSave by preferencesKey<Boolean>("auto_save") ?: true
    private val Context.lastDistro by preferencesKey<String>("last_distro") ?: "alpine"

    suspend fun <T> Context.get(key: androidx.datastore.preferences.core.PreferencesKey<T>): T =
        this.dataStore.data.first().getValue(key)

    suspend fun <T> Context.set(key: androidx.datastore.preferences.core.PreferencesKey<T>, value: T) {
        this.dataStore.edit { it[key] = value }
    }

    // Theme mode
    suspend fun Context.getThemeMode(): Int = get(this.themeMode)
    suspend fun Context.setThemeMode(value: Int) = set(this.themeMode, value)

    // Distribution
    suspend fun Context.getDistribution(): String = get(this.distribution)
    suspend fun Context.setDistribution(value: String) = set(this.distribution, value)

    // Rootfs size
    suspend fun Context.getRootfsSize(): Long = get(this.rootfsSize)
    suspend fun Context.setRootfsSize(value: Long) = set(this.rootfsSize, value)

    // Network
    suspend fun Context.isNetworkEnabled(): Boolean = get(this.networkEnabled)
    suspend fun Context.setNetworkEnabled(value: Boolean) = set(this.networkEnabled, value)

    // Font size
    suspend fun Context.getFontSize(): Float = get(this.fontSize)
    suspend fun Context.setFontSize(value: Float) = set(this.fontSize, value)

    // Word wrap
    suspend fun Context.getWordWrap(): Boolean = get(this.wordWrap)
    suspend fun Context.setWordWrap(value: Boolean) = set(this.wordWrap, value)

    // Line numbers
    suspend fun Context.getLineNumbers(): Boolean = get(this.lineNumbers)
    suspend fun Context.setLineNumbers(value: Boolean) = set(this.lineNumbers, value)

    // Auto save
    suspend fun Context.getAutoSave(): Boolean = get(this.autoSave)
    suspend fun Context.setAutoSave(value: Boolean) = set(this.autoSave, value)

    // Last distro
    suspend fun Context.getLastDistro(): String = get(this.lastDistro)
    suspend fun Context.setLastDistro(value: String) = set(this.lastDistro, value)
}
