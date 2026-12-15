plugins {
    alias(libs.plugins.convention.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            // GFM flavour (checklists). Exposed only through this module's own model.
            implementation(libs.jetbrains.markdown)
        }
    }
}
