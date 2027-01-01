package com.personal.pdfsuite.pdf

import android.content.Context
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean

class PdfPrintAdapter(
    private val pdfFile: File,
    private val documentTitle: String,
    private val pageCount: Int = PrintDocumentInfo.PAGE_COUNT_UNKNOWN,
    private val deleteOnFinish: Boolean = false
) : PrintDocumentAdapter() {

    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        val resolvedPageCount = if (pageCount > 0) pageCount else PrintDocumentInfo.PAGE_COUNT_UNKNOWN
        val info = PrintDocumentInfo.Builder(documentTitle.ifBlank { "Document.pdf" })
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(resolvedPageCount)
            .build()
        val layoutChanged = oldAttributes == null || oldAttributes != newAttributes
        callback.onLayoutFinished(info, layoutChanged)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onWriteCancelled()
            return
        }
        val cancelled = AtomicBoolean(false)
        cancellationSignal?.setOnCancelListener { cancelled.set(true) }

        Thread({
            try {
                FileInputStream(pdfFile).use { input ->
                    FileOutputStream(destination.fileDescriptor).use { output ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            if (cancelled.get() || cancellationSignal?.isCanceled == true) {
                                mainHandler.post { callback.onWriteCancelled() }
                                return@Thread
                            }
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                        }
                        output.flush()
                    }
                }
                if (cancelled.get() || cancellationSignal?.isCanceled == true) {
                    mainHandler.post { callback.onWriteCancelled() }
                } else {
                    mainHandler.post { callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES)) }
                }
            } catch (e: Exception) {
                if (cancelled.get() || cancellationSignal?.isCanceled == true) {
                    mainHandler.post { callback.onWriteCancelled() }
                } else {
                    val msg = e.message ?: "Unable to stream PDF to Android Print Spooler."
                    mainHandler.post { callback.onWriteFailed(msg) }
                }
            } finally {
                cancellationSignal?.setOnCancelListener(null)
            }
        }, "PdfPrintWrite").start()
    }

    override fun onFinish() {
        if (deleteOnFinish) {
            try {
                pdfFile.delete()
            } catch (_: Exception) {
            }
        }
    }

    companion object {
        fun startPrintJob(
            context: Context,
            pdfFile: File,
            title: String,
            pageCount: Int = PrintDocumentInfo.PAGE_COUNT_UNKNOWN,
            deleteOnFinish: Boolean = false
        ): Boolean {
            if (!pdfFile.exists() || !pdfFile.isFile || pdfFile.length() <= 0L) return false
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                ?: return false
            val cleanTitle = title.ifBlank { "Personal PDF Document" }
            printManager.print(
                cleanTitle,
                PdfPrintAdapter(pdfFile, cleanTitle, pageCount, deleteOnFinish),
                null
            )
            return true
        }
    }
}
