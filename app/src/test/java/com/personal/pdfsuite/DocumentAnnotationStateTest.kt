package com.personal.pdfsuite.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentAnnotationStateTest {

    @Test
    fun reorderZOrder_movesTargetToFrontAndBack() {
        val a = StampOverlayItem(id = "a", pageIndex = 0, kind = StampKind.TEXT_STAMP, rect = NormRect(0.1f, 0.1f, 0.3f, 0.2f), text = "A")
        val b = StampOverlayItem(id = "b", pageIndex = 0, kind = StampKind.IMAGE, rect = NormRect(0.2f, 0.2f, 0.4f, 0.3f))
        val c = StampOverlayItem(id = "c", pageIndex = 0, kind = StampKind.TEXT_STAMP, rect = NormRect(0.3f, 0.3f, 0.5f, 0.4f), text = "C")

        val state = DocumentAnnotationState(stamps = listOf(a, b, c))
        assertEquals(listOf("b", "c", "a"), state.reorderZOrder("a", toFront = true).stamps.map { it.id })
        assertEquals(listOf("c", "a", "b"), state.reorderZOrder("c", toFront = false).stamps.map { it.id })
    }

    @Test
    fun removeByIdAndSummaryItems_trackAnnotationsCorrectly() {
        val note = StickyNoteItem(id = "n1", pageIndex = 2, x = 0.5f, y = 0.5f, text = "Check clause")
        val mask = MaskBoxItem(id = "m1", pageIndex = 0, isRedaction = true, rect = NormRect(0.1f, 0.1f, 0.3f, 0.2f))
        val stroke = InkStrokeItem(id = "s1", pageIndex = 1, points = listOf(NormPoint(0.1f, 0.1f)), colorArgb = 0xFF000000)

        val state = DocumentAnnotationState(
            notes = listOf(note),
            masks = listOf(mask),
            strokes = listOf(stroke)
        )

        assertEquals(3, state.totalCount)
        assertTrue(state.hasRedactions)

        val summaries = state.summaryItems()
        assertEquals(listOf(0, 1, 2), summaries.map { it.pageIndex })
        assertEquals(listOf("Redaction Box", "Pen Stroke", "Sticky Note (Personal PDF Suite)"), summaries.map { it.title })

        val afterDelete = state.removeById("m1")
        assertEquals(2, afterDelete.totalCount)
        assertFalse(afterDelete.hasRedactions)
    }

    @Test
    fun duplicateById_clonesUnlockedWithNewIdAndKeepsSizeNearEdges() {
        val stamp = StampOverlayItem(
            id = "st1",
            pageIndex = 0,
            kind = StampKind.TEXT_STAMP,
            rect = NormRect(0.79f, 0.88f, 0.99f, 0.98f),
            text = "APPROVED",
            locked = true
        )
        val note = StickyNoteItem(id = "n1", pageIndex = 1, x = 0.95f, y = 0.95f, text = "Edge note", locked = true)
        val state = DocumentAnnotationState(stamps = listOf(stamp), notes = listOf(note))

        val (afterStamp, newStampId) = state.duplicateById("st1", offset = 0.03f)
        assertNotNull(newStampId)
        assertNotEquals("st1", newStampId)
        assertEquals(2, afterStamp.stamps.size)
        val clonedStamp = afterStamp.stamps.first { it.id == newStampId }
        assertFalse(clonedStamp.locked)
        assertEquals(0.20f, clonedStamp.rect.width, 0.001f)
        assertEquals(0.10f, clonedStamp.rect.height, 0.001f)
        assertEquals(0.76f, clonedStamp.rect.left, 0.001f)
        assertEquals(0.85f, clonedStamp.rect.top, 0.001f)

        val (afterNote, newNoteId) = afterStamp.duplicateById("n1", offset = 0.03f)
        assertNotNull(newNoteId)
        assertEquals(2, afterNote.notes.size)
        val clonedNote = afterNote.notes.first { it.id == newNoteId }
        assertFalse(clonedNote.locked)
        assertEquals(0.92f, clonedNote.x, 0.001f)
        assertEquals(0.92f, clonedNote.y, 0.001f)
    }

    @Test
    fun formatSummaryReport_groupsByPageAndIncludesDetails() {
        val state = DocumentAnnotationState(
            notes = listOf(StickyNoteItem(id = "n1", pageIndex = 2, x = 0.5f, y = 0.5f, text = "Check clause")),
            masks = listOf(MaskBoxItem(id = "m1", pageIndex = 0, isRedaction = true, rect = NormRect(0.1f, 0.1f, 0.3f, 0.2f)))
        )

        val report = state.formatSummaryReport("Contract.pdf").replace("\r\n", "\n")
        assertTrue(report.contains("Annotations Summary — Contract.pdf"))
        assertTrue(report.contains("Total items: 2"))
        assertTrue(report.contains("Pages annotated: 2"))
        assertTrue(report.contains("Page 1:\n  - Redaction Box"))
        assertTrue(report.contains("Page 3:\n  - Sticky Note (Personal PDF Suite): Check clause"))
        assertTrue(DocumentAnnotationState().formatSummaryReport("").contains("No pending annotations."))
    }

    @Test
    fun shiftPreservingDirection_keepsArrowVectorAndLengthAtEdges() {
        val arrow = NormRect(left = 0.8f, top = 0.9f, right = 0.6f, bottom = 0.7f)
        val shifted = arrow.shiftPreservingDirection(dx = 0.3f, dy = 0.2f)
        assertEquals(1.0f, shifted.left, 0.001f)
        assertEquals(1.0f, shifted.top, 0.001f)
        assertEquals(0.8f, shifted.right, 0.001f)
        assertEquals(0.8f, shifted.bottom, 0.001f)
        assertEquals(arrow.right - arrow.left, shifted.right - shifted.left, 0.001f)
        assertEquals(arrow.bottom - arrow.top, shifted.bottom - shifted.top, 0.001f)
    }

    @Test
    fun resizeCornerPreservingDirection_movesBottomRightCornerAcrossQuadrants() {
        // Down-right arrow moves (right, bottom)
        val dr = NormRect(0.2f, 0.2f, 0.6f, 0.6f).resizeCornerPreservingDirection(0.1f, 0.05f)
        assertEquals(0.2f, dr.left, 0.001f)
        assertEquals(0.2f, dr.top, 0.001f)
        assertEquals(0.7f, dr.right, 0.001f)
        assertEquals(0.65f, dr.bottom, 0.001f)

        // Up-left arrow moves (left, top) — bottom-right corner of its bbox
        val ul = NormRect(0.6f, 0.6f, 0.2f, 0.2f).resizeCornerPreservingDirection(0.1f, 0.05f)
        assertEquals(0.7f, ul.left, 0.001f)
        assertEquals(0.65f, ul.top, 0.001f)
        assertEquals(0.2f, ul.right, 0.001f)
        assertEquals(0.2f, ul.bottom, 0.001f)

        // Down-left arrow moves (left, bottom)
        val dl = NormRect(0.6f, 0.2f, 0.2f, 0.6f).resizeCornerPreservingDirection(0.1f, 0.05f)
        assertEquals(0.7f, dl.left, 0.001f)
        assertEquals(0.2f, dl.top, 0.001f)
        assertEquals(0.2f, dl.right, 0.001f)
        assertEquals(0.65f, dl.bottom, 0.001f)

        // Up-right arrow moves (right, top)
        val ur = NormRect(0.2f, 0.6f, 0.6f, 0.2f).resizeCornerPreservingDirection(0.1f, 0.05f)
        assertEquals(0.2f, ur.left, 0.001f)
        assertEquals(0.65f, ur.top, 0.001f)
        assertEquals(0.7f, ur.right, 0.001f)
        assertEquals(0.2f, ur.bottom, 0.001f)
    }

    @Test
    fun documentTextStats_countsWordsAndTrimmedCharsAcrossPages() {
        val stats = DocumentTextStats.fromPageTexts(
            listOf("  Hello   world\nPDF ", "   ", "One\ttwo\nthree")
        )
        assertEquals(6, stats.wordCount)
        assertEquals("Hello   world\nPDF".length + "One\ttwo\nthree".length, stats.charCount)

        val empty = DocumentTextStats.fromPageTexts(emptyList())
        assertEquals(0, empty.wordCount)
        assertEquals(0, empty.charCount)
        assertEquals(0, empty.estimatedReadingMinutes)
        assertEquals(1, DocumentTextStats(wordCount = 1, charCount = 4).estimatedReadingMinutes)
        assertEquals(1, DocumentTextStats(wordCount = 200, charCount = 900).estimatedReadingMinutes)
        assertEquals(2, DocumentTextStats(wordCount = 201, charCount = 905).estimatedReadingMinutes)
        assertEquals(3, DocumentTextStats(wordCount = 450, charCount = 2100).estimatedReadingMinutes)
    }

    @Test
    fun removeByPage_clearsOnlyTargetPageAndPreservesOthers() {
        val state = DocumentAnnotationState(
            notes = listOf(
                StickyNoteItem(id = "n0", pageIndex = 0, x = 0.2f, y = 0.2f, text = "Keep"),
                StickyNoteItem(id = "n1", pageIndex = 1, x = 0.5f, y = 0.5f, text = "Drop")
            ),
            strokes = listOf(
                InkStrokeItem(id = "s1", pageIndex = 1, points = listOf(NormPoint(0.1f, 0.1f)), colorArgb = 0xFF000000)
            )
        )
        assertTrue(state.hasAnnotationsOnPage(0))
        assertTrue(state.hasAnnotationsOnPage(1))
        assertFalse(state.hasAnnotationsOnPage(2))
        assertEquals(1, state.countOnPage(0))
        assertEquals(2, state.countOnPage(1))
        assertEquals(0, state.countOnPage(2))

        val cleared = state.removeByPage(1)
        assertTrue(cleared.hasAnnotationsOnPage(0))
        assertFalse(cleared.hasAnnotationsOnPage(1))
        assertEquals(1, cleared.totalCount)
        assertEquals("n0", cleared.notes.single().id)
    }

    @Test
    fun summaryItems_omitsEmptyParenthesesWhenAuthorBlank() {
        val state = DocumentAnnotationState(
            notes = listOf(StickyNoteItem(id = "n1", pageIndex = 0, x = 0.2f, y = 0.2f, text = "Memo", author = "   "))
        )
        assertEquals("Sticky Note", state.summaryItems().single().title)
    }

    @Test
    fun reorderZOrder_noOpsOnMissingIdOrSingleItem() {
        val only = StampOverlayItem(
            id = "only",
            pageIndex = 0,
            kind = StampKind.TEXT_STAMP,
            rect = NormRect(0.1f, 0.1f, 0.3f, 0.2f),
            text = "OK"
        )
        val singleState = DocumentAnnotationState(stamps = listOf(only))
        assertEquals(listOf("only"), singleState.reorderZOrder("only", toFront = true).stamps.map { it.id })
        assertEquals(listOf("only"), singleState.reorderZOrder("missing", toFront = false).stamps.map { it.id })
    }

    @Test
    fun pageOperationDisplayLabel_formatsBlankCopyAndNormalizedRotation() {
        assertEquals("Page 2", PageOperation(originalIndex = 1).displayLabel())
        assertEquals("Blank A4", PageOperation(originalIndex = null).displayLabel())
        assertEquals("Page 3 (Copy) (270°)", PageOperation(originalIndex = 2, rotationDelta = -90, isCopy = true).displayLabel())
    }

    @Test
    fun pageInfoAspectRatio_clampsExtremesAndZeroHeight() {
        assertEquals(0.75f, PageInfo(0, 600f, 800f, 0).aspectRatio, 0.001f)
        assertEquals(5f, PageInfo(1, 1000f, 0f, 0).aspectRatio, 0.001f)
        assertEquals(0.2f, PageInfo(2, 50f, 1000f, 0).aspectRatio, 0.001f)
    }

    @Test
    fun pageInfoDisplayLabel_prefersLogicalLabelWithPhysicalFallback() {
        assertEquals("ii", PageInfo(1, 600f, 800f, 0, pageLabel = " ii ").displayLabel())
        assertEquals("2", PageInfo(1, 600f, 800f, 0, pageLabel = "   ").displayLabel())
    }

    @Test
    fun describeDeltaFrom_reportsSingleMultipleAndEditChanges() {
        val empty = DocumentAnnotationState()
        val oneNote = empty.copy(notes = listOf(StickyNoteItem(id = "n1", pageIndex = 0, x = 0.1f, y = 0.1f, text = "A")))
        val editedNote = oneNote.copy(notes = listOf(oneNote.notes.single().copy(text = "B")))
        val twoItems = oneNote.copy(masks = listOf(MaskBoxItem(id = "m1", pageIndex = 0, isRedaction = false, rect = NormRect(0.1f, 0.1f, 0.2f, 0.2f))))
        assertEquals("Sticky Note", oneNote.describeDeltaFrom(empty))
        assertEquals("Sticky Note edit", editedNote.describeDeltaFrom(oneNote))
        assertEquals("2 items", twoItems.describeDeltaFrom(empty))
    }

    @Test
    fun computeShapeMeasurements_calculatesLineDistanceAndRectArea() {
        val pages = listOf(PageInfo(0, 720f, 720f, 0)) // 10 in x 10 in
        val line = ShapeAnnotationItem(id = "l1", pageIndex = 0, type = ShapeType.LINE, rect = NormRect(0f, 0f, 0.3f, 0.4f)) // 3 x 4 in -> 5 in
        val rect = ShapeAnnotationItem(id = "r1", pageIndex = 0, type = ShapeType.RECTANGLE, rect = NormRect(0f, 0f, 0.2f, 0.5f)) // 2 x 5 in -> P=14, A=10
        val out = computeShapeMeasurements(pages, listOf(line, rect), unitsPerInch = 1f, unitLabel = "in")
        assertEquals(2, out.size)
        assertEquals(5f, out[0].lengthValue, 0.01f)
        assertEquals(14f, out[1].lengthValue, 0.01f)
        assertEquals(10f, out[1].areaValue!!, 0.01f)
    }

    @Test
    fun headerFooterAndSanitizeHasFlags_detectNonEmptySelections() {
        assertFalse(HeaderFooterConfig(footerCenter = "").hasContent)
        assertTrue(HeaderFooterConfig(headerLeft = "Draft").hasContent)
        assertFalse(SanitizeOptions(stripMetadata = false, stripJavaScriptAndActions = false, stripAttachments = false, stripAnnotations = false).hasSelection)
        assertTrue(SanitizeOptions(stripMetadata = false, stripJavaScriptAndActions = false, stripAttachments = true, stripAnnotations = false).hasSelection)
    }

    @Test
    fun formatSummaryReport_includesReviewStatusAndReplies() {
        val note = StickyNoteItem(
            id = "n1",
            pageIndex = 0,
            x = 0.5f,
            y = 0.5f,
            text = "Fix typo",
            author = "Alice",
            reviewStatus = ReviewStatus.ACCEPTED,
            replies = listOf(NoteReply(id = "r1", author = "Bob", text = "Done"))
        )
        val report = DocumentAnnotationState(notes = listOf(note)).formatSummaryReport("spec.pdf")
        assertTrue(report.contains("[Accepted]"))
        assertTrue(report.contains("(1 reply)"))
        assertTrue(report.contains("Bob: Done"))
    }

    @Test
    fun documentTextStats_handlesBlankAndEstimatesReadingTime() {
        val blank = DocumentTextStats.fromPageTexts(listOf("", "   \n  "))
        assertEquals(0, blank.wordCount)
        assertEquals(0, blank.estimatedReadingMinutes)

        val fourHundredWords = (1..400).joinToString(" ") { "word" }
        val full = DocumentTextStats.fromPageTexts(listOf(fourHundredWords))
        assertEquals(400, full.wordCount)
        assertEquals(2, full.estimatedReadingMinutes)
    }

    @Test
    fun documentMetadata_formatSummaryIncludesFieldsAndStats() {
        val meta = DocumentMetadata(
            title = "Spec",
            author = "Alice",
            pageCount = 12,
            isEncrypted = true,
            fileSizeBytes = 2048L
        )
        val summary = meta.formatSummary("2 KB", wordCount = 300, charCount = 1800, linkCount = 4)
        assertTrue(summary.contains("Title: Spec"))
        assertTrue(summary.contains("Author: Alice"))
        assertTrue(summary.contains("Pages: 12"))
        assertTrue(summary.contains("Encrypted: Yes"))
        assertTrue(summary.contains("Words: 300 | Characters: 1800 | Links: 4"))
    }

    @Test
    fun toolModeFlags_classifyDrawingAndMarkupTools() {
        assertTrue(ToolMode.PEN.isDragDrawing)
        assertTrue(ToolMode.HIGHLIGHTER.isDragDrawing)
        assertTrue(ToolMode.HIGHLIGHT_TEXT.isTextMarkup)
        assertFalse(ToolMode.READ.isDragDrawing)
        assertFalse(ToolMode.READ.isTextMarkup)
    }

    @Test
    fun documentSecurityInfo_formatSummaryReportsEncryptionAndFlags() {
        val sec = DocumentSecurityInfo(
            isEncrypted = true,
            encryptionFilter = "Standard",
            keyLengthBits = 256,
            encryptionVersion = 5,
            isOwnerUnlocked = false,
            canPrint = true,
            canExtractContent = false
        )
        val report = sec.formatSummary()
        assertTrue(report.contains("Encrypted: Yes (Standard, 256-bit, v5)"))
        assertTrue(report.contains("Access: User"))
        assertTrue(report.contains("Printing: Allowed"))
        assertTrue(report.contains("Copying Text: Restricted"))
    }

    @Test
    fun pageBoxMetrics_formatDimensionsConvertsPtToMmAndInches() {
        val a4 = PageBoxMetrics("MediaBox", widthPt = 595.28f, heightPt = 841.89f, lowerLeftX = 0f, lowerLeftY = 0f)
        val formatted = a4.formatDimensions()
        assertTrue(formatted.contains("595.3 × 841.9 pt"))
        assertTrue(formatted.contains("210.0 × 297.0 mm"))
        assertTrue(formatted.contains("8.27 × 11.69 in"))
    }

    @Test
    fun normRect_normalizesInvertedContainsIntersectsAndGeometry() {
        val inv = NormRect(left = 0.6f, top = 0.8f, right = 0.2f, bottom = 0.4f)
        assertTrue(inv.contains(0.4f, 0.6f, pad = 0f))
        assertTrue(inv.intersects(NormRect(0.1f, 0.3f, 0.3f, 0.5f)))
        assertEquals(0.4f, inv.center().x, 0.001f)
        assertEquals(0.6f, inv.center().y, 0.001f)
        assertEquals(0.16f, inv.area(), 0.001f)
    }

    @Test
    fun lockedCountAndAnnotatedPageIndices_trackAcrossLayers() {
        val state = DocumentAnnotationState(
            notes = listOf(StickyNoteItem(id = "n1", pageIndex = 3, x = 0.5f, y = 0.5f, text = "A", locked = true)),
            shapes = listOf(ShapeAnnotationItem(id = "s1", pageIndex = 1, type = ShapeType.RECTANGLE, rect = NormRect(0.1f, 0.1f, 0.2f, 0.2f), locked = false)),
            stamps = listOf(StampOverlayItem(id = "t1", pageIndex = 1, kind = StampKind.TEXT_STAMP, rect = NormRect(0.2f, 0.2f, 0.4f, 0.3f), text = "OK", locked = true))
        )
        assertEquals(2, state.lockedCount())
        assertEquals(listOf(1, 3), state.annotatedPageIndices())
    }

    @Test
    fun recentDocumentEntry_formatSubtitleIncludesResumePageOnlyWhenPositive() {
        val entry = RecentDocumentEntry("content://a", "a.pdf", 0L, 2048L)
        assertEquals("2 KB • Today", entry.formatSubtitle("2 KB", lastPage0 = 0, dateText = "Today"))
        assertEquals("2 KB • p. 4 • Today", entry.formatSubtitle("2 KB", lastPage0 = 3, dateText = "Today"))
    }

    @Test
    fun reviewStatus_badgeColorArgbReturnsDistinctStateColors() {
        assertEquals(0L, ReviewStatus.NONE.badgeColorArgb())
        assertEquals(0xFF16A34AL, ReviewStatus.ACCEPTED.badgeColorArgb())
        assertEquals(0xFF16A34AL, ReviewStatus.COMPLETED.badgeColorArgb())
        assertEquals(0xFFDC2626L, ReviewStatus.REJECTED.badgeColorArgb())
        assertEquals(0xFF64748BL, ReviewStatus.CANCELLED.badgeColorArgb())
    }

    @Test
    fun normRect_guardsNonFiniteAndReportsAbsoluteSize() {
        val nonFinite = NormRect(Float.NaN, Float.POSITIVE_INFINITY, 0.5f, 0.25f).normalized()
        assertEquals(0f, nonFinite.left, 0.001f)
        assertEquals(0.5f, nonFinite.right, 0.001f)
        assertEquals(0f, nonFinite.top, 0.001f)
        assertEquals(0.25f, nonFinite.bottom, 0.001f)

        val inv = NormRect(0.8f, 0.7f, 0.2f, 0.1f)
        assertEquals(0.6f, inv.width, 0.001f)
        assertEquals(0.6f, inv.height, 0.001f)
    }

    @Test
    fun formatSummaryReport_collapsesMultilineNoteText() {
        val state = DocumentAnnotationState(
            notes = listOf(
                StickyNoteItem(id = "n1", pageIndex = 0, x = 0.2f, y = 0.3f, text = "Line 1\r\nLine 2\nLine 3", author = "QA")
            )
        )
        val report = state.formatSummaryReport("spec.pdf")
        assertTrue(report.contains("- Sticky Note (QA): Line 1 Line 2 Line 3"))
    }

    @Test
    fun pageInfo_orientationLabelAndIsLandscape() {
        val land = PageInfo(0, 842f, 595f, 0)
        val port = PageInfo(1, 595f, 842f, 0)
        val sq = PageInfo(2, 600f, 600f, 0)
        assertTrue(land.isLandscape)
        assertEquals("Landscape", land.orientationLabel())
        assertFalse(port.isLandscape)
        assertEquals("Portrait", port.orientationLabel())
        assertFalse(sq.isLandscape)
        assertEquals("Square", sq.orientationLabel())
    }

    @Test
    fun countByPageAndReviewStatusCounts_summarizeState() {
        val state = DocumentAnnotationState(
            notes = listOf(
                StickyNoteItem(id = "n1", pageIndex = 2, x = 0.1f, y = 0.1f, text = "A", reviewStatus = ReviewStatus.ACCEPTED),
                StickyNoteItem(id = "n2", pageIndex = 2, x = 0.2f, y = 0.2f, text = "B", reviewStatus = ReviewStatus.REJECTED),
                StickyNoteItem(id = "n3", pageIndex = 0, x = 0.3f, y = 0.3f, text = "C", reviewStatus = ReviewStatus.ACCEPTED),
                StickyNoteItem(id = "n4", pageIndex = 0, x = 0.4f, y = 0.4f, text = "D", reviewStatus = ReviewStatus.NONE)
            ),
            shapes = listOf(
                ShapeAnnotationItem(id = "s1", pageIndex = 5, type = ShapeType.LINE, rect = NormRect(0.1f, 0.1f, 0.3f, 0.3f))
            )
        )
        assertEquals(mapOf(0 to 2, 2 to 2, 5 to 1), state.countByPage())
        assertEquals(listOf(0, 2, 5), state.countByPage().keys.toList())
        assertEquals(mapOf(ReviewStatus.ACCEPTED to 2, ReviewStatus.REJECTED to 1), state.reviewStatusCounts())
    }

    @Test
    fun documentMetadata_collapsesNewlinesAndTracksEditableFields() {
        assertFalse(DocumentMetadata().hasEditableFields)
        val meta = DocumentMetadata(title = "Annual\r\nReport", author = "QA\nTeam", pageCount = 12)
        assertTrue(meta.hasEditableFields)
        val summary = meta.formatSummary("1.2 MB")
        assertTrue(summary.contains("Title: Annual Report"))
        assertTrue(summary.contains("Author: QA Team"))
    }

    @Test
    fun securityInfo_restrictedPermissionLabelsReportsOnlyDeniedFlags() {
        val full = DocumentSecurityInfo()
        assertTrue(full.restrictedPermissionLabels().isEmpty())
        val restricted = DocumentSecurityInfo(canPrint = false, canExtractContent = false, canAssembleDocument = false)
        assertEquals(listOf("Printing", "Copying Text", "Page Assembly"), restricted.restrictedPermissionLabels())
    }

    @Test
    fun compareDiffReport_changedPageIndicesExcludesIdenticalPages() {
        val report = CompareDiffReport(
            otherName = "v2.pdf",
            currentPageCount = 4,
            otherPageCount = 4,
            identicalCount = 2,
            changedCount = 1,
            addedCount = 1,
            removedCount = 0,
            diffs = listOf(
                ComparePageDiff(3, PageDiffStatus.ADDED, "", "new"),
                ComparePageDiff(0, PageDiffStatus.IDENTICAL, "a", "a"),
                ComparePageDiff(2, PageDiffStatus.CHANGED, "old", "new")
            )
        )
        assertEquals(listOf(2, 3), report.changedPageIndices())
    }

    @Test
    fun documentTextStats_formatBadgeHandlesZeroSingleAndMultipleWords() {
        assertEquals("No text", DocumentTextStats(0, 0).formatBadge())
        assertEquals("1 word • ~1 min", DocumentTextStats(1, 5).formatBadge())
        assertEquals("450 words • ~3 min", DocumentTextStats(450, 2200).formatBadge())
    }
}
