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

package dev.fobo66.valiutchik.web

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeViewport
import dev.fobo66.valiutchik.ui.main.MainContent
import dev.fobo66.valiutchik.ui.theme.AppTheme
import dev.fobo66.valiutchik.web.di.AppGraph
import dev.zacsweers.metro.createGraph
import dev.zacsweers.metrox.viewmodel.LocalMetroViewModelFactory
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import org.jetbrains.compose.resources.configureWebResources

fun main() {
    configureWebResources { resourcePathMapping { path -> "./$path" } }
    val appGraph = createGraph<AppGraph>()
    ComposeViewport {
        SideEffect(Unit) {
            Napier.base(DebugAntilog())
        }
        AppTheme {
            CompositionLocalProvider(LocalMetroViewModelFactory provides appGraph.metroVmf) {
                MainContent(
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
