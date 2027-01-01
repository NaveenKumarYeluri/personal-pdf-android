package com.personal.pdfsuite.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.pdfsuite.model.DocumentAnnotationState
import com.personal.pdfsuite.model.FloatingTextItem
import com.personal.pdfsuite.model.InkStrokeItem
import com.personal.pdfsuite.model.MaskBoxItem
import com.personal.pdfsuite.model.NormPoint
import com.personal.pdfsuite.model.NormRect
import com.personal.pdfsuite.model.PageInfo
import com.personal.pdfsuite.model.PageLinkHotspot
import com.personal.pdfsuite.model.SearchMatch
import com.personal.pdfsuite.model.SelectableOverlay
import com.personal.pdfsuite.model.ShapeAnnotationItem
import com.personal.pdfsuite.model.ShapeType
import com.personal.pdfsuite.model.StampKind
import com.personal.pdfsuite.model.StampOverlayItem
import com.personal.pdfsuite.model.StickyNoteItem
import com.personal.pdfsuite.model.TextBoxAlign
import com.personal.pdfsuite.model.TextMarkupItem
import com.personal.pdfsuite.model.TextMarkupType
import com.personal.pdfsuite.model.ToolMode
import com.personal.pdfsuite.model.ToolOptions
import com.personal.pdfsuite.pdf.SignatureProcessor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PdfPageCanvas(
    pageInfo: PageInfo,
    renderRevision: Int,
    zoomScale: Float,
    nightPaperMode: Boolean,
    toolOptions: ToolOptions,
    annotations: DocumentAnnotationState,
    pageLinks: List<PageLinkHotspot>,
    pageMatches: List<Pair<Int, SearchMatch>>,
    activeMatchIndex: Int,
    selectedOverlayId: String?,
    accentColor: Color,
    renderPage: suspend (Int, Int) -> Bitmap?,
    onSelectOverlay: (String?) -> Unit,
    onClickLink: (PageLinkHotspot) -> Unit,
    onDoubleTapZoom: () -> Unit,
    onCommitStroke: (Int, List<NormPoint>) -> Unit,
    onCommitShape: (Int, ShapeType, NormPoint, NormPoint) -> Unit,
    onCommitMask: (Int, Boolean, NormPoint, NormPoint) -> Unit,
    onCommitTextMarkup: (Int, TextMarkupType, NormRect) -> Unit,
    onTapStickyNoteTool: (Int, NormPoint) -> Unit,
    onOpenStickyNote: (StickyNoteItem) -> Unit,
    onTapTextBoxTool: (Int, NormPoint) -> Unit,
    onEditFloatingText: (FloatingTextItem) -> Unit,
    onTapStampOrSignatureTool: (Int, NormPoint) -> Unit,
    onEraseNear: (Int, NormPoint) -> Unit,
    onBeginOverlayTransform: () -> Unit,
    onMoveOverlay: (String, Float, Float) -> Unit,
    onResizeOverlay: (String, Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val pageIndex = pageInfo.pageIndex
    val density = LocalDensity.current

    var pageBitmap by remember(pageIndex, renderRevision) { mutableStateOf<ImageBitmap?>(null) }
    var activeStrokePoints by remember(pageIndex, toolOptions.activeTool) {
        mutableStateOf<List<NormPoint>>(emptyList())
    }
    var dragStart by remember(pageIndex, toolOptions.activeTool) { mutableStateOf<NormPoint?>(null) }
    var dragEnd by remember(pageIndex, toolOptions.activeTool) { mutableStateOf<NormPoint?>(null) }

    val pageMasks = remember(annotations.masks, pageIndex) {
        annotations.masks.filter { it.pageIndex == pageIndex }
    }
    val pageMarkups = remember(annotations.markups, pageIndex) {
        annotations.markups.filter { it.pageIndex == pageIndex }
    }
    val pageStrokes = remember(annotations.strokes, pageIndex) {
        annotations.strokes.filter { it.pageIndex == pageIndex }
    }
    val pageShapes = remember(annotations.shapes, pageIndex) {
        annotations.shapes.filter { it.pageIndex == pageIndex }
    }
    val pageNotes = remember(annotations.notes, pageIndex) {
        annotations.notes.filter { it.pageIndex == pageIndex }
    }
    val pageTextBoxes = remember(annotations.textBoxes, pageIndex) {
        annotations.textBoxes.filter { it.pageIndex == pageIndex }
    }
    val pageStamps = remember(annotations.stamps, pageIndex) {
        annotations.stamps.filter { it.pageIndex == pageIndex }
    }

    val overlayImagePaths = remember(pageStamps) {
        pageStamps.mapNotNull { stamp ->
            if (stamp.kind == StampKind.SIGNATURE_IMAGE || stamp.kind == StampKind.IMAGE) {
                stamp.imagePath?.takeIf { it.isNotBlank() }
            } else {
                null
            }
        }.distinct()
    }
    val signatureBitmaps = remember { mutableStateMapOf<String, ImageBitmap>() }
    LaunchedEffect(overlayImagePaths) {
        val missing = overlayImagePaths.filter { it !in signatureBitmaps }
        if (missing.isNotEmpty()) {
            val loaded = withContext(Dispatchers.IO) {
                buildMap {
                    for (path in missing) {
                        SignatureProcessor.loadBitmap(path)?.asImageBitmap()?.let { put(path, it) }
                    }
                }
            }
            signatureBitmaps.putAll(loaded)
        }
        val activeSet = overlayImagePaths.toSet()
        signatureBitmaps.keys.filter { it !in activeSet }.forEach { signatureBitmaps.remove(it) }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(pageInfo.aspectRatio)
            .shadow(4.dp, RoundedCornerShape(4.dp))
            .clip(RoundedCornerShape(4.dp))
            .background(Color.White)
    ) {
        val boxWidthPx = constraints.maxWidth.coerceAtLeast(320)
        val boxHeightPx = constraints.maxHeight.coerceAtLeast(320)
        val ptToPxScale = boxWidthPx.toFloat() / pageInfo.visualWidthPt.coerceAtLeast(72f)
        // Parent LazyColumn width already includes zoomScale, so boxWidthPx is already zoomed.
        val targetRenderWidth = boxWidthPx.coerceIn(640, 2400)

        LaunchedEffect(pageIndex, renderRevision, targetRenderWidth) {
            if (pageBitmap != null && zoomScale > 1.05f) {
                delay(140)
            }
            val bmp = renderPage(pageIndex, targetRenderWidth)
            if (bmp != null) {
                pageBitmap = bmp.asImageBitmap()
            }
        }

        // 1. Rendered PDF Bitmap
        val bmp = pageBitmap
        if (bmp != null) {
            val nightFilter = remember(nightPaperMode) {
                if (nightPaperMode) {
                    ColorFilter.colorMatrix(
                        ColorMatrix(
                            floatArrayOf(
                                -0.88f, 0f, 0f, 0f, 232f,
                                0f, -0.88f, 0f, 0f, 232f,
                                0f, 0f, -0.88f, 0f, 236f,
                                0f, 0f, 0f, 1f, 0f
                            )
                        )
                    )
                } else {
                    null
                }
            }
            Image(
                bitmap = bmp,
                contentDescription = "Page ${pageInfo.displayLabel()}",
                contentScale = ContentScale.FillBounds,
                colorFilter = nightFilter,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 2.5.dp)
            }
        }

        // 2. Vector Annotations & Live Drawing Canvas
        val gestureModifier = when {
            toolOptions.activeTool.isDragDrawing || toolOptions.activeTool.isTextMarkup -> {
                Modifier.pointerInput(pageIndex, toolOptions.activeTool) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            val pt = NormPoint(
                                (offset.x / size.width).coerceIn(0f, 1f),
                                (offset.y / size.height).coerceIn(0f, 1f)
                            )
                            when (toolOptions.activeTool) {
                                ToolMode.PEN, ToolMode.HIGHLIGHTER -> activeStrokePoints = listOf(pt)
                                ToolMode.ERASER -> onEraseNear(pageIndex, pt)
                                else -> {
                                    dragStart = pt
                                    dragEnd = pt
                                }
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val pt = NormPoint(
                                (change.position.x / size.width).coerceIn(0f, 1f),
                                (change.position.y / size.height).coerceIn(0f, 1f)
                            )
                            when (toolOptions.activeTool) {
                                ToolMode.PEN, ToolMode.HIGHLIGHTER -> activeStrokePoints = activeStrokePoints + pt
                                ToolMode.ERASER -> onEraseNear(pageIndex, pt)
                                else -> dragEnd = pt
                            }
                        },
                        onDragEnd = {
                            when (toolOptions.activeTool) {
                                ToolMode.PEN, ToolMode.HIGHLIGHTER -> {
                                    if (activeStrokePoints.isNotEmpty()) {
                                        onCommitStroke(pageIndex, activeStrokePoints)
                                    }
                                    activeStrokePoints = emptyList()
                                }
                                ToolMode.RECTANGLE -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitShape(pageIndex, ShapeType.RECTANGLE, s, e)
                                }
                                ToolMode.ELLIPSE -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitShape(pageIndex, ShapeType.ELLIPSE, s, e)
                                }
                                ToolMode.LINE -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitShape(pageIndex, ShapeType.LINE, s, e)
                                }
                                ToolMode.ARROW -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitShape(pageIndex, ShapeType.ARROW, s, e)
                                }
                                ToolMode.WHITEOUT -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitMask(pageIndex, false, s, e)
                                }
                                ToolMode.REDACT -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitMask(pageIndex, true, s, e)
                                }
                                ToolMode.HIGHLIGHT_TEXT -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitTextMarkup(pageIndex, TextMarkupType.HIGHLIGHT, NormRect(s.x, s.y, e.x, e.y))
                                }
                                ToolMode.UNDERLINE_TEXT -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitTextMarkup(pageIndex, TextMarkupType.UNDERLINE, NormRect(s.x, s.y, e.x, e.y))
                                }
                                ToolMode.STRIKETHROUGH_TEXT -> commitIfValid(dragStart, dragEnd) { s, e ->
                                    onCommitTextMarkup(pageIndex, TextMarkupType.STRIKETHROUGH, NormRect(s.x, s.y, e.x, e.y))
                                }
                                else -> Unit
                            }
                            dragStart = null
                            dragEnd = null
                        },
                        onDragCancel = {
                            activeStrokePoints = emptyList()
                            dragStart = null
                            dragEnd = null
                        }
                    )
                }
            }

            else -> {
                Modifier.pointerInput(
                    pageIndex,
                    toolOptions.activeTool,
                    pageShapes,
                    pageTextBoxes,
                    pageStamps,
                    pageMasks,
                    pageNotes,
                    pageLinks
                ) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (toolOptions.activeTool == ToolMode.READ) {
                                onDoubleTapZoom()
                            }
                        },
                        onTap = { offset ->
                            val pt = NormPoint(
                                (offset.x / size.width).coerceIn(0f, 1f),
                                (offset.y / size.height).coerceIn(0f, 1f)
                            )
                            when (toolOptions.activeTool) {
                                ToolMode.STICKY_NOTE -> onTapStickyNoteTool(pageIndex, pt)
                                ToolMode.TEXT_BOX -> onTapTextBoxTool(pageIndex, pt)
                                ToolMode.SIGNATURE, ToolMode.STAMP, ToolMode.IMAGE -> onTapStampOrSignatureTool(pageIndex, pt)
                                ToolMode.READ -> {
                                    val hitNote = pageNotes.lastOrNull {
                                        kotlin.math.abs(it.x - pt.x) < 0.045f && kotlin.math.abs(it.y - pt.y) < 0.045f
                                    }
                                    if (hitNote != null) {
                                        onSelectOverlay(hitNote.id)
                                        return@detectTapGestures
                                    }
                                    val hitOverlay = hitTestOverlays(
                                        pt = pt,
                                        pageAspect = pageInfo.aspectRatio,
                                        stamps = pageStamps,
                                        textBoxes = pageTextBoxes,
                                        shapes = pageShapes,
                                        masks = pageMasks
                                    )
                                    if (hitOverlay != null) {
                                        onSelectOverlay(hitOverlay.id)
                                        return@detectTapGestures
                                    }
                                    val hitLink = pageLinks.firstOrNull { it.rect.contains(pt.x, pt.y, pad = 0.008f) }
                                    if (hitLink != null) {
                                        onSelectOverlay(null)
                                        onClickLink(hitLink)
                                    } else {
                                        onSelectOverlay(null)
                                    }
                                }
                                else -> Unit
                            }
                        }
                    )
                }
            }
        }

        Canvas(modifier = Modifier.fillMaxSize().then(gestureModifier)) {
            val w = size.width
            val h = size.height

            // Clickable PDF link hotspots
            for (link in pageLinks) {
                val nr = link.rect.normalized()
                drawRect(
                    color = Color(0xFF2563EB).copy(alpha = 0.07f),
                    topLeft = Offset(nr.left * w, nr.top * h),
                    size = Size(nr.width * w, nr.height * h)
                )
            }

            // Search highlights
            for ((globalIdx, match) in pageMatches) {
                val isActive = globalIdx == activeMatchIndex
                val fill = if (isActive) Color(0xFFFF6D00).copy(alpha = 0.42f) else Color(0xFFFACC15).copy(alpha = 0.34f)
                for (r in match.rects) {
                    val nr = r.normalized()
                    drawRect(
                        color = fill,
                        topLeft = Offset(nr.left * w, nr.top * h),
                        size = Size(nr.width * w, nr.height * h)
                    )
                    if (isActive) {
                        drawRect(
                            color = Color(0xFFEA580C),
                            topLeft = Offset(nr.left * w, nr.top * h),
                            size = Size(nr.width * w, nr.height * h),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }

            // Whiteout & Pending Redaction boxes
            for (mask in pageMasks) {
                drawMaskOverlay(mask, w, h)
            }

            // Text Markups (highlight, underline, strikethrough)
            for (markup in pageMarkups) {
                drawMarkupOverlay(markup, w, h)
            }

            // Freehand Ink & Highlighter strokes
            for (stroke in pageStrokes) {
                drawStrokeOverlay(stroke, w, h, ptToPxScale)
            }

            // Geometric vector shapes
            for (shape in pageShapes) {
                drawShapeOverlay(shape, w, h, ptToPxScale)
            }

            // Signature & Inserted Image Stamps
            for (stamp in pageStamps) {
                if ((stamp.kind == StampKind.SIGNATURE_IMAGE || stamp.kind == StampKind.IMAGE) && !stamp.imagePath.isNullOrBlank()) {
                    val img = signatureBitmaps[stamp.imagePath]
                    if (img != null) {
                        val nr = stamp.rect.normalized()
                        val leftPx = (nr.left * w).roundToInt()
                        val topPx = (nr.top * h).roundToInt()
                        val widthPx = max(8, (nr.width * w).roundToInt())
                        val heightPx = max(8, (nr.height * h).roundToInt())
                        val center = Offset(leftPx + widthPx / 2f, topPx + heightPx / 2f)
                        rotate(degrees = stamp.rotationDeg, pivot = center) {
                            drawImage(
                                image = img,
                                dstOffset = IntOffset(leftPx, topPx),
                                dstSize = IntSize(widthPx, heightPx),
                                alpha = stamp.opacity
                            )
                        }
                    }
                }
            }

            // Live Stroke Preview
            if (activeStrokePoints.isNotEmpty()) {
                val isHi = toolOptions.activeTool == ToolMode.HIGHLIGHTER
                drawStrokeOverlay(
                    stroke = InkStrokeItem(
                        pageIndex = pageIndex,
                        points = activeStrokePoints,
                        colorArgb = if (isHi) toolOptions.highlighterColorArgb else toolOptions.colorArgb,
                        strokeWidthPt = if (isHi) toolOptions.highlighterWidthPt else toolOptions.strokeWidthPt,
                        opacity = if (isHi) toolOptions.highlighterOpacity else toolOptions.opacity,
                        isHighlighter = isHi
                    ),
                    w = w,
                    h = h,
                    ptToPxScale = ptToPxScale
                )
            }

            // Live Drag Shape / Mask / Text Selection Preview
            val s = dragStart
            val e = dragEnd
            if (s != null && e != null) {
                val previewRect = NormRect(s.x, s.y, e.x, e.y)
                when (toolOptions.activeTool) {
                    ToolMode.RECTANGLE -> drawShapeOverlay(
                        ShapeAnnotationItem(pageIndex = pageIndex, type = ShapeType.RECTANGLE, rect = previewRect.normalized(), colorArgb = toolOptions.colorArgb, strokeWidthPt = toolOptions.strokeWidthPt, opacity = toolOptions.opacity),
                        w, h, ptToPxScale
                    )
                    ToolMode.ELLIPSE -> drawShapeOverlay(
                        ShapeAnnotationItem(pageIndex = pageIndex, type = ShapeType.ELLIPSE, rect = previewRect.normalized(), colorArgb = toolOptions.colorArgb, strokeWidthPt = toolOptions.strokeWidthPt, opacity = toolOptions.opacity),
                        w, h, ptToPxScale
                    )
                    ToolMode.LINE -> drawShapeOverlay(
                        ShapeAnnotationItem(pageIndex = pageIndex, type = ShapeType.LINE, rect = previewRect, colorArgb = toolOptions.colorArgb, strokeWidthPt = toolOptions.strokeWidthPt, opacity = toolOptions.opacity),
                        w, h, ptToPxScale
                    )
                    ToolMode.ARROW -> drawShapeOverlay(
                        ShapeAnnotationItem(pageIndex = pageIndex, type = ShapeType.ARROW, rect = previewRect, colorArgb = toolOptions.colorArgb, strokeWidthPt = toolOptions.strokeWidthPt, opacity = toolOptions.opacity),
                        w, h, ptToPxScale
                    )
                    ToolMode.WHITEOUT -> drawMaskOverlay(
                        MaskBoxItem(pageIndex = pageIndex, isRedaction = false, rect = previewRect.normalized()),
                        w, h
                    )
                    ToolMode.REDACT -> drawMaskOverlay(
                        MaskBoxItem(pageIndex = pageIndex, isRedaction = true, rect = previewRect.normalized()),
                        w, h
                    )
                    ToolMode.HIGHLIGHT_TEXT, ToolMode.UNDERLINE_TEXT, ToolMode.STRIKETHROUGH_TEXT -> {
                        val nr = previewRect.normalized()
                        drawRect(
                            color = accentColor.copy(alpha = 0.22f),
                            topLeft = Offset(nr.left * w, nr.top * h),
                            size = Size(nr.width * w, nr.height * h)
                        )
                        drawRect(
                            color = accentColor,
                            topLeft = Offset(nr.left * w, nr.top * h),
                            size = Size(nr.width * w, nr.height * h),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                    else -> Unit
                }
            }
        }

        // 3. Text Stamps (Compose layer for sharp typography + rotation)
        for (stamp in pageStamps) {
            if (stamp.kind != StampKind.TEXT_STAMP) continue
            val nr = stamp.rect.normalized()
            val wDp = with(density) { (nr.width * boxWidthPx).toDp() }
            val hDp = with(density) { (nr.height * boxHeightPx).toDp() }
            val xPx = (nr.left * boxWidthPx).roundToInt()
            val yPx = (nr.top * boxHeightPx).roundToInt()
            val stampColor = Color(stamp.colorArgb)
            val maxStampFontPx = (nr.height * boxHeightPx * 0.62f).coerceAtLeast(6f)
            val fontSp = with(density) { minOf(stamp.fontSizePt * ptToPxScale * 0.72f, maxStampFontPx).toSp() }

            Box(
                modifier = Modifier
                    .offset { IntOffset(xPx, yPx) }
                    .size(wDp, hDp)
                    .graphicsLayer {
                        rotationZ = stamp.rotationDeg
                        alpha = stamp.opacity
                    }
                    .border(2.dp, stampColor, RoundedCornerShape(4.dp))
                    .background(stampColor.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                    .clickable(enabled = toolOptions.activeTool == ToolMode.READ) {
                        onSelectOverlay(stamp.id)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stamp.text.uppercase(),
                    color = stampColor,
                    fontSize = fontSp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        // 4. Floating Text Boxes
        for (box in pageTextBoxes) {
            val nr = box.rect.normalized()
            val wDp = with(density) { (nr.width * boxWidthPx).toDp() }
            val hDp = with(density) { (nr.height * boxHeightPx).toDp() }
            val xPx = (nr.left * boxWidthPx).roundToInt()
            val yPx = (nr.top * boxHeightPx).roundToInt()
            val fontSp = with(density) { (box.fontSizePt * ptToPxScale).coerceAtLeast(4f).toSp() }
            val isSelected = selectedOverlayId == box.id
            val fFamily = when {
                "times" in box.fontFamily.lowercase() || "serif" in box.fontFamily.lowercase() -> FontFamily.Serif
                "courier" in box.fontFamily.lowercase() || "mono" in box.fontFamily.lowercase() -> FontFamily.Monospace
                else -> FontFamily.SansSerif
            }

            Box(
                modifier = Modifier
                    .offset { IntOffset(xPx, yPx) }
                    .size(wDp, hDp)
                    .then(
                        when {
                            box.locked -> Modifier
                            isSelected -> Modifier.border(1.5.dp, Color(0xFF2563EB), RoundedCornerShape(3.dp))
                            else -> Modifier.border(0.75.dp, Color.Gray.copy(alpha = 0.35f), RoundedCornerShape(3.dp))
                        }
                    )
                    .clickable(enabled = toolOptions.activeTool == ToolMode.READ) {
                        if (isSelected && !box.locked) onEditFloatingText(box) else onSelectOverlay(box.id)
                    }
                    .padding(2.dp)
            ) {
                val r = ((box.colorArgb shr 16) and 0xFFL).toInt()
                val g = ((box.colorArgb shr 8) and 0xFFL).toInt()
                val b = (box.colorArgb and 0xFFL).toInt()
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                val textPreviewColor = if (nightPaperMode && lum < 50f) {
                    Color(0xFFE5E7EB)
                } else {
                    Color(box.colorArgb)
                }
                Text(
                    text = box.text,
                    color = textPreviewColor,
                    fontSize = fontSp,
                    lineHeight = fontSp * 1.25f,
                    fontFamily = fFamily,
                    fontWeight = if (box.isBold) FontWeight.Bold else FontWeight.Normal,
                    fontStyle = if (box.isItalic) FontStyle.Italic else FontStyle.Normal,
                    textAlign = when (box.align) {
                        TextBoxAlign.LEFT -> TextAlign.Start
                        TextBoxAlign.CENTER -> TextAlign.Center
                        TextBoxAlign.RIGHT -> TextAlign.End
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // 5. Sticky Notes
        for (note in pageNotes) {
            val iconSize = 28.dp
            val iconPx = with(density) { iconSize.roundToPx() }
            val halfPx = iconPx / 2f
            val xPx = (note.x * boxWidthPx - halfPx).roundToInt().coerceIn(0, (boxWidthPx - iconPx).coerceAtLeast(0))
            val yPx = (note.y * boxHeightPx - halfPx).roundToInt().coerceIn(0, (boxHeightPx - iconPx).coerceAtLeast(0))
            val isSelected = selectedOverlayId == note.id

            Box(
                modifier = Modifier
                    .offset { IntOffset(xPx, yPx) }
                    .size(iconSize)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(enabled = toolOptions.activeTool == ToolMode.READ) {
                            if (isSelected && !note.locked) onOpenStickyNote(note) else onSelectOverlay(note.id)
                        },
                    shape = CircleShape,
                    color = Color(note.colorArgb),
                    shadowElevation = 3.dp,
                    border = if (isSelected && !note.locked) BorderStroke(2.dp, Color(0xFF2563EB)) else BorderStroke(1.dp, Color(0xFF854D0E))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Comment,
                            contentDescription = note.text.trim().take(60).ifEmpty { "Sticky Note" },
                            tint = Color(0xFF422006),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                if (note.replies.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1D4ED8),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp)
                            .size(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = note.replies.size.coerceAtMost(9).toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                val statusColor = note.reviewStatus.badgeColorArgb()
                if (statusColor != 0L) {
                    Surface(
                        shape = CircleShape,
                        color = Color(statusColor),
                        border = BorderStroke(1.dp, Color.White),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(9.dp)
                    ) {}
                }
            }
        }

        // 6. Selected Overlay Move + Corner Resize Handles (Read mode only)
        if (toolOptions.activeTool == ToolMode.READ && selectedOverlayId != null) {
            val selected = findOnPage(
                id = selectedOverlayId,
                shapes = pageShapes,
                notes = pageNotes,
                textBoxes = pageTextBoxes,
                stamps = pageStamps,
                masks = pageMasks
            )
            if (selected != null) {
                val selRect = overlayNormRect(selected).normalized()
                val xPx = (selRect.left * boxWidthPx).roundToInt()
                val yPx = (selRect.top * boxHeightPx).roundToInt()
                val wDp = with(density) { max(32f, selRect.width * boxWidthPx).toDp() }
                val hDp = with(density) { max(32f, selRect.height * boxHeightPx).toDp() }

                val selectionColor = Color(0xFF2563EB)
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx, yPx) }
                        .size(wDp, hDp)
                        .then(
                            if (selected.locked) Modifier
                            else Modifier.border(1.5.dp, selectionColor, RoundedCornerShape(4.dp))
                        )
                        .pointerInput(selected.id, selected.locked, boxWidthPx, boxHeightPx) {
                            if (!selected.locked) {
                                detectDragGestures(
                                    onDragStart = { onBeginOverlayTransform() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        onMoveOverlay(
                                            selected.id,
                                            dragAmount.x / boxWidthPx.toFloat(),
                                            dragAmount.y / boxHeightPx.toFloat()
                                        )
                                    }
                                )
                            }
                        }
                ) {
                    if (selected.locked) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC334155),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-6).dp)
                                .size(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    } else if (selected !is StickyNoteItem) {
                        val handleOffsetX = ((selRect.right * boxWidthPx) - xPx).roundToInt()
                        val handleOffsetY = ((selRect.bottom * boxHeightPx) - yPx).roundToInt()
                        val handleSize = 22.dp
                        val handleHalfPx = with(density) { (handleSize / 2).roundToPx() }
                        Surface(
                            shape = CircleShape,
                            color = selectionColor,
                            border = BorderStroke(2.dp, Color.White),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .offset { IntOffset(handleOffsetX - handleHalfPx, handleOffsetY - handleHalfPx) }
                                .size(handleSize)
                                .pointerInput(selected.id, boxWidthPx, boxHeightPx) {
                                    detectDragGestures(
                                        onDragStart = { onBeginOverlayTransform() },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            onResizeOverlay(
                                                selected.id,
                                                dragAmount.x / boxWidthPx.toFloat(),
                                                dragAmount.y / boxHeightPx.toFloat()
                                            )
                                        }
                                    )
                                }
                        ) {}
                    }
                }
            }
        }
    }
}

private inline fun commitIfValid(
    start: NormPoint?,
    end: NormPoint?,
    action: (NormPoint, NormPoint) -> Unit
) {
    if (start != null && end != null) {
        action(start, end)
    }
}

private fun DrawScope.drawMaskOverlay(mask: MaskBoxItem, w: Float, h: Float) {
    val nr = mask.rect.normalized()
    val tl = Offset(nr.left * w, nr.top * h)
    val sz = Size(nr.width * w, nr.height * h)
    if (mask.isRedaction) {
        drawRect(color = Color.Black.copy(alpha = 0.78f), topLeft = tl, size = sz)
        drawRect(
            color = Color(0xFFEF4444),
            topLeft = tl,
            size = sz,
            style = Stroke(
                width = 1.8.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
            )
        )
        drawLine(Color(0xFFEF4444).copy(alpha = 0.75f), tl, Offset(tl.x + sz.width, tl.y + sz.height), strokeWidth = 1.5f)
        drawLine(Color(0xFFEF4444).copy(alpha = 0.75f), Offset(tl.x + sz.width, tl.y), Offset(tl.x, tl.y + sz.height), strokeWidth = 1.5f)
    } else {
        drawRect(color = Color.White, topLeft = tl, size = sz)
        drawRect(
            color = Color(0xFF94A3B8),
            topLeft = tl,
            size = sz,
            style = Stroke(
                width = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
            )
        )
    }
}

private fun DrawScope.drawMarkupOverlay(markup: TextMarkupItem, w: Float, h: Float) {
    val color = Color(markup.colorArgb).copy(alpha = markup.opacity)
    for (r in markup.rects) {
        val nr = r.normalized()
        when (markup.type) {
            TextMarkupType.HIGHLIGHT -> {
                drawRect(
                    color = color,
                    topLeft = Offset(nr.left * w, nr.top * h),
                    size = Size(nr.width * w, nr.height * h)
                )
            }
            TextMarkupType.UNDERLINE -> {
                drawLine(
                    color = color,
                    start = Offset(nr.left * w, nr.bottom * h),
                    end = Offset(nr.right * w, nr.bottom * h),
                    strokeWidth = 2.dp.toPx()
                )
            }
            TextMarkupType.STRIKETHROUGH -> {
                val y = ((nr.top + nr.bottom) * 0.5f) * h
                drawLine(
                    color = color,
                    start = Offset(nr.left * w, y),
                    end = Offset(nr.right * w, y),
                    strokeWidth = 2.dp.toPx()
                )
            }
        }
    }
}

private fun DrawScope.drawStrokeOverlay(
    stroke: InkStrokeItem,
    w: Float,
    h: Float,
    ptToPxScale: Float
) {
    if (stroke.points.isEmpty()) return
    val color = Color(stroke.colorArgb).copy(alpha = stroke.opacity)
    val widthPx = (stroke.strokeWidthPt * ptToPxScale).coerceAtLeast(1.5f)
    if (stroke.points.size == 1) {
        val p = stroke.points.first()
        drawCircle(color = color, radius = widthPx * 0.5f, center = Offset(p.x * w, p.y * h))
        return
    }
    val path = Path().apply {
        val first = stroke.points.first()
        moveTo(first.x * w, first.y * h)
        for (i in 1 until stroke.points.size) {
            val prev = stroke.points[i - 1]
            val curr = stroke.points[i]
            val midX = ((prev.x + curr.x) * 0.5f) * w
            val midY = ((prev.y + curr.y) * 0.5f) * h
            quadraticTo(prev.x * w, prev.y * h, midX, midY)
        }
        val last = stroke.points.last()
        lineTo(last.x * w, last.y * h)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawShapeOverlay(
    shape: ShapeAnnotationItem,
    w: Float,
    h: Float,
    ptToPxScale: Float
) {
    val color = Color(shape.colorArgb).copy(alpha = shape.opacity)
    val widthPx = (shape.strokeWidthPt * ptToPxScale).coerceAtLeast(1.5f)
    when (shape.type) {
        ShapeType.RECTANGLE -> {
            val nr = shape.rect.normalized()
            drawRect(
                color = color,
                topLeft = Offset(nr.left * w, nr.top * h),
                size = Size(nr.width * w, nr.height * h),
                style = Stroke(width = widthPx)
            )
        }
        ShapeType.ELLIPSE -> {
            val nr = shape.rect.normalized()
            drawOval(
                color = color,
                topLeft = Offset(nr.left * w, nr.top * h),
                size = Size(nr.width * w, nr.height * h),
                style = Stroke(width = widthPx)
            )
        }
        ShapeType.LINE -> {
            drawLine(
                color = color,
                start = Offset(shape.rect.left * w, shape.rect.top * h),
                end = Offset(shape.rect.right * w, shape.rect.bottom * h),
                strokeWidth = widthPx,
                cap = StrokeCap.Round
            )
        }
        ShapeType.ARROW -> {
            val p1 = Offset(shape.rect.left * w, shape.rect.top * h)
            val p2 = Offset(shape.rect.right * w, shape.rect.bottom * h)
            drawLine(color = color, start = p1, end = p2, strokeWidth = widthPx, cap = StrokeCap.Round)
            val dx = p2.x - p1.x
            val dy = p2.y - p1.y
            if (dx * dx + dy * dy >= 1f) {
                val segLen = kotlin.math.hypot(dx.toDouble(), dy.toDouble())
                val angle = atan2(dy.toDouble(), dx.toDouble())
                val headLen = minOf(max(12.0, widthPx * 4.2), segLen * 0.65)
                val wing = Math.toRadians(28.0)
                val a1 = Offset((p2.x - headLen * cos(angle - wing)).toFloat(), (p2.y - headLen * sin(angle - wing)).toFloat())
                val a2 = Offset((p2.x - headLen * cos(angle + wing)).toFloat(), (p2.y - headLen * sin(angle + wing)).toFloat())
                drawLine(color = color, start = a1, end = p2, strokeWidth = widthPx, cap = StrokeCap.Round)
                drawLine(color = color, start = a2, end = p2, strokeWidth = widthPx, cap = StrokeCap.Round)
            }
        }
    }
}

private fun hitTestOverlays(
    pt: NormPoint,
    pageAspect: Float,
    stamps: List<StampOverlayItem>,
    textBoxes: List<FloatingTextItem>,
    shapes: List<ShapeAnnotationItem>,
    masks: List<MaskBoxItem>
): SelectableOverlay? {
    stamps.lastOrNull { stamp ->
        val nr = stamp.rect.normalized()
        if (kotlin.math.abs(stamp.rotationDeg % 360f) < 1f) {
            nr.contains(pt.x, pt.y)
        } else {
            val cx = (nr.left + nr.right) * 0.5f
            val cy = (nr.top + nr.bottom) * 0.5f
            val dx = (pt.x - cx) * pageAspect
            val dy = pt.y - cy
            val rad = Math.toRadians(-stamp.rotationDeg.toDouble())
            val cosR = cos(rad).toFloat()
            val sinR = sin(rad).toFloat()
            val localX = cx + (dx * cosR - dy * sinR) / pageAspect.coerceAtLeast(0.1f)
            val localY = cy + (dx * sinR + dy * cosR)
            nr.contains(localX, localY)
        }
    }?.let { return it }
    textBoxes.lastOrNull { it.rect.normalized().contains(pt.x, pt.y) }?.let { return it }
    masks.lastOrNull { it.rect.normalized().contains(pt.x, pt.y) }?.let { return it }
    shapes.lastOrNull { it.rect.normalized().contains(pt.x, pt.y, pad = 0.02f) }?.let { return it }
    return null
}

private fun findOnPage(
    id: String,
    shapes: List<ShapeAnnotationItem>,
    notes: List<StickyNoteItem>,
    textBoxes: List<FloatingTextItem>,
    stamps: List<StampOverlayItem>,
    masks: List<MaskBoxItem>
): SelectableOverlay? =
    stamps.firstOrNull { it.id == id }
        ?: textBoxes.firstOrNull { it.id == id }
        ?: masks.firstOrNull { it.id == id }
        ?: shapes.firstOrNull { it.id == id }
        ?: notes.firstOrNull { it.id == id }

private fun overlayNormRect(item: SelectableOverlay): NormRect = when (item) {
    is StampOverlayItem -> item.rect
    is FloatingTextItem -> item.rect
    is MaskBoxItem -> item.rect
    is ShapeAnnotationItem -> item.rect
    is StickyNoteItem -> NormRect(
        left = (item.x - 0.03f).coerceIn(0f, 0.94f),
        top = (item.y - 0.03f).coerceIn(0f, 0.94f),
        right = (item.x + 0.03f).coerceIn(0.06f, 1f),
        bottom = (item.y + 0.03f).coerceIn(0.06f, 1f)
    )
}
