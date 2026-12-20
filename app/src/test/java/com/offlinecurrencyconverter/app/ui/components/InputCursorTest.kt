package com.offlinecurrencyconverter.app.ui.components

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class InputCursorTest {
    private fun check(input: String, cursor: Int, expected: String, expectedCursor: Int,
                      locale: Locale = Locale.UK) {
        val formatted = NumberFormatter.formatEditedInput(input, locale)
        assertEquals(expected, formatted)
        assertEquals(expectedCursor, NumberFormatter.mapInputOffset(input, formatted, cursor, locale))
    }

    private fun checkField(value: TextFieldValue, expected: TextFieldValue,
                           locale: Locale = Locale.UK) {
        assertEquals(expected, NumberFormatter.formatTextFieldValue(value, locale))
    }

    @Test fun fourthDigitKeepsCursorAtEnd() = check("1234", 4, "1,234", 5)
    @Test fun seventhDigitKeepsCursorAtEnd() = check("123,4567", 8, "1,234,567", 9)
    @Test fun insertionInMiddlePreservesPosition() = check("1,2934", 4, "12,934", 4)
    @Test fun removingGroupingPreservesPosition() = check("1,23", 4, "123", 3)
    @Test fun decimalInputPreservesPosition() = check("1234.50", 6, "1,234.50", 7)
    @Test fun germanGroupingPreservesPosition() = check("1234,50", 6, "1.234,50", 7, Locale.GERMANY)
    @Test fun clearKeepsCursorAtZero() = check("", 0, "", 0)
    @Test fun leadingZeroRemovalKeepsCursorAtEnd() = check("01234", 5, "1,234", 5)
    @Test fun selectionEndpointsRemainAnchored() {
        check("1234", 1, "1,234", 2)
        check("1234", 3, "1,234", 4)
    }

    @Test fun fieldFourthDigitKeepsCursorAtEnd() = checkField(
        TextFieldValue("1234", TextRange(4)),
        TextFieldValue("1,234", TextRange(5))
    )

    @Test fun fieldInsertionInMiddleKeepsCursor() = checkField(
        TextFieldValue("1,2934", TextRange(4)),
        TextFieldValue("12,934", TextRange(4))
    )

    @Test fun fieldGermanLocaleFormatsBothSeparators() = checkField(
        TextFieldValue("1234,50", TextRange(6)),
        TextFieldValue("1.234,50", TextRange(7)),
        Locale.GERMANY
    )

    @Test fun fieldSelectionSpanningDigitsKeepsEndpoints() = checkField(
        TextFieldValue("1234", TextRange(1, 3)),
        TextFieldValue("1,234", TextRange(2, 4))
    )

    @Test fun fieldSeparatorOnlySelectionCollapsesToCursor() = checkField(
        TextFieldValue("1,234", TextRange(1, 2)),
        TextFieldValue("1,234", TextRange(2))
    )

    @Test fun fieldClearKeepsCursorAtZero() = checkField(
        TextFieldValue("", TextRange(0)),
        TextFieldValue("", TextRange(0))
    )

    @Test fun fieldCompositionIsLeftUntouched() {
        val composing = TextFieldValue("12a34", TextRange(5), composition = TextRange(2, 3))
        checkField(composing, composing)
    }
}
