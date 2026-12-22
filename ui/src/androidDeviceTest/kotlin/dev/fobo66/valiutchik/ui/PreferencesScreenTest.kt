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

package dev.fobo66.valiutchik.ui

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.test.filters.SmallTest
import dev.fobo66.valiutchik.ui.preferences.PreferenceScreen
import fobo66.valiutchik.domain.entities.CityPreference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import valiutchik.ui.generated.resources.Res
import valiutchik.ui.generated.resources.action_cancel

@OptIn(ExperimentalTestApi::class)
@SmallTest
class PreferencesScreenTest {

    @Test
    fun showLicenses() = runComposeUiTest {
        var showLicense = false
        setContent {
            PreferenceScreen(
                defaultCityValue = 1L,
                defaultCityValues = persistentListOf(),
                updateIntervalValue = 1f,
                onDefaultCityChange = {},
                onUpdateIntervalChange = {},
                onOpenSourceLicensesClick = {
                    showLicense = true
                },
                onBackClick = {}
            )
        }

        onNodeWithTag(TAG_LICENSES).performClick()
        assertTrue(showLicense)
    }

    @Test
    fun sliderCommitsTheSelectedUpperBoundary() = runComposeUiTest {
        val updateInterval = mutableFloatStateOf(1f)
        val changes = mutableListOf<Float>()

        setContent {
            PreferenceScreen(
                defaultCityValue = 1L,
                defaultCityValues = persistentListOf(),
                updateIntervalValue = updateInterval.floatValue,
                onDefaultCityChange = {},
                onUpdateIntervalChange = {
                    changes.add(it)
                    updateInterval.floatValue = it
                },
                onOpenSourceLicensesClick = {},
                onBackClick = {}
            )
        }

        onNodeWithTag(TAG_SLIDER, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.SetProgress) { setProgress ->
                setProgress(24f)
            }

        runOnIdle { assertEquals(listOf(24f), changes) }
    }

    @Test
    fun defaultCityDialogShown() = runComposeUiTest {
        setContent {
            PreferenceScreen(
                defaultCityValue = 1L,
                defaultCityValues = persistentListOf(),
                updateIntervalValue = 1f,
                onDefaultCityChange = {},
                onUpdateIntervalChange = {},
                onOpenSourceLicensesClick = {},
                onBackClick = {}
            )
        }

        onNodeWithTag(TAG_DEFAULT_CITY).performClick()

        onNode(isDialog()).assertIsDisplayed()
    }

    @Test
    fun sliderReflectsAnExternalPreferenceUpdateWithoutCommittingItAgain() = runComposeUiTest {
        val updateInterval = mutableFloatStateOf(1f)
        val changes = mutableListOf<Float>()
        setContent {
            PreferenceScreen(
                defaultCityValue = 1L,
                defaultCityValues = persistentListOf(),
                updateIntervalValue = updateInterval.floatValue,
                onDefaultCityChange = {},
                onUpdateIntervalChange = { changes.add(it) },
                onOpenSourceLicensesClick = {},
                onBackClick = {}
            )
        }

        runOnIdle { updateInterval.floatValue = 9f }

        onNodeWithTag(TAG_SLIDER, useUnmergedTree = true).assert(
            SemanticsMatcher.expectValue(
                SemanticsProperties.ProgressBarRangeInfo,
                ProgressBarRangeInfo(9f, 1f..24f, 22)
            )
        )
        runOnIdle { assertTrue(changes.isEmpty()) }
    }

    @Test
    fun choosingAnotherCityCommitsItsValueAndClosesTheDialog() = runComposeUiTest {
        val selectedCity = mutableStateOf(1L)
        val changes = mutableListOf<String>()
        setContent {
            PreferenceScreen(
                defaultCityValue = selectedCity.value,
                defaultCityValues = persistentListOf(
                    CityPreference("Minsk", 1L),
                    CityPreference("Brest", 2L)
                ),
                updateIntervalValue = 1f,
                onDefaultCityChange = {
                    changes.add(it)
                    selectedCity.value = it.toLong()
                },
                onUpdateIntervalChange = {},
                onOpenSourceLicensesClick = {},
                onBackClick = {}
            )
        }

        onNodeWithTag(TAG_DEFAULT_CITY).performClick()
        onNodeWithText("Brest").performClick()

        onNode(isDialog()).assertDoesNotExist()
        onNodeWithText("Brest").assertIsDisplayed()
        runOnIdle { assertEquals(listOf("2"), changes) }
    }

    @Test
    fun cancelClosesTheCityDialogWithoutChangingThePreference() = runComposeUiTest {
        val changes = mutableListOf<String>()
        var cancelLabel = ""
        setContent {
            cancelLabel = stringResource(Res.string.action_cancel)
            PreferenceScreen(
                defaultCityValue = 1L,
                defaultCityValues = persistentListOf(CityPreference("Minsk", 1L)),
                updateIntervalValue = 1f,
                onDefaultCityChange = { changes.add(it) },
                onUpdateIntervalChange = {},
                onOpenSourceLicensesClick = {},
                onBackClick = {}
            )
        }

        onNodeWithTag(TAG_DEFAULT_CITY).performClick()
        onNodeWithText(runOnIdle { cancelLabel }).performClick()

        onNode(isDialog()).assertDoesNotExist()
        onNodeWithText("Minsk").assertIsDisplayed()
        runOnIdle { assertTrue(changes.isEmpty()) }
    }
}
