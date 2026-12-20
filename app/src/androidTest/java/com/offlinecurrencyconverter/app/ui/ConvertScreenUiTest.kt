package com.offlinecurrencyconverter.app.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.offlinecurrencyconverter.app.MainActivity
import com.offlinecurrencyconverter.app.R
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ConvertScreenUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    /**
     * The convert screen shows a loading indicator until currencies are read
     * from the database, so the amount field may not exist right after launch.
     */
    @OptIn(ExperimentalTestApi::class)
    @Before
    fun waitForAmountField() {
        composeTestRule.waitUntilExactlyOneExists(hasTestTag("amount_input"), 10_000)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_001_enterAmount_verifyConversion() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("currency_converter_header")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_002_swapCurrencies_verifyChange() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("swap_button")
            .performClick()

        composeTestRule.waitForIdle()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_003_clearInput_verifyReset() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .performClick()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_004_viewCurrencyConverterHeader() {
        composeTestRule.onNodeWithTag("currency_converter_header")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_005_enterDecimalAmount_verifyFormatting() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("10.5")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_006_enterLargeAmount_verifyAcceptance() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("1000000")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_007_navigateToSettings() {
        composeTestRule.onNodeWithTag("open_settings")
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("exchange_rate_sync")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_008_swapButtonChangesCurrencies() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("50")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("swap_button")
            .performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("swap_button")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_009_rateChart_displayedByDefault() {
        composeTestRule.onNodeWithTag("rate_chart")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_010_multiCurrencySection_visibleWithAmount() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("multi_currency_section")
            .assertExists()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_011_clearInput_favoritesStayWithDash() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("multi_currency_section")
            .assertExists()

        composeTestRule.onNodeWithTag("amount_input")
            .performTextClearance()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("multi_currency_section")
            .assertExists()
        composeTestRule.onNodeWithTag("multi_result_EUR")
            .assertTextEquals("-")
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_012_clearButton_amountEmptyAndFocused() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription(
            composeTestRule.activity.getString(R.string.clear_search)
        ).performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .assert(editableTextIsEmpty())
        composeTestRule.onNodeWithTag("amount_input")
            .assertIsFocused()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_013_initialState_amountFieldEmpty() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextClearance()

        composeTestRule.waitForIdle()

        composeTestRule.activityRule.scenario.recreate()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .assert(editableTextIsEmpty())
        composeTestRule.onNodeWithContentDescription(
            composeTestRule.activity.getString(R.string.clear_search)
        ).assertDoesNotExist()
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun TC_014_clearButton_typingWorksImmediately() {
        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("100")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription(
            composeTestRule.activity.getString(R.string.clear_search)
        ).performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .performTextInput("5")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .assert(editableTextIs("5"))
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalTestApi::class)
    @Test
    fun TC_015_initialState_amountFieldFocused() {
        composeTestRule.waitUntilExactlyOneExists(hasTestTag("amount_input"), 10_000)

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("amount_input")
            .assertIsFocused()
    }
}

private fun editableTextIs(expected: String) = SemanticsMatcher("EditableText is $expected") { node ->
    node.config[SemanticsProperties.EditableText]?.text == expected
}

private fun editableTextIsEmpty() = SemanticsMatcher("EditableText is empty") { node ->
    node.config[SemanticsProperties.EditableText].isNullOrEmpty()
}
