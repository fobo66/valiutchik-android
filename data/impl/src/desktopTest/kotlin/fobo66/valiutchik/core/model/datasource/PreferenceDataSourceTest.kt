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

package fobo66.valiutchik.core.model.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import app.cash.turbine.test
import kotlin.io.path.createTempFile
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toOkioPath

private const val KEY = "test"
private const val DEFAULT_FLOAT = 42.0f
private const val DEFAULT_LONG = 42L
private const val NEW_FLOAT = 128.0f
private const val NEW_LONG = 128L

class PreferenceDataSourceTest {
    private val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.createWithPath {
        createTempFile(suffix = ".preferences_pb").toOkioPath()
    }

    private val preferencesDataSource: PreferencesDataSource =
        DataStorePreferencesDataSourceImpl(dataStore)

    @Test
    fun `load float default`() = runTest {
        preferencesDataSource.observeFloat(KEY, DEFAULT_FLOAT).test {
            assertEquals(DEFAULT_FLOAT, awaitItem())
        }
    }

    @Test
    fun `load float`() = runTest {
        dataStore.edit {
            it[floatPreferencesKey(KEY)] = NEW_FLOAT
        }

        preferencesDataSource.observeFloat(KEY, DEFAULT_FLOAT).test {
            assertEquals(NEW_FLOAT, awaitItem())
        }
    }

    @Test
    fun `save float`() = runTest {
        preferencesDataSource.saveFloat(KEY, NEW_FLOAT)

        assertEquals(NEW_FLOAT, dataStore.fetchCurrentData()[floatPreferencesKey(KEY)])
    }

    @Test
    fun `load long default`() = runTest {
        preferencesDataSource.observeLong(KEY, DEFAULT_LONG).test {
            assertEquals(DEFAULT_LONG, awaitItem())
        }
    }

    @Test
    fun `load long`() = runTest {
        dataStore.edit {
            it[longPreferencesKey(KEY)] = NEW_LONG
        }

        preferencesDataSource.observeLong(KEY, DEFAULT_LONG).test {
            assertEquals(NEW_LONG, awaitItem())
        }
    }

    @Test
    fun `save long`() = runTest {
        preferencesDataSource.saveLong(KEY, NEW_LONG)

        assertEquals(NEW_LONG, dataStore.fetchCurrentData()[longPreferencesKey(KEY)])
    }
}
