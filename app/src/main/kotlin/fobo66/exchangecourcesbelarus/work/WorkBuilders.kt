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
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.workDataOf

internal const val WORK_TAG_REFRESH = "valiutchik-refresh"
internal const val WORK_RATES_REFRESH = "backgroundRefresh"
internal const val WORK_DATA_REFRESH = "backgroundDataRefresh"
internal const val WORK_CLEANUP = "cleanup"



fun buildConstraints(): Constraints = Constraints
    .Builder()
    .setRequiresBatteryNotLow(true)
    .setRequiredNetworkType(NetworkType.NOT_ROAMING)
    .build()


fun buildRatesRefreshRequest(
    constraints: Constraints,
    isLocationAvailable: Boolean = false
): OneTimeWorkRequest = OneTimeWorkRequestBuilder<RatesRefreshWorker>()
    .setConstraints(constraints)
    .setInputData(workDataOf(WORKER_ARG_LOCATION_AVAILABLE to isLocationAvailable))
    .addTag(WORK_TAG_REFRESH)
    .build()
