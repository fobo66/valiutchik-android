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

import androidx.test.core.app.ApplicationProvider
import androidx.test.filters.SmallTest
import androidx.work.testing.TestListenableWorkerBuilder
import fobo66.exchangecourcesbelarus.App
import kotlin.test.assertIs
import kotlin.test.assertNotSame
import org.junit.Test

@SmallTest
class MetroWorkerFactoryTest {
    @Test
    fun applicationFactoryCreatesEachRegisteredWorker() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val factory = app.workManagerConfiguration.workerFactory

        assertIs<RatesRefreshWorker>(
            TestListenableWorkerBuilder<RatesRefreshWorker>(app).setWorkerFactory(factory).build()
        )
        assertIs<DataRefreshWorker>(
            TestListenableWorkerBuilder<DataRefreshWorker>(app).setWorkerFactory(factory).build()
        )
        assertIs<CleanupWorker>(
            TestListenableWorkerBuilder<CleanupWorker>(app).setWorkerFactory(factory).build()
        )
    }

    @Test
    fun applicationFactoryReturnsAFreshWorkerForEachRequest() {
        val app = ApplicationProvider.getApplicationContext<App>()
        val factory = app.workManagerConfiguration.workerFactory
        val first = TestListenableWorkerBuilder<RatesRefreshWorker>(app)
            .setWorkerFactory(factory)
            .build()
        val second = TestListenableWorkerBuilder<RatesRefreshWorker>(app)
            .setWorkerFactory(factory)
            .build()

        assertNotSame(first, second)
    }
}
