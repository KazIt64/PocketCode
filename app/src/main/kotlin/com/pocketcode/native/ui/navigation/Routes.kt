package com.pocketcode.native.ui.navigation

import androidx.navigation.NavHostController

sealed class Route {
    object Setup : Route()
    data class Editor(val projectPath: String) : Route()
    data class Terminal(val projectPath: String) : Route()
    object Settings : Route()
    object LanguagePacks : Route()
}
