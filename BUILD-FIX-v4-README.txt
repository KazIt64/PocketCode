PocketCode build fix v4

Gradle / Android module fixes:
- Added com.android.library to core, editor, terminal, linux, and project.
- Corrected core JavaVersion.VERSION_1.8 to JavaVersion.VERSION_1_8.

Jetpack Compose fixes:
- Enabled buildFeatures.compose in app, editor, and terminal.
- Set Compose compiler extension to 1.5.10 in those modules to match Kotlin 1.9.22.
- Added the Compose BOM 2024.06.00 to editor and terminal, which use Compose dependencies without explicit versions.

The archive retains the Gradle 8.5 GitHub Actions workflow from v2, including `bash ./gradlew` and SDK license acceptance.

Replace the project with this archive, or copy the six modified build.gradle.kts files into the matching paths.
