package com.pocketcode.native.linux

import android.content.Context
import android.content.pm.ApplicationInfo
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Manages the Linux environment inside Pocket Code.
 *
 * Uses proot (GPLv2+) shipped as a native library to provide a rootless Linux
 * environment. Alpine minirootfs is the default rootfs; Debian is selectable.
 *
 * Binary execution on Android 10+:
 *   Android mounts the app data dir (filesDir) noexec on API 29+.
 *   We ship proot as app/src/main/jniLibs/<abi>/libproot.so with
 *   android:extractNativeLibs="true". The installer extracts it to
 *   applicationInfo.nativeLibraryDir (e.g. /data/app/~~/lib/arm64/),
 *   which is executable. We run proot from there via ProcessBuilder.
 *
 * GPL license: proot is GPLv2+. Distributing it in the APK makes the APK a
 * combined work under GPL. Corresponding source must be available. See
 * NOTICE/GPL in the app settings and README.md.
 */
class LinuxEnvironmentManager(private val context: Context) {

    enum class Distro { ALPINE, DEBIAN }

    private val rootfsDir: File
        get() = File(context.filesDir, "rootfs")

    private val prootPath: String
        get() {
            val nativeDir = context.applicationInfo.nativeLibraryDir
            return File(nativeDir, "libproot.so").absolutePath
        }

    private val downloadsDir: File
        get() = File(context.filesDir, "downloads")

    private var distro: Distro = Distro.ALPINE

    fun setDistro(distro: Distro) {
        this.distro = distro
    }

    fun isProotAvailable(): Boolean {
        return File(prootPath).exists()
    }

    fun getProotPath(): String {
        return prootPath
    }

    fun getRootfsDir(): File {
        return rootfsDir
    }

    /**
     * Returns the rootfs download info for the selected distro.
     * Note: these URLs are examples — verify and pin exact SHA-256 before release.
     */
    fun rootfsInfo(): RootfsInfo {
        return when (distro) {
            Distro.ALPINE -> RootfsInfo(
                distro = "Alpine Linux",
                url = "https://dl-cdn.alpinelinux.org/alpine/v3.20/releases/aarch64/alpine-minirootfs-3.20.3-aarch64.tar.gz",
                sha256 = "PLACEHOLDER_VERIFY_BEFORE_BUILD",
                sizeBytes = 4_900_000L,
                arch = "arm64-v8a"
            )
            Distro.DEBIAN -> RootfsInfo(
                distro = "Debian",
                url = "https://deb.debian.org/debian/dists/bookworm/main/installer-aarch64/current/images/netboot/mini.iso",
                sha256 = "PLACEHOLDER_VERIFY_BEFORE_BUILD",
                sizeBytes = 60_000_000L,
                arch = "arm64-v8a"
            )
        }
    }

    /**
     * Computes SHA-256 of a file.
     */
    suspend fun sha256(file: File): String = withContext(Dispatchers.Default) {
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
     * Verifies a downloaded file against expected SHA-256.
     * Throws IOException if mismatch.
     */
    suspend fun verifyChecksum(file: File, expectedSha256: String) {
        val actual = sha256(file)
        if (!actual.equals(expectedSha256, ignoreCase = true)) {
            throw IOException("Checksum mismatch: expected $expectedSha256, got $actual")
        }
    }

    /**
     * Launches a proot-based login shell.
     * Returns the Process for the caller to manage PTY I/O.
     */
    fun launchShell(
        projectPath: String,
        env: Map<String, String> = emptyMap()
    ): ProcessBuilder {
        val pb = ProcessBuilder(
            prootPath,
            "-0", // fake root
            "--link2symlink",
            "-b", "/dev",
            "-b", "/proc",
            "-b", "/sys",
            "-b", "$projectPath:/workspace",
            "-w", "/workspace",
            "/bin/sh"
        )

        val environment = pb.environment()
        environment.putAll(env)
        environment["HOME"] = "/root"
        environment["PATH"] = "/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin"
        environment["TERM"] = "xterm-256color"
        environment["LANG"] = "C.UTF-8"
        environment["TMPDIR"] = "/tmp"
        environment["WORKSPACE"] = "/workspace"

        pb.directory(rootfsDir)
        pb.redirectErrorStream(false)
        return pb
    }

    /**
     * Returns the applicationInfo.nativeLibraryDir where libproot.so lives.
     * This directory is executable on Android 10+, unlike filesDir.
     */
    fun getNativeLibraryDir(): String {
        return context.applicationInfo.nativeLibraryDir
    }
}
