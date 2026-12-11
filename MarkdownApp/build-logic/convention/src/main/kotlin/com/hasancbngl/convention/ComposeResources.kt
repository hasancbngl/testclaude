package com.hasancbngl.convention

import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension

/**
 * Gives every module a unique, predictable `Res` package
 * (e.g. `com.hasancbngl.markdownapp.core.designsystem.generated.resources`).
 * Without this, the several `presentation` modules could clash.
 */
internal fun Project.configureComposeResources(publicResClass: Boolean = false) {
    extensions.configure<ComposeExtension> {
        extensions.configure<ResourcesExtension> {
            packageOfResClass = "${pathToPackageName()}.generated.resources"
            this.publicResClass = publicResClass
        }
    }
}
