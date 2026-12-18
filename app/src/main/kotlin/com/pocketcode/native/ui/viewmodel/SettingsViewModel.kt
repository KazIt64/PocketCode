package com.pocketcode.native.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.pocketcode.native.core.storage.DataStoreSettings
import javax.inject.Inject
import android.content.Context

class SettingsViewModel @Inject constructor(
    private val context: Context
) : ViewModel() {

    fun getThemeMode(): Int = context.getThemeMode()
    fun setThemeMode(value: Int) = context.setThemeMode(value)
    fun getDistribution(): String = context.getDistribution()
    fun setDistribution(value: String) = context.setDistribution(value)
    fun isNetworkEnabled(): Boolean = context.isNetworkEnabled()
    fun setNetworkEnabled(value: Boolean) = context.setNetworkEnabled(value)
    fun getFontSize(): Float = context.getFontSize()
    fun setFontSize(value: Float) = context.setFontSize(value)
    fun getWordWrap(): Boolean = context.getWordWrap()
    fun setWordWrap(value: Boolean) = context.setWordWrap(value)
    fun getLineNumbers(): Boolean = context.getLineNumbers()
    fun setLineNumbers(value: Boolean) = context.setLineNumbers(value)
    fun getAutoSave(): Boolean = context.getAutoSave()
    fun setAutoSave(value: Boolean) = context.setAutoSave(value)
}
