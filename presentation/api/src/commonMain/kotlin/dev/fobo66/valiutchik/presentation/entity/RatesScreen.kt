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

package dev.fobo66.valiutchik.presentation.entity

import com.slack.circuit.runtime.CircuitUiState
import com.slack.circuit.serialization.CircuitSerializable
import com.slack.circuitx.adaptive.ExperimentalCircuitAdaptiveApi
import com.slack.circuitx.adaptive.PaneScreen
import com.slack.circuitx.adaptive.PaneStyle
import dev.zacsweers.metro.AppScope
import fobo66.valiutchik.domain.entities.BestCurrencyRate
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalCircuitAdaptiveApi::class)
@CircuitSerializable(AppScope::class)
data object RatesScreen : PaneScreen {
    override val paneStyle: PaneStyle
        get() = PaneStyle.List

    data class State(
        val isLocationPermissionGranted: Boolean = false,
        val isLoading: Boolean = false,
        val rates: ImmutableList<BestCurrencyRate> = persistentListOf(),
        val eventSink: (RatesScreenEvent) -> Unit
    ) : CircuitUiState
}
