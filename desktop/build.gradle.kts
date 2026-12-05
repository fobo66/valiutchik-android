/*
 *    Copyright 2026 Andrey Mukamolov
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.licenses)
    alias(libs.plugins.metro)
    id("buildlogic.common-conventions")
}

kotlin {
    jvm("desktop") {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(project(":ui"))
                implementation(project(":api:wiring"))
                implementation(project(":data:wiring"))
                implementation(project(":domain:wiring"))
                implementation(project(":presentation:wiring"))
                implementation(libs.compose.ui)
                implementation(libs.compose.foundation)
                implementation(libs.compose.resources)
                implementation(libs.compose.material)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.viewmodel)
                implementation(libs.metrox.viewmodel)
                implementation(libs.metrox.viewmodel.compose)
                implementation(libs.androidx.datastore)
                implementation(libs.napier)
            }
        }

        named("desktopMain") {
            dependencies {
                implementation(libs.kotlinx.coroutines.swing)
                implementation(libs.slf4j)
                implementation(libs.logback)
            }
        }
    }
}

compose.desktop {
    application {
        mainClass = "dev.fobo66.valiutchik.desktop.MainKt"

        jvmArgs("-Dapple.awt.application.appearance=system")

        buildTypes {
            release {
                proguard {
                    isEnabled = true
                    optimize = false
                    obfuscate = true
                    configurationFiles.from(
                        project.layout.projectDirectory.file("proguard-rules.pro")
                    )
                }
            }
        }

        nativeDistributions {
            modules("java.sql")
            targetFormats(TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Dmg)
            packageName = "dev.fobo66.valiutchik.desktop"
            packageVersion = "1.0.1"

            linux {
                iconFile = project.layout.projectDirectory.file("icons/ic_launcher.png")
            }
            macOS {
                dockName = "Valiutchik"
                iconFile = project.layout.projectDirectory.file("icons/ic_launcher.icns")
            }
            windows {
                iconFile = project.layout.projectDirectory.file("icons/ic_launcher.ico")
            }
        }
    }
}

aboutLibraries {
    export {
        outputFile = file("src/desktopMain/resources/open_source_licenses.json")
    }
}

detekt {
    config.setFrom(rootProject.file("config/detekt/compose.yml"))
}

dependencies {
    detektPlugins(libs.detekt.rules.compose)
}
