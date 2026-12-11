plugins {
    alias(libs.plugins.convention.cmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // The ONLY module allowed to use Material 3 (as a base for designed components).
            implementation(libs.compose.material3)
        }
    }
}
