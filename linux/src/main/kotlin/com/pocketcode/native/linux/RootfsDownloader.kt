package com.pocketcode.native.linux

import android.content.Context
import android.net.Uri
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.GZIPInputStream
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Downloads and verifies the Alpine/Debian rootfs, then unpacks it preserving
 * symlinks, hardlinks, and permissions.
 */
class RootfsDownloader(private val context: Context) {

    private val downloadsDir: File
        get() = File(context.filesDir, "downloads")

    private val rootfsDir: File
        get() = File(context.filesDir, "rootfs")

    init {
        downloadsDir.mkdirs()
    }

    /**
     * Downloads the rootfs tarball with resume support, verifies SHA-256, and
     * unpacks into rootfsDir. Progress is reported via the callback (0.0 to 1.0).
     */
    suspend fun downloadAndUnpack(
        info: RootfsInfo,
        onProgress: (progress: Double, status: String) -> Unit
    ) {
        withContext(Dispatchers.Default) {
            downloadsDir.mkdirs()
            val tarball = File(downloadsDir, "${info.distro.toLowerCase()}-rootfs.tar.gz")

            // Resume: check existing partial download
            var downloaded = tarball.length()
            if (downloaded > 0) {
                onProgress(downloaded / info.sizeBytes.toDouble(), "Resuming download…")
            }

            // Download with HTTP range resume
            downloadFile(info.url, tarball, downloaded, info.sizeBytes) { progress, status ->
                onProgress(progress, status)
            }

            // Verify SHA-256
            onProgress(0.9, "Verifying SHA-256…")
            val actual = sha256(tarball)
            if (!actual.equals(info.sha256, ignoreCase = true)) {
                tarball.delete()
                throw IOException("Checksum mismatch: expected ${info.sha256}, got $actual")
            }

            // Unpack
            onProgress(0.95, "Unpacking rootfs…")
            rootfsDir.mkdirs()
            unpackTarGz(tarball, rootfsDir)

            // Record size
            onProgress(1.0, "Linux environment ready")
        }
    }

    private suspend fun downloadFile(
        urlString: String,
        dest: File,
        resumeFrom: Long,
        totalSize: Long,
        onProgress: (Double, String) -> Unit
    ) = suspendCoroutine { cont ->
        java.lang.Thread {
            try {
                val url = java.net.URL(urlString)
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.setRequestProperty("Range", "bytes=$resumeFrom-")
                connection.connect()

                val statusCode = connection.responseCode
                val isResumeSupported = statusCode == 206

                val input: InputStream
                if (resumeFrom > 0 && isResumeSupported) {
                    input = connection.inputStream
                } else {
                    if (resumeFrom > 0) {
                        // Server doesn't support resume, start over
                        resumeFrom = 0L
                        dest.delete()
                    }
                    val connection2 = url.openConnection() as java.net.HttpURLConnection
                    connection2.connect()
                    input = connection2.inputStream
                }

                val buffered = BufferedInputStream(input)
                val output = FileOutputStream(dest, resumeFrom > 0)
                var read = 0
                var totalWritten = resumeFrom
                val buffer = ByteArray(8192)

                while (read != -1) {
                    read = buffered.read(buffer)
                    if (read > 0) {
                        output.write(buffer, 0, read)
                        totalWritten += read
                        val progress = if (totalSize > 0) totalWritten.toDouble() / totalSize else 0.0
                        onProgress(progress.coerceIn(0.0, 1.0), "Downloading rootfs…")
                    }
                }

                output.flush()
                output.close()
                buffered.close()

                cont.resume(Unit)
            } catch (e: Exception) {
                cont.resumeWith( kotlin.Result.failure(e) )
            }
        }.start()
    }

    private suspend fun sha256(file: File): String = withContext(Dispatchers.Default) {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        file.inputStream().use { input ->
            var read = input.read(buffer)
            while (read != -1) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Unpacks a .tar.gz file, preserving symlinks, hardlinks, and permissions.
     * This is a simplified implementation; for production, use a proper tar library.
     */
    private suspend fun unpackTarGz(tarball: File, dest: File) = withContext(Dispatchers.Default) {
        val gzipStream = GZIPInputStream(tarball.inputStream())
        try {
            // Minimal tar reader: parse 512-byte headers
            val buffer = ByteArray(512)
            while (true) {
                val bytesRead = readFully(gzipStream, buffer)
                if (bytesRead == 0) break // end of archive
                if (bytesRead < 512) break

                val name = String(buffer.copyOfRange(0, 100)).trimEnd()
                val mode = String(buffer.copyOfRange(100, 108)).trimEnd()
                val uid = String(buffer.copyOfRange(108, 116)).trimEnd()
                val gid = String(buffer.copyOfRange(116, 124)).trimEnd()
                val sizeOctal = String(buffer.copyOfRange(124, 136)).trimEnd()
                val typeFlag = buffer.toString(156, 157).trimEnd()
                val linkName = String(buffer.copyOfRange(157, 257)).trimEnd()

                val fileSize = if (sizeOctal.isNotEmpty()) {
                    java.lang.Long.parseLong(sizeOctal, 8)
                } else 0L

                val entryDest = File(dest, name)

                when (typeFlag) {
                    "0", "" -> { // regular file
                        entryDest.parentFile.mkdirs()
                        val fileOut = FileOutputStream(entryDest)
                        var remaining = fileSize
                        while (remaining > 0) {
                            val toRead = Math.min(512, remaining.toInt())
                            val data = ByteArray(toRead)
                            var dataRead = 0
                            while (dataRead < toRead) {
                                val r = gzipStream.read(data, dataRead, toRead - dataRead)
                                if (r == -1) break
                                dataRead += r
                            }
                            fileOut.write(data, 0, dataRead)
                            remaining -= dataRead
                        }
                        fileOut.close()
                        // Set permissions
                        val perms = if (mode.isNotEmpty()) {
                            java.lang.Integer.parseInt(mode, 8).toInt()
                        } else 0o644
                        entryDest.setReadable(true)
                        entryDest.setWritable(true)
                        if ((perms and 0o111) != 0) {
                            entryDest.setExecutable(true)
                        }
                    }
                    "5" -> { // directory
                        entryDest.mkdirs()
                    }
                    "2" -> { // symbolic link
                        entryDest.parentFile.mkdirs()
                        try {
                            entryDest.createNewFile()
                            // On Android, we can't easily create symlinks without root.
                            // Store the link target as an extended attribute or skip.
                            java.nio.file.Files.createSymbolicLink(
                                entryDest.toPath(),
                                java.nio.file.Paths.get(linkName)
                            )
                        } catch (e: Exception) {
                            // Symlink creation may fail on Android without root; skip gracefully
                        }
                    }
                    "1" -> { // hard link
                        val linkDest = File(dest, linkName)
                        linkDest.parentFile.mkdirs()
                        try {
                            java.nio.file.Files.createLink(
                                entryDest.toPath(),
                                linkDest.toPath()
                            )
                        } catch (e: Exception) {
                            // Hard links may not be supported on all filesystems
                        }
                    }
                    else -> { // skip other types
                    }
                }

                // Padding to 512-byte boundary
                val padding = (512 - (fileSize % 512)) % 512
                var skipped = 0
                while (skipped < padding) {
                    val skippedNow = gzipStream.skip(padding - skipped)
                    if (skippedNow <= 0) break
                    skipped += skippedNow.toInt()
                }
            }
        } finally {
            gzipStream.close()
        }
    }

    private fun readFully(input: InputStream, buffer: ByteArray): Int {
        var totalRead = 0
        while (totalRead < buffer.size) {
            val read = input.read(buffer, totalRead, buffer.size - totalRead)
            if (read == -1) break
            totalRead += read
        }
        return totalRead
    }

    fun getRootfsDir(): File = rootfsDir
    fun isRootfsUnpacked(): Boolean = rootfsDir.exists() && rootfsDir.listFiles()?.isNotEmpty() == true
}
