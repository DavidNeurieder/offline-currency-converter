package com.offlinecurrencyconverter.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

    private val base = darkColorScheme(
        onSurfaceVariant = Color(0xFF808080),
        surfaceContainerHighest = Color(0xFF404040)
    )

    @Test
    fun `muted text gets lighter`() {
        val enhanced = enhanceDarkContrast(base)
        assertTrue(enhanced.onSurfaceVariant.luminance() > base.onSurfaceVariant.luminance())
        assertTrue(enhanced.onSurface.luminance() > base.onSurface.luminance())
    }

    @Test
    fun `card surfaces get darker`() {
        val enhanced = enhanceDarkContrast(base)
        assertTrue(enhanced.surfaceContainerHighest.luminance() < base.surfaceContainerHighest.luminance())
        assertTrue(enhanced.surfaceContainer.luminance() < base.surfaceContainer.luminance())
    }

    @Test
    fun `outlines get lighter`() {
        val enhanced = enhanceDarkContrast(base)
        assertTrue(enhanced.outline.luminance() > base.outline.luminance())
    }
}
