import com.hasancbngl.convention.configureComposeResources
import com.hasancbngl.convention.libs
import com.hasancbngl.convention.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * kmp.library + Compose Multiplatform.
 *
 * Deliberately does NOT add Material 3: per AGENTS.md, Material 3 may only appear inside
 * :core:designsystem, which adds it explicitly.
 */
class CmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.hasancbngl.convention.kmp.library")
                apply("org.jetbrains.kotlin.plugin.compose")
                apply("org.jetbrains.compose")
            }

            configureComposeResources()

            dependencies {
                "commonMainImplementation"(libs.library("compose-runtime"))
                "commonMainImplementation"(libs.library("compose-foundation"))
                "commonMainImplementation"(libs.library("compose-ui"))
                "commonMainImplementation"(libs.library("compose-components-resources"))
                "commonMainImplementation"(libs.library("compose-uiToolingPreview"))

                // KMP modules have no build types, so debugImplementation is unavailable.
                // androidMainImplementation is what makes @Preview render in Android Studio.
                "androidMainImplementation"(libs.library("compose-uiTooling"))
            }
        }
    }
}
