import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    js {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            implementation(npm("os-browserify", "0.3.0"))
            implementation(libs.maplibre.compose)
            implementation(project(":shared"))
            implementation(libs.compose.ui)
        }
    }
}