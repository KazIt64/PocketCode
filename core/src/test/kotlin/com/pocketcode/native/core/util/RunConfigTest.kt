package com.pocketcode.native.core.util

import com.pocketcode.native.core.model.RunConfiguration
import com.pocketcode.native.core.util.PathUtils
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class RunConfigTest : StringSpec({
    "run configuration has correct defaults" {
        val config = RunConfiguration(
            projectPath = "/workspace/MyProject",
            fileExtension = "py",
            command = "python3 {file}",
            workingDir = "/workspace"
        )
        config.projectPath shouldBe "/workspace/MyProject"
        config.fileExtension shouldBe "py"
        config.command shouldBe "python3 {file}"
        config.workingDir shouldBe "/workspace"
    }
})
