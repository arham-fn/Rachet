package com.ratchet.app.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastCheckerTest {

    @Test
    fun darkThemeTextAndAccentsMeetAaContrast() {
        val d = RatchetPalette.Dark
        assertTrue(ContrastChecker.meetsAaText(d.textPrimary, d.ink))
        assertTrue(ContrastChecker.meetsAaText(d.textPrimary, d.surface))
        assertTrue(ContrastChecker.meetsAaText(d.textSecondary, d.surface))
        assertTrue(ContrastChecker.meetsAaText(d.accent, d.surface))
        assertTrue(ContrastChecker.meetsAaText(d.warning, d.surface))
        assertTrue(ContrastChecker.meetsAaText(d.info, d.surface))
        assertTrue(ContrastChecker.meetsAaText(d.onAccentFill, d.accentFill))
    }

    @Test
    fun lightThemeTextAndAccentsMeetAaContrast() {
        val l = RatchetPalette.Light
        assertTrue(ContrastChecker.meetsAaText(l.textPrimary, l.ink))
        assertTrue(ContrastChecker.meetsAaText(l.textPrimary, l.surface))
        assertTrue(ContrastChecker.meetsAaText(l.textSecondary, l.surface))
        assertTrue(ContrastChecker.meetsAaText(l.accent, l.surface))
        assertTrue(ContrastChecker.meetsAaText(l.warning, l.surface))
        assertTrue(ContrastChecker.meetsAaText(l.info, l.surface))
        assertTrue(ContrastChecker.meetsAaText(l.onAccentFill, l.accentFill))
    }

    @Test
    fun limeIsNeverValidTextOnWhite() {
        assertFalse(ContrastChecker.meetsAaText(Color(0xFFC8FF2E), Color.White))
    }
}
