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

import dev.fobo66.valiutchik.core.db.City

internal const val RAW_RATE = 1.23
internal const val LONG_RATE = 1.2345679
internal const val RATE = "BYN 1.23"
internal const val BANK_NAME = "Приорбанк" // taken from API
internal const val TRANSLITERATED_BANK_NAME = "Priorbank"
internal const val BELARUSIFIED_BANK_NAME = "Прыорбанк"
internal const val CURRENCY_NAME = "US dollar"
internal const val CURRENCY_NAME_PLURAL = "US dollars"
internal const val TAG = "en-US"
internal const val BELARUSIAN_TAG = "be-BY"
internal const val PASSTHROUGH_TAG = "ru-RU"

internal val city = City(1, "test", "test2", "test3")
