package com.offlinecurrencyconverter.app.ui.components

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
}
