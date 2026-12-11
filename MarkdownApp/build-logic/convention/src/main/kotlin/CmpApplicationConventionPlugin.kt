import com.hasancbngl.convention.configureComposeResources
import com.hasancbngl.convention.configureKotlinMultiplatform
import com.hasancbngl.convention.libs
import com.hasancbngl.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

/**
 * :composeApp — a KMP *library* (Gradle 9 forbids com.android.application in KMP modules).
 * It is the only module that exports the iOS framework consumed by Xcode.
 */
class CmpApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.kotlin.multiplatform.library")
                apply("org.jetbrains.kotlin.multiplatform")
                apply("org.jetbrains.compose")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            configureKotlinMultiplatform(namespace = "com.hasancbngl.markdownapp.composeapp")
            configureComposeResources()

            extensions.configure<KotlinMultiplatformExtension> {
                targets.withType(KotlinNativeTarget::class.java).configureEach {
                    binaries.framework {
                        baseName = "ComposeApp"
                        isStatic = true
                    }
                }
            }

            dependencies {
                "androidMainImplementation"(libs.library("compose-uiTooling"))
            }
        }
    }
}
