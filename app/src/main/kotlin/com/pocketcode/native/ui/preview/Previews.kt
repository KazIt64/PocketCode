@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.pocketcode.native.ui.preview

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.pocketcode.native.theme.PocketCodeTheme
import com.pocketcode.native.theme.ThemeMode

@Composable
fun PocketCodePreviewContent() {
    PocketCodeTheme(themeMode = ThemeMode.DARCULA) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Text(text = "Pocket Code - Darcula Theme")
        }
    }
}

@Preview(showBackground = true, name = "Compact Phone 360x640")
@Composable
fun PreviewCompactPhone() {
    PocketCodePreviewContent()
}

@Preview(showBackground = true, name = "Tall Phone 412x915", widthDp = 412, heightDp = 915)
@Composable
fun PreviewTallPhone() {
    PocketCodePreviewContent()
}

@Preview(showBackground = true, name = "Foldable 673x841", widthDp = 673, heightDp = 841)
@Composable
fun PreviewFoldable() {
    PocketCodePreviewContent()
}

@Preview(showBackground = true, name = "Tablet Portrait 800x1280", widthDp = 800, heightDp = 1280)
@Composable
fun PreviewTabletPortrait() {
    PocketCodePreviewContent()
}

@Preview(showBackground = true, name = "Tablet Landscape 1280x800", widthDp = 1280, heightDp = 800)
@Composable
fun PreviewTabletLandscape() {
    PocketCodePreviewContent()
}

@Preview(showBackground = true, name = "IntelliJ Light Theme")
@Composable
fun PreviewLightTheme() {
    PocketCodeTheme(themeMode = ThemeMode.INTELLIJ_LIGHT) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Text(text = "Pocket Code - IntelliJ Light")
        }
    }
}
