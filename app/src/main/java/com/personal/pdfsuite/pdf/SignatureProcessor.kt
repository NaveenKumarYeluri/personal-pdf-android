package com.personal.pdfsuite.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import com.personal.pdfsuite.model.NormPoint
import com.personal.pdfsuite.model.SavedSignatureEntry
import com.personal.pdfsuite.model.newItemId
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class TypedSignatureStyle(val label: String) {
    SCRIPT("Cursive Script"),
    SERIF("Elegant Serif"),
    CLASSIC("Classic Bold")
}

object SignatureProcessor {

    /**
     * Extract crisp dark or blue signature ink from a scanned/photographed paper signature,
     * removing discolored or shadowed paper background to alpha=0 with smooth antialiasing.
     */
    fun extractSignatureInk(
        source: Bitmap,
        removeBackground: Boolean = true,
        threshold: Int = 215
    ): Bitmap {
        val maxDim = 1200
        val scaled = scaleDownIfNeeded(source, maxDim)
        val argb = if (scaled.config == Bitmap.Config.ARGB_8888 && scaled.isMutable) {
            scaled
        } else {
            val copied = scaled.copy(Bitmap.Config.ARGB_8888, true) ?: return scaled
            if (scaled !== source) scaled.recycle()
            copied
        }
        val w = argb.width
        val h = argb.height
        if (w <= 0 || h <= 0) return argb

        if (!removeBackground) {
            return cropTransparentBounds(argb, pad = 10).also {
                if (argb !== source && argb !== it) argb.recycle()
            }
        }

        val pixels = IntArray(w * h)
        argb.getPixels(pixels, 0, w, 0, 0, w, h)

        var transparentCount = 0
        var opaqueCount = 0
        for (px in pixels) {
            val a = Color.alpha(px)
            if (a < 32) transparentCount++
            if (a > 200) opaqueCount++
        }
        val hasPreExistingTransparency = transparentCount > 0 &&
            (transparentCount.toFloat() / pixels.size.toFloat()) > 0.15f &&
            opaqueCount > 0
        if (hasPreExistingTransparency) {
            return cropTransparentBounds(argb, pad = 12).also {
                if (argb !== source && argb !== it) argb.recycle()
            }
        }
        if (argb !== source) argb.recycle()

        // Composite semi-transparent pixels over pure white paper before ink extraction
        if (transparentCount > 0) {
            for (i in pixels.indices) {
                val px = pixels[i]
                val a = Color.alpha(px) / 255f
                val r = (Color.red(px) * a + 255f * (1f - a)).roundToInt().coerceIn(0, 255)
                val g = (Color.green(px) * a + 255f * (1f - a)).roundToInt().coerceIn(0, 255)
                val b = (Color.blue(px) * a + 255f * (1f - a)).roundToInt().coerceIn(0, 255)
                pixels[i] = Color.argb(255, r, g, b)
            }
        }

        val borderThickness = max(2, (min(w, h) * 0.08f).toInt())
        var sumR = 0.0
        var sumG = 0.0
        var sumB = 0.0
        var borderCount = 0
        var minLum = 255f

        for (y in 0 until h) {
            val isBorderY = y < borderThickness || y >= h - borderThickness
            for (x in 0 until w) {
                val px = pixels[y * w + x]
                val r = Color.red(px)
                val g = Color.green(px)
                val b = Color.blue(px)
                val lum = 0.299f * r + 0.587f * g + 0.114f * b
                if (lum < minLum) minLum = lum
                if (isBorderY || x < borderThickness || x >= w - borderThickness) {
                    sumR += r
                    sumG += g
                    sumB += b
                    borderCount++
                }
            }
        }

        val bgR = if (borderCount > 0) (sumR / borderCount).toFloat() else 255f
        val bgG = if (borderCount > 0) (sumG / borderCount).toFloat() else 255f
        val bgB = if (borderCount > 0) (sumB / borderCount).toFloat() else 255f
        val bgLum = 0.299f * bgR + 0.587f * bgG + 0.114f * bgB

        val sensitivity = ((threshold - 130f) / 120f).coerceIn(0.1f, 0.95f)
        val contrastRange = max(15f, bgLum - minLum)
        val cutoff = bgLum - (contrastRange * (0.04f + (1f - sensitivity) * 0.42f))
        val colorTol = 25f * (sensitivity + 0.4f)
        val alphaDenom = max(10f, cutoff - minLum)

        for (i in pixels.indices) {
            val px = pixels[i]
            val r = Color.red(px).toFloat()
            val g = Color.green(px).toFloat()
            val b = Color.blue(px).toFloat()
            val lum = 0.299f * r + 0.587f * g + 0.114f * b
            val dr = r - bgR
            val dg = g - bgG
            val db = b - bgB
            val colorDist = sqrt(dr * dr + dg * dg + db * db)

            if (lum >= cutoff || colorDist < colorTol) {
                pixels[i] = Color.TRANSPARENT
            } else {
                val delta = (cutoff - lum).coerceAtLeast(0f)
                val ratio = (delta / alphaDenom).coerceIn(0f, 1f)
                val alpha = (255f * ratio.pow(0.75f)).roundToInt().coerceIn(0, 255)
                val isBlue = b > r + 15f && b > g + 10f
                val outR: Int
                val outG: Int
                val outB: Int
                if (isBlue) {
                    outR = min(25f, r).roundToInt().coerceIn(0, 255)
                    outG = min(50f, g).roundToInt().coerceIn(0, 255)
                    outB = max(120f, b).roundToInt().coerceIn(0, 255)
                } else {
                    outR = (r - 60f).roundToInt().coerceIn(0, 20)
                    outG = (g - 60f).roundToInt().coerceIn(0, 20)
                    outB = (b - 60f).roundToInt().coerceIn(0, 20)
                }
                pixels[i] = Color.argb(alpha, outR, outG, outB)
            }
        }

        val outBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        outBitmap.setPixels(pixels, 0, w, 0, 0, w, h)
        return cropTransparentBounds(outBitmap, pad = 12).also {
            if (it !== outBitmap) outBitmap.recycle()
        }
    }

    fun renderTypedSignature(
        name: String,
        colorArgb: Int,
        style: TypedSignatureStyle = TypedSignatureStyle.SCRIPT
    ): Bitmap {
        val text = name.trim().ifEmpty { "Signature" }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorArgb
            textSize = 96f
            typeface = when (style) {
                TypedSignatureStyle.SCRIPT -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                TypedSignatureStyle.SERIF -> Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                TypedSignatureStyle.CLASSIC -> Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            }
            textSkewX = when (style) {
                TypedSignatureStyle.SCRIPT -> -0.28f
                TypedSignatureStyle.SERIF -> -0.10f
                TypedSignatureStyle.CLASSIC -> -0.18f
            }
        }

        val bounds = Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        val pad = 36
        val width = max(240, bounds.width() + pad * 2 + 32)
        val height = max(120, bounds.height() + pad * 2)

        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.TRANSPARENT)
        val x = pad.toFloat() - bounds.left
        val y = (height - bounds.height()) / 2f - bounds.top
        canvas.drawText(text, x, y, paint)
        return cropTransparentBounds(bmp, pad = 12).also {
            if (it !== bmp) bmp.recycle()
        }
    }

    fun renderDrawnSignature(
        strokes: List<List<NormPoint>>,
        strokeWidthPx: Float,
        colorArgb: Int,
        widthPx: Int = 900,
        heightPx: Int = 340
    ): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.TRANSPARENT)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorArgb
            style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx.coerceIn(2f, 24f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        for (stroke in strokes) {
            if (stroke.isEmpty()) continue
            if (stroke.size == 1) {
                val p = stroke.first()
                val fillPaint = Paint(paint).apply { style = Paint.Style.FILL }
                canvas.drawCircle(p.x * widthPx, p.y * heightPx, paint.strokeWidth / 2f, fillPaint)
                continue
            }
            val path = Path()
            val first = stroke.first()
            path.moveTo(first.x * widthPx, first.y * heightPx)
            for (i in 1 until stroke.size) {
                val prev = stroke[i - 1]
                val curr = stroke[i]
                val midX = ((prev.x + curr.x) * 0.5f) * widthPx
                val midY = ((prev.y + curr.y) * 0.5f) * heightPx
                path.quadTo(prev.x * widthPx, prev.y * heightPx, midX, midY)
            }
            val last = stroke.last()
            path.lineTo(last.x * widthPx, last.y * heightPx)
            canvas.drawPath(path, paint)
        }

        return cropTransparentBounds(bmp, pad = 12).also {
            if (it !== bmp) bmp.recycle()
        }
    }

    fun signatureDir(context: Context): File =
        File(context.filesDir, "signatures").apply { mkdirs() }

    fun saveSignature(context: Context, bitmap: Bitmap, label: String): SavedSignatureEntry {
        val id = newItemId()
        val safeLabel = label.trim()
            .replace(Regex("""[^a-zA-Z0-9 _-]"""), "")
            .trim()
            .ifBlank { "Signature" }
        val file = File(signatureDir(context), "sig_${id}_${safeLabel}.png")
        try {
            FileOutputStream(file).use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    "Unable to encode signature PNG."
                }
            }
        } catch (t: Throwable) {
            file.delete()
            throw t
        }
        return SavedSignatureEntry(id = id, label = safeLabel, filePath = file.absolutePath)
    }

    fun listSavedSignatures(context: Context): List<SavedSignatureEntry> {
        val dir = signatureDir(context)
        val files = dir.listFiles { f -> f.isFile && f.length() > 0L && f.extension.equals("png", ignoreCase = true) }
            ?: return emptyList()
        return files.sortedByDescending { it.lastModified() }.map { f ->
            val parts = f.nameWithoutExtension.split("_", limit = 3)
            val id = parts.getOrNull(1) ?: f.nameWithoutExtension
            val label = parts.getOrNull(2)?.ifBlank { "Signature" } ?: "Signature"
            SavedSignatureEntry(id = id, label = label, filePath = f.absolutePath)
        }
    }

    fun deleteSignature(entry: SavedSignatureEntry) {
        try {
            File(entry.filePath).delete()
        } catch (_: Exception) {
        }
    }

    fun loadBitmap(path: String): Bitmap? = runCatching {
        BitmapFactory.decodeFile(path)
    }.getOrNull()

    private fun scaleDownIfNeeded(bmp: Bitmap, maxDim: Int): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val longest = max(w, h)
        if (longest <= maxDim || longest <= 0) return bmp
        val ratio = maxDim.toFloat() / longest.toFloat()
        val nw = (w * ratio).roundToInt().coerceAtLeast(1)
        val nh = (h * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bmp, nw, nh, true)
    }

    fun cropTransparentBounds(bmp: Bitmap, pad: Int = 10): Bitmap {
        val w = bmp.width
        val h = bmp.height
        if (w <= 0 || h <= 0) return bmp
        val pixels = IntArray(w * h)
        bmp.getPixels(pixels, 0, w, 0, 0, w, h)

        var minX = w
        var minY = h
        var maxX = -1
        var maxY = -1
        for (y in 0 until h) {
            val rowOffset = y * w
            for (x in 0 until w) {
                if (Color.alpha(pixels[rowOffset + x]) > 6) {
                    if (x < minX) minX = x
                    if (x > maxX) maxX = x
                    if (y < minY) minY = y
                    if (y > maxY) maxY = y
                }
            }
        }
        if (maxX < minX || maxY < minY) return bmp
        val left = (minX - pad).coerceAtLeast(0)
        val top = (minY - pad).coerceAtLeast(0)
        val right = (maxX + pad + 1).coerceAtMost(w)
        val bottom = (maxY + pad + 1).coerceAtMost(h)
        return Bitmap.createBitmap(bmp, left, top, (right - left).coerceAtLeast(1), (bottom - top).coerceAtLeast(1))
    }
}
