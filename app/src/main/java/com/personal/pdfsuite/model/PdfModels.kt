package com.personal.pdfsuite.model

import java.util.UUID

fun newItemId(): String = UUID.randomUUID().toString().replace("-", "").take(12)

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

enum class PageFitMode(val key: String, val label: String, val zoomScale: Float) {
    FIT_WIDTH("fit_width", "Fit Width", 1.0f),
    FIT_PAGE("fit_page", "Fit Page", 0.72f),
    ACTUAL_SIZE("actual", "100%", 1.25f);

    companion object {
        fun fromKey(key: String?): PageFitMode =
            entries.firstOrNull { it.key == key } ?: FIT_WIDTH
    }
}

enum class AccentPreset(val key: String, val label: String, val colorArgb: Long) {
    CRIMSON("crimson", "Acrobat Crimson", 0xFFEA2E3F),
    ROYAL_BLUE("blue", "Royal Blue", 0xFF2563EB),
    EMERALD("emerald", "Emerald Green", 0xFF059669),
    AMETHYST("amethyst", "Amethyst Purple", 0xFF7C3AED),
    AMBER("amber", "Sunset Amber", 0xFFD97706),
    OCEAN_TEAL("teal", "Ocean Teal", 0xFF0D9488),
    SLATE("slate", "Slate Gray", 0xFF475569);

    companion object {
        fun fromKey(key: String?): AccentPreset =
            entries.firstOrNull { it.key == key } ?: CRIMSON
    }
}

enum class BottomNavTab {
    READ,
    ANNOTATE,
    SIGN_EDIT,
    TOOLS
}

enum class ToolMode(val label: String, val isDragDrawing: Boolean = false, val isTextMarkup: Boolean = false) {
    READ("Read & Select"),
    PEN("Freehand Pen", isDragDrawing = true),
    HIGHLIGHTER("Highlighter", isDragDrawing = true),
    ERASER("Eraser", isDragDrawing = true),
    HIGHLIGHT_TEXT("Highlight Text", isTextMarkup = true),
    UNDERLINE_TEXT("Underline Text", isTextMarkup = true),
    STRIKETHROUGH_TEXT("Strikethrough Text", isTextMarkup = true),
    STICKY_NOTE("Sticky Note"),
    TEXT_BOX("Add Text Box"),
    RECTANGLE("Rectangle", isDragDrawing = true),
    ELLIPSE("Ellipse / Circle", isDragDrawing = true),
    LINE("Line", isDragDrawing = true),
    ARROW("Arrow", isDragDrawing = true),
    SIGNATURE("Place Signature"),
    STAMP("Place Stamp"),
    IMAGE("Place Image"),
    WHITEOUT("Whiteout Box", isDragDrawing = true),
    REDACT("Redaction Box", isDragDrawing = true)
}

enum class ShapeType {
    RECTANGLE,
    ELLIPSE,
    LINE,
    ARROW
}

enum class TextMarkupType {
    HIGHLIGHT,
    UNDERLINE,
    STRIKETHROUGH
}

enum class StampKind {
    TEXT_STAMP,
    SIGNATURE_IMAGE,
    IMAGE
}

enum class TextBoxAlign(val label: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right")
}

enum class ReviewStatus(val label: String) {
    NONE("None"),
    ACCEPTED("Accepted"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled"),
    COMPLETED("Completed");

    fun badgeColorArgb(): Long = when (this) {
        ACCEPTED, COMPLETED -> 0xFF16A34AL
        REJECTED -> 0xFFDC2626L
        CANCELLED -> 0xFF64748BL
        NONE -> 0x00000000L
    }
}

enum class BatesPosition(val key: String, val label: String) {
    TOP_LEFT("top-left", "Top Left"),
    TOP_CENTER("top-center", "Top Center"),
    TOP_RIGHT("top-right", "Top Right"),
    BOTTOM_LEFT("bottom-left", "Bottom Left"),
    BOTTOM_CENTER("bottom-center", "Bottom Center"),
    BOTTOM_RIGHT("bottom-right", "Bottom Right")
}

data class NormPoint(
    val x: Float,
    val y: Float
)

data class NormRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
) {
    val width: Float get() = kotlin.math.abs(right - left).coerceAtLeast(0.001f)
    val height: Float get() = kotlin.math.abs(bottom - top).coerceAtLeast(0.001f)

    fun center(): NormPoint {
        val n = normalized()
        return NormPoint((n.left + n.right) * 0.5f, (n.top + n.bottom) * 0.5f)
    }

    fun area(): Float {
        val n = normalized()
        return (n.right - n.left).coerceAtLeast(0f) * (n.bottom - n.top).coerceAtLeast(0f)
    }

    fun normalized(): NormRect {
        val l = if (left.isFinite()) left else 0f
        val t = if (top.isFinite()) top else 0f
        val r = if (right.isFinite()) right else 0f
        val b = if (bottom.isFinite()) bottom else 0f
        return NormRect(
            left = minOf(l, r).coerceIn(0f, 1f),
            top = minOf(t, b).coerceIn(0f, 1f),
            right = maxOf(l, r).coerceIn(0f, 1f),
            bottom = maxOf(t, b).coerceIn(0f, 1f)
        )
    }

    fun contains(nx: Float, ny: Float, pad: Float = 0.015f): Boolean {
        val minX = minOf(left, right)
        val maxX = maxOf(left, right)
        val minY = minOf(top, bottom)
        val maxY = maxOf(top, bottom)
        return nx >= minX - pad && nx <= maxX + pad && ny >= minY - pad && ny <= maxY + pad
    }

    fun intersects(other: NormRect): Boolean {
        val a = normalized()
        val b = other.normalized()
        return a.left <= b.right && a.right >= b.left && a.top <= b.bottom && a.bottom >= b.top
    }

    fun offsetClamped(dx: Float, dy: Float): NormRect {
        val norm = normalized()
        val w = norm.width
        val h = norm.height
        val actualDx = if (norm.left + dx + w <= 1f) dx else -dx
        val actualDy = if (norm.top + dy + h <= 1f) dy else -dy
        val newLeft = (norm.left + actualDx).coerceIn(0f, (1f - w).coerceAtLeast(0f))
        val newTop = (norm.top + actualDy).coerceIn(0f, (1f - h).coerceAtLeast(0f))
        return NormRect(
            left = newLeft,
            top = newTop,
            right = (newLeft + w).coerceAtMost(1f),
            bottom = (newTop + h).coerceAtMost(1f)
        )
    }

    /**
     * Shift both endpoints by the same clamped delta so lines/arrows keep their angle and length near page edges.
     */
    fun shiftPreservingDirection(dx: Float, dy: Float): NormRect {
        val minX = minOf(left, right).coerceIn(0f, 1f)
        val maxX = maxOf(left, right).coerceIn(minX, 1f)
        val minY = minOf(top, bottom).coerceIn(0f, 1f)
        val maxY = maxOf(top, bottom).coerceIn(minY, 1f)
        val clampedDx = dx.coerceIn(-minX, 1f - maxX)
        val clampedDy = dy.coerceIn(-minY, 1f - maxY)
        return NormRect(
            left = left + clampedDx,
            top = top + clampedDy,
            right = right + clampedDx,
            bottom = bottom + clampedDy
        )
    }

    /**
     * Adjust the endpoint sitting at the bottom-right corner of this line/arrow's bounding box
     * so dragging the bottom-right handle never flips direction across quadrants.
     */
    fun resizeCornerPreservingDirection(dw: Float, dh: Float): NormRect {
        val newLeft = if (left > right) (left + dw).coerceIn(0.01f, 0.99f) else left
        val newRight = if (right >= left) (right + dw).coerceIn(0.01f, 0.99f) else right
        val newTop = if (top > bottom) (top + dh).coerceIn(0.01f, 0.99f) else top
        val newBottom = if (bottom >= top) (bottom + dh).coerceIn(0.01f, 0.99f) else bottom
        return NormRect(newLeft, newTop, newRight, newBottom)
    }
}

sealed interface SelectableOverlay {
    val id: String
    val pageIndex: Int
    val locked: Boolean
}

data class InkStrokeItem(
    val id: String = newItemId(),
    val pageIndex: Int,
    val points: List<NormPoint>,
    val colorArgb: Long,
    val strokeWidthPt: Float = 3f,
    val opacity: Float = 1f,
    val isHighlighter: Boolean = false
)

data class ShapeAnnotationItem(
    override val id: String = newItemId(),
    override val pageIndex: Int,
    val type: ShapeType,
    val rect: NormRect,
    val colorArgb: Long = 0xFFEF4444,
    val strokeWidthPt: Float = 2.5f,
    val opacity: Float = 1f,
    override val locked: Boolean = false
) : SelectableOverlay

data class TextMarkupItem(
    val id: String = newItemId(),
    val pageIndex: Int,
    val type: TextMarkupType,
    val rects: List<NormRect>,
    val colorArgb: Long = 0xFFEAB308,
    val opacity: Float = 0.38f
)

data class NoteReply(
    val id: String = newItemId(),
    val author: String = "Personal PDF Suite",
    val text: String,
    val timestampMs: Long = System.currentTimeMillis()
)

data class StickyNoteItem(
    override val id: String = newItemId(),
    override val pageIndex: Int,
    val x: Float,
    val y: Float,
    val text: String = "Note",
    val author: String = "Personal PDF Suite",
    val colorArgb: Long = 0xFFFACC15,
    val reviewStatus: ReviewStatus = ReviewStatus.NONE,
    val replies: List<NoteReply> = emptyList(),
    override val locked: Boolean = false
) : SelectableOverlay

data class FloatingTextItem(
    override val id: String = newItemId(),
    override val pageIndex: Int,
    val rect: NormRect,
    val text: String,
    val fontFamily: String = "Helvetica",
    val fontSizePt: Float = 14f,
    val colorArgb: Long = 0xFF000000,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val align: TextBoxAlign = TextBoxAlign.LEFT,
    override val locked: Boolean = false
) : SelectableOverlay

data class StampOverlayItem(
    override val id: String = newItemId(),
    override val pageIndex: Int,
    val kind: StampKind,
    val rect: NormRect,
    val text: String = "",
    val colorArgb: Long = 0xFFDC2626,
    val fontSizePt: Float = 18f,
    val opacity: Float = 0.9f,
    val rotationDeg: Float = -8f,
    val imagePath: String? = null,
    override val locked: Boolean = false
) : SelectableOverlay

data class MaskBoxItem(
    override val id: String = newItemId(),
    override val pageIndex: Int,
    val isRedaction: Boolean,
    val rect: NormRect,
    override val locked: Boolean = false
) : SelectableOverlay

data class AnnotationSummaryItem(
    val id: String,
    val pageIndex: Int,
    val title: String,
    val subtitle: String,
    val selectable: Boolean,
    val reviewStatus: ReviewStatus = ReviewStatus.NONE
)

data class DocumentAnnotationState(
    val strokes: List<InkStrokeItem> = emptyList(),
    val shapes: List<ShapeAnnotationItem> = emptyList(),
    val markups: List<TextMarkupItem> = emptyList(),
    val notes: List<StickyNoteItem> = emptyList(),
    val textBoxes: List<FloatingTextItem> = emptyList(),
    val stamps: List<StampOverlayItem> = emptyList(),
    val masks: List<MaskBoxItem> = emptyList()
) {
    val isEmpty: Boolean
        get() = strokes.isEmpty() && shapes.isEmpty() && markups.isEmpty() &&
            notes.isEmpty() && textBoxes.isEmpty() && stamps.isEmpty() && masks.isEmpty()

    val hasRedactions: Boolean
        get() = masks.any { it.isRedaction }

    val totalCount: Int
        get() = strokes.size + shapes.size + markups.size + notes.size +
            textBoxes.size + stamps.size + masks.size

    fun lockedCount(): Int =
        shapes.count { it.locked } +
            notes.count { it.locked } +
            textBoxes.count { it.locked } +
            stamps.count { it.locked } +
            masks.count { it.locked }

    fun reviewStatusCounts(): Map<ReviewStatus, Int> {
        val counts = LinkedHashMap<ReviewStatus, Int>()
        for (note in notes) {
            if (note.reviewStatus != ReviewStatus.NONE) {
                counts[note.reviewStatus] = (counts[note.reviewStatus] ?: 0) + 1
            }
        }
        return counts
    }

    fun reorderZOrder(id: String, toFront: Boolean): DocumentAnnotationState = copy(
        shapes = moveZOrder(shapes, id, toFront),
        notes = moveZOrder(notes, id, toFront),
        textBoxes = moveZOrder(textBoxes, id, toFront),
        stamps = moveZOrder(stamps, id, toFront),
        masks = moveZOrder(masks, id, toFront)
    )

    fun removeById(id: String): DocumentAnnotationState = copy(
        strokes = strokes.filterNot { it.id == id },
        shapes = shapes.filterNot { it.id == id },
        markups = markups.filterNot { it.id == id },
        notes = notes.filterNot { it.id == id },
        textBoxes = textBoxes.filterNot { it.id == id },
        stamps = stamps.filterNot { it.id == id },
        masks = masks.filterNot { it.id == id }
    )

    fun countOnPage(pageIndex: Int): Int =
        strokes.count { it.pageIndex == pageIndex } +
            shapes.count { it.pageIndex == pageIndex } +
            markups.count { it.pageIndex == pageIndex } +
            notes.count { it.pageIndex == pageIndex } +
            textBoxes.count { it.pageIndex == pageIndex } +
            stamps.count { it.pageIndex == pageIndex } +
            masks.count { it.pageIndex == pageIndex }

    fun annotatedPageIndices(): List<Int> = buildSet {
        strokes.forEach { add(it.pageIndex) }
        shapes.forEach { add(it.pageIndex) }
        markups.forEach { add(it.pageIndex) }
        notes.forEach { add(it.pageIndex) }
        textBoxes.forEach { add(it.pageIndex) }
        stamps.forEach { add(it.pageIndex) }
        masks.forEach { add(it.pageIndex) }
    }.sorted()

    fun countByPage(): Map<Int, Int> {
        val counts = HashMap<Int, Int>()
        strokes.forEach { counts[it.pageIndex] = (counts[it.pageIndex] ?: 0) + 1 }
        shapes.forEach { counts[it.pageIndex] = (counts[it.pageIndex] ?: 0) + 1 }
        markups.forEach { counts[it.pageIndex] = (counts[it.pageIndex] ?: 0) + 1 }
        notes.forEach { counts[it.pageIndex] = (counts[it.pageIndex] ?: 0) + 1 }
        textBoxes.forEach { counts[it.pageIndex] = (counts[it.pageIndex] ?: 0) + 1 }
        stamps.forEach { counts[it.pageIndex] = (counts[it.pageIndex] ?: 0) + 1 }
        masks.forEach { counts[it.pageIndex] = (counts[it.pageIndex] ?: 0) + 1 }
        return counts.toSortedMap()
    }

    fun hasAnnotationsOnPage(pageIndex: Int): Boolean =
        strokes.any { it.pageIndex == pageIndex } ||
            shapes.any { it.pageIndex == pageIndex } ||
            markups.any { it.pageIndex == pageIndex } ||
            notes.any { it.pageIndex == pageIndex } ||
            textBoxes.any { it.pageIndex == pageIndex } ||
            stamps.any { it.pageIndex == pageIndex } ||
            masks.any { it.pageIndex == pageIndex }

    fun removeByPage(pageIndex: Int): DocumentAnnotationState = copy(
        strokes = strokes.filterNot { it.pageIndex == pageIndex },
        shapes = shapes.filterNot { it.pageIndex == pageIndex },
        markups = markups.filterNot { it.pageIndex == pageIndex },
        notes = notes.filterNot { it.pageIndex == pageIndex },
        textBoxes = textBoxes.filterNot { it.pageIndex == pageIndex },
        stamps = stamps.filterNot { it.pageIndex == pageIndex },
        masks = masks.filterNot { it.pageIndex == pageIndex }
    )

    fun duplicateById(id: String, offset: Float = 0.03f): Pair<DocumentAnnotationState, String?> {
        shapes.firstOrNull { it.id == id }?.let { item ->
            val clone = item.copy(id = newItemId(), rect = item.rect.offsetClamped(offset, offset), locked = false)
            return copy(shapes = shapes + clone) to clone.id
        }
        notes.firstOrNull { it.id == id }?.let { item ->
            val nx = if (item.x + offset <= 0.96f) item.x + offset else (item.x - offset).coerceAtLeast(0.04f)
            val ny = if (item.y + offset <= 0.96f) item.y + offset else (item.y - offset).coerceAtLeast(0.04f)
            val clone = item.copy(id = newItemId(), x = nx, y = ny, locked = false)
            return copy(notes = notes + clone) to clone.id
        }
        textBoxes.firstOrNull { it.id == id }?.let { item ->
            val clone = item.copy(id = newItemId(), rect = item.rect.offsetClamped(offset, offset), locked = false)
            return copy(textBoxes = textBoxes + clone) to clone.id
        }
        stamps.firstOrNull { it.id == id }?.let { item ->
            val clone = item.copy(id = newItemId(), rect = item.rect.offsetClamped(offset, offset), locked = false)
            return copy(stamps = stamps + clone) to clone.id
        }
        masks.firstOrNull { it.id == id }?.let { item ->
            val clone = item.copy(id = newItemId(), rect = item.rect.offsetClamped(offset, offset), locked = false)
            return copy(masks = masks + clone) to clone.id
        }
        return this to null
    }

    fun summaryItems(): List<AnnotationSummaryItem> {
        val out = mutableListOf<AnnotationSummaryItem>()
        notes.forEach {
            val authorLabel = it.author.trim()
            val statusSuffix = if (it.reviewStatus != ReviewStatus.NONE) " [${it.reviewStatus.label}]" else ""
            val replySuffix = when (it.replies.size) {
                0 -> ""
                1 -> " (1 reply)"
                else -> " (${it.replies.size} replies)"
            }
            out += AnnotationSummaryItem(
                id = it.id,
                pageIndex = it.pageIndex,
                title = (if (authorLabel.isNotEmpty()) "Sticky Note ($authorLabel)" else "Sticky Note") + statusSuffix + replySuffix,
                subtitle = it.text.ifBlank { "Empty note" },
                selectable = true,
                reviewStatus = it.reviewStatus
            )
        }
        stamps.forEach {
            val title = when (it.kind) {
                StampKind.SIGNATURE_IMAGE -> "Signature"
                StampKind.IMAGE -> "Inserted Image"
                StampKind.TEXT_STAMP -> "Stamp: ${it.text}"
            }
            out += AnnotationSummaryItem(it.id, it.pageIndex, title, "Page ${it.pageIndex + 1}", true)
        }
        textBoxes.forEach {
            out += AnnotationSummaryItem(it.id, it.pageIndex, "Text Box", it.text.trim().ifBlank { "Empty text box" }, true)
        }
        shapes.forEach {
            out += AnnotationSummaryItem(it.id, it.pageIndex, "Shape (${it.type.name.lowercase()})", "Page ${it.pageIndex + 1}", true)
        }
        masks.forEach {
            out += AnnotationSummaryItem(
                it.id,
                it.pageIndex,
                if (it.isRedaction) "Redaction Box" else "Whiteout Box",
                "Page ${it.pageIndex + 1}",
                true
            )
        }
        markups.forEach {
            out += AnnotationSummaryItem(it.id, it.pageIndex, "Text ${it.type.name.lowercase()}", "Page ${it.pageIndex + 1}", false)
        }
        strokes.forEach {
            out += AnnotationSummaryItem(
                it.id,
                it.pageIndex,
                if (it.isHighlighter) "Highlighter Stroke" else "Pen Stroke",
                "Page ${it.pageIndex + 1}",
                false
            )
        }
        return out.sortedBy { it.pageIndex }
    }

    fun formatSummaryReport(documentName: String): String {
        val items = summaryItems()
        val safeDoc = documentName.ifBlank { "Document.pdf" }
        val sb = StringBuilder()
        sb.appendLine("Annotations Summary — $safeDoc")
        sb.appendLine("Total items: ${items.size}")
        if (items.isEmpty()) {
            sb.appendLine()
            sb.appendLine("No pending annotations.")
            return sb.toString().trimEnd()
        }
        val grouped = items.groupBy { it.pageIndex }
        sb.appendLine("Pages annotated: ${grouped.size}")
        for ((pageIdx, pageItems) in grouped) {
            sb.appendLine()
            sb.appendLine("Page ${pageIdx + 1}:")
            for (item in pageItems) {
                val safeTitle = item.title.replace(Regex("""[\r\n]+"""), " ").trim()
                val detail = item.subtitle
                    .replace(Regex("""[\r\n]+"""), " ")
                    .trim()
                    .takeIf { it.isNotBlank() && it != "Page ${pageIdx + 1}" }
                if (detail != null) {
                    sb.appendLine("  - $safeTitle: $detail")
                } else {
                    sb.appendLine("  - $safeTitle")
                }
                notes.firstOrNull { it.id == item.id }?.replies?.forEach { reply ->
                    val rAuthor = reply.author.trim().ifEmpty { "Note" }
                    val rText = reply.text.replace(Regex("""[\r\n]+"""), " ").trim()
                    sb.appendLine("      ↳ $rAuthor: $rText")
                }
            }
        }
        return sb.toString().trimEnd()
    }

    fun describeDeltaFrom(other: DocumentAnnotationState): String {
        val dNotes = notes.size - other.notes.size
        val dStamps = stamps.size - other.stamps.size
        val dText = textBoxes.size - other.textBoxes.size
        val dShapes = shapes.size - other.shapes.size
        val dMasks = masks.size - other.masks.size
        val dMarkups = markups.size - other.markups.size
        val dStrokes = strokes.size - other.strokes.size
        val nonZero = listOf(
            dNotes to "Sticky Note",
            dStamps to "Stamp / Signature",
            dText to "Text Box",
            dShapes to "Shape",
            dMasks to "Mask / Redaction",
            dMarkups to "Text Markup",
            dStrokes to "Stroke"
        ).filter { it.first != 0 }
        return when {
            nonZero.size == 1 && kotlin.math.abs(nonZero[0].first) == 1 -> nonZero[0].second
            nonZero.size == 1 -> "${kotlin.math.abs(nonZero[0].first)} ${nonZero[0].second}s"
            nonZero.size > 1 -> "${nonZero.sumOf { kotlin.math.abs(it.first) }} items"
            notes != other.notes -> "Sticky Note edit"
            stamps != other.stamps -> "Stamp / Signature edit"
            textBoxes != other.textBoxes -> "Text Box edit"
            shapes != other.shapes -> "Shape edit"
            masks != other.masks -> "Mask / Redaction edit"
            markups != other.markups -> "Text Markup edit"
            strokes != other.strokes -> "Stroke edit"
            else -> "annotation change"
        }
    }

    companion object {
        fun <T : SelectableOverlay> moveZOrder(list: List<T>, id: String, toFront: Boolean): List<T> {
            val idx = list.indexOfFirst { it.id == id }
            if (idx < 0 || list.size <= 1) return list
            val mutable = list.toMutableList()
            val item = mutable.removeAt(idx)
            if (toFront) mutable.add(item) else mutable.add(0, item)
            return mutable
        }
    }
}

data class PageInfo(
    val pageIndex: Int,
    val visualWidthPt: Float,
    val visualHeightPt: Float,
    val rotation: Int,
    val pageLabel: String = ""
) {
    val aspectRatio: Float get() = (visualWidthPt / visualHeightPt.coerceAtLeast(1f)).coerceIn(0.2f, 5f)
    val isLandscape: Boolean get() = visualWidthPt > visualHeightPt + 1f
    fun orientationLabel(): String = when {
        visualWidthPt > visualHeightPt + 1f -> "Landscape"
        visualHeightPt > visualWidthPt + 1f -> "Portrait"
        else -> "Square"
    }
    fun displayLabel(): String = pageLabel.trim().ifEmpty { (pageIndex + 1).toString() }
}

data class PageBoxMetrics(
    val name: String,
    val widthPt: Float,
    val heightPt: Float,
    val lowerLeftX: Float,
    val lowerLeftY: Float
) {
    fun formatDimensions(): String {
        val wMm = widthPt * 25.4f / 72f
        val hMm = heightPt * 25.4f / 72f
        val wIn = widthPt / 72f
        val hIn = heightPt / 72f
        return String.format(
            java.util.Locale.US,
            "%.1f × %.1f pt (%.1f × %.1f mm • %.2f × %.2f in)",
            widthPt, heightPt, wMm, hMm, wIn, hIn
        )
    }
}

data class PageBoxesInfo(
    val pageIndex: Int,
    val rotationDeg: Int,
    val boxes: List<PageBoxMetrics>
)

data class TextWordBox(
    val text: String,
    val rect: NormRect
)

data class SearchMatch(
    val pageIndex: Int,
    val snippet: String,
    val rects: List<NormRect>
)

data class OutlineNode(
    val id: String = newItemId(),
    val title: String,
    val pageIndex: Int,
    val level: Int,
    val isCustomBookmark: Boolean = false
)

data class FormFieldItem(
    val qualifiedName: String,
    val fieldType: String,
    val value: String,
    val isCheckBox: Boolean = false,
    val isChecked: Boolean = false,
    val isReadOnly: Boolean = false,
    val isRequired: Boolean = false,
    val defaultValue: String = "",
    val defaultChecked: Boolean = false,
    val options: List<String> = emptyList(),
    val tooltip: String = "",
    val maxLength: Int = 0
)

data class PageLinkHotspot(
    val pageIndex: Int,
    val rect: NormRect,
    val targetPageIndex: Int? = null,
    val uri: String? = null
)

data class DocumentMetadata(
    val title: String = "",
    val author: String = "",
    val subject: String = "",
    val keywords: String = "",
    val creator: String = "",
    val producer: String = "",
    val pageCount: Int = 0,
    val isEncrypted: Boolean = false,
    val fileSizeBytes: Long = 0L
) {
    val hasEditableFields: Boolean
        get() = title.isNotBlank() || author.isNotBlank() || subject.isNotBlank() || keywords.isNotBlank()

    fun formatSummary(
        formattedSize: String,
        wordCount: Int = 0,
        charCount: Int = 0,
        linkCount: Int = 0
    ): String = buildString {
        fun cleanLine(v: String): String = v.replace(Regex("""[\r\n]+"""), " ").trim()
        if (title.isNotBlank()) appendLine("Title: ${cleanLine(title)}")
        if (author.isNotBlank()) appendLine("Author: ${cleanLine(author)}")
        if (subject.isNotBlank()) appendLine("Subject: ${cleanLine(subject)}")
        if (keywords.isNotBlank()) appendLine("Keywords: ${cleanLine(keywords)}")
        appendLine("Pages: $pageCount")
        appendLine("Size: $formattedSize")
        appendLine("Encrypted: ${if (isEncrypted) "Yes" else "No"}")
        append("Words: $wordCount | Characters: $charCount | Links: $linkCount")
    }
}

data class DocumentSecurityInfo(
    val isEncrypted: Boolean = false,
    val encryptionFilter: String = "None",
    val keyLengthBits: Int = 0,
    val encryptionVersion: Int = 0,
    val isOwnerUnlocked: Boolean = true,
    val canPrint: Boolean = true,
    val canModify: Boolean = true,
    val canExtractContent: Boolean = true,
    val canModifyAnnotations: Boolean = true,
    val canFillInForm: Boolean = true,
    val canExtractForAccessibility: Boolean = true,
    val canAssembleDocument: Boolean = true
) {
    fun restrictedPermissionLabels(): List<String> = buildList {
        if (!canPrint) add("Printing")
        if (!canModify) add("Modifying Content")
        if (!canExtractContent) add("Copying Text")
        if (!canModifyAnnotations) add("Annotations")
        if (!canFillInForm) add("Form Filling")
        if (!canExtractForAccessibility) add("Accessibility")
        if (!canAssembleDocument) add("Page Assembly")
    }

    fun formatSummary(): String = buildString {
        appendLine(if (isEncrypted) "Encrypted: Yes ($encryptionFilter, $keyLengthBits-bit, v$encryptionVersion)" else "Encrypted: No")
        if (isEncrypted) appendLine("Access: ${if (isOwnerUnlocked) "Owner" else "User"}")
        appendLine("Printing: ${if (canPrint) "Allowed" else "Restricted"}")
        appendLine("Modifying Content: ${if (canModify) "Allowed" else "Restricted"}")
        appendLine("Copying Text: ${if (canExtractContent) "Allowed" else "Restricted"}")
        appendLine("Annotations: ${if (canModifyAnnotations) "Allowed" else "Restricted"}")
        appendLine("Form Filling: ${if (canFillInForm) "Allowed" else "Restricted"}")
        appendLine("Accessibility: ${if (canExtractForAccessibility) "Allowed" else "Restricted"}")
        append("Page Assembly: ${if (canAssembleDocument) "Allowed" else "Restricted"}")
    }
}

data class DocumentTextStats(
    val wordCount: Int,
    val charCount: Int
) {
    val estimatedReadingMinutes: Int
        get() = if (wordCount <= 0) 0 else (wordCount + 199) / 200

    fun formatBadge(): String {
        if (wordCount <= 0) return "No text"
        val wordUnit = if (wordCount == 1) "word" else "words"
        return "$wordCount $wordUnit • ~${estimatedReadingMinutes} min"
    }

    companion object {
        private val WHITESPACE = Regex("""\s+""")

        fun fromPageTexts(pageTexts: List<String>): DocumentTextStats {
            var words = 0
            var chars = 0
            for (text in pageTexts) {
                val trimmed = text.trim()
                if (trimmed.isEmpty()) continue
                chars += trimmed.length
                words += trimmed.split(WHITESPACE).count { it.isNotEmpty() }
            }
            return DocumentTextStats(wordCount = words, charCount = chars)
        }
    }
}

data class PageOperation(
    val originalIndex: Int?, // null => insert blank A4 page
    val rotationDelta: Int = 0,
    val isCopy: Boolean = false
) {
    fun displayLabel(): String {
        val base = if (originalIndex != null) "Page ${originalIndex + 1}" else "Blank A4"
        val copyTag = if (isCopy) " (Copy)" else ""
        val normRot = ((rotationDelta % 360) + 360) % 360
        val rotTag = if (normRot != 0) " (${normRot}°)" else ""
        return "$base$copyTag$rotTag"
    }
}

data class WatermarkConfig(
    val text: String = "CONFIDENTIAL",
    val angleDeg: Int = 45,
    val opacity: Float = 0.25f,
    val fontSizePt: Int = 48,
    val colorArgb: Long = 0xFFDC2626
)

data class SanitizeOptions(
    val stripMetadata: Boolean = true,
    val stripJavaScriptAndActions: Boolean = true,
    val stripAttachments: Boolean = true,
    val stripAnnotations: Boolean = false
) {
    val hasSelection: Boolean
        get() = stripMetadata || stripJavaScriptAndActions || stripAttachments || stripAnnotations
}

data class CropPagesConfig(
    val topPt: Float = 36f,
    val rightPt: Float = 36f,
    val bottomPt: Float = 36f,
    val leftPt: Float = 36f,
    val applyAllPages: Boolean = false,
    val resetToMediaBox: Boolean = false
)

enum class PageSizePreset(val label: String, val widthPt: Float, val heightPt: Float) {
    A4("A4 (210 × 297 mm)", 595.28f, 841.89f),
    LETTER("Letter (8.5 × 11 in)", 612f, 792f),
    LEGAL("Legal (8.5 × 14 in)", 612f, 1008f),
    A5("A5 (148 × 210 mm)", 419.53f, 595.28f)
}

enum class ImpositionMode(val label: String, val subtitle: String) {
    TWO_UP("2-Up (Side by Side)", "2 pages per landscape A4 sheet"),
    FOUR_UP("4-Up (2×2 Grid)", "4 pages per landscape A4 sheet"),
    BOOKLET("Booklet (Folded)", "Signature-ordered pairs for center-fold printing")
}

data class DigitalSignatureInfo(
    val fieldName: String,
    val signerName: String,
    val reason: String,
    val location: String,
    val filter: String,
    val subFilter: String,
    val signDateMs: Long?,
    val contactInfo: String,
    val byteRangeSummary: String
)

enum class PageDiffStatus(val label: String) {
    IDENTICAL("Same"),
    CHANGED("Changed"),
    ADDED("Only in B"),
    REMOVED("Only in A")
}

data class ComparePageDiff(
    val pageIndex: Int,
    val status: PageDiffStatus,
    val previewA: String,
    val previewB: String
)

data class CompareDiffReport(
    val otherName: String,
    val currentPageCount: Int,
    val otherPageCount: Int,
    val identicalCount: Int,
    val changedCount: Int,
    val addedCount: Int,
    val removedCount: Int,
    val diffs: List<ComparePageDiff>
) {
    fun changedPageIndices(): List<Int> = diffs
        .filter { it.status != PageDiffStatus.IDENTICAL }
        .map { it.pageIndex }
        .sorted()
}

data class OcgLayerItem(
    val name: String,
    val isEnabled: Boolean
)

data class PdfAttachmentItem(
    val name: String,
    val sizeBytes: Long
)

data class ShapeMeasurement(
    val pageIndex: Int,
    val kind: String,
    val lengthLabel: String,
    val lengthValue: Float,
    val areaValue: Float?,
    val unit: String
)

fun computeShapeMeasurements(
    pages: List<PageInfo>,
    shapes: List<ShapeAnnotationItem>,
    unitsPerInch: Float,
    unitLabel: String
): List<ShapeMeasurement> {
    val safeScale = if (unitsPerInch.isFinite() && unitsPerInch > 0f) unitsPerInch else 1f
    val safeUnit = unitLabel.trim().ifBlank { "in" }
    val out = mutableListOf<ShapeMeasurement>()
    for (shape in shapes) {
        val page = pages.getOrNull(shape.pageIndex)
        val pw = page?.visualWidthPt ?: 595.28f
        val ph = page?.visualHeightPt ?: 841.89f
        val r = shape.rect.normalized()
        val dxIn = (kotlin.math.abs(r.right - r.left) * pw) / 72f
        val dyIn = (kotlin.math.abs(r.bottom - r.top) * ph) / 72f
        val wU = dxIn * safeScale
        val hU = dyIn * safeScale
        when (shape.type) {
            ShapeType.LINE, ShapeType.ARROW -> {
                val len = kotlin.math.sqrt(wU * wU + hU * hU)
                out += ShapeMeasurement(shape.pageIndex, if (shape.type == ShapeType.ARROW) "Arrow" else "Line", "Distance", len, null, safeUnit)
            }
            ShapeType.RECTANGLE -> {
                val perim = 2f * (wU + hU)
                val area = wU * hU
                out += ShapeMeasurement(shape.pageIndex, "Rectangle", "Perimeter", perim, area, safeUnit)
            }
            ShapeType.ELLIPSE -> {
                val a = wU * 0.5f
                val b = hU * 0.5f
                val perim = (kotlin.math.PI * (3.0 * (a + b) - kotlin.math.sqrt((3.0 * a + b) * (a + 3.0 * b)))).toFloat()
                val area = (kotlin.math.PI * a * b).toFloat()
                out += ShapeMeasurement(shape.pageIndex, "Ellipse", "Perimeter", perim, area, safeUnit)
            }
        }
    }
    return out.sortedBy { it.pageIndex }
}

data class BatesConfig(
    val format: String = "Page {page} of {total}",
    val position: BatesPosition = BatesPosition.BOTTOM_CENTER,
    val startNumber: Int = 1,
    val prefix: String = "",
    val fontSizePt: Int = 10,
    val colorArgb: Long = 0xFF334155
)

data class HeaderFooterConfig(
    val headerLeft: String = "",
    val headerCenter: String = "",
    val headerRight: String = "",
    val footerLeft: String = "",
    val footerCenter: String = "Page {page} of {total}",
    val footerRight: String = "",
    val fontSizePt: Int = 9,
    val colorArgb: Long = 0xFF334155
) {
    val hasContent: Boolean
        get() = listOf(headerLeft, headerCenter, headerRight, footerLeft, footerCenter, footerRight).any { it.isNotBlank() }
}

data class RecentDocumentEntry(
    val uriString: String,
    val displayName: String,
    val lastOpenedMs: Long,
    val fileSizeBytes: Long
) {
    fun formatSubtitle(formattedSize: String, lastPage0: Int, dateText: String): String {
        val pagePart = if (lastPage0 > 0) " • p. ${lastPage0 + 1}" else ""
        return "$formattedSize$pagePart • $dateText"
    }
}

data class SavedSignatureEntry(
    val id: String,
    val label: String,
    val filePath: String
)

data class ToolOptions(
    val activeTool: ToolMode = ToolMode.READ,
    val colorArgb: Long = 0xFFEF4444,
    val highlighterColorArgb: Long = 0xFFFACC15,
    val strokeWidthPt: Float = 4f,
    val highlighterWidthPt: Float = 18f,
    val opacity: Float = 1f,
    val highlighterOpacity: Float = 0.38f,
    val fontFamily: String = "Helvetica",
    val fontSizePt: Float = 14f,
    val activeStampText: String = "APPROVED",
    val activeStampColorArgb: Long = 0xFF16A34A,
    val activeSignaturePath: String? = null,
    val activeImagePath: String? = null
)
