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
            val newRenderer = PdfRenderer(newPfd)
            currentFile = file
            pfd = newPfd
            renderer = newRenderer

            val pages = ArrayList<PageInfo>(newRenderer.pageCount)
            for (i in 0 until newRenderer.pageCount) {
                newRenderer.openPage(i).use { page ->
                    pages += PageInfo(
                        pageIndex = i,
                        visualWidthPt = page.width.toFloat().coerceAtLeast(72f),
                        visualHeightPt = page.height.toFloat().coerceAtLeast(72f),
                        rotation = 0
                    )
                }
            }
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
        val key = "${docVersion}_${if (isThumbnail) "t" else "p"}_${pageIndex}_$bucketWidth"
        bitmapCache.get(key)?.let { cached ->
            if (!cached.isRecycled) return@withContext cached
        }

        renderMutex.withLock {
            bitmapCache.get(key)?.let { cached ->
                if (!cached.isRecycled) return@withLock cached
            }
            val r = renderer ?: return@withLock null
            if (pageIndex < 0 || pageIndex >= r.pageCount) return@withLock null

            r.openPage(pageIndex).use { page ->
                val pw = page.width.toFloat().coerceAtLeast(1f)
                val ph = page.height.toFloat().coerceAtLeast(1f)
                val aspect = ph / pw
                val w = bucketWidth.coerceIn(120, 2400)
                val h = (w * aspect).roundToInt().coerceIn(120, 3400)
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                Canvas(bmp).drawColor(Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmapCache.put(key, bmp)
                bmp
            }
        }
    }

    suspend fun close() = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            closeInternal()
            bitmapCache.evictAll()
        }
    }

    private fun closeInternal() {
        runCatching { renderer?.close() }
        runCatching { pfd?.close() }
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

    companion object {
        fun renderSinglePageSync(
            pdfFile: File,
            pageIndex: Int,
            targetWidthPx: Int = 1800
        ): Bitmap {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { r ->
                    require(pageIndex in 0 until r.pageCount) {
                        "Invalid page index $pageIndex (total ${r.pageCount})"
                    }
                    r.openPage(pageIndex).use { page ->
                        val pw = page.width.toFloat().coerceAtLeast(1f)
                        val ph = page.height.toFloat().coerceAtLeast(1f)
                        val aspect = ph / pw
                        val w = targetWidthPx.coerceIn(200, 3200)
                        val h = (w * aspect).roundToInt().coerceIn(200, 4400)
                        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        Canvas(bmp).drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                        return bmp
                    }
                }
            }
        }
    }
}
