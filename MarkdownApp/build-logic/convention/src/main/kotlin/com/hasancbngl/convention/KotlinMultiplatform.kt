package com.hasancbngl.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Shared KMP setup for every library module: Android (Gradle 9 KMP library plugin) + iOS.
 * No desktop or web targets — Marky is Android + iOS only.
 */
internal fun Project.configureKotlinMultiplatform(
    namespace: String = pathToPackageName(),
) {
    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            this.namespace = namespace
            compileSdk {
                version = release(libs.intVersion("projectCompileSdkVersion")) {
                    minorApiLevel = libs.intVersion("projectCompileSdkMinorVersion")
                }
            }
            minSdk = libs.intVersion("projectMinSdkVersion")

            // commonTest + androidHostTest run on the JVM via `testAndroidHostTest`.
            withHostTest {}
        }

        iosArm64()
        iosSimulatorArm64()

        applyDefaultHierarchyTemplate()

        compilerOptions {
            freeCompilerArgs.add("-Xexpect-actual-classes")
            optIn.add("kotlin.RequiresOptIn")
            optIn.add("kotlin.time.ExperimentalTime")
        }
    }

    configureJvmTarget()
}
