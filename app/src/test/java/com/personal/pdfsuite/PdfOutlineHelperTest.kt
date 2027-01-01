package com.personal.pdfsuite.pdf

import com.personal.pdfsuite.model.OutlineNode
import com.personal.pdfsuite.model.PageOperation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfOutlineHelperTest {

    @Test
    fun normalizeLevels_promotesFirstOrphanAndClampsSkippedDepths() {
        val raw = listOf(
            OutlineNode(id = "a", title = "Orphan Subchapter", pageIndex = 0, level = 3),
            OutlineNode(id = "b", title = "Deep Child", pageIndex = 1, level = 5),
            OutlineNode(id = "c", title = "Nested", pageIndex = 2, level = 8),
            OutlineNode(id = "d", title = "Back To Top", pageIndex = 3, level = 0)
        )

        val normalized = PdfOutlineHelper.normalizeLevels(raw)

        assertEquals(listOf(1, 2, 3, 1), normalized.map { it.level })
        assertTrue(PdfOutlineHelper.normalizeLevels(emptyList()).isEmpty())
    }

    @Test
    fun remapForPageRange_filtersAndShiftsPageIndices() {
        val outline = listOf(
            OutlineNode(id = "1", title = "Intro", pageIndex = 0, level = 1),
            OutlineNode(id = "2", title = "Sec A", pageIndex = 2, level = 2),
            OutlineNode(id = "3", title = "Sec B", pageIndex = 4, level = 2),
            OutlineNode(id = "4", title = "End", pageIndex = 6, level = 1)
        )

        val splitChunk = PdfOutlineHelper.remapForPageRange(outline, start0 = 2, end0 = 4)

        assertEquals(listOf("2", "3"), splitChunk.map { it.id })
        assertEquals(listOf(0, 2), splitChunk.map { it.pageIndex })
        // Leading level-2 orphan gets promoted to level 1; subsequent sibling stays nested <= 2
        assertEquals(listOf(1, 2), splitChunk.map { it.level })
    }

    @Test
    fun remapForOperations_mapsReorderedPagesAndDropsDeletedOnes() {
        val outline = listOf(
            OutlineNode(id = "p0", title = "Cover", pageIndex = 0, level = 1),
            OutlineNode(id = "p1", title = "Removed", pageIndex = 1, level = 2),
            OutlineNode(id = "p2", title = "Body", pageIndex = 2, level = 3)
        )
        // Blank cover inserted at index 0, old page 2 moved to index 1, old page 0 moved to index 2, old page 1 removed
        val ops = listOf(
            PageOperation(originalIndex = null),
            PageOperation(originalIndex = 2),
            PageOperation(originalIndex = 0)
        )

        val remapped = PdfOutlineHelper.remapForOperations(outline, ops)

        assertEquals(listOf("p0", "p2"), remapped.map { it.id })
        assertEquals(listOf(2, 1), remapped.map { it.pageIndex })
        assertEquals(listOf(1, 2), remapped.map { it.level })
    }

    @Test
    fun buildRotatePageOps_appliesDeltaOnlyToTargetPage() {
        val ops = PdfOutlineHelper.buildRotatePageOps(pageCount = 4, targetPageIndex = 2, deltaDeg = 90)

        assertEquals(4, ops.size)
        assertEquals(listOf(0, 1, 2, 3), ops.map { it.originalIndex })
        assertEquals(listOf(0, 0, 90, 0), ops.map { it.rotationDelta })
    }

    @Test
    fun buildInsertBlankAfterOps_insertsBlankAtMiddleAndBeforeFirstPage() {
        val midOps = PdfOutlineHelper.buildInsertBlankAfterOps(pageCount = 3, afterPageIndex = 1)
        assertEquals(listOf(0, 1, null, 2), midOps.map { it.originalIndex })

        val headOps = PdfOutlineHelper.buildInsertBlankAfterOps(pageCount = 2, afterPageIndex = -1)
        assertNull(headOps.first().originalIndex)
        assertEquals(listOf(null, 0, 1), headOps.map { it.originalIndex })
    }

    @Test
    fun buildDeletePageOps_removesOnlyTargetPage() {
        val ops = PdfOutlineHelper.buildDeletePageOps(pageCount = 3, targetPageIndex = 1)
        assertEquals(listOf(0, 2), ops.map { it.originalIndex })
    }

    @Test(expected = IllegalArgumentException::class)
    fun buildDeletePageOps_rejectsSinglePageDocument() {
        PdfOutlineHelper.buildDeletePageOps(pageCount = 1, targetPageIndex = 0)
    }

    @Test
    fun buildDuplicatePageOps_insertsCopyImmediatelyAfterTarget() {
        val ops = PdfOutlineHelper.buildDuplicatePageOps(pageCount = 3, targetPageIndex = 1)
        assertEquals(listOf(0, 1, 1, 2), ops.map { it.originalIndex })
        assertEquals(listOf(false, false, true, false), ops.map { it.isCopy })
    }

    @Test
    fun findActiveNodeId_picksClosestPrecedingNodeEvenWhenCustomBookmarkIsEarlier() {
        val outlineAndBookmarks = listOf(
            OutlineNode(id = "ch1", title = "Chapter 1", pageIndex = 0, level = 1),
            OutlineNode(id = "ch2", title = "Chapter 2", pageIndex = 8, level = 1),
            OutlineNode(id = "ch3", title = "Chapter 3", pageIndex = 15, level = 1),
            OutlineNode(id = "bm1", title = "Early Bookmark", pageIndex = 2, level = 1, isCustomBookmark = true)
        )

        assertEquals("ch2", PdfOutlineHelper.findActiveNodeId(outlineAndBookmarks, currentPageIndex = 10))
        assertEquals("bm1", PdfOutlineHelper.findActiveNodeId(outlineAndBookmarks, currentPageIndex = 4))
        assertNull(PdfOutlineHelper.findActiveNodeId(emptyList(), currentPageIndex = 0))
    }

    @Test
    fun buildRotatePageOps_handlesNegativeDeltaAndEmptyPageCount() {
        val ops = PdfOutlineHelper.buildRotatePageOps(pageCount = 3, targetPageIndex = 1, deltaDeg = -90)
        assertEquals(listOf(0, -90, 0), ops.map { it.rotationDelta })
        assertTrue(PdfOutlineHelper.buildRotatePageOps(pageCount = 0, targetPageIndex = 0, deltaDeg = 90).isEmpty())
    }

    @Test
    fun remapForOperations_keepsFirstOccurrenceWhenPageDuplicated() {
        val outline = listOf(
            OutlineNode(id = "a", title = "Target", pageIndex = 1, level = 1)
        )
        val ops = listOf(
            PageOperation(originalIndex = 0),
            PageOperation(originalIndex = 1),
            PageOperation(originalIndex = 1, isCopy = true)
        )
        val remapped = PdfOutlineHelper.remapForOperations(outline, ops)
        assertEquals(1, remapped.size)
        assertEquals(1, remapped.single().pageIndex)
    }

    @Test
    fun formatTocMarkdown_indentsByLevelAndLinksPages() {
        val nodes = listOf(
            OutlineNode(id = "1", title = "Intro", pageIndex = 0, level = 1),
            OutlineNode(id = "2", title = "Details", pageIndex = 3, level = 2)
        )
        val md = PdfOutlineHelper.formatTocMarkdown(nodes)
        assertEquals("- [Intro](#page-1) *(p. 1)*\n  - [Details](#page-4) *(p. 4)*", md)
    }

    @Test
    fun formatTocMarkdown_escapesBracketsAndCollapsesNewlines() {
        val nodes = listOf(
            OutlineNode(id = "1", title = "Part [A]\nOverview", pageIndex = 1, level = 1)
        )
        assertEquals("- [Part \\[A\\] Overview](#page-2) *(p. 2)*", PdfOutlineHelper.formatTocMarkdown(nodes))
    }

    @Test
    fun filterNodes_matchesTitleOrOneBasedPageNumber() {
        val nodes = listOf(
            OutlineNode(id = "1", title = "Introduction", pageIndex = 0, level = 1),
            OutlineNode(id = "2", title = "Methods", pageIndex = 4, level = 1),
            OutlineNode(id = "3", title = "Appendix", pageIndex = 9, level = 1)
        )
        assertEquals(3, PdfOutlineHelper.filterNodes(nodes, "  ").size)
        assertEquals(listOf("2"), PdfOutlineHelper.filterNodes(nodes, "meth").map { it.id })
        assertEquals(listOf("2"), PdfOutlineHelper.filterNodes(nodes, "5").map { it.id })
        assertEquals(listOf("3"), PdfOutlineHelper.filterNodes(nodes, "p. 10").map { it.id })
        assertTrue(PdfOutlineHelper.filterNodes(nodes, "missing").isEmpty())
    }
}
