plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.notes.domain)
            implementation(projects.core.markdown)
            implementation(libs.kotlinx.coroutines.core)
        }
        androidMain.dependencies {
            // rememberLauncherForActivityResult for the Storage Access Framework file picker.
            implementation(libs.androidx.activity.compose)
        }
    }
}
