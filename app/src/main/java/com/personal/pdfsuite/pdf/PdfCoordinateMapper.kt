package com.personal.pdfsuite.pdf

import com.personal.pdfsuite.model.NormPoint
import com.personal.pdfsuite.model.NormRect

data class PdfBoxBounds(
    val lowerLeftX: Float,
    val lowerLeftY: Float,
    val width: Float,
    val height: Float,
    val rotationDeg: Int
) {
    val normalizedRotation: Int
        get() = ((rotationDeg % 360) + 360) % 360

    val visualWidthPt: Float
        get() = if (normalizedRotation == 90 || normalizedRotation == 270) height else width

    val visualHeightPt: Float
        get() = if (normalizedRotation == 90 || normalizedRotation == 270) width else height
}

data class PdfPoint(
    val x: Float,
    val y: Float
)

data class PdfRectBounds(
    val minX: Float,
    val minY: Float,
    val maxX: Float,
    val maxY: Float
) {
    val width: Float get() = maxX - minX
    val height: Float get() = maxY - minY
}

object PdfCoordinateMapper {

    /**
     * Convert visual top-left normalized point [nx, ny] in [0f..1f] into unrotated PDF user-space
     * coordinates inside [bounds], accounting for PDF page /Rotate (0, 90, 180, 270 CW).
     */
    fun normToPdfPoint(nx: Float, ny: Float, bounds: PdfBoxBounds): PdfPoint {
        val cx = if (nx.isFinite()) nx.coerceIn(0f, 1f) else 0f
        val cy = if (ny.isFinite()) ny.coerceIn(0f, 1f) else 0f
        val llx = bounds.lowerLeftX
        val lly = bounds.lowerLeftY
        val w = bounds.width
        val h = bounds.height

        return when (bounds.normalizedRotation) {
            90 -> PdfPoint(
                x = llx + cy * w,
                y = lly + cx * h
            )
            180 -> PdfPoint(
                x = llx + (1f - cx) * w,
                y = lly + cy * h
            )
            270 -> PdfPoint(
                x = llx + (1f - cy) * w,
                y = lly + (1f - cx) * h
            )
            else -> PdfPoint(
                x = llx + cx * w,
                y = lly + (1f - cy) * h
            )
        }
    }

    fun normToPdfPoint(point: NormPoint, bounds: PdfBoxBounds): PdfPoint =
        normToPdfPoint(point.x, point.y, bounds)

    fun normRectToPdfRect(rect: NormRect, bounds: PdfBoxBounds): PdfRectBounds {
        val n = rect.normalized()
        val p1 = normToPdfPoint(n.left, n.top, bounds)
        val p2 = normToPdfPoint(n.right, n.bottom, bounds)
        return PdfRectBounds(
            minX = minOf(p1.x, p2.x),
            minY = minOf(p1.y, p2.y),
            maxX = maxOf(p1.x, p2.x),
            maxY = maxOf(p1.y, p2.y)
        )
    }

    /**
     * Inverse of [normToPdfPoint]: convert unrotated PDF user-space point into visual normalized [0..1].
     */
    fun pdfToNormPoint(pdfX: Float, pdfY: Float, bounds: PdfBoxBounds): NormPoint {
        val rawFx = if (pdfX.isFinite()) (pdfX - bounds.lowerLeftX) / bounds.width.coerceAtLeast(1f) else 0f
        val rawFy = if (pdfY.isFinite()) (pdfY - bounds.lowerLeftY) / bounds.height.coerceAtLeast(1f) else 0f
        val fx = if (rawFx.isFinite()) rawFx.coerceIn(0f, 1f) else 0f
        val fy = if (rawFy.isFinite()) rawFy.coerceIn(0f, 1f) else 0f
        return when (bounds.normalizedRotation) {
            90 -> NormPoint(x = fy, y = fx)
            180 -> NormPoint(x = 1f - fx, y = fy)
            270 -> NormPoint(x = 1f - fy, y = 1f - fx)
            else -> NormPoint(x = fx, y = 1f - fy)
        }
    }

    fun pdfRectToNormRect(
        minX: Float,
        minY: Float,
        maxX: Float,
        maxY: Float,
        bounds: PdfBoxBounds
    ): NormRect {
        val p1 = pdfToNormPoint(minX, minY, bounds)
        val p2 = pdfToNormPoint(maxX, maxY, bounds)
        return NormRect(
            left = minOf(p1.x, p2.x),
            top = minOf(p1.y, p2.y),
            right = maxOf(p1.x, p2.x),
            bottom = maxOf(p1.y, p2.y)
        ).normalized()
    }

    /**
     * Counter-clockwise rotation angle (in degrees) in unrotated PDF space so that an item with
     * clockwise visual rotation [visualCwDeg] renders upright when the PDF viewer applies [pageRotationDeg].
     */
    fun pdfCcwRotationDegrees(pageRotationDeg: Int, visualCwDeg: Float = 0f): Double {
        val normPage = ((pageRotationDeg % 360) + 360) % 360
        return normPage.toDouble() - visualCwDeg.toDouble()
    }

    /**
     * Validate and parse 1-based comma-separated page ranges such as "1-3, 5, 7-10".
     */
    fun parsePageRanges(rangeSpec: String, totalPages: Int): List<IntRange> {
        require(totalPages > 0) { "The PDF document contains no pages." }
        val trimmed = rangeSpec.trim()
        require(trimmed.isNotEmpty()) { "Please enter page ranges (e.g. 1-3, 5)." }

        val segments = trimmed.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        require(segments.isNotEmpty()) { "Please enter valid page ranges (e.g. 1-3, 5)." }

        val singleRegex = Regex("""^(\d+)$""")
        val rangeRegex = Regex("""^(\d+)\s*-\s*(\d+)$""")
        val out = mutableListOf<IntRange>()

        for (seg in segments) {
            val single = singleRegex.matchEntire(seg)
            val range = rangeRegex.matchEntire(seg)
            require(single != null || range != null) {
                "Invalid page range \"$seg\". Use numbers and hyphens (e.g. 1-3, 5)."
            }
            val start: Int
            val end: Int
            if (single != null) {
                val parsed = single.groupValues[1].toIntOrNull()
                require(parsed != null) { "Page number \"${single.groupValues[1]}\" is too large." }
                start = parsed
                end = start
            } else if (range != null) {
                val parsedStart = range.groupValues[1].toIntOrNull()
                val parsedEnd = range.groupValues[2].toIntOrNull()
                require(parsedStart != null && parsedEnd != null) {
                    "Invalid page range \"$seg\": page number is too large."
                }
                start = parsedStart
                end = parsedEnd
            } else {
                continue
            }
            require(start >= 1 && end >= 1) { "Page numbers must be 1 or greater." }
            require(start <= totalPages && end <= totalPages) {
                if (start == end) {
                    "Page $start exceeds document total pages ($totalPages)."
                } else {
                    "Range $start-$end exceeds document total pages ($totalPages)."
                }
            }
            require(start <= end) {
                "Invalid range \"$seg\": start page ($start) cannot exceed end page ($end)."
            }
            out += (start..end)
        }
        return out
    }
}
