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

package dev.fobo66.core.data.testing.fake

import dev.fobo66.valiutchik.core.db.City
import fobo66.valiutchik.core.entities.LanguageTag
import fobo66.valiutchik.core.model.datasource.FormattingDataSource

class FakeFormattingDataSource : FormattingDataSource {
    override fun formatCurrencyValue(value: Double, languageTag: LanguageTag): String =
        value.toString()

    override fun formatCurrencyName(
        currencyCode: String,
        quantity: Long,
        languageTag: LanguageTag
    ): String = currencyCode

    override fun formatCurrencySymbol(currencyCode: String, languageTag: LanguageTag): String =
        currencyCode

    override fun formatBankName(name: String, languageTag: LanguageTag): String = name

    override fun formatCityName(city: City, languageTag: LanguageTag): String = city.name
}
