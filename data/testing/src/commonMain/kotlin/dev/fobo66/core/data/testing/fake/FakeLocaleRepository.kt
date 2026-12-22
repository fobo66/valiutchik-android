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
import fobo66.valiutchik.core.entities.BestCourse
import fobo66.valiutchik.core.entities.LanguageTag
import fobo66.valiutchik.core.model.repository.LocaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeLocaleRepository : LocaleRepository {
    val locale = MutableStateFlow("en-US")

    override fun loadLocale(): Flow<LanguageTag> = locale.asStateFlow()

    override fun formatRate(rate: BestCourse, languageTag: LanguageTag): String =
        rate.currencyValue.toString()

    override fun formatBankName(rate: BestCourse, languageTag: LanguageTag): String = rate.bankName

    override fun formatCurrencyName(rate: BestCourse, languageTag: LanguageTag): String =
        rate.currencyName

    override fun formatCurrencySymbol(rate: BestCourse, languageTag: LanguageTag): String =
        rate.currencyName

    override fun formatCityName(city: City, languageTag: LanguageTag): String = city.name
}
