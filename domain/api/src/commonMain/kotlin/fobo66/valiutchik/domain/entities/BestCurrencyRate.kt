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

package fobo66.valiutchik.domain.entities

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import kotlinx.serialization.Serializable

@Stable
@Serializable
sealed class BestCurrencyRate {
    abstract val key: Long
    abstract val bank: String
    abstract val rateValue: String
    abstract val quantity: Long
    abstract val currencyName: String
    abstract val currencySymbol: String

    @Immutable
    @Serializable
    data class BuyRate(
        override val key: Long,
        override val bank: String,
        override val rateValue: String,
        override val quantity: Long,
        override val currencyName: String,
        override val currencySymbol: String
    ) : BestCurrencyRate()

    @Immutable
    @Serializable
    data class SellRate(
        override val key: Long,
        override val bank: String,
        override val rateValue: String,
        override val quantity: Long,
        override val currencyName: String,
        override val currencySymbol: String
    ) : BestCurrencyRate()
}
