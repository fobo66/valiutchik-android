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

package fobo66.exchangecourcesbelarus.work

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import fobo66.valiutchik.domain.entities.BestCurrencyRate
import fobo66.valiutchik.domain.usecases.LoadExchangeRates
import fobo66.valiutchik.domain.usecases.LoadUpdateIntervalPreference
import fobo66.valiutchik.domain.usecases.RatesInteractor
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val WORK_TAG_REFRESH = "valiutchik-refresh"
private const val WORK_RATES_REFRESH = "backgroundRefresh"
private const val WORK_DATA_REFRESH = "backgroundDataRefresh"
private const val WORK_CLEANUP = "cleanup"

@Inject
@ContributesBinding(AppScope::class)
class RatesInteractorWorkManagerImpl(
    private val workManager: WorkManager,
    private val loadUpdateIntervalPreference: LoadUpdateIntervalPreference,
    private val loadExchangeRates: LoadExchangeRates
) : RatesInteractor {
    override val rates: Flow<List<BestCurrencyRate>>
        get() = loadExchangeRates.invoke()

    override val isRefreshInProgress: Flow<Boolean>
        get() = workManager.getWorkInfosByTagFlow(WORK_TAG_REFRESH)
            .map { infos ->
                infos.any { info ->
                    info.state == WorkInfo.State.RUNNING
                }
            }

    override suspend fun initiateRefresh(isLocationAvailable: Boolean) {
        val updateIntervalHours = loadUpdateIntervalPreference()
            .map { it.roundToLong() }
            .first()

        val constraints = Constraints
            .Builder()
            .setRequiresBatteryNotLow(true)
            .setRequiredNetworkType(NetworkType.NOT_ROAMING)
            .build()

        val periodicRatesRefresh =
            PeriodicWorkRequestBuilder<RatesRefreshWorker>(updateIntervalHours, TimeUnit.HOURS)
                .setConstraints(constraints)
                .setInitialDelay(updateIntervalHours, TimeUnit.HOURS)
                .setInputData(workDataOf(WORKER_ARG_LOCATION_AVAILABLE to isLocationAvailable))
                .build()

        val ratesRefreshRequest =
            OneTimeWorkRequestBuilder<RatesRefreshWorker>()
                .setConstraints(constraints)
                .setInputData(workDataOf(WORKER_ARG_LOCATION_AVAILABLE to isLocationAvailable))
                .addTag(WORK_TAG_REFRESH)
                .build()

        val cleanupRequest =
            PeriodicWorkRequestBuilder<CleanupWorker>(1, TimeUnit.DAYS)
                .build()

        val dataRefreshRequest =
            OneTimeWorkRequestBuilder<DataRefreshWorker>()
                .setConstraints(constraints)
                .addTag(WORK_TAG_REFRESH)
                .build()

        val dataRefreshPeriodicRequest =
            PeriodicWorkRequestBuilder<DataRefreshWorker>(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .setInitialDelay(1, TimeUnit.DAYS)
                .build()
        workManager.beginWith(ratesRefreshRequest)
            .then(dataRefreshRequest)
            .enqueue()

        workManager.enqueueUniquePeriodicWork(
            WORK_RATES_REFRESH,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            periodicRatesRefresh
        )
        workManager.enqueueUniquePeriodicWork(
            WORK_CLEANUP,
            ExistingPeriodicWorkPolicy.KEEP,
            cleanupRequest
        )
        workManager.enqueueUniquePeriodicWork(
            WORK_DATA_REFRESH,
            ExistingPeriodicWorkPolicy.KEEP,
            dataRefreshPeriodicRequest
        )
    }
}
