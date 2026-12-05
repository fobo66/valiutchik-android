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

package dev.fobo66.valiutchik.desktop.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.viewmodel.MetroViewModelFactory
import dev.zacsweers.metrox.viewmodel.ViewModelGraph
import fobo66.valiutchik.api.di.CredentialsModule
import fobo66.valiutchik.core.di.DesktopThirdPartyModule
import fobo66.valiutchik.core.model.datasource.UriDataSource
import fobo66.valiutchik.core.model.datasource.UriDataSourceExternalImpl
import fobo66.valiutchik.domain.usecases.RatesInteractor
import fobo66.valiutchik.domain.usecases.RatesInteractorImpl
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.asCoroutineDispatcher

@DependencyGraph(
    AppScope::class,
    bindingContainers = [CredentialsModule::class, DesktopThirdPartyModule::class]
)
interface AppGraph : ViewModelGraph {

    val metroVmf: MetroViewModelFactory

    val ratesInteractor: RatesInteractor
    val uriDataSource: UriDataSource

    @Binds
    val RatesInteractorImpl.bind: RatesInteractor

    @Binds
    val UriDataSourceExternalImpl.bind: UriDataSource

    @Provides
    fun provideDispatcher(): CoroutineDispatcher =
        Executors.newVirtualThreadPerTaskExecutor().asCoroutineDispatcher()
}
