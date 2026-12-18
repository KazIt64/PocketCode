package com.pocketcode.app

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import java.io.File
import java.util.*
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    // UI Components
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var bottomNavigation: BottomNavigationView
    private lateinit var projectRecyclerView: RecyclerView
    private lateinit var editorText: androidx.appcompat.widget.AppCompatEditText
    private lateinit var terminalOutput: android.widget.TextView
    private lateinit var lineNumbers: android.widget.TextView

    // State
    private var currentFolderUri: Uri? = null
    private var currentFolderName: String = "No folder"
    private var currentFilePath: String? = null
    private var isDarkTheme: Boolean = true
    private val projectFiles: MutableList<FileItem> = mutableListOf()

    // Preferences
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPreferences = getSharedPreferences("pocketcode_prefs", Context.MODE_PRIVATE)
        isDarkTheme = sharedPreferences.getBoolean("theme_dark", true)
        applyTheme()

        setupViews()
        setupBottomNavigation()
        setupDrawer()
        setupEditor()
        setupEditorTextWatcher()

        // Handle intent if opened from file picker
        val intent = intent
        if (Intent.ACTION_VIEW == intent.action) {
            intent.data?.let { uri ->
                openFolderUri(uri)
            }
        }
    }

    private fun setupViews() {
        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)
        bottomNavigation = findViewById(R.id.bottomNavigation)
        projectRecyclerView = findViewById(R.id.projectRecyclerView)
        editorText = findViewById(R.id.editorText)
        terminalOutput = findViewById(R.id.terminalOutput)
        lineNumbers = findViewById(R.id.lineNumbers)

        projectRecyclerView.layoutManager = LinearLayoutManager(this)
        projectRecyclerView.adapter = ProjectAdapter(projectFiles) { file ->
            openFile(file)
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_files -> {
                    drawerLayout.openDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_search -> {
                    showSearchDialog()
                    true
                }
                R.id.nav_run -> {
                    runCurrentFile()
                    true
                }
                R.id.nav_settings -> {
                    showSettingsDialog()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupDrawer() {
        navigationView.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_open_folder -> {
                    openFolderPicker()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_new_file -> {
                    showNewFileDialog()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_new_folder -> {
                    showNewFolderDialog()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_close_folder -> {
                    closeFolder()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_theme -> {
                    toggleTheme()
                    drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                else -> false
            }
        }
    }

    private fun setupEditor() {
        editorText.isFocusable = true
        editorText.isFocusableInTouchMode = true
        editorText.isCursorVisible = true
        editorText.setSingleLine(false)

        editorText.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                editorText.post {
                    if (currentFilePath != null) {
                        editorText.setSelection(editorText.text.length)
                    }
                }
            }
        }

        setupKeyBar()
    }

    private fun setupKeyBar() {
        val keyBar = findViewById<android.view.View>(R.id.key_bar)

        // Tab key
        findViewById<android.widget.Button>(R.id.key_tab).setOnClickListener {
            insertText("    ")
        }

        // Parens
        findViewById<android.widget.Button>(R.id.key_paren_open).setOnClickListener {
            insertText("(")
        }
        findViewById<android.widget.Button>(R.id.key_paren_close).setOnClickListener {
            insertText(")")
        }

        // Braces
        findViewById<android.widget.Button>(R.id.key_brace_open).setOnClickListener {
            insertText("{")
        }
        findViewById<android.widget.Button>(R.id.key_brace_close).setOnClickListener {
            insertText("}")
        }

        // Brackets
        findViewById<android.widget.Button>(R.id.key_bracket_open).setOnClickListener {
            insertText("[")
        }
        findViewById<android.widget.Button>(R.id.key_bracket_close).setOnClickListener {
            insertText("]")
        }

        // Quote
        findViewById<android.widget.Button>(R.id.key_quote).setOnClickListener {
            insertText("\"")
        }

        // Semicolon
        findViewById<android.widget.Button>(R.id.key_semicolon).setOnClickListener {
            insertText(";")
        }

        // Comma
        findViewById<android.widget.Button>(R.id.key_comma).setOnClickListener {
            insertText(",")
        }

        // Period
        findViewById<android.widget.Button>(R.id.key_period).setOnClickListener {
            insertText(".")
        }
    }

    private fun insertText(text: String) {
        val start = editorText.selectionStart
        val end = editorText.selectionEnd
        val currentText = editorText.text.toString()
        val newText = currentText.substring(0, start) + text + currentText.substring(end)
        editorText.text = newText
        editorText.setSelection(start + text.length)
    }

    private fun applyTheme() {
        val themeResId = if (isDarkTheme) R.style.Theme_PocketCode else R.style.Theme_PocketCode_Light
        setTheme(themeResId)

        val bgColor = if (isDarkTheme) {
            ContextCompat.getColor(this, R.color.darcula_bg)
        } else {
            ContextCompat.getColor(this, R.color.light_bg)
        }
        val textColor = if (isDarkTheme) {
            ContextCompat.getColor(this, R.color.darcula_fg)
        } else {
            ContextCompat.getColor(this, R.color.light_fg)
        }

        editorText.setTextColor(textColor)
        editorText.setBackgroundColor(bgColor)
        window.decorView.setBackgroundColor(bgColor)
    }

    private fun toggleTheme() {
        isDarkTheme = !isDarkTheme
        sharedPreferences.edit().putBoolean("theme_dark", isDarkTheme).apply()
        applyTheme()
        recreate()
    }

    // --- Folder Operations ---
    private fun openFolderPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, REQUEST_OPEN_FOLDER)
    }

    private fun openFolderUri(uri: Uri) {
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        )
        currentFolderUri = uri
        currentFolderName = getFolderName(uri)
        sharedPreferences.edit().putString("last_folder_uri", uri.toString()).apply()
        loadProjectFiles()
        title = currentFolderName
        syncModeUI()
    }

    private fun getFolderName(uri: Uri): String {
        return try {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor?.let {
                val displayNameIndex = it.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                if (displayNameIndex >= 0) {
                    it.moveToFirst()
                    it.getString(displayNameIndex)
                } else {
                    "Folder"
                }
                it.close()
            } ?: "Folder"
        } catch (e: Exception) {
            "Folder"
        }
    }

    private fun loadProjectFiles() {
        projectFiles.clear()
        currentFolderUri?.let { uri ->
            loadFolderContents(uri, "")
        }
        projectRecyclerView.adapter?.notifyDataSetChanged()
    }

    private fun loadFolderContents(treeUri: Uri, parentPath: String) {
        val documentUri = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentPath)
        val cursor = contentResolver.query(
            documentUri,
            arrayOf(
                android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE
            ),
            null, null, null
        )

        cursor?.use { cursor ->
            while (cursor.moveToNext()) {
                val docId = cursor.getString(cursor.getColumnIndex(
                    android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID)) ?: ""
                val displayName = cursor.getString(cursor.getColumnIndex(
                    android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME)) ?: ""
                val mimeType = cursor.getString(cursor.getColumnIndex(
                    android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE)) ?: ""

                val isDir = mimeType == android.provider.DocumentsContract.Document.MIME_TYPE_DIR
                val path = if (parentPath.isEmpty()) displayName else "$parentPath/$displayName"

                projectFiles.add(FileItem(displayName, isDir, docId, path))

                if (isDir) {
                    loadFolderContents(treeUri, path)
                }
            }
        }
    }

    private fun openFile(file: FileItem) {
        if (file.isDir) {
            return
        }

        currentFilePath = file.path
        title = file.name

        thread {
            val content = readFileFromUri(currentFolderUri!!, file.documentId)
            runOnUiThread {
                editorText.text = content
                editorText.setSelection(editorText.text.length)
                applySyntaxHighlighting(file.name)
                updateLineNumbers(content)
                syncModeUI()
            }
        }
    }

    private fun applySyntaxHighlighting(fileName: String) {
        val ext = fileName.substringAfterLast(".")
        val highlighted = SyntaxHighlighter.highlight(editorText.text.toString(), ext)
        editorText.text = highlighted
        editorText.setSelection(editorText.text.length)
    }

    private fun setupEditorTextWatcher() {
        editorText.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (s != null && currentFilePath != null) {
                    val ext = currentFilePath?.substringAfterLast(".") ?: ""
                    val highlighted = SyntaxHighlighter.highlight(s.toString(), ext)
                    editorText.setText(highlighted)
                    editorText.setSelection(s.length)
                    updateLineNumbers(s.toString())
                }
            }
        })
    }

    private fun updateLineNumbers(text: String) {
        val lineCount = text.lineCount()
        val sb = StringBuilder()
        for (i in 1..lineCount) {
            sb.append(i.toString())
            sb.append('\n')
        }
        lineNumbers.text = sb.toString()
    }

    private fun readFileFromUri(treeUri: Uri, docId: String): String {
        val docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        return contentResolver.openInputStream(docUri)?.use { input ->
            input.bufferedReader().use { reader ->
                reader.readText()
            }
        } ?: ""
    }

    private fun syncModeUI() {
        val hasFolder = currentFolderUri != null
        val hasFile = currentFilePath != null

        bottomNavigation.menu.findItem(R.id.nav_run).isEnabled = hasFile

        title = if (hasFile) currentFilePath?.let { it.substringAfterLast("/") } else currentFolderName
    }

    private fun closeFolder() {
        currentFolderUri = null
        currentFolderName = "No folder"
        currentFilePath = null
        projectFiles.clear()
        projectRecyclerView.adapter?.notifyDataSetChanged()
        editorText.text = ""
        title = "Pocket Code"
        sharedPreferences.edit().remove("last_folder_uri").apply()
        syncModeUI()
    }

    // --- File Operations ---
    private fun runCurrentFile() {
        currentFilePath ?: return
        val content = editorText.text.toString()
        val fileName = currentFilePath?.substringAfterLast("/") ?: "file"

        val runDialog = RunDialog(this)

        when {
            fileName.endsWith(".js") || fileName.endsWith(".ts") || fileName.endsWith(".jsx") ||
                fileName.endsWith(".tsx") -> {
                runDialog.show("Run JavaScript", content) { code ->
                    runJavaScript(code)
                }
            }
            fileName.endsWith(".py") -> {
                runDialog.show("Run Python", content) { code ->
                    runPython(code)
                }
            }
            fileName.endsWith(".html") -> {
                runDialog.show("Run HTML", content) { code ->
                    runHtml(code)
                }
            }
            else -> {
                Toast.makeText(this, "Run not supported for this file type", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveCurrentFile() {
        currentFilePath ?: return
        val content = editorText.text.toString()

        thread {
            val docId = findDocIdByPath(currentFilePath!!)
            if (docId != null) {
                writeFileToUri(currentFolderUri!!, docId, content)
                runOnUiThread {
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this, "Save failed: file not found", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun findDocIdByPath(path: String): String? {
        return projectFiles.firstOrNull { it.path == path }?.documentId
    }

    private fun writeFileToUri(treeUri: Uri, docId: String, content: String) {
        val docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        contentResolver.openOutputStream(docUri)?.use { output ->
            output.write(content.toByteArray())
        }
    }

    // --- Dialogs ---
    private fun showNewFileDialog() {
        AlertDialog.Builder(this)
            .setTitle("New File")
            .setView(
                EditText(this).apply {
                    setHint("Enter file name (e.g., main.js)")
                }
            ).run { dialog ->
                val editText = findViewById<EditText>(R.id.editText)
                setPositiveButton("Create") { _, _ ->
                    val name = editText.text.toString().trim()
                    if (name.isNotEmpty()) {
                        createNewFile(name)
                    }
                }
                setNegativeButton("Cancel", null)
                show()
            }
    }

    private fun createNewFile(name: String) {
        currentFolderUri ?: return

        val docId = createDocument(currentFolderUri!!, name, false)
        if (docId != null) {
            val path = if (currentFolderName == "No folder") name else "$currentFolderName/$name"
            projectFiles.add(FileItem(name, false, docId, path))
            projectRecyclerView.adapter?.notifyDataSetChanged()
            openFile(FileItem(name, false, docId, path))
        } else {
            Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun renameFile(file: FileItem) {
        AlertDialog.Builder(this)
            .setTitle("Rename File")
            .setView(
                EditText(this).apply {
                    setHint(file.name)
                    setText(file.name)
                    setSelection(file.name.length)
                }
            )
            .setPositiveButton("Rename") { _, _ ->
                val newName = editText.text.toString().trim()
                if (newName.isNotEmpty() && newName != file.name) {
                    renameFileDocument(file, newName)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun renameFileDocument(file: FileItem, newName: String) {
        val docId = file.documentId
        try {
            val docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(currentFolderUri!!, file.documentId)
            android.provider.DocumentsContract.renameDocument(contentResolver, docUri, newName)
            
            // Update the file item
            val idx = projectFiles.indexOfFirst { it.documentId == docId }
            if (idx != -1) {
                val newPath = if (currentFolderName == "No folder") newName else "$currentFolderName/$newName"
                projectFiles[idx] = FileItem(newName, file.isDir, docId, newPath)
                projectRecyclerView.adapter?.notifyItemChanged(idx)
                
                // If this is the active file, update references
                if (currentFilePath == file.path) {
                    S.active = newPath
                    title = newName
                }
            }
            
            Toast.makeText(this, "Renamed to $newName", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            toast("Rename failed")
        }
    }

    private fun deleteFile(file: FileItem) {
        AlertDialog.Builder(this)
            .setTitle("Delete ${file.name}?")
            .setMessage("This cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                deleteFileDocument(file)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteFileDocument(file: FileItem) {
        try {
            android.provider.DocumentsContract.deleteDocument(contentResolver, file.documentId)
            
            projectFiles.removeAll { it.documentId == file.documentId }
            projectRecyclerView.adapter?.notifyDataSetChanged()
            
            // If deleting active file, clear editor
            if (currentFilePath == file.path) {
                S.active = null
                editorText.text = ""
                title = currentFolderName
            }
            
            Toast.makeText(this, "Deleted ${file.name}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
            toast("Delete failed")
        }
    }

    private fun createDocument(treeUri: Uri, name: String, isDir: Boolean): String? {
        val mimeType = if (isDir) {
            android.provider.DocumentsContract.Document.MIME_TYPE_DIR
        } else {
            "*/*"
        }
        return try {
            val createdUri = android.provider.DocumentsContract.createDocument(
                contentResolver,
                android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, ""),
                mimeType,
                name
            )
            android.provider.DocumentsContract.getDocumentId(createdUri)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun showSearchDialog() {
        AlertDialog.Builder(this)
            .setTitle("Search")
            .setMessage("Search feature coming soon")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("Settings")
            .setItems(arrayOf("Theme: ${if (isDarkTheme) "Dark" else "Light"}", "Clear Recent Projects")) { _, which ->
                when (which) {
                    0 -> toggleTheme()
                    1 -> sharedPreferences.edit().remove("last_folder_uri").apply()
                }
            }
            .show()
    }

    private fun showNewFolderDialog() {
        AlertDialog.Builder(this)
            .setTitle("New Folder")
            .setView(
                EditText(this).apply {
                    setHint("Enter folder name")
                }
            ).run { dialog ->
                val editText = findViewById<EditText>(R.id.editText)
                setPositiveButton("Create") { _, _ ->
                    val name = editText.text.toString().trim()
                    if (name.isNotEmpty()) {
                        createNewFolder(name)
                    }
                }
                setNegativeButton("Cancel", null)
                show()
            }
    }

    private fun createNewFolder(name: String) {
        currentFolderUri ?: return

        val docId = createDocument(currentFolderUri!!, name, true)
        if (docId != null) {
            val path = if (currentFolderName == "No folder") name else "$currentFolderName/$name"
            projectFiles.add(FileItem(name, true, docId, path))
            projectRecyclerView.adapter?.notifyDataSetChanged()
        } else {
            Toast.makeText(this, "Failed to create folder", Toast.LENGTH_SHORT).show()
        }
    }

    private fun runJavaScript(code: String) {
        runCodeInTerminal(code, "javascript", "node")
    }

    private fun runPython(code: String) {
        runCodeInTerminal(code, "python", "python")
    }

    private fun runHtml(code: String) {
        RunDialog(this).showOutput("HTML Preview", """
<html>
<head><title>Preview</title></head>
<body>
<h1>HTML Preview</h1>
<pre>${code}</pre>
</body>
</html>

Note: HTML preview requires WebView integration.
        """.trimIndent())
    }

    private fun runCodeInTerminal(code: String, lang: String, cmd: String) {
        // Write code to temp file
        val fileName = when (lang) {
            "javascript" -> "main.js"
            "python" -> "main.py"
            else -> "main.txt"
        }

        thread {
            try {
                val tempDir = externalCacheDir ?: cacheDir
                val scriptFile = File(tempDir, fileName)
                scriptFile.writeText(code)

                // Run via Termux intent
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setPackage("com.termux")
                    setData(Uri.fromFile(scriptFile))
                    putExtra(Intent.EXTRA_TEXT, "cd /sdcard/Download && $cmd $fileName")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(intent)

                runOnUiThread {
                    terminalOutput.visibility = android.view.View.VISIBLE
                    terminalOutput.text = "Running $lang file: $fileName\n\nCommand: $cmd $fileName\n\nOutput:\n---\n"
                }

                // Wait a bit then check output
                thread {
                    Thread.sleep(3000)
                    runOnUiThread {
                        terminalOutput.append("\n\n[Output captured - check terminal app for full output]")
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    toast("Error running file: ${e.message}")
                }
            }
        }
    }

    // ---- Import/Export Functions ----
    private fun importFilesFromZip() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "application/zip"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, REQUEST_IMPORT_ZIP)
    }

    private fun exportProjectToZip() {
        thread {
            try {
                val tempDir = externalCacheDir ?: cacheDir
                val zipFile = File(tempDir, "pocket-code-export-${System.currentTimeMillis()}.zip")

                val zipOut = java.util.zip.ZipOutputStream(java.io.FileOutputStream(zipFile))

                for (file in projectFiles) {
                    if (!file.isDir) {
                        val content = readFileFromUri(currentFolderUri!!, file.documentId)
                        val entry = java.util.zip.ZipEntry(file.path)
                        zipOut.putNextEntry(entry)
                        zipOut.write(content.toByteArray())
                        zipOut.closeEntry()
                    }
                }

                zipOut.close()

                runOnUiThread {
                    toast("Exported project to: ${zipFile.path}")
                    
                    // Share the zip
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"
                        putExtra(Intent.EXTRA_STREAM, Uri.fromFile(zipFile))
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(intent, "Export project to..."))
                }
            } catch (e: Exception) {
                runOnUiThread {
                    toast("Export failed: ${e.message}")
                }
            }
        }
    }

    private fun importSingleFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, REQUEST_IMPORT_FILE)
    }

    private fun importFileUri(uri: Uri) {
        try {
            val fileName = Uri.parse(uri).lastPathSegment ?: "imported-file"
            val data = contentResolver.openInputStream(uri)?.use { it.readBytes() }

            if (data != null) {
                val targetPath = "$currentFolderName/$fileName"
                val docId = createDocument(currentFolderUri!!, fileName, false)
                if (docId != null) {
                    writeFileToUri(currentFolderUri!!, docId, String(data, Charsets.UTF_8))
                    projectFiles.add(FileItem(fileName, false, docId, targetPath))
                    projectRecyclerView.adapter?.notifyDataSetChanged()
                    toast("Imported $fileName")
                } else {
                    toast("Failed to import file")
                }
            }
        } catch (e: Exception) {
            toast("Import failed: ${e.message}")
        }
    }

    private fun exportFileToUri(uri: Uri) {
        currentFilePath ?: return

        val docId = findDocIdByPath(currentFilePath)
        if (docId == null) {
            toast("Could not find file")
            return
        }

        try {
            val docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(currentFolderUri!!, docId)
            val data = contentResolver.openInputStream(docUri)?.use { it.readBytes() }

            if (data != null) {
                val outputUri = Uri.fromFile(java.io.File(uri.path))
                val outStream = contentResolver.openOutputStream(outputUri)
                outStream?.use { out ->
                    out.write(data)
                }
                toast("File exported successfully")
            }
        } catch (e: Exception) {
            toast("Export failed: ${e.message}")
        }
    }

    // ============================================================================
    // Menu Item Handlers
    // ==========================================================================

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: android.view.MenuItem): Boolean {
        when (item.itemId) {
            R.id.hdrProjNew -> {
                showNewFileDialog()
                true
            }
            R.id.action_import_zip -> {
                importFilesFromZip()
                true
            }
            R.id.action_export_zip -> {
                exportProjectToZip()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // ---- Import/Export Functions ----
    private fun importFilesFromZip() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "application/zip"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, REQUEST_IMPORT_ZIP)
    }

    private fun importZipFile(uri: Uri) {
        try {
            val tempDir = externalCacheDir ?: cacheDir
            val zipFile = File(tempDir, "import-${System.currentTimeMillis()}.zip")
            
            // Read zip file from URI
            val inputStream = contentResolver.openInputStream(uri)
            inputStream?.use { input ->
                scriptFile.writeBytes(input.readBytes())
            }
        } catch (e: Exception) {
            toast("Failed to read zip: ${e.message}")
            return
        }

        // Extract zip
        thread {
            try {
                val zipFile = File(externalCacheDir ?: cacheDir, "import.zip")
                val destDir = File(externalCacheDir ?: cacheDir, "imported-${System.currentTimeMillis()}")
                
                // Use Java's ZipFile to extract
                import java.util.zip.ZipFile
                val zip = java.util.zip.ZipFile(zipFile)
                zip.entries().forEach { entry ->
                    if (!entry.isDirectory) {
                        val destFile = File(destDir, entry.name)
                        destFile.parentFile.mkdirs()
                        zip.getInputStream(entry).use { input ->
                            destFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        }
                    }
                }

                // Load extracted files into project
                runOnUiThread {
                    toast("Imported ${zip.size()} items from zip")
                    loadProjectFiles()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    toast("Import failed: ${e.message}")
                }
            }
        }
    }

    private fun exportProjectToZip() {
        // Create temp zip with all project files
        thread {
            try {
                val tempDir = externalCacheDir ?: cacheDir
                val zipFile = File(tempDir, "pocket-code-export-${System.currentTimeMillis()}.zip")
                
                java.util.zip.ZipFile(java.io.File("dummy")).use { dummy ->
                    // Just to get ZipFile class loaded
                }
                
                val zipOut = java.util.zip.ZipOutputStream(java.io.FileOutputStream(zipFile))
                
                for (file in projectFiles) {
                    if (!file.isDir) {
                        val content = readFileFromUri(currentFolderUri!!, file.documentId)
                        val entry = java.util.zip.ZipEntry(file.path)
                        zipOut.putNextEntry(entry)
                        zipOut.write(content.toByteArray())
                        zipOut.closeEntry()
                    }
                }
                
                zipOut.close()
                
                runOnUiThread {
                    toast("Exported project to: $zipFile")
                    
                    // Share the zip
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"
                        putExtra(Intent.EXTRA_STREAM, Uri.fromFile(zipFile))
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(intent, "Export project to..."))
                }
            } catch (e: Exception) {
                runOnUiThread {
                    toast("Export failed: ${e.message}")
                }
            }
        }
    }

    private fun importSingleFile() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "*/*"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        startActivityForResult(intent, REQUEST_IMPORT_FILE)
    }

    private fun importFileUri(uri: Uri) {
        try {
            val fileName = Uri.parse(uri).lastPathSegment ?: "imported-file"
            val data = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            
            if (data != null) {
                val targetPath = "$currentFolderName/$fileName"
                val docId = createDocument(currentFolderUri!!, fileName, false)
                if (docId != null) {
                    writeFileToUri(currentFolderUri!!, docId, String(data, Charsets.UTF_8))
                    projectFiles.add(FileItem(fileName, false, docId, targetPath))
                    projectRecyclerView.adapter?.notifyDataSetChanged()
                    toast("Imported $fileName")
                } else {
                    toast("Failed to import file")
                }
            }
        } catch (e: Exception) {
            toast("Import failed: ${e.message}")
        }
    }

    private fun exportFileToUri(uri: Uri) {
        currentFilePath ?: return
        
        val docId = findDocIdByPath(currentFilePath)
        if (docId == null) {
            toast("Could not find file")
            return
        }
        
        try {
            val docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(currentFolderUri!!, docId)
            val data = contentResolver.openInputStream(docUri)?.use { it.readBytes() }
            
            if (data != null) {
                val outputUri = Uri.fromFile(java.io.File(uri.path))
                val outStream = contentResolver.openOutputStream(targetUri)
                outStream?.use { out ->
                    out.write(data)
                }
                toast("File exported successfully")
            }
        } catch (e: Exception) {
            toast("Export failed: ${e.message}")
        }
    }
                runOnUiThread {
                    toast("Error running file: ${e.message}")
                }
            }
        }
    }
                runOnUiThread {
                    toast("Error running file: ${e.message}")
                }
            }
        }
    }
                runOnUiThread {
                    toast("Error running file: ${e.message}")
                }
            }
        }
    }
                runOnUiThread {
                    toast("Error running file: ${e.message}")
                }
            }
        }
    }
                runOnUiThread {
                    toast("Error running file: ${e.message}")
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_OPEN_FOLDER && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                openFolderUri(uri)
            }
        } else if (requestCode == REQUEST_IMPORT_ZIP && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                importZipFile(uri)
            }
        } else if (requestCode == REQUEST_EXPORT_ZIP && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                exportZipToUri(uri)
            }
        } else if (requestCode == REQUEST_IMPORT_FILE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                importFileUri(uri)
            }
        } else if (requestCode == REQUEST_EXPORT_FILE && resultCode == Activity.RESULT_OK) {
            data?.data?.let { uri ->
                exportFileToUri(uri)
            }
        }
    }

    companion object {
        private const val REQUEST_OPEN_FOLDER = 1001
        private const val REQUEST_IMPORT_ZIP = 1002
        private const val REQUEST_EXPORT_ZIP = 1003
        private const val REQUEST_IMPORT_FILE = 1004
        private const val REQUEST_EXPORT_FILE = 1005
    }
}

// Data class for project files
data class FileItem(
    val name: String,
    val isDir: Boolean,
    val documentId: String,
    val path: String
)

// Adapter for project files tree
class ProjectAdapter(
    private val items: List<FileItem>,
    private val onClick: (FileItem) -> Unit
) : RecyclerView.Adapter<ProjectAdapter.ViewHolder>() {

    class ViewHolder(itemView: android.view.View) : RecyclerView.ViewHolder(itemView) {
        val nameText: android.widget.TextView = itemView.findViewById(R.id.fileNameText)
        val iconText: android.widget.TextView = itemView.findViewById(R.id.fileIconText)
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.nameText.text = item.name
        holder.iconText.text = if (item.isDir) "📁" else "📄"
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}

private fun setupKeyBar() {
    findViewById<android.widget.Button>(R.id.key_tab).setOnClickListener {
        insertText("    ")
    }
    findViewById<android.widget.Button>(R.id.key_thunder).setOnClickListener {
        insertText("⚡")
    }
}

private fun insertText(text: String) {
    val start = editorText.selectionStart
    val end = editorText.selectionEnd
    val currentText = editorText.text.toString()
    val newText = currentText.substring(0, start) + text + currentText.substring(end)
    editorText.text = SyntaxHighlighter.highlight(newText, currentFilePath)
    editorText.setSelection(start + text.length)
}

private fun insertSymbol(text: String) {
    val start = editorText.selectionStart
    val end = editorText.selectionEnd
    val currentText = editorText.text.toString()
    val newText = currentText.substring(0, start) + text + currentText.substring(end)
    editorText.text = SyntaxHighlighter.highlight(newText, currentFilePath)
    editorText.setSelection(start + text.length)
}
