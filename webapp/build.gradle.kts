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

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.licenses)
    alias(libs.plugins.metro)
    id("buildlogic.common-conventions")
}

kotlin {

    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        webMain {
            dependencies {
                implementation(project(":ui"))
                implementation(project(":api:wiring"))
                implementation(project(":data:wiring"))
                implementation(project(":domain:wiring"))
                implementation(project(":presentation:wiring"))
                implementation(libs.compose.ui)
                implementation(libs.compose.resources)
                implementation(libs.compose.material)
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.koin.viewmodel)
                implementation(libs.metrox.viewmodel)
                implementation(libs.metrox.viewmodel.compose)
                implementation(libs.androidx.datastore.core)
                implementation(libs.napier)
            }
        }
    }
}

detekt {
    config.setFrom(rootProject.file("config/detekt/compose.yml"))
}

dependencies {
    detektPlugins(libs.detekt.rules.compose)
}
