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
    id("buildlogic.library-conventions")
    alias(libs.plugins.koin.compiler)
    alias(libs.plugins.metro)
}

kotlin {
    android {
        namespace = "fobo66.valiutchik.domain.wiring"
    }

    sourceSets {
        commonMain {
            dependencies {
                api(project(":data:api"))
                api(project(":domain:api"))
                api(project(":domain:impl"))
                implementation(libs.koin.core)
            }
        }

        commonTest {
            dependencies {
                implementation(kotlin("test"))
            }
        }

        named("desktopTest") {
            dependencies {
                implementation(libs.koin.test)
                implementation(libs.ktor.client)
            }
        }
    }
}
