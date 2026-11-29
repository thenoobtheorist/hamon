import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        jvmMain.dependencies {
            implementation(projects.shared)
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutines.swing)
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.thenoobtheorist.hamon.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Hamon"
            packageVersion = "1.0.0"
            description = "GitHub Actions CI/CD workflow monitor and artifact downloader"
            copyright = "Copyright (C) 2026 thenoobtheorist (GPL-3.0)"
            vendor = "thenoobtheorist"

            val icnsFile = project.file("src/jvmMain/resources/icon.icns")
            val icoFile = project.file("src/jvmMain/resources/icon.ico")
            val rootPng = rootProject.file("icon.png")

            macOS {
                bundleID = "com.thenoobtheorist.hamon"
                iconFile.set(if (icnsFile.exists() && icnsFile.length() > 0L) icnsFile else rootPng)
            }
            windows {
                iconFile.set(if (icoFile.exists() && icoFile.length() > 0L) icoFile else rootPng)
                menuGroup = "Hamon"
                shortcut = true
                perUserInstall = true
            }
            linux {
                packageName = "hamon"
                iconFile.set(rootPng)
                shortcut = true
            }
        }
    }
}
