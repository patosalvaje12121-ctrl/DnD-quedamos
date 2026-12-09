import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.androidx.compose.material.core)
    implementation(libs.maplibre.compose)
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.example.dnd_quedamos.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.example.dnd_quedamos"
            packageVersion = "1.0.0"

            nativeDistributions {
                macOS {
                    iconFile.set(project.file("Mascot.icns"))
                }
                windows {
                    iconFile.set(project.file("Mascot.ico"))
                }
                linux {
                    iconFile.set(project.file("Mascot.png"))
                }
            }
        }
    }
}