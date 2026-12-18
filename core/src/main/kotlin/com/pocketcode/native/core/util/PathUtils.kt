package com.pocketcode.native.core.util

import java.io.File

object PathUtils {

    /**
     * Maps a Linux path inside proot (/workspace/...) to the real Android path.
     */
    fun linuxToAndroid(linuxPath: String, workspaceRoot: File): File {
        var normalized = linuxPath
        if (normalized.startsWith("/workspace/")) {
            normalized = normalized.removePrefix("/workspace/")
        } else if (normalized == "/workspace") {
            normalized = ""
        }
        return if (normalized.isEmpty()) workspaceRoot else File(workspaceRoot, normalized)
    }

    /**
     * Maps a real Android file path to a Linux path inside proot.
     */
    fun androidToLinux(androidPath: String, workspaceRoot: File): String {
        val file = File(androidPath)
        val root = workspaceRoot
        if (file.path.startsWith(root.path)) {
            val relative = file.path.removePrefix(root.path).removePrefix(File.separator)
            return if (relative.isEmpty()) "/workspace" else "/workspace/$relative"
        }
        return androidPath
    }

    /**
     * Returns the display name for a file item (last segment of path).
     */
    fun displayName(path: String): String {
        val file = File(path)
        return if (file.name.isNotEmpty()) file.name else path
    }

    /**
     * Returns the parent directory path, or null if at root.
     */
    fun parentPath(path: String): String? {
        val file = File(path)
        val parent = file.parentFile
        return if (parent == null) null else parent.absolutePath
    }

    /**
     * Determines the run command template for a file extension.
     */
    fun defaultRunCommandFor(extension: String): String {
        return when (extension.lowercase()) {
            "py" -> "python3 {file}"
            "pyw" -> "python3 {file}"
            "js" -> "node {file}"
            "jsx" -> "node {file}"
            "ts" -> "npx tsc {file} && node {file.removeSuffix(".ts")}.js"
            "tsx" -> "npx tsc {file}"
            "html" -> "xdg-open {file} || sensiblexdg-open {file}"
            "css" -> "echo '{file} is a stylesheet'"
            "c" -> "gcc {file} -o {out} && ./{out}"
            "cpp" -> "g++ {file} -o {out} && ./{out}"
            "cc" -> "g++ {file} -o {out} && ./{out}"
            "cxx" -> "g++ {file} -o {out} && ./{out}"
            "java" -> "javac {file} && java {className}"
            "kt" -> "kotlinc {file} -include-runtime -o {out}.jar && java -jar {out}.jar"
            "kts" -> "kotlinc -script {file}"
            "rs" -> "rustc {file} -o {out} && ./{out}"
            "go" -> "go run {file}"
            "php" -> "php {file}"
            "sh" -> "bash {file}"
            "bash" -> "bash {file}"
            "rb" -> "ruby {file}"
            "pl" -> "perl {file}"
            "sql" -> "sqlite3 {file} < {file} || echo 'SQL file: {file}'"
            "json" -> "cat {file} | python3 -m json.tool || echo '{file} is JSON'"
            "yaml" -> "python3 -c 'import yaml; print(open(\"{file}\").read())' || cat {file}"
            "yml" -> "python3 -c 'import yaml; print(open(\"{file}\").read())' || cat {file}"
            "xml" -> "python3 -c 'import xml.dom.minidom; print(xml.dom.minidom.parse(\"{file}\").toprettyxml())' || cat {file}"
            "md" -> "cat {file}"
            "txt" -> "cat {file}"
            else -> "echo 'No run command configured for .{extension} files. Edit run configuration.'"
        }
    }
}
