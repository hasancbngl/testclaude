import com.android.build.api.dsl.ApplicationExtension
import com.hasancbngl.convention.JAVA_TARGET
import com.hasancbngl.convention.configureJvmTarget
import com.hasancbngl.convention.intVersion
import com.hasancbngl.convention.libs
import com.hasancbngl.convention.stringVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Thin Android shell (:androidApp). */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                namespace = libs.stringVersion("projectApplicationId")
                compileSdk {
                    version = release(libs.intVersion("projectCompileSdkVersion")) {
                        minorApiLevel = libs.intVersion("projectCompileSdkMinorVersion")
                    }
                }

                defaultConfig {
                    applicationId = libs.stringVersion("projectApplicationId")
                    minSdk = libs.intVersion("projectMinSdkVersion")
                    targetSdk = libs.intVersion("projectTargetSdkVersion")
                    versionCode = libs.intVersion("projectVersionCode")
                    versionName = libs.stringVersion("projectVersionName")
                }
                packaging {
                    resources {
                        excludes += "/META-INF/{AL2.0,LGPL2.1}"
                    }
                }
                buildTypes {
                    getByName("release") {
                        isMinifyEnabled = false
                        proguardFiles(
                            getDefaultProguardFile("proguard-android-optimize.txt"),
                            "proguard-rules.pro"
                        )
                    }
                }
                compileOptions {
                    sourceCompatibility = JAVA_TARGET
                    targetCompatibility = JAVA_TARGET
                }
            }

            configureJvmTarget()
        }
    }
}
