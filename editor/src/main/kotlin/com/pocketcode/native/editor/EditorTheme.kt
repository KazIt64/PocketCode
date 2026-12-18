package com.pocketcode.native.editor

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Editor color theme — Darcula (dark, default) and IntelliJ Light.
 */
object EditorTheme {

    object Darcula {
        val background = 0xFF2B2B2B
        val surface = 0xFF3C3F41
        val editor = 0xFF2B2B2B
        val text = 0xFFA9B7C6
        val keyword = 0xFF569CD6
        val string = 0xFFCE9178
        val comment = 0xFF6A9955
        val function = 0xFFDCDCAA
        val type = 0xFF4EC9B0
        val number = 0xFFB5CEA8
        val lineNumber = 0xFF858585
        val bracketMatch = 0xFFFFD700
    }

    object IntelliJLight {
        val background = 0xFFFFFFFF
        val surface = 0xFFF0F0F0
        val editor = 0xFFFFFFFF
        val text = 0xFF000000
        val keyword = 0xFF0000FF
        val string = 0xFFA31515
        val comment = 0xFF008000
        val function = 0xFF795E26
        val type = 0xFF267F99
        val number = 0xFF098658
        val lineNumber = 0xFF808080
        val bracketMatch = 0xFFFF0000
    }

    @Composable
    fun EditorSurface(
        darkTheme: Boolean,
        content: @Composable () -> Unit
    ) {
        val color = if (darkTheme) Darcula else IntelliJLight
        Surface(
            color = androidx.compose.ui.graphics.Color(color.editor),
            contentColor = androidx.compose.ui.graphics.Color(color.text),
            modifier = Modifier.fillMaxSize(),
            content = content
        )
    }
}
