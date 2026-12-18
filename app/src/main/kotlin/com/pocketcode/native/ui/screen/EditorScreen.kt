package com.pocketcode.native.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pocketcode.native.editor.SoraEditor
import com.pocketcode.native.editor.LanguageSupport
import com.pocketcode.native.editor.CodeSnippets
import com.pocketcode.native.editor.expandAbbreviation
import com.pocketcode.native.editor.formatCode
import com.pocketcode.native.linux.LinuxEnvironmentManager
import com.pocketcode.native.linux.ProotSession
import com.pocketcode.native.linux.ProotSessionManager
import com.pocketcode.native.project.ProjectManager
import com.pocketcode.native.core.model.FileItem
import com.pocketcode.native.core.util.PathUtils
import java.io.File
import androidx.compose.ui.platform.LocalContext

@Composable
fun EditorScreen(
    navController: NavHostController,
    projectManager: ProjectManager,
    linuxManager: LinuxEnvironmentManager,
    sessionManager: ProotSessionManager
) {
    val context = LocalContext.current
    val currentFile = remember { mutableStateOf<String?>(null) }
    val fileContent = remember { mutableStateOf("") }
    val isTerminalOpen = remember { mutableStateOf(false) }
    val selectedFileItem = remember { mutableStateOf<FileItem?>(null) }
    var isFindOpen by remember { mutableStateOf(false) }
    var findText by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var showSnippets by remember { mutableStateOf(false) }

    val projectDir = remember {
        val projects = projectManager.listProjects()
        if (projects.isNotEmpty()) projects[0]
        else projectManager.createProject("MyProject")
    }

    val terminalSession = remember {
        ProotSession("editor_terminal", linuxManager, projectDir.absolutePath)
    }

    val currentExtension = remember {
        if (currentFile.value != null) {
            LanguageSupport.extensionForFileName(File(currentFile.value!!).name)
        } else ""
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Project tree (left)
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Text(
                    text = "Project",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                Divider()
                ProjectTree(
                    rootDir = projectDir,
                    onFileClick = { fileItem ->
                        if (!fileItem.isDirectory) {
                            selectedFileItem.value = fileItem
                            currentFile.value = fileItem.path
                            fileContent.value = projectManager.readFile(File(fileItem.path))
                        }
                    }
                )
            }

            // Editor + terminal (right)
            Column(
                modifier = Modifier.weight(1f).fillMaxSize()
            ) {
                // Editor toolbar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp).height(40.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    if (currentFile.value != null) {
                        Text(
                            text = File(currentFile.value!!).name,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "  •  $currentExtension",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                    }

                    // Find/Replace
                    IconButton(onClick = { isFindOpen = !isFindOpen }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Search,
                            contentDescription = "Find",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Format
                    IconButton(onClick = {
                        if (currentFile.value != null && currentExtension.isNotEmpty()) {
                            fileContent.value = formatCode(fileContent.value, currentExtension)
                        }
                    }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.FormatAlignLeft,
                            contentDescription = "Format",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Snippets
                    IconButton(onClick = { showSnippets = !showSnippets }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Code,
                            contentDescription = "Snippets",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Terminal toggle
                    IconButton(onClick = { isTerminalOpen.value = !isTerminalOpen.value }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.Terminal,
                            contentDescription = "Toggle terminal",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Run
                    TextButton(onClick = {
                        terminalSession.start()
                        terminalSession.writeLine("echo 'Hello from Pocket Code'")
                    }) {
                        Text(text = "Run")
                    }
                }

                // Find/Replace bar
                if (isFindOpen) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = findText,
                                onValueChange = { findText = it },
                                label = { Text(text = "Find") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            OutlinedTextField(
                                value = replaceText,
                                onValueChange = { replaceText = it },
                                label = { Text(text = "Replace") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            TextButton(onClick = { }) {
                                Text(text = "Replace All")
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            IconButton(onClick = { isFindOpen = false }) {
                                Icon(
                                    imageVector = androidx.compose.material.icons.Icons.Default.Close,
                                    contentDescription = "Close find",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Snippets bar
                if (showSnippets) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        items(CodeSnippets.getAllAbbreviations()) { abbrev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .clickable {
                                        // Insert snippet at cursor - would need editor integration
                                        showSnippets = false
                                    }
                            ) {
                                Text(
                                    text = abbrev,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                    )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = CodeSnippets.getSnippet(abbrev)?.take(30) ?: "",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                }

                // Editor area
                if (currentFile.value != null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SoraEditor(
                            text = fileContent.value,
                            onTextChange = { fileContent.value = it },
                            languageId = LanguageSupport.languageIdForExtension(currentExtension),
                            darkTheme = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Text(
                            text = "No file selected. Open a file from the project tree.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }

                // Terminal (bottom, collapsible)
                if (isTerminalOpen.value) {
                    Column(
                        modifier = Modifier
                            .height(200.dp)
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Text(text = "Terminal", style = MaterialTheme.typography.titleSmall)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Terminal session ready. Use the Terminal screen for full PTY access.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

private fun Divider() {
    androidx.compose.foundation.layout.Spacer(
        modifier = Modifier.fillMaxWidth().height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

/**
 * Project tree — expandable folder tree with file click.
 */
@Composable
fun ProjectTree(
    rootDir: File,
    onFileClick: (FileItem) -> Unit
) {
    val items = remember { buildTree(rootDir) }
    androidx.compose.foundation.lazy.LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(items) { index, item ->
            ProjectTreeItem(
                item = item,
                onClick = { onFileClick(item) }
            )
        }
    }
}

private fun buildTree(dir: File): List<FileItem> {
    val files = dir.listFiles() ?: return emptyList()
    return files.map { f ->
        FileItem(
            path = f.absolutePath,
            name = f.name,
            isDirectory = f.isDirectory,
            size = if (f.isDirectory) 0 else f.length(),
            lastModified = f.lastModified()
        )
    }.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
}

@Composable
fun ProjectTreeItem(
    item: FileItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp)
            .clickable { onClick() }
    ) {
        if (item.isDirectory) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.Folder,
                contentDescription = "Folder",
                tint = Color(0xFFA9B7C6)
            )
        } else {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Default.InsertDriveFile,
                contentDescription = "File",
                tint = Color(0xFFA9B7C6)
            )
        }
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 4.dp).weight(1f)
        )
    }
}
