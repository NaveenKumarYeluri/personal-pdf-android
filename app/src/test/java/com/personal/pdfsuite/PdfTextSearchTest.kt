package com.personal.pdfsuite.pdf

import com.personal.pdfsuite.model.NormRect
import com.personal.pdfsuite.model.TextWordBox
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfTextSearchTest {

    private fun samplePages(): List<ExtractedPageText> {
        val p0Words = listOf(
            TextWordBox("Personal", NormRect(0.10f, 0.10f, 0.25f, 0.13f)),
            TextWordBox("PDF", NormRect(0.26f, 0.10f, 0.34f, 0.13f)),
            TextWordBox("Suite", NormRect(0.35f, 0.10f, 0.45f, 0.13f)),
            TextWordBox("signature", NormRect(0.10f, 0.20f, 0.24f, 0.23f)),
            TextWordBox("signatures", NormRect(0.25f, 0.20f, 0.41f, 0.23f))
        )
        val p1Words = listOf(
            TextWordBox("PDF", NormRect(0.12f, 0.15f, 0.22f, 0.18f)),
            TextWordBox("Encryption", NormRect(0.23f, 0.15f, 0.42f, 0.18f))
        )
        return listOf(
            ExtractedPageText(0, "Personal PDF Suite signature signatures", p0Words),
            ExtractedPageText(1, "PDF Encryption", p1Words)
        )
    }

    @Test
    fun searchPages_mergesSameLineWordsForPhraseMatch() {
        val matches = PdfTextSearch.searchPages(samplePages(), "Personal PDF Suite")
        assertEquals(1, matches.size)
        assertEquals(0, matches.first().pageIndex)
        assertEquals(1, matches.first().rects.size)
        val r = matches.first().rects.first()
        assertEquals(0.10f, r.left, 0.01f)
        assertEquals(0.45f, r.right, 0.01f)
    }

    @Test
    fun searchPages_respectsWholeWordAndCaseSensitivity() {
        val pages = samplePages()
        val insensitiveAll = PdfTextSearch.searchPages(pages, "signature", caseSensitive = false, wholeWord = false)
        assertEquals(2, insensitiveAll.size)

        val wholeWordOnly = PdfTextSearch.searchPages(pages, "signature", caseSensitive = false, wholeWord = true)
        assertEquals(1, wholeWordOnly.size)

        val caseSensitiveMiss = PdfTextSearch.searchPages(pages, "personal", caseSensitive = true, wholeWord = false)
        assertTrue(caseSensitiveMiss.isEmpty())
    }

    @Test
    fun searchPages_emptyQueryReturnsEmptyList() {
        assertTrue(PdfTextSearch.searchPages(samplePages(), "   ").isEmpty())
    }

    @Test
    fun searchPages_wholeWordSupportsPunctuationTokens() {
        val punctPages = listOf(
            ExtractedPageText(
                pageIndex = 0,
                plainText = "Use C++ or \$100 today (not C++bar or x\$100).",
                words = emptyList()
            )
        )
        val cppMatches = PdfTextSearch.searchPages(punctPages, "C++", wholeWord = true)
        assertEquals(1, cppMatches.size)

        val priceMatches = PdfTextSearch.searchPages(punctPages, "\$100", wholeWord = true)
        assertEquals(1, priceMatches.size)
    }

    @Test
    fun searchPages_plainTextFallbackAddsEllipsisForLongContext() {
        val longText = "Alpha beta gamma delta epsilon TARGET zeta eta theta iota kappa lambda mu"
        val pages = listOf(ExtractedPageText(pageIndex = 2, plainText = longText, words = emptyList()))
        val matches = PdfTextSearch.searchPages(pages, "TARGET")
        assertEquals(1, matches.size)
        assertEquals(2, matches.single().pageIndex)
        assertTrue(matches.single().rects.isEmpty())
        assertTrue(matches.single().snippet.startsWith("..."))
        assertTrue(matches.single().snippet.endsWith("..."))
    }

    @Test
    fun searchPages_collapsesRepeatedWhitespaceAndNbspInSnippet() {
        val pages = listOf(
            ExtractedPageText(
                pageIndex = 0,
                plainText = "First\u00A0\u00A0   second\r\n\tMATCH   third",
                words = emptyList()
            )
        )
        val matches = PdfTextSearch.searchPages(pages, "MATCH")
        assertEquals(1, matches.size)
        assertEquals("First second MATCH third", matches.single().snippet)
    }

    @Test
    fun searchRegexPages_findsEmailMatchesAcrossWordBoxes() {
        val words = listOf(
            TextWordBox("Contact", NormRect(0.10f, 0.10f, 0.25f, 0.13f)),
            TextWordBox("dev@example.com", NormRect(0.26f, 0.10f, 0.55f, 0.13f)),
            TextWordBox("now.", NormRect(0.56f, 0.10f, 0.65f, 0.13f))
        )
        val pages = listOf(ExtractedPageText(0, "Contact dev@example.com now.", words))
        val matches = PdfTextSearch.searchRegexPages(pages, Regex("""[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}"""))
        assertEquals(1, matches.size)
        assertEquals(1, matches.single().rects.size)
    }

    @Test
    fun searchRegexPages_fallsBackToPlainTextWhenWordBoxesEmpty() {
        val pages = listOf(
            ExtractedPageText(pageIndex = 3, plainText = "Reach support@example.org for help", words = emptyList())
        )
        val matches = PdfTextSearch.searchRegexPages(pages, Regex("""\S+@\S+\.\S+"""))
        assertEquals(1, matches.size)
        assertEquals(3, matches.single().pageIndex)
        assertTrue(matches.single().rects.isEmpty())
    }

    @Test
    fun mergeLineRects_normalizesInvertedRectBeforeSorting() {
        val inverted = NormRect(left = 0.40f, top = 0.25f, right = 0.10f, bottom = 0.20f)
        val next = NormRect(left = 0.41f, top = 0.20f, right = 0.60f, bottom = 0.25f)
        val merged = PdfTextSearch.mergeLineRects(listOf(inverted, next))
        assertEquals(1, merged.size)
        assertEquals(0.10f, merged.single().left, 0.001f)
        assertEquals(0.60f, merged.single().right, 0.001f)
    }

    @Test
    fun countMatchesByPageAndHasMatchOnPage_summarizeHits() {
        val matches = PdfTextSearch.searchPages(samplePages(), "PDF")
        assertEquals(mapOf(0 to 1, 1 to 1), PdfTextSearch.countMatchesByPage(matches))
        assertTrue(PdfTextSearch.hasMatchOnPage(matches, 0))
        assertTrue(PdfTextSearch.hasMatchOnPage(matches, 1))
        assertFalse(PdfTextSearch.hasMatchOnPage(matches, 2))
    }
}
