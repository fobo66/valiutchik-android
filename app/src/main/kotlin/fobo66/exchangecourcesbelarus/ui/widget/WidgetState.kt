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

package fobo66.exchangecourcesbelarus.ui.widget

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import fobo66.valiutchik.domain.entities.BestCurrencyRate
import java.io.InputStream
import java.io.OutputStream
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

object WidgetStateSerializer : Serializer<WidgetState> {

    override suspend fun readFrom(input: InputStream): WidgetState = try {
        Json.decodeFromString(WidgetState.serializer(), input.readBytes().decodeToString())
    } catch (serialization: SerializationException) {
        throw CorruptionException("Unable to read Settings", serialization)
    }

    override suspend fun writeTo(t: WidgetState, output: OutputStream) {
        output.write(Json.encodeToString(WidgetState.serializer(), t).encodeToByteArray())
    }

    override val defaultValue: WidgetState
        get() = WidgetState(persistentListOf())
}

val Context.widgetStateStore by dataStore("valiutchik_widget_state.json", WidgetStateSerializer)

@Serializable
data class WidgetState(val rates: List<BestCurrencyRate>)
