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

package fobo66.exchangecourcesbelarus.entity

import androidx.datastore.core.CorruptionException
import androidx.test.filters.SmallTest
import fobo66.valiutchik.domain.entities.BestCurrencyRate
import java.io.ByteArrayOutputStream
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import org.junit.Test

@SmallTest
class RatesStateSerializerTest {
    @Test
    fun missingStateDefaultsToNoRates() {
        assertTrue(RatesStateSerializer.defaultValue.rates.isEmpty())
    }

    @Test
    fun mixedRatesKeepTheirTypesOrderAndValuesAfterSerialization() = runTest {
        val state = RatesState(
            listOf(
                BestCurrencyRate.BuyRate(7, "Банк", "3,1250", 1, "USD", "$"),
                BestCurrencyRate.SellRate(Long.MAX_VALUE, "Другі банк", "8,6300", 100, "JPY", "¥")
            )
        )

        assertEquals(state, roundTrip(state))
    }

    @Test
    fun emptyRatesRoundTrip() = runTest {
        val state = RatesState(emptyList())

        assertEquals(state, roundTrip(state))
    }

    @Test
    fun truncatedStateIsReportedAsCorrupt() = runTest {
        val error = assertFailsWith<CorruptionException> {
            RatesStateSerializer.readFrom("""{"rates":[""".byteInputStream())
        }

        assertIs<SerializationException>(error.cause)
    }

    private suspend fun roundTrip(state: RatesState): RatesState {
        val output = ByteArrayOutputStream()
        RatesStateSerializer.writeTo(state, output)
        return RatesStateSerializer.readFrom(output.toByteArray().inputStream())
    }
}
