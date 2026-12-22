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

import android.Manifest.permission
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.action
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.work.WorkManager
import dev.fobo66.valiutchik.android.widget.ActionListLayout
import dev.fobo66.valiutchik.android.widget.PreviewLargeWidget
import dev.fobo66.valiutchik.android.widget.PreviewMediumWidget
import dev.fobo66.valiutchik.android.widget.PreviewSmallWidget
import fobo66.exchangecourcesbelarus.R
import fobo66.exchangecourcesbelarus.entity.appStateStore
import fobo66.exchangecourcesbelarus.ui.MainActivity
import fobo66.exchangecourcesbelarus.work.buildConstraints
import fobo66.exchangecourcesbelarus.work.buildRatesRefreshRequest
import fobo66.valiutchik.domain.entities.BestCurrencyRate
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

class CurrencyWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode
        get() = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId): Nothing {
        provideContent {
            var rates by remember(id) {
                mutableStateOf(emptyList<BestCurrencyRate>().toImmutableList())
            }

            LaunchedEffect(id) {
                val state = context.appStateStore.fetchCurrentData()
                rates = state.rates.toImmutableList()
            }

            ValiutchikWidgetTheme {
                CurrencyWidgetContent(
                    rates = rates,
                    onTitleBarActionClick = {
                        val isLocationAvailable = ContextCompat.checkSelfPermission(
                            context,
                            permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val constraints = buildConstraints()
                        val ratesRefreshRequest =
                            buildRatesRefreshRequest(constraints, isLocationAvailable)
                        WorkManager.getInstance(context).enqueue(ratesRefreshRequest)
                    }
                )
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent {
            ValiutchikWidgetTheme {
                CurrencyWidgetContent(
                    rates = persistentListOf(),
                    onTitleBarActionClick = {}
                )
            }
        }
    }
}

@Composable
fun CurrencyWidgetContent(
    rates: ImmutableList<BestCurrencyRate>,
    onTitleBarActionClick: () -> Unit,
    modifier: GlanceModifier = GlanceModifier
) {
    val context = LocalContext.current

    ActionListLayout(
        title = context.getString(R.string.app_name),
        titleIconRes = R.drawable.ic_widget_logo,
        titleBarActionIconRes = R.drawable.ic_refresh,
        titleBarActionIconContentDescription = context.getString(R.string.widget_action_refresh),
        titleBarAction = action(null, onTitleBarActionClick),
        items = rates,
        actionButtonClick = actionStartActivity<MainActivity>(),
        itemHeadlineTextProvider = {
            context.getString(
                resolveCurrencyName(),
                quantity,
                currencySymbol
            )
        },
        itemMainTextProvider = { rateValue },
        itemSupportingTextProvider = { bank },
        emptyListContent = { EmptyListContent() },
        supportingTextIcon = R.drawable.ic_bank,
        supportingTextIconDescription = context.getString(R.string.bank_name_indicator),
        leadingIcon = R.drawable.ic_currency_exchange,
        trailingIcon = R.drawable.ic_open_in_app,
        trailingIconDescription = context.getString(R.string.open_app),
        modifier = modifier
    )
}

@StringRes
private fun BestCurrencyRate.resolveCurrencyName(): Int = when (this) {
    is BestCurrencyRate.BuyRate -> R.string.currency_rate_buy
    is BestCurrencyRate.SellRate -> R.string.currency_rate_sell
}

class CurrencyAppWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget
        get() = CurrencyWidget()
}

@Composable
@PreviewLargeWidget
@PreviewMediumWidget
@PreviewSmallWidget
private fun CurrencyWidgetPreview() {
    ValiutchikWidgetTheme {
        CurrencyWidgetContent(
            rates =
                persistentListOf(
                    BestCurrencyRate.BuyRate(
                        key = 1,
                        bank = "test",
                        rateValue = "1.23",
                        quantity = 1,
                        currencyName = "USD",
                        currencySymbol = "$"
                    ),
                    BestCurrencyRate.SellRate(
                        key = 2,
                        bank = "test",
                        rateValue = "4.56",
                        quantity = 1,
                        currencyName = "USD",
                        currencySymbol = "$"
                    )
                ),
            onTitleBarActionClick = {}
        )
    }
}
