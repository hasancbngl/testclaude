plugins {
    alias(libs.plugins.convention.cmp.feature)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.editor.domain)
            implementation(projects.core.markdown)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}
