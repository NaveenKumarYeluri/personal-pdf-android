package com.personal.pdfsuite.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import com.personal.pdfsuite.model.PageInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

class PdfRenderManager {
    private val renderMutex = Mutex()
    private var currentFile: File? = null
    private var pfd: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null
    @Volatile
    private var docVersion: Long = 0L

    private val maxCacheBytes: Int = (
        Runtime.getRuntime().maxMemory().coerceAtMost(256L * 1024L * 1024L) / 8L
        ).toInt().coerceIn(16 * 1024 * 1024, 36 * 1024 * 1024)

    private val bitmapCache = object : LruCache<String, Bitmap>(maxCacheBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    suspend fun openDocument(file: File): List<PageInfo> = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            closeInternal()
            docVersion++
            bitmapCache.evictAll()

            val newPfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val newRenderer = try {
                PdfRenderer(newPfd)
            } catch (t: Throwable) {
                try {
                    newPfd.close()
                } catch (_: Exception) {
                }
                throw t
            }
            val pages = try {
                val list = ArrayList<PageInfo>(newRenderer.pageCount)
                for (i in 0 until newRenderer.pageCount) {
                    newRenderer.openPage(i).use { page ->
                        list += PageInfo(
                            pageIndex = i,
                            visualWidthPt = page.width.toFloat().coerceAtLeast(72f),
                            visualHeightPt = page.height.toFloat().coerceAtLeast(72f),
                            rotation = 0
                        )
                    }
                }
                list
            } catch (t: Throwable) {
                try {
                    newRenderer.close()
                } catch (_: Exception) {
                }
                try {
                    newPfd.close()
                } catch (_: Exception) {
                }
                throw t
            }
            currentFile = file
            pfd = newPfd
            renderer = newRenderer
            pages
        }
    }

    suspend fun getPageCount(): Int = withContext(Dispatchers.IO) {
        renderMutex.withLock { renderer?.pageCount ?: 0 }
    }

    suspend fun renderPage(
        pageIndex: Int,
        targetWidthPx: Int,
        isThumbnail: Boolean = false
    ): Bitmap? = withContext(Dispatchers.IO) {
        val bucketWidth = if (isThumbnail) {
            220
        } else {
            quantizeWidth(targetWidthPx)
        }
        val version = docVersion
        val key = "${version}_${if (isThumbnail) "t" else "p"}_${pageIndex}_$bucketWidth"
        bitmapCache.get(key)?.let { cached ->
            if (!cached.isRecycled) return@withContext cached
        }

        renderMutex.withLock {
            if (docVersion != version) return@withLock null
            bitmapCache.get(key)?.let { cached ->
                if (!cached.isRecycled) return@withLock cached
            }
            val r = renderer ?: return@withLock null
            if (pageIndex < 0 || pageIndex >= r.pageCount) return@withLock null

            r.openPage(pageIndex).use { page ->
                val (w, h) = computeRenderDimensions(
                    pageWidth = page.width.toFloat(),
                    pageHeight = page.height.toFloat(),
                    targetWidthPx = bucketWidth,
                    maxWidthPx = 2400,
                    maxHeightPx = 3400
                )
                val bmp = renderPageWithOomFallback(page, w, h, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    ?: return@withLock null
                bitmapCache.put(key, bmp)
                bmp
            }
        }
    }

    suspend fun close() = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            docVersion++
            closeInternal()
            bitmapCache.evictAll()
        }
    }

    private fun closeInternal() {
        try {
            renderer?.close()
        } catch (_: Exception) {
        }
        try {
            pfd?.close()
        } catch (_: Exception) {
        }
        renderer = null
        pfd = null
        currentFile = null
    }

    private fun quantizeWidth(rawWidth: Int): Int {
        val w = rawWidth.coerceIn(360, 2400)
        return when {
            w <= 720 -> 720
            w <= 1080 -> 1080
            w <= 1500 -> 1440
            w <= 1950 -> 1920
            else -> 2400
        }
    }

    private fun renderPageWithOomFallback(
        page: PdfRenderer.Page,
        width: Int,
        height: Int,
        renderMode: Int
    ): Bitmap? {
        return try {
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            try {
                Canvas(bmp).drawColor(Color.WHITE)
                page.render(bmp, null, null, renderMode)
                bmp
            } catch (t: Throwable) {
                bmp.recycle()
                throw t
            }
        } catch (_: OutOfMemoryError) {
            bitmapCache.evictAll()
            val fallbackW = (width / 2).coerceAtLeast(1)
            val fallbackH = (height / 2).coerceAtLeast(1)
            try {
                val bmp = Bitmap.createBitmap(fallbackW, fallbackH, Bitmap.Config.ARGB_8888)
                try {
                    Canvas(bmp).drawColor(Color.WHITE)
                    page.render(bmp, null, null, renderMode)
                    bmp
                } catch (t: Throwable) {
                    bmp.recycle()
                    throw t
                }
            } catch (_: OutOfMemoryError) {
                null
            }
        }
    }

    companion object {
        fun computeRenderDimensions(
            pageWidth: Float,
            pageHeight: Float,
            targetWidthPx: Int,
            maxWidthPx: Int = 2400,
            maxHeightPx: Int = 3400
        ): Pair<Int, Int> {
            val pw = if (pageWidth.isFinite() && pageWidth > 0f) pageWidth else 1f
            val ph = if (pageHeight.isFinite() && pageHeight > 0f) pageHeight else 1f
            val aspect = ph / pw
            var w = targetWidthPx.coerceIn(1, maxWidthPx)
            var h = (w * aspect).roundToInt().coerceAtLeast(1)
            if (h > maxHeightPx) {
                h = maxHeightPx
                w = (maxHeightPx / aspect).roundToInt().coerceIn(1, maxWidthPx)
            }
            return w to h
        }

        fun <T> withPdfRenderer(pdfFile: File, block: (PdfRenderer) -> T): T {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    return block(renderer)
                }
            }
        }

        fun renderPageFromRenderer(
            renderer: PdfRenderer,
            pageIndex: Int,
            targetWidthPx: Int = 1800
        ): Bitmap {
            require(pageIndex in 0 until renderer.pageCount) {
                "Invalid page index $pageIndex (total ${renderer.pageCount})"
            }
            renderer.openPage(pageIndex).use { page ->
                val (w, h) = computeRenderDimensions(
                    pageWidth = page.width.toFloat(),
                    pageHeight = page.height.toFloat(),
                    targetWidthPx = targetWidthPx,
                    maxWidthPx = 3200,
                    maxHeightPx = 4400
                )
                return try {
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    try {
                        Canvas(bmp).drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                        bmp
                    } catch (t: Throwable) {
                        bmp.recycle()
                        throw t
                    }
                } catch (_: OutOfMemoryError) {
                    val fw = (w / 2).coerceAtLeast(1)
                    val fh = (h / 2).coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(fw, fh, Bitmap.Config.ARGB_8888)
                    try {
                        Canvas(bmp).drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                        bmp
                    } catch (t: Throwable) {
                        bmp.recycle()
                        throw t
                    }
                }
            }
        }

        fun renderSinglePageSync(
            pdfFile: File,
            pageIndex: Int,
            targetWidthPx: Int = 1800
        ): Bitmap = withPdfRenderer(pdfFile) { r ->
            renderPageFromRenderer(r, pageIndex, targetWidthPx)
        }
    }
}
