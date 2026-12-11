plugins {
    alias(libs.plugins.convention.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.feature.search.domain)
            implementation(projects.core.domain)
            implementation(projects.core.data)
            implementation(projects.core.database)
        }
    }
}
