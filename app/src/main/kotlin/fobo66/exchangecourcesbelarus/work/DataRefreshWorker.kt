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

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesIntoMap
import fobo66.valiutchik.domain.entities.RefreshException
import fobo66.valiutchik.domain.usecases.RefreshData
import io.github.aakira.napier.Napier
import kotlin.time.measureTime

@AssistedInject
class DataRefreshWorker(
    private val refreshData: RefreshData,
    @Assisted context: Context,
    @Assisted workerParameters: WorkerParameters
) : CoroutineWorker(context, workerParameters) {
    override suspend fun doWork(): Result = try {
        val refreshTime = measureTime {
            refreshData()
        }

        Napier.d {
            "Data refresh took ${refreshTime.inWholeMilliseconds} ms"
        }
        Result.success()
    } catch (e: RefreshException) {
        Napier.e("Data refresh failed", e)
        Result.failure()
    }

    @AssistedFactory
    @ContributesIntoMap(AppScope::class)
    @WorkerFactoryKey(DataRefreshWorker::class)
    interface Factory : ListenableWorkerFactory {
        override fun create(context: Context, workerParameters: WorkerParameters): DataRefreshWorker
    }
}
