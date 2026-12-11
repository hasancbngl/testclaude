package com.hasancbngl.convention

import org.gradle.api.Project

internal const val BASE_PACKAGE = "com.hasancbngl.markdownapp"

/**
 * Maps a Gradle path to a package / namespace,
 * e.g. `:feature:notes:presentation` -> `com.hasancbngl.markdownapp.feature.notes.presentation`.
 */
fun Project.pathToPackageName(): String {
    val relativePackageName = path
        .replace(':', '.')
        .replace('-', '_')
        .lowercase()
    return "$BASE_PACKAGE$relativePackageName"
}
