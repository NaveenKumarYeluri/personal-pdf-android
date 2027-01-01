package com.personal.pdfsuite.pdf

import org.junit.Assert.assertEquals
import org.junit.Test

class LigatureHealerTest {

    @Test
    fun heal_repairsStandardUnicodeLigatures() {
        assertEquals(
            "official office waffle muffin first",
            LigatureHealer.heal("o\uFB03cial o\uFB03ce wa\uFB04e mu\uFB03n \uFB01rst")
        )
    }

    @Test
    fun heal_repairsBrokenCalibriCMapTokens() {
        assertEquals(
            "Partition partition Implementation specific different difficult",
            LigatureHealer.heal("Par\u019f\u019fon par\ufffd\ufffdon Implementa\u019fon spe\ufffdc dif\ufffderent dif\ufffdcult")
        )
    }

    @Test
    fun toWinAnsiSafe_normalizesSmartTypography() {
        val input = "\u201CHello \u2014 World\u201D \u2022 Item\u2026"
        assertEquals("\"Hello - World\" * Item...", LigatureHealer.toWinAnsiSafe(input))
    }

    @Test
    fun toWinAnsiSafe_preservesUserTypedQuestionMarks() {
        assertEquals("Why?or when? Ready?No", LigatureHealer.toWinAnsiSafe("Why?or when? Ready?No"))
        assertEquals("Is it ok? a test", LigatureHealer.toWinAnsiSafe("Is it ok? a test"))
        assertEquals("official?", LigatureHealer.toWinAnsiSafe("o\uFB03cial?"))
    }

    @Test
    fun toWinAnsiSafe_sanitizesC1ControlsAndDropsSoftHyphen() {
        val input = "soft\u00ADhyphen\u007F\u0081\u009Fend"
        // heal() strips \u007F (DEL), toWinAnsiSafe() drops \u00AD and maps C1 controls \u0081/\u009F to spaces.
        assertEquals("softhyphen  end", LigatureHealer.toWinAnsiSafe(input))
    }

    @Test
    fun toWinAnsiSafe_normalizesNonBreakingSpaceAndEllipsis() {
        assertEquals("hello world...", LigatureHealer.toWinAnsiSafe("hello\u00A0world\u2026"))
    }

    @Test
    fun toWinAnsiSingleLine_stripsNewlinesTabsAndCollapsesSpaces() {
        assertEquals("APPROVED BY JOHN", LigatureHealer.toWinAnsiSingleLine("  APPROVED\r\nBY\t\tJOHN  "))
        assertEquals("Hello - World", LigatureHealer.toWinAnsiSingleLine("Hello\n\u2014\tWorld"))
    }

    @Test
    fun toWinAnsiSafe_mapsUnicodeHyphensAndMinusSignToAsciiDash() {
        assertEquals("a-b-c-d", LigatureHealer.toWinAnsiSafe("a\u2010b\u2011c\u2012d"))
        assertEquals("-42", LigatureHealer.toWinAnsiSafe("\u221242"))
    }
}
