package com.personal.pdfsuite.pdf

import org.junit.Assert.assertEquals
import org.junit.Test

class PdfFileNamesTest {

    @Test
    fun sanitize_replacesTraversalAndIllegalCharacters() {
        assertEquals(
            "_evil_doc_name_.pdf",
            PdfFileNames.sanitize("../evil:doc*name?.pdf")
        )
        assertEquals(
            "a_b.pdf",
            PdfFileNames.sanitize("a/../b.pdf")
        )
        assertEquals(
            "report_final.pdf",
            PdfFileNames.sanitize("report\u0000final.pdf")
        )
    }

    @Test
    fun sanitize_usesFallbackWhenEmptyOrOnlyDotsAndSpaces() {
        assertEquals("fallback.pdf", PdfFileNames.sanitize("   ...  ", fallback = "fallback.pdf"))
        assertEquals("fallback.pdf", PdfFileNames.sanitize(" . . . ", fallback = "fallback.pdf"))
        assertEquals("document.pdf", PdfFileNames.sanitize(""))
    }

    @Test
    fun stripPdfExtension_removesCaseInsensitiveSuffixAndSanitizes() {
        assertEquals("My Report", PdfFileNames.stripPdfExtension("My Report.PDF"))
        assertEquals("trimmed", PdfFileNames.stripPdfExtension("  trimmed.pdf   "))
        assertEquals("doc", PdfFileNames.stripPdfExtension(".pdf", fallback = "doc"))
        assertEquals("a_b", PdfFileNames.stripPdfExtension("a/b.pdf"))
    }

    @Test
    fun formatFileSize_formatsBytesKbAndMb() {
        assertEquals("0 B", PdfFileNames.formatFileSize(0L))
        assertEquals("<1 KB", PdfFileNames.formatFileSize(512L))
        assertEquals("1 KB", PdfFileNames.formatFileSize(1024L))
        assertEquals("41 KB", PdfFileNames.formatFileSize(42_500L))
        assertEquals("2.5 MB", PdfFileNames.formatFileSize(2_621_440L))
        assertEquals("1.50 GB", PdfFileNames.formatFileSize(1_610_612_736L))
    }

    @Test
    fun sanitize_stripsDelControlCharacter() {
        assertEquals("clean_name.pdf", PdfFileNames.sanitize("clean\u007Fname.pdf"))
    }

    @Test
    fun withSuffix_buildsSanitizedExportFilename() {
        assertEquals("Report_grayscale.pdf", PdfFileNames.withSuffix("Report.PDF", "grayscale"))
        assertEquals("my_doc_split.pdf", PdfFileNames.withSuffix("my:doc.pdf", "split/1".replace("/", "_")))
        assertEquals("notes_export.md", PdfFileNames.withSuffix("notes.pdf", "export", extension = ".md"))
        assertEquals("doc.pdf", PdfFileNames.withSuffix(".pdf", "   "))
    }
}
