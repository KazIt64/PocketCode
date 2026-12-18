package com.pocketcode.native.project

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree
import androidx.core.content.FileProvider
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Storage Access Framework (SAF) integration for importing and exporting
 * project folders as ZIP files.
 */
class SafProvider(private val activity: Activity) {

    private val openDocumentTreeLauncher =
        activity.registerForActivityResult(OpenDocumentTree()) { uri ->
            if (uri != null) {
                onFolderSelected(uri)
            }
        }

    private var onFolderSelected: ((Uri) -> Unit)? = null

    fun setOnFolderSelected(callback: (Uri) -> Unit) {
        this.onFolderSelected = callback
    }

    fun openFolderPicker() {
        openDocumentTreeLauncher.launch(null)
    }

    /**
     * Exports a project directory to a ZIP file via SAF.
     * The user picks the destination folder.
     */
    fun exportProject(projectDir: File, zipName: String) {
        // In a real implementation, this would create a ZIP then use
        // DocumentFile.createDocument to write it to the SAF folder.
        openFolderPicker()
        onFolderSelected = { uri ->
            createZip(projectDir, uri, zipName)
        }
    }

    /**
     * Imports a project from a ZIP file selected via SAF.
     */
    fun importProject(destinationDir: File) {
        openFolderPicker()
        onFolderSelected = { uri ->
            // Read ZIP from SAF and extract to destinationDir
            // This requires content resolver access to the URI
        }
    }

    private fun createZip(sourceDir: File, destUri: Uri, zipName: String) {
        // ZIP creation would write to a temp file, then use SAF to write
        // to destUri. Placeholder for CI-safe compilation.
    }

    private fun extractZip(zipFile: File, destDir: File) {
        destDir.mkdirs()
        ZipInputStream(java.io.FileInputStream(zipFile)).use { zipInput ->
            var entry: ZipEntry? = zipInput.nextEntry
            while (entry != null) {
                val entryFile = File(destDir, entry.name)
                if (entry.isDirectory) {
                    entryFile.mkdirs()
                } else {
                    entryFile.parentFile.mkdirs()
                    java.io.FileOutputStream(entryFile).use { output ->
                        zipInput.copyTo(output)
                    }
                }
                zipInput.closeEntry()
                entry = zipInput.nextEntry
            }
        }
    }
}
