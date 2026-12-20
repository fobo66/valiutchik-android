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

package fobo66.exchangecourcesbelarus.ui

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.filters.SmallTest
import androidx.work.Data
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import com.google.common.truth.Truth.assertThat
import dev.fobo66.domain.testing.fake.FakeForceRefreshExchangeRates
import dev.fobo66.domain.testing.fake.FakeForceRefreshExchangeRatesForDefaultCity
import dev.fobo66.domain.testing.fake.FakeLoadExchangeRates
import fobo66.exchangecourcesbelarus.entity.RatesState
import fobo66.exchangecourcesbelarus.entity.appStateStore
import fobo66.exchangecourcesbelarus.work.RatesRefreshWorker
import fobo66.exchangecourcesbelarus.work.WORKER_ARG_LOCATION_AVAILABLE
import fobo66.valiutchik.domain.entities.BestCurrencyRate
import fobo66.valiutchik.domain.entities.RefreshException
import fobo66.valiutchik.domain.usecases.ForceRefreshExchangeRatesForDefaultCity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

@SmallTest
class RatesRefreshWorkerTest {
    private val loadExchangeRates = FakeLoadExchangeRates()
    private val forceRefreshExchangeRates = FakeForceRefreshExchangeRates()
    private val forceRefreshExchangeRatesForDefaultCity =
        FakeForceRefreshExchangeRatesForDefaultCity()

    @Test
    fun runWorkerWithNoPermission() {
        val worker = prepareWorker(isLocationAvailable = false)
        runTest {
            val result = worker.doWork()
            assertThat(result).isEqualTo(ListenableWorker.Result.success())
            assertThat(forceRefreshExchangeRates.isRefreshed).isFalse()
            assertThat(forceRefreshExchangeRatesForDefaultCity.isRefreshed).isTrue()
        }
    }

    @Test
    fun runWorkerWithPermission() {
        val worker = prepareWorker(isLocationAvailable = true)
        runTest {
            val result = worker.doWork()
            assertThat(result).isEqualTo(ListenableWorker.Result.success())
            assertThat(forceRefreshExchangeRates.isRefreshed).isTrue()
            assertThat(forceRefreshExchangeRatesForDefaultCity.isRefreshed).isFalse()
        }
    }

    @Test
    fun refreshWithoutLocationInputReplacesWidgetStateWithLatestRates() = runTest {
        val store = ApplicationProvider.getApplicationContext<Context>().appStateStore
        val previousState = store.data.first()
        val oldRate = BestCurrencyRate.BuyRate(1, "Old Bank", "3.10", 1, "USD", "$")
        val newRate = BestCurrencyRate.SellRate(2, "New Bank", "3.40", 1, "USD", "$")

        try {
            store.updateData { RatesState(listOf(oldRate)) }
            val refreshDefaultCity = object : ForceRefreshExchangeRatesForDefaultCity {
                override suspend fun invoke() {
                    loadExchangeRates.rates.value = listOf(newRate)
                }
            }

            val result = prepareWorker(Data.EMPTY, refreshDefaultCity).doWork()

            assertThat(result).isEqualTo(ListenableWorker.Result.success())
            assertThat(store.data.first()).isEqualTo(RatesState(listOf(newRate)))
        } finally {
            store.updateData { previousState }
        }
    }

    @Test
    fun failedRefreshLeavesLastGoodWidgetRatesAvailable() = runTest {
        val store = ApplicationProvider.getApplicationContext<Context>().appStateStore
        val previousState = store.data.first()
        val savedState = RatesState(
            listOf(BestCurrencyRate.BuyRate(1, "Saved Bank", "3.10", 1, "USD", "$"))
        )

        try {
            store.updateData { savedState }
            val failingRefresh = object : ForceRefreshExchangeRatesForDefaultCity {
                override suspend fun invoke() {
                    throw RefreshException(IllegalStateException("Refresh failed"))
                }
            }

            val result = prepareWorker(Data.EMPTY, failingRefresh).doWork()

            assertThat(result).isEqualTo(ListenableWorker.Result.failure())
            assertThat(store.data.first()).isEqualTo(savedState)
        } finally {
            store.updateData { previousState }
        }
    }

    private fun prepareWorker(isLocationAvailable: Boolean): RatesRefreshWorker =
        prepareWorker(workDataOf(WORKER_ARG_LOCATION_AVAILABLE to isLocationAvailable))

    private fun prepareWorker(
        data: Data,
        refreshDefaultCity: ForceRefreshExchangeRatesForDefaultCity =
            forceRefreshExchangeRatesForDefaultCity
    ): RatesRefreshWorker =
        TestListenableWorkerBuilder<RatesRefreshWorker>(
            context = ApplicationProvider.getApplicationContext(),
            inputData = data
        ).setWorkerFactory(
            object : WorkerFactory() {
                override fun createWorker(
                    appContext: Context,
                    workerClassName: String,
                    workerParameters: WorkerParameters
                ): ListenableWorker = RatesRefreshWorker(
                    loadExchangeRates,
                    forceRefreshExchangeRates,
                    refreshDefaultCity,
                    appContext,
                    workerParameters
                )
            }
        ).build()
}
