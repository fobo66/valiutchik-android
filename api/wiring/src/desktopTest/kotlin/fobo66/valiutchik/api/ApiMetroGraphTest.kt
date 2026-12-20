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

package fobo66.valiutchik.api

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraph
import io.ktor.client.HttpClient
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.io.asSource
import kotlinx.io.buffered

@DependencyGraph(AppScope::class)
internal interface ApiTestGraph {
    val httpClient: HttpClient
    val apiDataSource: ApiDataSource
    val geocodingDataSource: GeocodingDataSource
    val parser: ApiResponseParser

    @Provides
    fun provideDispatcher(): CoroutineDispatcher = Dispatchers.Default
}

class ApiMetroGraphTest {
    @Test
    fun appGraphResolvesApiAndGeocodingBindings() {
        val graph = createGraph<ApiTestGraph>()
        try {
            assertIs<ApiDataSourceImpl>(graph.apiDataSource)
            assertIs<GeocodingDataSourceImpl>(graph.geocodingDataSource)
        } finally {
            graph.httpClient.close()
        }
    }

    @Test
    fun graphParserAcceptsUnknownFieldsInProviderPayload() {
        val graph = createGraph<ApiTestGraph>()
        val payload = """[{"id":6,"name":"Bank","unrecognizedField":true}]"""

        val banks = payload.byteInputStream().asSource().buffered().use(graph.parser::parseBanks)

        assertEquals(6L, banks.single().id)
    }
}
