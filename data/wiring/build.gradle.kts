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
    kotlin("plugin.serialization")
    alias(libs.plugins.sqlidelight)
    alias(libs.plugins.metro)
}

kotlin {
    android {
        namespace = "fobo66.valiutchik.data.wiring"

        packaging {
            jniLibs.pickFirsts.add("lib/**/libc++_shared.so")
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                api(project(":api:api"))
                api(project(":data:api"))
                api(project(":data:impl"))
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.androidx.annotation)
                implementation(libs.androidx.collection)
                implementation(libs.aboutlibraries.core)
                implementation(libs.kotlinx.serialization)
                implementation(libs.kotlinx.serialization.io)
                implementation(libs.kotlinx.io)
                implementation(libs.kotlinx.datetime)
                implementation(libs.sqlidelight.androidx)
                implementation(libs.androidx.sqlite)
                implementation(libs.sqlidelight.coroutines)
                implementation(libs.androidx.datastore.core)
                implementation(libs.napier)
                implementation(libs.uri)
            }
        }

        commonTest {
            dependencies {
                implementation(kotlin("test"))
            }
        }

        named("desktopMain") {
            dependencies {
                implementation(libs.icu)
                implementation(libs.sqlidelight.jvm)
                implementation(libs.sqlidelight.androidx.jvm)
                implementation(libs.androidx.sqlite.bundled)
            }
        }

        androidMain {
            dependencies {
                implementation(libs.androidx.datastore)
                implementation(libs.sqlidelight.android)
            }
        }

        webMain {
            dependencies {
                implementation(libs.kotlinx.browser)
                implementation(libs.doistx.normalize)
                implementation(libs.androidx.sqlite.web)
                implementation(libs.sqlidelight.js)
                implementation(libs.sqlidelight.androidx.web)
            }
        }
    }
}

sqldelight {
    databases {
        create("Database") {
            packageName = "dev.fobo66.valiutchik.core.db"
            generateAsync = true
        }
    }
}
