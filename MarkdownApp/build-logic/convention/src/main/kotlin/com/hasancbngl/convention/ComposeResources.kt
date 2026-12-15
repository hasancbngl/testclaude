package com.hasancbngl.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension

/**
 * Gives every module a unique, predictable `Res` package
 * (e.g. `com.hasancbngl.markdownapp.core.designsystem.generated.resources`).
 * Without this, the several `presentation` modules could clash.
 */
internal fun Project.configureComposeResources(publicResClass: Boolean = false) {
    // Package this module's composeResources (strings, fonts) into the Android app. The KMP
    // Android library target leaves Android resources off by default, which compiles fine but
    // crashes at runtime with MissingResourceException.
    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            androidResources.enable = true
        }
    }
    extensions.configure<ComposeExtension> {
        extensions.configure<ResourcesExtension> {
            packageOfResClass = "${pathToPackageName()}.generated.resources"
            this.publicResClass = publicResClass
        }
    }
}
