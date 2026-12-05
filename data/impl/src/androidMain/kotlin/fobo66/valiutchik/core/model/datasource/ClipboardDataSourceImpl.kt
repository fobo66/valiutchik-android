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

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.core.content.getSystemService
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

private const val CLIP_LABEL = "CURRENCY_EXCHANGE_RATE"

@Inject
@ContributesBinding(AppScope::class)
class ClipboardDataSourceImpl(private val context: Context) : ClipboardDataSource {

    @Suppress("UsePropertyAccessSyntax") // false positive
    override suspend fun copyToClipboard(value: CharSequence): Boolean {
        val clipData = ClipData.newPlainText(CLIP_LABEL, value)
        val clipboardManager = context.getSystemService<ClipboardManager>()
        return clipboardManager?.let {
            it.setPrimaryClip(clipData)
            it.hasPrimaryClip()
        } == true
    }
}
