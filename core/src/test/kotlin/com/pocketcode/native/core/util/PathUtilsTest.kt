package com.pocketcode.native.core.util

import com.pocketcode.native.core.model.FileItem
import com.pocketcode.native.core.util.PathUtils
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.io.File
import java.io.FileWriter

class PathUtilsTest : StringSpec({
    "default run command for .py" {
        PathUtils.defaultRunCommandFor("py") shouldBe "python3 {file}"
    }
    "default run command for .cpp" {
        PathUtils.defaultRunCommandFor("cpp") shouldBe "g++ {file} -o {out} && ./{out}"
    }
    "default run command for .java" {
        PathUtils.defaultRunCommandFor("java") shouldBe "javac {file} && java {className}"
    }
    "default run command for unknown extension" {
        PathUtils.defaultRunCommandFor("xyz").shouldContain("No run command configured")
    }
    "linuxToAndroid maps /workspace to root" {
        val root = File("/data/user/0/com.pocketcode.native/files/projects/MyProject")
        val result = PathUtils.linuxToAndroid("/workspace/main.py", root)
        result.absolutePath shouldBe "/data/user/0/com.pocketcode.native/files/projects/MyProject/main.py"
    }
    "androidToLinux maps back to /workspace" {
        val root = File("/data/user/0/com.pocketcode.native/files/projects/MyProject")
        val result = PathUtils.androidToLinux("/data/user/0/com.pocketcode.native/files/projects/MyProject/main.py", root)
        result shouldBe "/workspace/main.py"
    }
    "displayName returns last segment" {
        PathUtils.displayName("/a/b/c/main.py") shouldBe "main.py"
    }
    "parentPath returns parent" {
        PathUtils.parentPath("/a/b/c/main.py") shouldBe "/a/b/c"
    }
})
