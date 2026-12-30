package com.personal.pdfsuite.pdf

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.personal.pdfsuite.model.BatesConfig
import com.personal.pdfsuite.model.BatesPosition
import com.personal.pdfsuite.model.CropPagesConfig
import com.personal.pdfsuite.model.DigitalSignatureInfo
import com.personal.pdfsuite.model.DocumentAnnotationState
import com.personal.pdfsuite.model.DocumentMetadata
import com.personal.pdfsuite.model.DocumentSecurityInfo
import com.personal.pdfsuite.model.FloatingTextItem
import com.personal.pdfsuite.model.FormFieldItem
import com.personal.pdfsuite.model.HeaderFooterConfig
import com.personal.pdfsuite.model.ImpositionMode
import com.personal.pdfsuite.model.InkStrokeItem
import com.personal.pdfsuite.model.MaskBoxItem
import com.personal.pdfsuite.model.NormRect
import com.personal.pdfsuite.model.OcgLayerItem
import com.personal.pdfsuite.model.OutlineNode
import com.personal.pdfsuite.model.PageBoxMetrics
import com.personal.pdfsuite.model.PageBoxesInfo
import com.personal.pdfsuite.model.PageInfo
import com.personal.pdfsuite.model.PageLinkHotspot
import com.personal.pdfsuite.model.PageOperation
import com.personal.pdfsuite.model.PageSizePreset
import com.personal.pdfsuite.model.PdfAttachmentItem
import com.personal.pdfsuite.model.SanitizeOptions
import com.personal.pdfsuite.model.ShapeAnnotationItem
import com.personal.pdfsuite.model.ShapeType
import com.personal.pdfsuite.model.StampKind
import com.personal.pdfsuite.model.StampOverlayItem
import com.personal.pdfsuite.model.StickyNoteItem
import com.personal.pdfsuite.model.TextBoxAlign
import com.personal.pdfsuite.model.TextMarkupItem
import com.personal.pdfsuite.model.TextMarkupType
import com.personal.pdfsuite.model.WatermarkConfig
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import com.tom_roush.pdfbox.pdmodel.font.PDFont
import com.tom_roush.pdfbox.pdmodel.font.PDType1Font
import com.tom_roush.pdfbox.pdmodel.graphics.color.PDColor
import com.tom_roush.pdfbox.pdmodel.graphics.color.PDDeviceRGB
import com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory
import com.tom_roush.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState
import com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionGoTo
import com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionURI
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationText
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDNamedDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageFitWidthDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDCheckBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDChoice
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDTextField
import com.tom_roush.pdfbox.util.Matrix
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

sealed interface InspectResult {
    data object PasswordRequired : InspectResult
    data object InvalidPassword : InspectResult
    data class Success(
        val unlockedWorkingFile: File,
        val pages: List<PageInfo>,
        val metadata: DocumentMetadata,
        val outline: List<OutlineNode>,
        val pageTexts: List<ExtractedPageText>,
        val formFields: List<FormFieldItem>,
        val links: List<PageLinkHotspot>,
        val wasEncrypted: Boolean,
        val securityInfo: DocumentSecurityInfo = DocumentSecurityInfo()
    ) : InspectResult
}

data class SplitOutputFile(
    val suggestedName: String,
    val file: File
)

object PdfDocumentProcessor {

    private const val A4_WIDTH = 595.28f
    private const val A4_HEIGHT = 841.89f

    fun inspectAndPrepareWorkingFile(
        sourceFile: File,
        unlockedTargetFile: File,
        password: String?
    ): InspectResult {
        val doc = try {
            if (password != null) {
                PDDocument.load(sourceFile, password, MemoryUsageSetting.setupTempFileOnly())
            } else {
                PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly())
            }
        } catch (_: InvalidPasswordException) {
            return if (password == null) InspectResult.PasswordRequired else InspectResult.InvalidPassword
        }

        return doc.use { pdDoc ->
            try {
                val wasEncrypted = pdDoc.isEncrypted
                val enc = pdDoc.encryption
                val perm = pdDoc.currentAccessPermission
                val securityInfo = DocumentSecurityInfo(
                    isEncrypted = wasEncrypted,
                    encryptionFilter = enc?.filter?.ifBlank { "Standard" } ?: if (wasEncrypted) "Standard" else "None",
                    keyLengthBits = enc?.length ?: 0,
                    encryptionVersion = enc?.version ?: 0,
                    isOwnerUnlocked = perm?.isOwnerPermission ?: true,
                    canPrint = perm?.canPrint() ?: true,
                    canModify = perm?.canModify() ?: true,
                    canExtractContent = perm?.canExtractContent() ?: true,
                    canModifyAnnotations = perm?.canModifyAnnotations() ?: true,
                    canFillInForm = perm?.canFillInForm() ?: true,
                    canExtractForAccessibility = perm?.canExtractForAccessibility() ?: true,
                    canAssembleDocument = perm?.canAssembleDocument() ?: true
                )
                if (wasEncrypted) {
                    pdDoc.isAllSecurityToBeRemoved = true
                    pdDoc.save(unlockedTargetFile)
                } else if (sourceFile.absolutePath != unlockedTargetFile.absolutePath) {
                    sourceFile.copyTo(unlockedTargetFile, overwrite = true)
                }

                val pageLabels = runCatching {
                    pdDoc.documentCatalog?.pageLabels?.labelsByPageIndices
                }.getOrNull()
                val pages = (0 until pdDoc.numberOfPages).map { idx ->
                    val bounds = pageBoxBounds(pdDoc.getPage(idx))
                    val rawLabel = pageLabels?.getOrNull(idx)?.trim().orEmpty()
                    PageInfo(
                        pageIndex = idx,
                        visualWidthPt = bounds.visualWidthPt,
                        visualHeightPt = bounds.visualHeightPt,
                        rotation = bounds.normalizedRotation,
                        pageLabel = rawLabel
                    )
                }

                val info = pdDoc.documentInformation
                val metadata = DocumentMetadata(
                    title = info?.title.orEmpty(),
                    author = info?.author.orEmpty(),
                    subject = info?.subject.orEmpty(),
                    keywords = info?.keywords.orEmpty(),
                    creator = info?.creator.orEmpty(),
                    producer = info?.producer.orEmpty(),
                    pageCount = pdDoc.numberOfPages,
                    isEncrypted = wasEncrypted,
                    fileSizeBytes = sourceFile.length()
                )

                val outline = PdfTextExtractor.extractOutline(pdDoc)
                val pageTexts = PdfTextExtractor.extractAllPages(pdDoc)
                val formFields = extractFormFields(pdDoc)
                val links = extractPageLinks(pdDoc)

                InspectResult.Success(
                    unlockedWorkingFile = unlockedTargetFile,
                    pages = pages,
                    metadata = metadata,
                    outline = outline,
                    pageTexts = pageTexts,
                    formFields = formFields,
                    links = links,
                    wasEncrypted = wasEncrypted,
                    securityInfo = securityInfo
                )
            } catch (t: Throwable) {
                if (sourceFile.absolutePath != unlockedTargetFile.absolutePath) {
                    unlockedTargetFile.delete()
                }
                throw t
            }
        }
    }

    fun burnAnnotationsAndFlatten(
        sourceFile: File,
        outputFile: File,
        annotations: DocumentAnnotationState,
        applyRedactions: Boolean,
        flattenForms: Boolean,
        tempDir: File
    ) {
        val intermediateFile = File(tempDir, "burn_stage_${System.nanoTime()}.pdf")
        try {
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
                if (flattenForms) {
                    doc.documentCatalog?.acroForm?.let { form ->
                        try {
                            form.flatten()
                        } catch (_: Throwable) {
                            // Keep saving remaining annotations even if one form field fails to flatten.
                        }
                    }
                }

                for (pageIdx in 0 until doc.numberOfPages) {
                    val page = doc.getPage(pageIdx)
                    val bounds = pageBoxBounds(page)
                    val whiteouts = annotations.masks.filter { it.pageIndex == pageIdx && !it.isRedaction }
                    val markups = annotations.markups.filter { it.pageIndex == pageIdx }
                    val strokes = annotations.strokes.filter { it.pageIndex == pageIdx }
                    val shapes = annotations.shapes.filter { it.pageIndex == pageIdx }
                    val textBoxes = annotations.textBoxes.filter { it.pageIndex == pageIdx }
                    val stamps = annotations.stamps.filter { it.pageIndex == pageIdx }
                    val notes = annotations.notes.filter { it.pageIndex == pageIdx }

                    if (whiteouts.isNotEmpty() || markups.isNotEmpty() || strokes.isNotEmpty() ||
                        shapes.isNotEmpty() || textBoxes.isNotEmpty() || stamps.isNotEmpty()
                    ) {
                        PDPageContentStream(
                            doc,
                            page,
                            PDPageContentStream.AppendMode.APPEND,
                            true,
                            true
                        ).use { cs ->
                            whiteouts.forEach { drawMaskRect(cs, it, bounds, Color.WHITE) }
                            markups.forEach { drawTextMarkup(cs, it, bounds) }
                            strokes.forEach { drawInkStroke(cs, it, bounds) }
                            shapes.forEach { drawShape(cs, it, bounds) }
                            textBoxes.forEach { drawFloatingText(cs, it, bounds) }
                            stamps.forEach { drawStampOrSignature(doc, cs, it, bounds) }
                        }
                    }

                    notes.forEach { note ->
                        addStickyNoteAnnotation(doc, page, note, bounds)
                    }
                }

            if (applyRedactions && annotations.hasRedactions) {
                doc.save(intermediateFile)
            } else {
                doc.save(outputFile)
            }
            }

            if (applyRedactions && annotations.hasRedactions) {
                flattenRedactedPages(intermediateFile, outputFile, annotations.masks.filter { it.isRedaction })
            }
        } finally {
            intermediateFile.delete()
        }
    }

    private fun flattenRedactedPages(
        sourceFile: File,
        outputFile: File,
        redactions: List<MaskBoxItem>
    ) {
        val byPage = redactions.groupBy { it.pageIndex }
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            PdfRenderManager.withPdfRenderer(sourceFile) { renderer ->
                for ((pageIdx, pageMasks) in byPage) {
                    if (pageIdx !in 0 until doc.numberOfPages || pageIdx !in 0 until renderer.pageCount || pageMasks.isEmpty()) continue
                    val rendered = PdfRenderManager.renderPageFromRenderer(
                        renderer = renderer,
                        pageIndex = pageIdx,
                        targetWidthPx = 2100
                    )
                    val mutableBmp = try {
                        if (rendered.isMutable) rendered else rendered.copy(Bitmap.Config.ARGB_8888, true)
                    } catch (t: Throwable) {
                        rendered.recycle()
                        throw t
                    }
                    if (mutableBmp !== rendered) {
                        rendered.recycle()
                    }
                    try {
                        val canvas = Canvas(mutableBmp)
                        val paint = Paint().apply {
                            color = Color.BLACK
                            style = Paint.Style.FILL
                        }
                        for (mask in pageMasks) {
                            val nr = mask.rect.normalized()
                            canvas.drawRect(
                                nr.left * mutableBmp.width,
                                nr.top * mutableBmp.height,
                                nr.right * mutableBmp.width,
                                nr.bottom * mutableBmp.height,
                                paint
                            )
                        }

                        val page = doc.getPage(pageIdx)
                        val bounds = pageBoxBounds(page)
                        val visW = bounds.visualWidthPt
                        val visH = bounds.visualHeightPt
                        page.rotation = 0
                        page.mediaBox = PDRectangle(visW, visH)
                        page.cropBox = PDRectangle(visW, visH)
                        page.annotations.clear()

                        val pdImage = LosslessFactory.createFromImage(doc, mutableBmp)
                        PDPageContentStream(
                            doc,
                            page,
                            PDPageContentStream.AppendMode.OVERWRITE,
                            true,
                            true
                        ).use { cs ->
                            cs.drawImage(pdImage, 0f, 0f, visW, visH)
                        }
                    } finally {
                        mutableBmp.recycle()
                    }
                }
            }
            doc.save(outputFile)
        }
    }

    fun organizePages(
        sourceFile: File,
        outputFile: File,
        operations: List<PageOperation>
    ) {
        val effectiveOps = operations.ifEmpty { listOf(PageOperation(originalIndex = null)) }
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { srcDoc ->
            val srcOutline = PdfTextExtractor.extractOutline(srcDoc)
            PDDocument().use { outDoc ->
                for (op in effectiveOps) {
                    if (op.originalIndex == null) {
                        val blank = PDPage(PDRectangle.A4)
                        if (op.rotationDelta != 0) {
                            blank.rotation = ((op.rotationDelta % 360) + 360) % 360
                        }
                        outDoc.addPage(blank)
                    } else if (op.originalIndex in 0 until srcDoc.numberOfPages) {
                        val srcPage = srcDoc.getPage(op.originalIndex)
                        val imported = outDoc.importPage(srcPage)
                        imported.mediaBox = srcPage.mediaBox
                        if (srcPage.cropBox != null) imported.cropBox = srcPage.cropBox
                        val baseRot = srcPage.rotation
                        imported.rotation = ((baseRot + op.rotationDelta) % 360 + 360) % 360
                    }
                }
                if (outDoc.numberOfPages == 0) {
                    outDoc.addPage(PDPage(PDRectangle.A4))
                }
                val remappedOutline = PdfOutlineHelper.remapForOperations(srcOutline, effectiveOps)
                if (remappedOutline.isNotEmpty()) {
                    writeOutlineTree(outDoc, remappedOutline)
                }
                outDoc.save(outputFile)
            }
        }
    }

    fun splitByRanges(
        sourceFile: File,
        outputDir: File,
        rangeSpec: String,
        baseName: String
    ): List<SplitOutputFile> {
        val cleanBase = PdfFileNames.stripPdfExtension(baseName, "document")
        val results = mutableListOf<SplitOutputFile>()

        try {
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { srcDoc ->
                val srcOutline = PdfTextExtractor.extractOutline(srcDoc)
                val ranges = PdfCoordinateMapper.parsePageRanges(rangeSpec, srcDoc.numberOfPages)
                for ((idx, range) in ranges.withIndex()) {
                    val label = if (range.first == range.last) {
                        "page_${range.first}"
                    } else {
                        "pages_${range.first}-${range.last}"
                    }
                    val fileName = "${cleanBase}_$label.pdf"
                    val outFile = File(outputDir, "split_${idx}_${System.nanoTime()}.pdf")
                    try {
                        PDDocument().use { partDoc ->
                            for (p1 in range) {
                                val srcPage = srcDoc.getPage(p1 - 1)
                                val imported = partDoc.importPage(srcPage)
                                imported.mediaBox = srcPage.mediaBox
                                if (srcPage.cropBox != null) imported.cropBox = srcPage.cropBox
                                imported.rotation = srcPage.rotation
                            }
                            val subOutline = PdfOutlineHelper.remapForPageRange(srcOutline, range.first - 1, range.last - 1)
                            if (subOutline.isNotEmpty()) {
                                writeOutlineTree(partDoc, subOutline)
                            }
                            partDoc.save(outFile)
                        }
                    } catch (t: Throwable) {
                        outFile.delete()
                        throw t
                    }
                    results += SplitOutputFile(suggestedName = fileName, file = outFile)
                }
            }
            return results
        } catch (t: Throwable) {
            results.forEach { it.file.delete() }
            throw t
        }
    }

    fun splitEveryN(
        sourceFile: File,
        outputDir: File,
        pagesPerChunk: Int,
        baseName: String
    ): List<SplitOutputFile> {
        require(pagesPerChunk >= 1) { "Pages per split file must be at least 1." }
        val cleanBase = PdfFileNames.stripPdfExtension(baseName, "document")
        val results = mutableListOf<SplitOutputFile>()

        try {
            PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { srcDoc ->
                val total = srcDoc.numberOfPages
                require(total > 0) { "The PDF document contains no pages." }
                val srcOutline = PdfTextExtractor.extractOutline(srcDoc)
                var chunkIdx = 0
                var start0 = 0
                while (start0 < total) {
                    val end0 = min(total - 1, start0 + pagesPerChunk - 1)
                    val label = if (start0 == end0) "page_${start0 + 1}" else "pages_${start0 + 1}-${end0 + 1}"
                    val fileName = "${cleanBase}_$label.pdf"
                    val outFile = File(outputDir, "chunk_${chunkIdx++}_${System.nanoTime()}.pdf")
                    try {
                        PDDocument().use { partDoc ->
                            for (p0 in start0..end0) {
                                val srcPage = srcDoc.getPage(p0)
                                val imported = partDoc.importPage(srcPage)
                                imported.mediaBox = srcPage.mediaBox
                                if (srcPage.cropBox != null) imported.cropBox = srcPage.cropBox
                                imported.rotation = srcPage.rotation
                            }
                            val subOutline = PdfOutlineHelper.remapForPageRange(srcOutline, start0, end0)
                            if (subOutline.isNotEmpty()) {
                                writeOutlineTree(partDoc, subOutline)
                            }
                            partDoc.save(outFile)
                        }
                    } catch (t: Throwable) {
                        outFile.delete()
                        throw t
                    }
                    results += SplitOutputFile(suggestedName = fileName, file = outFile)
                    start0 += pagesPerChunk
                }
            }
            return results
        } catch (t: Throwable) {
            results.forEach { it.file.delete() }
            throw t
        }
    }

    fun mergePdfFiles(sourceFiles: List<File>, outputFile: File) {
        require(sourceFiles.isNotEmpty()) { "Select at least one PDF file to merge." }
        val merger = PDFMergerUtility()
        merger.destinationFileName = outputFile.absolutePath
        for ((idx, file) in sourceFiles.withIndex()) {
            // Verify each input is unlocked before merging
            try {
                PDDocument.load(file, MemoryUsageSetting.setupTempFileOnly()).close()
            } catch (_: InvalidPasswordException) {
                throw IllegalStateException("Password-protected PDF (#${idx + 1}) must be unlocked before merging.")
            }
            merger.addSource(file)
        }
        merger.mergeDocuments(MemoryUsageSetting.setupTempFileOnly())
    }

    fun applyPageBackground(
        sourceFile: File,
        outputFile: File,
        colorArgb: Long
    ) {
        val (r, g, b) = argbToFloats(colorArgb)
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            for (page in doc.pages) {
                val box = page.mediaBox ?: PDRectangle.A4
                PDPageContentStream(doc, page, PDPageContentStream.AppendMode.PREPEND, true, true).use { cs ->
                    cs.saveGraphicsState()
                    cs.setNonStrokingColor(r, g, b)
                    cs.addRect(box.lowerLeftX, box.lowerLeftY, box.width, box.height)
                    cs.fill()
                    cs.restoreGraphicsState()
                }
            }
            doc.save(outputFile)
        }
    }

    fun applyWatermark(sourceFile: File, outputFile: File, config: WatermarkConfig) {
        val label = LigatureHealer.toWinAnsiSafe(config.text.trim().ifEmpty { "CONFIDENTIAL" })
            .trim()
            .ifEmpty { "CONFIDENTIAL" }
        val fontSize = config.fontSizePt.coerceIn(10, 160).toFloat()
        val opacity = config.opacity.coerceIn(0.05f, 1f)
        val (r, g, b) = argbToFloats(config.colorArgb)
        val font = PDType1Font.HELVETICA_BOLD
        val textWidth = font.getStringWidth(label) / 1000f * fontSize
        val textHeight = fontSize * 0.72f

        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            for (page in doc.pages) {
                val bounds = pageBoxBounds(page)
                val centerPdf = PdfCoordinateMapper.normToPdfPoint(0.5f, 0.5f, bounds)
                val ccwAngle = PdfCoordinateMapper.pdfCcwRotationDegrees(
                    pageRotationDeg = bounds.normalizedRotation,
                    visualCwDeg = -config.angleDeg.toFloat()
                )

                PDPageContentStream(
                    doc,
                    page,
                    PDPageContentStream.AppendMode.APPEND,
                    true,
                    true
                ).use { cs ->
                    val gs = PDExtendedGraphicsState().apply {
                        nonStrokingAlphaConstant = opacity
                        strokingAlphaConstant = opacity
                    }
                    cs.saveGraphicsState()
                    cs.setGraphicsStateParameters(gs)
                    cs.setNonStrokingColor(r, g, b)
                    cs.beginText()
                    cs.setFont(font, fontSize)
                    val m = Matrix.getRotateInstance(Math.toRadians(ccwAngle), centerPdf.x, centerPdf.y)
                    m.translate(-textWidth / 2f, -textHeight / 2f)
                    cs.setTextMatrix(m)
                    cs.showText(label)
                    cs.endText()
                    cs.restoreGraphicsState()
                }
            }
            doc.save(outputFile)
        }
    }

    fun applyHeaderFooter(
        sourceFile: File,
        outputFile: File,
        config: HeaderFooterConfig,
        documentTitle: String
    ) {
        val font = PDType1Font.HELVETICA
        val fontSize = config.fontSizePt.coerceIn(7, 24).toFloat()
        val (r, g, b) = argbToFloats(config.colorArgb)
        val dateStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
        val cleanTitle = PdfFileNames.stripPdfExtension(documentTitle, "Document")
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val total = doc.numberOfPages
            for (idx in 0 until total) {
                val page = doc.getPage(idx)
                val bounds = pageBoxBounds(page)
                val vw = bounds.visualWidthPt.coerceAtLeast(1f)
                val vh = bounds.visualHeightPt.coerceAtLeast(1f)
                val ccwAngle = PdfCoordinateMapper.pdfCcwRotationDegrees(bounds.normalizedRotation, 0f)
                fun expand(raw: String): String {
                    val expanded = LigatureHealer.toWinAnsiSafe(
                        raw.replace("{page}", (idx + 1).toString())
                            .replace("{total}", total.toString())
                            .replace("{date}", dateStr)
                            .replace("{title}", cleanTitle)
                    ).trim()
                    val maxW = vw * 0.42f
                    if (expanded.isEmpty() || font.getStringWidth(expanded) / 1000f * fontSize <= maxW) {
                        return expanded
                    }
                    var trimmed = expanded
                    while (trimmed.length > 1 && font.getStringWidth("$trimmed...") / 1000f * fontSize > maxW) {
                        trimmed = trimmed.dropLast(1)
                    }
                    return "$trimmed..."
                }
                val slots = listOf(
                    Triple(expand(config.headerLeft), 28f, 22f),
                    Triple(expand(config.headerCenter), vw * 0.5f, 22f),
                    Triple(expand(config.headerRight), vw - 28f, 22f),
                    Triple(expand(config.footerLeft), 28f, vh - 18f),
                    Triple(expand(config.footerCenter), vw * 0.5f, vh - 18f),
                    Triple(expand(config.footerRight), vw - 28f, vh - 18f)
                )
                PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                    cs.setNonStrokingColor(r, g, b)
                    for ((slotIdx, triple) in slots.withIndex()) {
                        val (text, vx, vy) = triple
                        if (text.isEmpty()) continue
                        val tw = font.getStringWidth(text) / 1000f * fontSize
                        val adjVx = when (slotIdx % 3) {
                            0 -> vx + tw * 0.5f
                            2 -> vx - tw * 0.5f
                            else -> vx
                        }
                        val pt = PdfCoordinateMapper.normToPdfPoint((adjVx / vw).coerceIn(0f, 1f), (vy / vh).coerceIn(0f, 1f), bounds)
                        cs.saveGraphicsState()
                        cs.transform(Matrix.getRotateInstance(Math.toRadians(ccwAngle), pt.x, pt.y))
                        cs.beginText()
                        cs.setFont(font, fontSize)
                        cs.newLineAtOffset(-tw * 0.5f, -fontSize * 0.35f)
                        cs.showText(text)
                        cs.endText()
                        cs.restoreGraphicsState()
                    }
                }
            }
            doc.save(outputFile)
        }
    }

    fun applyBatesNumbering(sourceFile: File, outputFile: File, config: BatesConfig) {
        val fmt = config.format.ifBlank { "Page {page} of {total}" }
        val prefix = config.prefix.trim()
        val startNum = config.startNumber.coerceAtLeast(1)
        val fontSize = config.fontSizePt.coerceIn(7, 36).toFloat()
        val (r, g, b) = argbToFloats(config.colorArgb)
        val font = PDType1Font.HELVETICA

        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val total = doc.numberOfPages
            val lastNum = startNum + total - 1

            for (idx in 0 until total) {
                val page = doc.getPage(idx)
                val bounds = pageBoxBounds(page)
                val currentNum = startNum + idx
                val rawLabel = fmt
                    .replace("{page}", currentNum.toString())
                    .replace("{total}", lastNum.toString())
                val fullLabel = LigatureHealer.toWinAnsiSafe(
                    if (prefix.isNotEmpty()) "$prefix $rawLabel" else rawLabel
                ).trim().ifEmpty { currentNum.toString() }
                val tw = font.getStringWidth(fullLabel) / 1000f * fontSize
                val vw = bounds.visualWidthPt.coerceAtLeast(72f)
                val vh = bounds.visualHeightPt.coerceAtLeast(72f)

                val vx: Float = when (config.position) {
                    BatesPosition.TOP_LEFT, BatesPosition.BOTTOM_LEFT -> 32f
                    BatesPosition.TOP_RIGHT, BatesPosition.BOTTOM_RIGHT -> max(20f, vw - tw - 32f)
                    BatesPosition.TOP_CENTER, BatesPosition.BOTTOM_CENTER -> max(20f, (vw - tw) / 2f)
                }
                val vy: Float = when (config.position) {
                    BatesPosition.TOP_LEFT, BatesPosition.TOP_CENTER, BatesPosition.TOP_RIGHT -> 28f
                    BatesPosition.BOTTOM_LEFT, BatesPosition.BOTTOM_CENTER, BatesPosition.BOTTOM_RIGHT -> max(24f, vh - 22f)
                }

                val nx = (vx / vw).coerceIn(0f, 1f)
                val ny = (vy / vh).coerceIn(0f, 1f)
                val anchorPdf = PdfCoordinateMapper.normToPdfPoint(nx, ny, bounds)
                val ccwAngle = PdfCoordinateMapper.pdfCcwRotationDegrees(bounds.normalizedRotation, 0f)

                PDPageContentStream(
                    doc,
                    page,
                    PDPageContentStream.AppendMode.APPEND,
                    true,
                    true
                ).use { cs ->
                    cs.saveGraphicsState()
                    cs.setNonStrokingColor(r, g, b)
                    cs.beginText()
                    cs.setFont(font, fontSize)
                    cs.setTextMatrix(Matrix.getRotateInstance(Math.toRadians(ccwAngle), anchorPdf.x, anchorPdf.y))
                    cs.showText(fullLabel)
                    cs.endText()
                    cs.restoreGraphicsState()
                }
            }
            doc.save(outputFile)
        }
    }

    fun updateMetadata(
        sourceFile: File,
        outputFile: File,
        metadata: DocumentMetadata,
        preferIncremental: Boolean = false
    ): Boolean {
        if (preferIncremental) {
            try {
                PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
                    val info = doc.documentInformation
                    info.title = metadata.title
                    info.author = metadata.author
                    info.subject = metadata.subject
                    info.keywords = metadata.keywords
                    doc.documentInformation = info
                    info.cosObject.isNeedToBeUpdated = true
                    doc.documentCatalog.cosObject.isNeedToBeUpdated = true
                    FileOutputStream(outputFile).use { out ->
                        doc.saveIncremental(out)
                    }
                    return true
                }
            } catch (_: Throwable) {
                outputFile.delete()
            }
        }
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val info = doc.documentInformation
            info.title = metadata.title
            info.author = metadata.author
            info.subject = metadata.subject
            info.keywords = metadata.keywords
            doc.documentInformation = info
            doc.save(outputFile)
        }
        return false
    }

    fun updateFormFields(
        sourceFile: File,
        outputFile: File,
        updatedFields: List<FormFieldItem>
    ): Int {
        var skipped = 0
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val acroForm = doc.documentCatalog?.acroForm
            if (acroForm != null) {
                for (item in updatedFields) {
                    if (item.isReadOnly) continue
                    val field = acroForm.getField(item.qualifiedName) ?: run {
                        skipped++
                        continue
                    }
                    try {
                        when (field) {
                            is PDCheckBox -> if (item.isChecked) field.check() else field.unCheck()
                            is PDTextField -> field.setValue(LigatureHealer.toWinAnsiSafe(item.value))
                            is PDChoice -> field.setValue(item.value)
                            else -> field.setValue(LigatureHealer.toWinAnsiSafe(item.value))
                        }
                    } catch (_: Exception) {
                        skipped++
                    }
                }
            }
            doc.save(outputFile)
        }
        return skipped
    }

    fun findBlankPageIndices(
        sourceFile: File,
        pageTexts: List<ExtractedPageText>,
        nonWhiteRatioThreshold: Float = 0.0025f
    ): List<Int> {
        val textEmptySet = pageTexts.filter { it.plainText.isBlank() }.map { it.pageIndex }.toSet()
        if (textEmptySet.isEmpty()) return emptyList()
        val blankIndices = mutableListOf<Int>()
        PdfRenderManager.withPdfRenderer(sourceFile) { renderer ->
            for (idx in 0 until renderer.pageCount) {
                if (idx !in textEmptySet) continue
                val bmp = PdfRenderManager.renderPageFromRenderer(renderer, idx, targetWidthPx = 96)
                try {
                    val w = bmp.width
                    val h = bmp.height
                    val total = (w * h).coerceAtLeast(1)
                    val pixels = IntArray(total)
                    bmp.getPixels(pixels, 0, w, 0, 0, w, h)
                    var nonWhite = 0
                    val limit = (total * nonWhiteRatioThreshold).toInt() + 1
                    for (px in pixels) {
                        val r = Color.red(px)
                        val g = Color.green(px)
                        val b = Color.blue(px)
                        if (r < 245 || g < 245 || b < 245) {
                            nonWhite++
                            if (nonWhite >= limit) break
                        }
                    }
                    if (nonWhite < limit) {
                        blankIndices += idx
                    }
                } finally {
                    bmp.recycle()
                }
            }
        }
        return blankIndices
    }

    fun exportGrayscalePdf(
        sourceFile: File,
        outputFile: File,
        targetWidthPx: Int = 1600
    ): Int {
        val cm = android.graphics.ColorMatrix().apply { setSaturation(0f) }
        val grayPaint = Paint().apply {
            colorFilter = android.graphics.ColorMatrixColorFilter(cm)
        }
        PDDocument().use { dstDoc ->
            var count = 0
            PdfRenderManager.withPdfRenderer(sourceFile) { renderer ->
                count = renderer.pageCount
                for (idx in 0 until count) {
                    val rendered = PdfRenderManager.renderPageFromRenderer(renderer, idx, targetWidthPx)
                    val grayBmp = try {
                        val copy = Bitmap.createBitmap(rendered.width, rendered.height, Bitmap.Config.ARGB_8888)
                        Canvas(copy).drawBitmap(rendered, 0f, 0f, grayPaint)
                        copy
                    } finally {
                        rendered.recycle()
                    }
                    try {
                        val pageW = A4_WIDTH
                        val pageH = (pageW * (grayBmp.height.toFloat() / grayBmp.width.coerceAtLeast(1))).coerceAtLeast(72f)
                        val page = PDPage(PDRectangle(pageW, pageH))
                        dstDoc.addPage(page)
                        val img = com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory.createFromImage(dstDoc, grayBmp, 0.82f)
                        PDPageContentStream(dstDoc, page).use { cs ->
                            cs.drawImage(img, 0f, 0f, pageW, pageH)
                        }
                    } finally {
                        grayBmp.recycle()
                    }
                }
            }
            dstDoc.save(outputFile)
            return count
        }
    }

    fun exportContactSheetPdf(
        sourceFile: File,
        outputFile: File,
        columns: Int = 3,
        rows: Int = 4
    ): Int {
        val cols = columns.coerceIn(2, 5)
        val rws = rows.coerceIn(2, 6)
        val perSheet = cols * rws
        val margin = 24f
        val gapX = 12f
        val gapY = 18f
        val labelH = 14f
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { srcDoc ->
            val srcCount = srcDoc.numberOfPages
            if (srcCount <= 0) {
                PDDocument().use { dst ->
                    dst.addPage(PDPage(PDRectangle.A4))
                    dst.save(outputFile)
                }
                return 1
            }
            PDDocument().use { dstDoc ->
                val layerUtil = com.tom_roush.pdfbox.multipdf.LayerUtility(dstDoc)
                val cellW = (A4_WIDTH - margin * 2f - gapX * (cols - 1)) / cols
                val cellH = (A4_HEIGHT - margin * 2f - gapY * (rws - 1)) / rws - labelH
                val font = PDType1Font.HELVETICA
                var start = 0
                while (start < srcCount) {
                    val sheet = PDPage(PDRectangle.A4)
                    dstDoc.addPage(sheet)
                    PDPageContentStream(dstDoc, sheet).use { cs ->
                        for (slot in 0 until perSheet) {
                            val pageIdx = start + slot
                            if (pageIdx >= srcCount) break
                            val col = slot % cols
                            val row = slot / cols
                            val x = margin + col * (cellW + gapX)
                            val yTop = A4_HEIGHT - margin - row * (cellH + labelH + gapY)
                            val yBot = yTop - cellH
                            val srcPage = srcDoc.getPage(pageIdx)
                            val srcBox = srcPage.cropBox ?: srcPage.mediaBox ?: PDRectangle.A4
                            val sw = srcBox.width.coerceAtLeast(1f)
                            val sh = srcBox.height.coerceAtLeast(1f)
                            val rot = ((srcPage.rotation % 360) + 360) % 360
                            val visW = if (rot == 90 || rot == 270) sh else sw
                            val visH = if (rot == 90 || rot == 270) sw else sh
                            val scale = min(cellW / visW, cellH / visH)
                            val form = layerUtil.importPageAsForm(srcDoc, pageIdx)
                            cs.saveGraphicsState()
                            cs.transform(Matrix.getTranslateInstance(x + cellW * 0.5f, yBot + cellH * 0.5f))
                            if (rot != 0) {
                                cs.transform(Matrix.getRotateInstance(Math.toRadians(-rot.toDouble()), 0f, 0f))
                            }
                            cs.transform(Matrix.getScaleInstance(scale, scale))
                            cs.transform(Matrix.getTranslateInstance(-(srcBox.lowerLeftX + sw * 0.5f), -(srcBox.lowerLeftY + sh * 0.5f)))
                            cs.drawForm(form)
                            cs.restoreGraphicsState()
                            cs.setStrokingColor(0.75f, 0.78f, 0.82f)
                            cs.setLineWidth(0.6f)
                            cs.addRect(x, yBot, cellW, cellH)
                            cs.stroke()
                            val label = "Page ${pageIdx + 1}"
                            val tw = font.getStringWidth(label) / 1000f * 8f
                            cs.beginText()
                            cs.setNonStrokingColor(0.25f, 0.28f, 0.33f)
                            cs.setFont(font, 8f)
                            cs.newLineAtOffset(x + (cellW - tw) * 0.5f, yBot - 10f)
                            cs.showText(label)
                            cs.endText()
                        }
                    }
                    start += perSheet
                }
                dstDoc.save(outputFile)
                return dstDoc.numberOfPages
            }
        }
    }

    fun mirrorPages(
        sourceFile: File,
        outputFile: File,
        currentPageIndex: Int,
        horizontal: Boolean,
        applyAllPages: Boolean
    ): Int {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { srcDoc ->
            val srcCount = srcDoc.numberOfPages
            if (srcCount <= 0) return 0
            val targetIdx = currentPageIndex.coerceIn(0, srcCount - 1)
            PDDocument().use { dstDoc ->
                val layerUtil = com.tom_roush.pdfbox.multipdf.LayerUtility(dstDoc)
                var flipped = 0
                for (idx in 0 until srcCount) {
                    val srcPage = srcDoc.getPage(idx)
                    val shouldFlip = applyAllPages || idx == targetIdx
                    if (!shouldFlip) {
                        val imported = dstDoc.importPage(srcPage)
                        imported.mediaBox = srcPage.mediaBox
                        if (srcPage.cropBox != null) imported.cropBox = srcPage.cropBox
                        imported.rotation = srcPage.rotation
                    } else {
                        val box = srcPage.cropBox ?: srcPage.mediaBox ?: PDRectangle.A4
                        val w = box.width.coerceAtLeast(1f)
                        val h = box.height.coerceAtLeast(1f)
                        val newPage = PDPage(PDRectangle(w, h))
                        newPage.rotation = srcPage.rotation
                        dstDoc.addPage(newPage)
                        val form = layerUtil.importPageAsForm(srcDoc, idx)
                        PDPageContentStream(dstDoc, newPage).use { cs ->
                            cs.saveGraphicsState()
                            val rotNorm = ((srcPage.rotation % 360) + 360) % 360
                            val flipX = if (rotNorm == 90 || rotNorm == 270) !horizontal else horizontal
                            if (flipX) {
                                cs.transform(Matrix.getTranslateInstance(w + box.lowerLeftX, -box.lowerLeftY))
                                cs.transform(Matrix.getScaleInstance(-1f, 1f))
                            } else {
                                cs.transform(Matrix.getTranslateInstance(-box.lowerLeftX, h + box.lowerLeftY))
                                cs.transform(Matrix.getScaleInstance(1f, -1f))
                            }
                            cs.drawForm(form)
                            cs.restoreGraphicsState()
                        }
                        flipped++
                    }
                }
                dstDoc.save(outputFile)
                return flipped
            }
        }
    }

    fun imposePages(
        sourceFile: File,
        outputFile: File,
        mode: ImpositionMode
    ): Int {
        val sheetW = A4_HEIGHT // landscape A4 width
        val sheetH = A4_WIDTH  // landscape A4 height
        val margin = 18f
        val gap = 12f
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { srcDoc ->
            val srcCount = srcDoc.numberOfPages
            if (srcCount <= 0) {
                PDDocument().use { dstDoc ->
                    dstDoc.addPage(PDPage(PDRectangle(sheetW, sheetH)))
                    dstDoc.save(outputFile)
                }
                return 1
            }
            PDDocument().use { dstDoc ->
                val layerUtil = com.tom_roush.pdfbox.multipdf.LayerUtility(dstDoc)
                fun drawIntoCell(
                    cs: PDPageContentStream,
                    pageIdx: Int,
                    cellX: Float,
                    cellY: Float,
                    cellW: Float,
                    cellH: Float
                ) {
                    if (pageIdx !in 0 until srcCount) return
                    val srcPage = srcDoc.getPage(pageIdx)
                    val srcBox = srcPage.cropBox ?: srcPage.mediaBox ?: PDRectangle.A4
                    val sw = srcBox.width.coerceAtLeast(1f)
                    val sh = srcBox.height.coerceAtLeast(1f)
                    val rot = ((srcPage.rotation % 360) + 360) % 360
                    val visW = if (rot == 90 || rot == 270) sh else sw
                    val visH = if (rot == 90 || rot == 270) sw else sh
                    val form = layerUtil.importPageAsForm(srcDoc, pageIdx)
                    val scale = min(cellW / visW, cellH / visH)
                    val cellCx = cellX + cellW * 0.5f
                    val cellCy = cellY + cellH * 0.5f
                    val boxCx = srcBox.lowerLeftX + sw * 0.5f
                    val boxCy = srcBox.lowerLeftY + sh * 0.5f
                    cs.saveGraphicsState()
                    cs.transform(Matrix.getTranslateInstance(cellCx, cellCy))
                    if (rot != 0) {
                        cs.transform(Matrix.getRotateInstance(Math.toRadians(-rot.toDouble()), 0f, 0f))
                    }
                    cs.transform(Matrix.getScaleInstance(scale, scale))
                    cs.transform(Matrix.getTranslateInstance(-boxCx, -boxCy))
                    cs.drawForm(form)
                    cs.restoreGraphicsState()
                }
                when (mode) {
                    ImpositionMode.TWO_UP -> {
                        val cellW = (sheetW - margin * 2f - gap) * 0.5f
                        val cellH = sheetH - margin * 2f
                        var i = 0
                        while (i < srcCount) {
                            val sheet = PDPage(PDRectangle(sheetW, sheetH))
                            dstDoc.addPage(sheet)
                            PDPageContentStream(dstDoc, sheet).use { cs ->
                                drawIntoCell(cs, i, margin, margin, cellW, cellH)
                                if (i + 1 < srcCount) {
                                    drawIntoCell(cs, i + 1, margin + cellW + gap, margin, cellW, cellH)
                                }
                            }
                            i += 2
                        }
                    }
                    ImpositionMode.FOUR_UP -> {
                        val cellW = (sheetW - margin * 2f - gap) * 0.5f
                        val cellH = (sheetH - margin * 2f - gap) * 0.5f
                        var i = 0
                        while (i < srcCount) {
                            val sheet = PDPage(PDRectangle(sheetW, sheetH))
                            dstDoc.addPage(sheet)
                            PDPageContentStream(dstDoc, sheet).use { cs ->
                                drawIntoCell(cs, i, margin, margin + cellH + gap, cellW, cellH)
                                drawIntoCell(cs, i + 1, margin + cellW + gap, margin + cellH + gap, cellW, cellH)
                                drawIntoCell(cs, i + 2, margin, margin, cellW, cellH)
                                drawIntoCell(cs, i + 3, margin + cellW + gap, margin, cellW, cellH)
                            }
                            i += 4
                        }
                    }
                    ImpositionMode.BOOKLET -> {
                        val padded = ((srcCount + 3) / 4) * 4
                        val cellW = (sheetW - margin * 2f - gap) * 0.5f
                        val cellH = sheetH - margin * 2f
                        var low = 0
                        var high = padded - 1
                        var front = true
                        while (low < high) {
                            val sheet = PDPage(PDRectangle(sheetW, sheetH))
                            dstDoc.addPage(sheet)
                            PDPageContentStream(dstDoc, sheet).use { cs ->
                                val leftIdx = if (front) high else low
                                val rightIdx = if (front) low else high
                                drawIntoCell(cs, leftIdx, margin, margin, cellW, cellH)
                                drawIntoCell(cs, rightIdx, margin + cellW + gap, margin, cellW, cellH)
                            }
                            low++
                            high--
                            front = !front
                        }
                    }
                }
                dstDoc.save(outputFile)
                return dstDoc.numberOfPages
            }
        }
    }

    fun optimizePdfImages(
        sourceFile: File,
        outputFile: File,
        maxDimensionPx: Int = 1400,
        jpegQuality: Float = 0.72f
    ): Pair<Long, Long> {
        val beforeSize = sourceFile.length()
        val safeMax = maxDimensionPx.coerceIn(480, 2600)
        val safeQuality = jpegQuality.coerceIn(0.35f, 0.95f)
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            for (page in doc.pages) {
                val resources = page.resources ?: continue
                val names = resources.xObjectNames?.toList() ?: continue
                for (name in names) {
                    val xObj = runCatching { resources.getXObject(name) }.getOrNull() ?: continue
                    if (xObj !is com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject) continue
                    // Skip images with soft masks/alpha transparency so we don't flatten transparency to black
                    if (xObj.softMask != null || xObj.mask != null) continue
                    val w = xObj.width
                    val h = xObj.height
                    val longest = max(w, h)
                    if (longest <= safeMax || longest <= 0) continue
                    val bmp = runCatching { xObj.image }.getOrNull() ?: continue
                    val ratio = safeMax.toFloat() / longest.toFloat()
                    val nw = (w * ratio).toInt().coerceAtLeast(1)
                    val nh = (h * ratio).toInt().coerceAtLeast(1)
                    val scaled = try {
                        Bitmap.createScaledBitmap(bmp, nw, nh, true)
                    } catch (_: Throwable) {
                        bmp.recycle()
                        continue
                    }
                    if (scaled !== bmp) bmp.recycle()
                    try {
                        val compressed = com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory.createFromImage(
                            doc,
                            scaled,
                            safeQuality
                        )
                        val oldLen = xObj.cosObject.length
                        val newLen = compressed.cosObject.length
                        if (oldLen <= 0L || newLen <= 0L || newLen < oldLen) {
                            resources.put(name, compressed)
                        }
                    } catch (_: Throwable) {
                        // Leave original image untouched on unsupported encodings
                    } finally {
                        scaled.recycle()
                    }
                }
            }
            doc.save(outputFile)
        }
        return beforeSize to outputFile.length()
    }

    fun resizePages(
        sourceFile: File,
        outputFile: File,
        preset: PageSizePreset
    ): Int {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { srcDoc ->
            PDDocument().use { dstDoc ->
                val layerUtil = com.tom_roush.pdfbox.multipdf.LayerUtility(dstDoc)
                for (idx in 0 until srcDoc.numberOfPages) {
                    val srcPage = srcDoc.getPage(idx)
                    val srcBox = srcPage.cropBox ?: srcPage.mediaBox ?: PDRectangle.A4
                    val srcW = srcBox.width.coerceAtLeast(1f)
                    val srcH = srcBox.height.coerceAtLeast(1f)
                    val isLandscape = srcW > srcH
                    val targetW = if (isLandscape) preset.heightPt else preset.widthPt
                    val targetH = if (isLandscape) preset.widthPt else preset.heightPt
                    val newPage = PDPage(PDRectangle(targetW, targetH))
                    newPage.rotation = srcPage.rotation
                    dstDoc.addPage(newPage)
                    val form = layerUtil.importPageAsForm(srcDoc, idx)
                    val scale = min(targetW / srcW, targetH / srcH)
                    val scaledW = srcW * scale
                    val scaledH = srcH * scale
                    val tx = (targetW - scaledW) * 0.5f - srcBox.lowerLeftX * scale
                    val ty = (targetH - scaledH) * 0.5f - srcBox.lowerLeftY * scale
                    PDPageContentStream(dstDoc, newPage).use { cs ->
                        cs.saveGraphicsState()
                        cs.transform(Matrix.getTranslateInstance(tx, ty))
                        cs.transform(Matrix.getScaleInstance(scale, scale))
                        cs.drawForm(form)
                        cs.restoreGraphicsState()
                    }
                }
                dstDoc.save(outputFile)
                return dstDoc.numberOfPages
            }
        }
    }

    fun cropPages(
        sourceFile: File,
        outputFile: File,
        currentPageIndex: Int,
        config: CropPagesConfig
    ): Int {
        var count = 0
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            if (doc.numberOfPages <= 0) return 0
            val indices = if (config.applyAllPages) {
                0 until doc.numberOfPages
            } else {
                val safe = currentPageIndex.coerceIn(0, (doc.numberOfPages - 1).coerceAtLeast(0))
                safe..safe
            }
            for (idx in indices) {
                val page = doc.getPage(idx)
                val media = page.mediaBox ?: PDRectangle.A4
                if (config.resetToMediaBox) {
                    page.cropBox = PDRectangle(media.lowerLeftX, media.lowerLeftY, media.width, media.height)
                } else {
                    val vLeft = config.leftPt.coerceAtLeast(0f)
                    val vRight = config.rightPt.coerceAtLeast(0f)
                    val vBottom = config.bottomPt.coerceAtLeast(0f)
                    val vTop = config.topPt.coerceAtLeast(0f)
                    val rot = ((page.rotation % 360) + 360) % 360
                    val (left, right, bottom, top) = when (rot) {
                        90 -> listOf(vTop, vBottom, vLeft, vRight)
                        180 -> listOf(vRight, vLeft, vTop, vBottom)
                        270 -> listOf(vBottom, vTop, vRight, vLeft)
                        else -> listOf(vLeft, vRight, vBottom, vTop)
                    }
                    val newW = (media.width - left - right).coerceAtLeast(36f)
                    val newH = (media.height - bottom - top).coerceAtLeast(36f)
                    val llx = (media.lowerLeftX + left).coerceAtMost(media.upperRightX - newW)
                    val lly = (media.lowerLeftY + bottom).coerceAtMost(media.upperRightY - newH)
                    page.cropBox = PDRectangle(llx, lly, newW, newH)
                }
                count++
            }
            doc.save(outputFile)
        }
        return count
    }

    private fun collectEmbeddedFiles(
        node: com.tom_roush.pdfbox.pdmodel.PDEmbeddedFilesNameTreeNode?,
        out: MutableMap<String, com.tom_roush.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification>
    ) {
        if (node == null) return
        node.names?.forEach { (k, v) -> if (k != null && v != null) out[k] = v }
        node.kids?.forEach { child ->
            if (child is com.tom_roush.pdfbox.pdmodel.PDEmbeddedFilesNameTreeNode) {
                collectEmbeddedFiles(child, out)
            }
        }
    }

    fun listAttachments(sourceFile: File): List<PdfAttachmentItem> {
        val map = LinkedHashMap<String, com.tom_roush.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification>()
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val efTree = doc.documentCatalog?.names?.embeddedFiles ?: return emptyList()
            collectEmbeddedFiles(efTree, map)
            return map.entries.map { (key, fs) ->
                val display = fs.filename?.ifBlank { key } ?: key
                val size = fs.embeddedFile?.size?.toLong()?.coerceAtLeast(0L) ?: 0L
                PdfAttachmentItem(name = display, sizeBytes = size)
            }
        }
    }

    fun extractAttachment(sourceFile: File, targetName: String, outputFile: File): Boolean {
        val map = LinkedHashMap<String, com.tom_roush.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification>()
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val efTree = doc.documentCatalog?.names?.embeddedFiles ?: return false
            collectEmbeddedFiles(efTree, map)
            val entry = map.entries.firstOrNull { (k, fs) ->
                k == targetName || fs.filename == targetName
            } ?: return false
            val emb = entry.value.embeddedFile ?: return false
            try {
                emb.createInputStream().use { input ->
                    FileOutputStream(outputFile).use { out -> input.copyTo(out) }
                }
            } catch (t: Throwable) {
                outputFile.delete()
                throw t
            }
            return true
        }
    }

    fun attachFile(
        sourceFile: File,
        outputFile: File,
        fileName: String,
        bytes: ByteArray,
        mimeType: String = "application/octet-stream"
    ) {
        val safeName = fileName.trim().ifEmpty { "attachment.bin" }
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val catalog = doc.documentCatalog
            val names = catalog.names ?: com.tom_roush.pdfbox.pdmodel.PDDocumentNameDictionary(catalog).also {
                catalog.names = it
            }
            val map = LinkedHashMap<String, com.tom_roush.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification>()
            collectEmbeddedFiles(names.embeddedFiles, map)
            val ef = com.tom_roush.pdfbox.pdmodel.common.filespecification.PDEmbeddedFile(
                doc,
                java.io.ByteArrayInputStream(bytes)
            ).apply {
                size = bytes.size
                subtype = mimeType
            }
            val fs = com.tom_roush.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification().apply {
                file = safeName
                fileUnicode = safeName
                embeddedFile = ef
                embeddedFileUnicode = ef
            }
            map[safeName] = fs
            val newTree = com.tom_roush.pdfbox.pdmodel.PDEmbeddedFilesNameTreeNode()
            newTree.names = map
            names.embeddedFiles = newTree
            doc.save(outputFile)
        }
    }

    fun deleteAttachment(sourceFile: File, outputFile: File, targetName: String): Boolean {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val names = doc.documentCatalog?.names ?: return false
            val efTree = names.embeddedFiles ?: return false
            val map = LinkedHashMap<String, com.tom_roush.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification>()
            collectEmbeddedFiles(efTree, map)
            val keyToRemove = map.entries.firstOrNull { (k, fs) ->
                k == targetName || fs.filename == targetName
            }?.key ?: return false
            map.remove(keyToRemove)
            if (map.isEmpty()) {
                names.cosObject.removeItem(com.tom_roush.pdfbox.cos.COSName.EMBEDDED_FILES)
            } else {
                val newTree = com.tom_roush.pdfbox.pdmodel.PDEmbeddedFilesNameTreeNode()
                newTree.names = map
                names.embeddedFiles = newTree
            }
            doc.save(outputFile)
            return true
        }
    }

    fun listOcgLayers(sourceFile: File): List<OcgLayerItem> {
        val out = mutableListOf<OcgLayerItem>()
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val oc = doc.documentCatalog?.ocProperties ?: return emptyList()
            val groups = oc.optionalContentGroups ?: return emptyList()
            for (group in groups) {
                val name = group.name?.trim().orEmpty()
                if (name.isEmpty()) continue
                out += OcgLayerItem(name = name, isEnabled = oc.isGroupEnabled(group))
            }
        }
        return out
    }

    fun applyOcgLayerVisibility(
        sourceFile: File,
        outputFile: File,
        enabledByName: Map<String, Boolean>
    ): Int {
        var changed = 0
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val oc = doc.documentCatalog?.ocProperties
            val groups = oc?.optionalContentGroups
            if (oc != null && groups != null) {
                for (group in groups) {
                    val name = group.name?.trim().orEmpty()
                    val desired = enabledByName[name] ?: continue
                    if (oc.isGroupEnabled(group) != desired) {
                        oc.setGroupEnabled(group, desired)
                        changed++
                    }
                }
            }
            doc.save(outputFile)
        }
        return changed
    }

    fun inspectDigitalSignatures(sourceFile: File): List<DigitalSignatureInfo> {
        val out = mutableListOf<DigitalSignatureInfo>()
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val acroForm = doc.documentCatalog?.acroForm ?: return emptyList()
            for (field in acroForm.fieldTree) {
                if (field is com.tom_roush.pdfbox.pdmodel.interactive.form.PDSignatureField) {
                    val sig = field.signature ?: continue
                    val br = sig.byteRange
                    val brText = if (br != null && br.size == 4) {
                        "[${br[0]}, ${br[1]}, ${br[2]}, ${br[3]}]"
                    } else {
                        "Unknown"
                    }
                    out += DigitalSignatureInfo(
                        fieldName = field.fullyQualifiedName.orEmpty().ifBlank { "Signature" },
                        signerName = sig.name.orEmpty(),
                        reason = sig.reason.orEmpty(),
                        location = sig.location.orEmpty(),
                        filter = sig.filter.orEmpty(),
                        subFilter = sig.subFilter.orEmpty(),
                        signDateMs = sig.signDate?.timeInMillis,
                        contactInfo = sig.contactInfo.orEmpty(),
                        byteRangeSummary = brText
                    )
                }
            }
        }
        return out
    }

    fun inspectPageBoxes(sourceFile: File, pageIndex: Int): PageBoxesInfo {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            if (doc.numberOfPages <= 0) {
                return PageBoxesInfo(pageIndex = 0, rotationDeg = 0, boxes = emptyList())
            }
            val safeIdx = pageIndex.coerceIn(0, doc.numberOfPages - 1)
            val page = doc.getPage(safeIdx)
            fun toMetrics(name: String, rect: PDRectangle?): PageBoxMetrics? = rect?.let {
                PageBoxMetrics(
                    name = name,
                    widthPt = it.width,
                    heightPt = it.height,
                    lowerLeftX = it.lowerLeftX,
                    lowerLeftY = it.lowerLeftY
                )
            }
            val list = mutableListOf<PageBoxMetrics>()
            toMetrics("MediaBox", page.mediaBox)?.let { list += it }
            toMetrics("CropBox", page.cropBox)?.let { list += it }
            toMetrics("BleedBox", page.bleedBox)?.let { list += it }
            toMetrics("TrimBox", page.trimBox)?.let { list += it }
            toMetrics("ArtBox", page.artBox)?.let { list += it }
            return PageBoxesInfo(pageIndex = safeIdx, rotationDeg = page.rotation, boxes = list)
        }
    }

    fun sanitizeDocument(
        sourceFile: File,
        outputFile: File,
        options: SanitizeOptions
    ): Int {
        var removedCount = 0
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val catalog = doc.documentCatalog
            if (options.stripMetadata) {
                val info = doc.documentInformation
                val hasInfo = listOf(
                    info?.title,
                    info?.author,
                    info?.subject,
                    info?.keywords,
                    info?.creator,
                    info?.producer
                ).any { !it.isNullOrBlank() } || info?.creationDate != null || info?.modificationDate != null
                doc.documentInformation = com.tom_roush.pdfbox.pdmodel.PDDocumentInformation()
                if (hasInfo) removedCount++
                if (catalog?.metadata != null) {
                    catalog.metadata = null
                    removedCount++
                }
            }
            if (options.stripJavaScriptAndActions && catalog != null) {
                if (catalog.cosObject.containsKey(com.tom_roush.pdfbox.cos.COSName.OPEN_ACTION)) {
                    catalog.cosObject.removeItem(com.tom_roush.pdfbox.cos.COSName.OPEN_ACTION)
                    removedCount++
                }
                if (catalog.cosObject.containsKey(com.tom_roush.pdfbox.cos.COSName.AA)) {
                    catalog.cosObject.removeItem(com.tom_roush.pdfbox.cos.COSName.AA)
                    removedCount++
                }
                val names = catalog.names
                val jsKey = com.tom_roush.pdfbox.cos.COSName.JAVA_SCRIPT
                if (names != null && names.cosObject.containsKey(jsKey)) {
                    names.cosObject.removeItem(jsKey)
                    removedCount++
                }
                for (page in doc.pages) {
                    if (page.cosObject.containsKey(com.tom_roush.pdfbox.cos.COSName.AA)) {
                        page.cosObject.removeItem(com.tom_roush.pdfbox.cos.COSName.AA)
                        removedCount++
                    }
                }
            }
            if (options.stripAttachments) {
                val names = catalog?.names
                val efKey = com.tom_roush.pdfbox.cos.COSName.EMBEDDED_FILES
                if (names != null && names.cosObject.containsKey(efKey)) {
                    names.cosObject.removeItem(efKey)
                    removedCount++
                }
            }
            if (options.stripAnnotations) {
                for (page in doc.pages) {
                    val count = page.annotations?.size ?: 0
                    if (count > 0) {
                        page.annotations = emptyList()
                        removedCount += count
                    }
                }
            }
            doc.save(outputFile)
        }
        return removedCount
    }

    fun encryptPdfAes256(
        sourceFile: File,
        outputFile: File,
        password: String,
        allowPrint: Boolean,
        allowCopy: Boolean
    ) {
        require(password.isNotBlank()) { "A non-empty password is required to encrypt the PDF." }
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val perm = AccessPermission().apply {
                setCanPrint(allowPrint)
                setCanPrintFaithful(allowPrint)
                setCanExtractContent(allowCopy)
                setCanExtractForAccessibility(true)
            }
            val policy = StandardProtectionPolicy(password, password, perm).apply {
                encryptionKeyLength = 256
                isPreferAES = true
            }
            doc.protect(policy)
            doc.save(outputFile)
        }
    }

    fun saveOutlineBookmarks(
        sourceFile: File,
        outputFile: File,
        bookmarks: List<OutlineNode>
    ) {
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            writeOutlineTree(doc, PdfOutlineHelper.normalizeLevels(bookmarks))
            doc.save(outputFile)
        }
    }

    private fun writeOutlineTree(doc: PDDocument, bookmarks: List<OutlineNode>) {
        if (doc.numberOfPages <= 0) return
        val root = PDDocumentOutline()
        val stack = mutableListOf<Pair<Int, PDOutlineItem>>()
        val maxPageIdx = doc.numberOfPages - 1
        for (node in bookmarks) {
            val pIdx = node.pageIndex.coerceIn(0, maxPageIdx)
            val dest = PDPageFitWidthDestination().apply {
                page = doc.getPage(pIdx)
            }
            val item = PDOutlineItem().apply {
                title = node.title
                destination = dest
            }
            while (stack.isNotEmpty() && stack.last().first >= node.level) {
                stack.removeAt(stack.lastIndex)
            }
            if (stack.isEmpty()) {
                root.addLast(item)
            } else {
                stack.last().second.addLast(item)
            }
            stack += node.level to item
        }
        doc.documentCatalog.documentOutline = root
    }

    fun exportPageToPng(
        workingPdfFile: File,
        pageIndex: Int,
        outputPngFile: File,
        annotations: DocumentAnnotationState,
        targetWidthPx: Int = 2000
    ) {
        val safeTempDir = outputPngFile.absoluteFile.parentFile ?: workingPdfFile.absoluteFile.parentFile
        val tempPdf = if (!annotations.isEmpty) File(safeTempDir, "export_tmp_${System.nanoTime()}.pdf") else null
        val renderFile = tempPdf ?: workingPdfFile
        try {
            if (tempPdf != null) {
                burnAnnotationsAndFlatten(
                    sourceFile = workingPdfFile,
                    outputFile = tempPdf,
                    annotations = annotations,
                    applyRedactions = false,
                    flattenForms = false,
                    tempDir = safeTempDir
                )
            }
            val bmp = PdfRenderManager.renderSinglePageSync(renderFile, pageIndex, targetWidthPx)
            try {
                FileOutputStream(outputPngFile).use { out ->
                    check(bmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        "Unable to encode page ${pageIndex + 1} to PNG."
                    }
                }
            } finally {
                bmp.recycle()
            }
        } finally {
            tempPdf?.delete()
        }
    }

    fun exportAllPagesToPngZip(
        workingPdfFile: File,
        outputZipFile: File,
        annotations: DocumentAnnotationState,
        baseName: String,
        targetWidthPx: Int = 1800
    ): Int {
        val cleanBase = PdfFileNames.stripPdfExtension(baseName, "document")
        val safeTempDir = outputZipFile.absoluteFile.parentFile ?: workingPdfFile.absoluteFile.parentFile
        val tempPdf = if (!annotations.isEmpty) File(safeTempDir, "export_all_tmp_${System.nanoTime()}.pdf") else null
        val renderFile = tempPdf ?: workingPdfFile
        try {
            if (tempPdf != null) {
                burnAnnotationsAndFlatten(
                    sourceFile = workingPdfFile,
                    outputFile = tempPdf,
                    annotations = annotations,
                    applyRedactions = false,
                    flattenForms = false,
                    tempDir = safeTempDir
                )
            }
            var total = 0
            PdfRenderManager.withPdfRenderer(renderFile) { renderer ->
                total = renderer.pageCount
                ZipOutputStream(BufferedOutputStream(FileOutputStream(outputZipFile))).use { zos ->
                    val pngBuf = ByteArrayOutputStream()
                    for (pageIdx in 0 until total) {
                        val bmp = PdfRenderManager.renderPageFromRenderer(renderer, pageIdx, targetWidthPx)
                        try {
                            pngBuf.reset()
                            check(bmp.compress(Bitmap.CompressFormat.PNG, 100, pngBuf)) {
                                "Unable to encode page ${pageIdx + 1} to PNG."
                            }
                            zos.putNextEntry(ZipEntry("${cleanBase}_page_${pageIdx + 1}.png"))
                            pngBuf.writeTo(zos)
                            zos.closeEntry()
                        } finally {
                            bmp.recycle()
                        }
                    }
                }
            }
            return total
        } finally {
            tempPdf?.delete()
        }
    }

    fun createBlankA4Pdf(outputFile: File) {
        PDDocument().use { doc ->
            doc.addPage(PDPage(PDRectangle.A4))
            doc.documentInformation.apply {
                title = "Blank Document"
                creator = "Personal PDF Suite (Android)"
            }
            doc.save(outputFile)
        }
    }

    fun createSamplePdf(outputFile: File) {
        PDDocument().use { doc ->
            val p1 = PDPage(PDRectangle.A4)
            val p2 = PDPage(PDRectangle.A4)
            doc.addPage(p1)
            doc.addPage(p2)

            PDPageContentStream(doc, p1).use { cs ->
                cs.setNonStrokingColor(0.92f, 0.18f, 0.25f)
                cs.addRect(48f, 752f, A4_WIDTH - 96f, 44f)
                cs.fill()

                cs.beginText()
                cs.setNonStrokingColor(1f, 1f, 1f)
                cs.setFont(PDType1Font.HELVETICA_BOLD, 18f)
                cs.newLineAtOffset(64f, 767f)
                cs.showText("Personal PDF Suite - Sample Document")
                cs.endText()

                val lines = listOf(
                    "Welcome to Personal PDF Suite for Android.",
                    "Use the bottom toolbar to read, annotate, sign, redact, or organize pages.",
                    "",
                    "Key Features Included:",
                    "- High-DPI native Android PdfRenderer viewing & pinch-to-zoom",
                    "- Freehand Pen, Highlighter, Sticky Notes, Shapes & Text Markups",
                    "- Electronic Signatures (Draw, Type, or Upload with Background Removal)",
                    "- Page Organizer (Reorder, Rotate, Duplicate, Insert Blank, Delete)",
                    "- Split, Merge, Watermarks, Bates Numbering, Whiteout & AES-256 Encryption",
                    "",
                    "Try searching for 'Signature', highlighting text, or placing a stamp below."
                )
                var y = 710f
                cs.setNonStrokingColor(0.12f, 0.14f, 0.18f)
                for (line in lines) {
                    if (line.isNotEmpty()) {
                        cs.beginText()
                        cs.setFont(
                            if (line.startsWith("Key")) PDType1Font.HELVETICA_BOLD else PDType1Font.HELVETICA,
                            12f
                        )
                        cs.newLineAtOffset(54f, y)
                        cs.showText(line)
                        cs.endText()
                    }
                    y -= 24f
                }

                // Signature target box
                cs.setStrokingColor(0.6f, 0.65f, 0.72f)
                cs.setLineWidth(1f)
                cs.addRect(54f, 180f, 240f, 70f)
                cs.stroke()
                cs.beginText()
                cs.setNonStrokingColor(0.45f, 0.5f, 0.55f)
                cs.setFont(PDType1Font.HELVETICA_OBLIQUE, 10f)
                cs.newLineAtOffset(64f, 164f)
                cs.showText("Signature Field Box (Tap Sign & Edit to place signature)")
                cs.endText()
            }

            PDPageContentStream(doc, p2).use { cs ->
                cs.beginText()
                cs.setNonStrokingColor(0.12f, 0.14f, 0.18f)
                cs.setFont(PDType1Font.HELVETICA_BOLD, 16f)
                cs.newLineAtOffset(54f, 760f)
                cs.showText("Page 2 - Page Organization & Watermark Demo")
                cs.endText()

                cs.beginText()
                cs.setFont(PDType1Font.HELVETICA, 12f)
                cs.newLineAtOffset(54f, 725f)
                cs.showText("Try rotating, duplicating, splitting, or encrypting this document from Tools.")
                cs.endText()
            }

            val outline = PDDocumentOutline()
            val item1 = PDOutlineItem().apply {
                title = "1. Overview & Signature Demo"
                destination = PDPageFitWidthDestination().apply { page = p1 }
            }
            val item2 = PDOutlineItem().apply {
                title = "2. Organization & Tools Demo"
                destination = PDPageFitWidthDestination().apply { page = p2 }
            }
            outline.addLast(item1)
            outline.addLast(item2)
            doc.documentCatalog.documentOutline = outline

            doc.documentInformation.apply {
                title = "Personal PDF Suite Sample"
                author = "Personal PDF Suite"
                subject = "Mobile PDF Editing & Signing Sample"
            }

            val jumpLink = PDAnnotationLink().apply {
                rectangle = PDRectangle(54f, 118f, 240f, 24f)
                action = PDActionGoTo().apply {
                    destination = PDPageFitWidthDestination().apply { page = p2 }
                }
            }
            p1.annotations.add(jumpLink)
            PDPageContentStream(doc, p1, PDPageContentStream.AppendMode.APPEND, true, true).use { cs ->
                cs.beginText()
                cs.setNonStrokingColor(0.15f, 0.39f, 0.92f)
                cs.setFont(PDType1Font.HELVETICA_BOLD, 11f)
                cs.newLineAtOffset(58f, 125f)
                cs.showText("Tap here -> Jump to Page 2 Demo")
                cs.endText()
            }

            doc.save(outputFile)
        }
    }

    private fun extractPageLinks(doc: PDDocument): List<PageLinkHotspot> {
        val pageMap = java.util.IdentityHashMap<PDPage, Int>()
        doc.pages.forEachIndexed { idx, page -> pageMap[page] = idx }
        val out = mutableListOf<PageLinkHotspot>()

        fun resolveDestPage(dest: PDDestination?): Int? {
            return when (dest) {
                is PDPageDestination -> {
                    dest.page?.let { pageMap[it] } ?: dest.retrievePageNumber().takeIf { it in 0 until doc.numberOfPages }
                }
                is PDNamedDestination -> {
                    val resolved = runCatching { doc.documentCatalog?.findNamedDestinationPage(dest) }.getOrNull()
                    resolved?.page?.let { pageMap[it] } ?: resolved?.retrievePageNumber()?.takeIf { it in 0 until doc.numberOfPages }
                }
                else -> null
            }
        }

        for (pageIdx in 0 until doc.numberOfPages) {
            val page = doc.getPage(pageIdx)
            val bounds = pageBoxBounds(page)
            val annots = runCatching { page.annotations }.getOrNull() ?: continue
            for (annot in annots) {
                if (annot !is PDAnnotationLink) continue
                val rect = annot.rectangle ?: continue
                val normRect = PdfCoordinateMapper.pdfRectToNormRect(
                    rect.lowerLeftX,
                    rect.lowerLeftY,
                    rect.upperRightX,
                    rect.upperRightY,
                    bounds
                )
                val action = annot.action
                when {
                    action is PDActionURI && !action.uri.isNullOrBlank() -> {
                        val cleaned = action.uri.trim()
                        if (cleaned.isNotEmpty()) {
                            out += PageLinkHotspot(pageIndex = pageIdx, rect = normRect, uri = cleaned)
                        }
                    }
                    action is PDActionGoTo -> {
                        val target = resolveDestPage(action.destination)
                        if (target != null) {
                            out += PageLinkHotspot(pageIndex = pageIdx, rect = normRect, targetPageIndex = target)
                        }
                    }
                    annot.destination != null -> {
                        val target = resolveDestPage(annot.destination)
                        if (target != null) {
                            out += PageLinkHotspot(pageIndex = pageIdx, rect = normRect, targetPageIndex = target)
                        }
                    }
                }
            }
        }
        return out
    }

    fun addAcroFormField(
        sourceFile: File,
        outputFile: File,
        pageIndex: Int,
        fieldName: String,
        isCheckBox: Boolean,
        isRequired: Boolean,
        tooltip: String,
        defaultValue: String
    ) {
        val cleanName = fieldName.trim().ifEmpty { "Field_${System.nanoTime() % 10000}" }
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            require(doc.numberOfPages > 0) { "The PDF document contains no pages." }
            val safeIdx = pageIndex.coerceIn(0, doc.numberOfPages - 1)
            val page = doc.getPage(safeIdx)
            val catalog = doc.documentCatalog
            val acroForm = catalog.acroForm ?: com.tom_roush.pdfbox.pdmodel.interactive.form.PDAcroForm(doc).also {
                catalog.acroForm = it
            }
            val res = acroForm.defaultResources ?: com.tom_roush.pdfbox.pdmodel.PDResources().also {
                acroForm.defaultResources = it
            }
            val helvName = com.tom_roush.pdfbox.cos.COSName.getPDFName("Helv")
            if (res.getFont(helvName) == null) {
                res.put(helvName, PDType1Font.HELVETICA)
            }
            require(acroForm.getField(cleanName) == null) { "A field named \"$cleanName\" already exists." }

            val box = page.cropBox ?: page.mediaBox ?: PDRectangle.A4
            val existingCount = acroForm.fieldTree.count()
            val col = (existingCount / 10).coerceAtMost(2)
            val yOffset = ((existingCount % 10) * 34f)
            val fieldW = if (isCheckBox) 18f else 200f
            val fieldH = if (isCheckBox) 18f else 24f
            val baseX = (box.lowerLeftX + 54f + col * 180f).coerceAtMost((box.upperRightX - fieldW - 18f).coerceAtLeast(box.lowerLeftX + 12f))
            val baseY = (box.upperRightY - (if (isCheckBox) 84f else 90f) - yOffset).coerceAtLeast(box.lowerLeftY + 24f)
            val rect = PDRectangle(baseX, baseY, fieldW, fieldH)

            val field: com.tom_roush.pdfbox.pdmodel.interactive.form.PDTerminalField = if (isCheckBox) {
                PDCheckBox(acroForm)
            } else {
                PDTextField(acroForm).apply {
                    defaultAppearance = "/Helv 11 Tf 0 g"
                    if (defaultValue.isNotBlank()) {
                        setDefaultValue(LigatureHealer.toWinAnsiSafe(defaultValue))
                        setValue(LigatureHealer.toWinAnsiSafe(defaultValue))
                    }
                }
            }
            field.partialName = cleanName
            if (tooltip.isNotBlank()) {
                field.alternateFieldName = tooltip.trim()
            }
            if (isRequired) {
                field.fieldFlags = field.fieldFlags or 2
            }
            val widget = if (field.widgets.isNotEmpty()) {
                field.widgets[0]
            } else {
                com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationWidget().also {
                    field.widgets = listOf(it)
                }
            }
            widget.rectangle = rect
            widget.page = page
            widget.isPrinted = true
            page.annotations.add(widget)
            acroForm.fields.add(field)
            acroForm.needAppearances = true
            doc.save(outputFile)
        }
    }

    fun updateFormFieldProperties(
        sourceFile: File,
        outputFile: File,
        updated: FormFieldItem
    ): Boolean {
        var found = false
        PDDocument.load(sourceFile, MemoryUsageSetting.setupTempFileOnly()).use { doc ->
            val acroForm = doc.documentCatalog?.acroForm ?: return false
            val field = acroForm.getField(updated.qualifiedName) ?: return false
            field.alternateFieldName = updated.tooltip.ifBlank { null }
            field.isReadOnly = updated.isReadOnly
            val nextFlags = if (updated.isRequired) (field.fieldFlags or 2) else (field.fieldFlags and 2.inv())
            field.fieldFlags = nextFlags
            if (field is PDTextField) {
                if (updated.maxLength > 0) {
                    field.maxLen = updated.maxLength
                } else {
                    field.cosObject.removeItem(com.tom_roush.pdfbox.cos.COSName.MAX_LEN)
                }
            }
            if (field is PDChoice && updated.options.isNotEmpty()) {
                field.options = updated.options
            }
            found = true
            doc.save(outputFile)
        }
        return found
    }

    private fun extractFormFields(doc: PDDocument): List<FormFieldItem> {
        val acroForm = doc.documentCatalog?.acroForm ?: return emptyList()
        val out = mutableListOf<FormFieldItem>()
        for (field in acroForm.fieldTree) {
            val name = field.fullyQualifiedName ?: continue
            val readOnly = field.isReadOnly
            val required = (field.fieldFlags and 2) != 0
            val tip = field.alternateFieldName.orEmpty()
            when (field) {
                is PDCheckBox -> {
                    val dv = field.cosObject.getNameAsString(com.tom_roush.pdfbox.cos.COSName.DV)
                    val defChecked = !dv.isNullOrBlank() && !dv.equals("Off", ignoreCase = true)
                    out += FormFieldItem(
                        qualifiedName = name,
                        fieldType = "CheckBox",
                        value = if (field.isChecked) "Yes" else "Off",
                        isCheckBox = true,
                        isChecked = field.isChecked,
                        isReadOnly = readOnly,
                        isRequired = required,
                        defaultValue = if (defChecked) "Yes" else "Off",
                        defaultChecked = defChecked,
                        tooltip = tip
                    )
                }
                is PDTextField -> out += FormFieldItem(
                    qualifiedName = name,
                    fieldType = "Text",
                    value = field.value.orEmpty(),
                    isReadOnly = readOnly,
                    isRequired = required,
                    defaultValue = field.defaultValue.orEmpty(),
                    tooltip = tip,
                    maxLength = field.maxLen.coerceAtLeast(0)
                )
                is PDChoice -> out += FormFieldItem(
                    qualifiedName = name,
                    fieldType = "Choice",
                    value = field.valueAsString.orEmpty(),
                    isReadOnly = readOnly,
                    isRequired = required,
                    defaultValue = field.cosObject.getString(com.tom_roush.pdfbox.cos.COSName.DV).orEmpty(),
                    options = field.options ?: emptyList(),
                    tooltip = tip
                )
                else -> out += FormFieldItem(
                    qualifiedName = name,
                    fieldType = field.fieldType ?: "Field",
                    value = field.valueAsString.orEmpty(),
                    isReadOnly = readOnly,
                    isRequired = required,
                    tooltip = tip
                )
            }
        }
        return out
    }

    private fun drawMaskRect(
        cs: PDPageContentStream,
        mask: MaskBoxItem,
        bounds: PdfBoxBounds,
        fillColorInt: Int
    ) {
        val r = PdfCoordinateMapper.normRectToPdfRect(mask.rect, bounds)
        val (rf, gf, bf) = argbToFloats(fillColorInt.toLong() and 0xFFFFFFFFL)
        cs.saveGraphicsState()
        cs.setNonStrokingColor(rf, gf, bf)
        cs.addRect(r.minX, r.minY, max(1f, r.width), max(1f, r.height))
        cs.fill()
        cs.restoreGraphicsState()
    }

    private fun drawTextMarkup(
        cs: PDPageContentStream,
        markup: TextMarkupItem,
        bounds: PdfBoxBounds
    ) {
        val (r, g, b) = argbToFloats(markup.colorArgb)
        val alpha = markup.opacity.coerceIn(0.1f, 1f)
        val gs = PDExtendedGraphicsState().apply {
            nonStrokingAlphaConstant = alpha
            strokingAlphaConstant = alpha
        }
        cs.saveGraphicsState()
        cs.setGraphicsStateParameters(gs)
        for (nr in markup.rects) {
            val pr = PdfCoordinateMapper.normRectToPdfRect(nr, bounds)
            when (markup.type) {
                TextMarkupType.HIGHLIGHT -> {
                    cs.setNonStrokingColor(r, g, b)
                    cs.addRect(pr.minX, pr.minY, max(1f, pr.width), max(1f, pr.height))
                    cs.fill()
                }
                TextMarkupType.UNDERLINE -> {
                    val start = PdfCoordinateMapper.normToPdfPoint(nr.left, nr.bottom, bounds)
                    val end = PdfCoordinateMapper.normToPdfPoint(nr.right, nr.bottom, bounds)
                    cs.setStrokingColor(r, g, b)
                    cs.setLineWidth(1.5f)
                    cs.moveTo(start.x, start.y)
                    cs.lineTo(end.x, end.y)
                    cs.stroke()
                }
                TextMarkupType.STRIKETHROUGH -> {
                    val midY = (nr.top + nr.bottom) * 0.5f
                    val start = PdfCoordinateMapper.normToPdfPoint(nr.left, midY, bounds)
                    val end = PdfCoordinateMapper.normToPdfPoint(nr.right, midY, bounds)
                    cs.setStrokingColor(r, g, b)
                    cs.setLineWidth(1.5f)
                    cs.moveTo(start.x, start.y)
                    cs.lineTo(end.x, end.y)
                    cs.stroke()
                }
            }
        }
        cs.restoreGraphicsState()
    }

    private fun drawInkStroke(
        cs: PDPageContentStream,
        stroke: InkStrokeItem,
        bounds: PdfBoxBounds
    ) {
        if (stroke.points.isEmpty()) return
        val (r, g, b) = argbToFloats(stroke.colorArgb)
        val alpha = stroke.opacity.coerceIn(0.05f, 1f)
        val gs = PDExtendedGraphicsState().apply {
            strokingAlphaConstant = alpha
            nonStrokingAlphaConstant = alpha
        }
        cs.saveGraphicsState()
        cs.setGraphicsStateParameters(gs)
        cs.setStrokingColor(r, g, b)
        cs.setLineCapStyle(1)
        cs.setLineJoinStyle(1)
        cs.setLineWidth(stroke.strokeWidthPt.coerceIn(0.5f, 48f))

        val pts = stroke.points.map { PdfCoordinateMapper.normToPdfPoint(it, bounds) }
        if (pts.size == 1) {
            val p = pts.first()
            cs.moveTo(p.x, p.y)
            cs.lineTo(p.x + 0.1f, p.y + 0.1f)
        } else if (pts.size == 2) {
            cs.moveTo(pts[0].x, pts[0].y)
            cs.lineTo(pts[1].x, pts[1].y)
        } else {
            var curX = pts[0].x
            var curY = pts[0].y
            cs.moveTo(curX, curY)
            for (i in 1 until pts.size) {
                val ctrlX = pts[i - 1].x
                val ctrlY = pts[i - 1].y
                val midX = (ctrlX + pts[i].x) * 0.5f
                val midY = (ctrlY + pts[i].y) * 0.5f
                val c1x = curX + (2f / 3f) * (ctrlX - curX)
                val c1y = curY + (2f / 3f) * (ctrlY - curY)
                val c2x = midX + (2f / 3f) * (ctrlX - midX)
                val c2y = midY + (2f / 3f) * (ctrlY - midY)
                cs.curveTo(c1x, c1y, c2x, c2y, midX, midY)
                curX = midX
                curY = midY
            }
            cs.lineTo(pts.last().x, pts.last().y)
        }
        cs.stroke()
        cs.restoreGraphicsState()
    }

    private fun drawShape(
        cs: PDPageContentStream,
        shape: ShapeAnnotationItem,
        bounds: PdfBoxBounds
    ) {
        val (r, g, b) = argbToFloats(shape.colorArgb)
        val alpha = shape.opacity.coerceIn(0.05f, 1f)
        val gs = PDExtendedGraphicsState().apply {
            strokingAlphaConstant = alpha
        }
        cs.saveGraphicsState()
        cs.setGraphicsStateParameters(gs)
        cs.setStrokingColor(r, g, b)
        cs.setLineCapStyle(1)
        cs.setLineJoinStyle(1)
        cs.setLineWidth(shape.strokeWidthPt.coerceIn(0.5f, 24f))

        when (shape.type) {
            ShapeType.RECTANGLE -> {
                val pr = PdfCoordinateMapper.normRectToPdfRect(shape.rect, bounds)
                cs.addRect(pr.minX, pr.minY, max(1f, pr.width), max(1f, pr.height))
                cs.stroke()
            }
            ShapeType.ELLIPSE -> {
                val pr = PdfCoordinateMapper.normRectToPdfRect(shape.rect, bounds)
                val cx = (pr.minX + pr.maxX) * 0.5f
                val cy = (pr.minY + pr.maxY) * 0.5f
                val rx = max(1f, pr.width * 0.5f)
                val ry = max(1f, pr.height * 0.5f)
                val k = 0.55228475f
                val ox = rx * k
                val oy = ry * k
                cs.moveTo(cx + rx, cy)
                cs.curveTo(cx + rx, cy + oy, cx + ox, cy + ry, cx, cy + ry)
                cs.curveTo(cx - ox, cy + ry, cx - rx, cy + oy, cx - rx, cy)
                cs.curveTo(cx - rx, cy - oy, cx - ox, cy - ry, cx, cy - ry)
                cs.curveTo(cx + ox, cy - ry, cx + rx, cy - oy, cx + rx, cy)
                cs.closePath()
                cs.stroke()
            }
            ShapeType.LINE -> {
                val p1 = PdfCoordinateMapper.normToPdfPoint(shape.rect.left, shape.rect.top, bounds)
                val p2 = PdfCoordinateMapper.normToPdfPoint(shape.rect.right, shape.rect.bottom, bounds)
                cs.moveTo(p1.x, p1.y)
                cs.lineTo(p2.x, p2.y)
                cs.stroke()
            }
            ShapeType.ARROW -> {
                val p1 = PdfCoordinateMapper.normToPdfPoint(shape.rect.left, shape.rect.top, bounds)
                val p2 = PdfCoordinateMapper.normToPdfPoint(shape.rect.right, shape.rect.bottom, bounds)
                cs.moveTo(p1.x, p1.y)
                cs.lineTo(p2.x, p2.y)
                cs.stroke()

                val dx = p2.x - p1.x
                val dy = p2.y - p1.y
                if (dx * dx + dy * dy >= 1f) {
                    val segLen = kotlin.math.hypot(dx.toDouble(), dy.toDouble())
                    val angle = atan2(dy.toDouble(), dx.toDouble())
                    val headLen = minOf(max(10.0, shape.strokeWidthPt * 3.8), segLen * 0.65)
                    val wingAngle = Math.toRadians(28.0)
                    val xA = (p2.x - headLen * cos(angle - wingAngle)).toFloat()
                    val yA = (p2.y - headLen * sin(angle - wingAngle)).toFloat()
                    val xB = (p2.x - headLen * cos(angle + wingAngle)).toFloat()
                    val yB = (p2.y - headLen * sin(angle + wingAngle)).toFloat()
                    cs.moveTo(xA, yA)
                    cs.lineTo(p2.x, p2.y)
                    cs.lineTo(xB, yB)
                    cs.stroke()
                }
            }
        }
        cs.restoreGraphicsState()
    }

    private fun drawFloatingText(
        cs: PDPageContentStream,
        item: FloatingTextItem,
        bounds: PdfBoxBounds
    ) {
        val nr = item.rect.normalized()
        val font = resolvePdfFont(item.fontFamily, item.isBold, item.isItalic)
        val fontSize = item.fontSizePt.coerceIn(6f, 96f)
        val boxWidthPt = max(24f, nr.width * bounds.visualWidthPt)
        val lines = wrapTextLines(item.text, font, fontSize, boxWidthPt)
        if (lines.isEmpty()) return

        val (r, g, b) = argbToFloats(item.colorArgb)
        val lineHeightPt = fontSize * 1.25f
        val ccwAngle = PdfCoordinateMapper.pdfCcwRotationDegrees(bounds.normalizedRotation, 0f)

        cs.saveGraphicsState()
        cs.setNonStrokingColor(r, g, b)

        for ((lineIdx, line) in lines.withIndex()) {
            val safeLine = LigatureHealer.toWinAnsiSafe(line).replace("\r", "").replace("\n", " ")
            if (safeLine.isEmpty()) continue
            val lineW = font.getStringWidth(safeLine) / 1000f * fontSize
            val offsetX = when (item.align) {
                TextBoxAlign.LEFT -> 0f
                TextBoxAlign.CENTER -> max(0f, (boxWidthPt - lineW) * 0.5f)
                TextBoxAlign.RIGHT -> max(0f, boxWidthPt - lineW)
            }
            val vy = nr.top * bounds.visualHeightPt + fontSize + lineIdx * lineHeightPt
            if (vy > bounds.visualHeightPt + fontSize * 0.2f) break
            val vx = nr.left * bounds.visualWidthPt + offsetX
            val pt = PdfCoordinateMapper.normToPdfPoint(
                (vx / bounds.visualWidthPt).coerceIn(0f, 1f),
                (vy / bounds.visualHeightPt).coerceIn(0f, 1f),
                bounds
            )
            cs.beginText()
            cs.setFont(font, fontSize)
            cs.setTextMatrix(Matrix.getRotateInstance(Math.toRadians(ccwAngle), pt.x, pt.y))
            cs.showText(safeLine)
            cs.endText()
        }
        cs.restoreGraphicsState()
    }

    private fun drawStampOrSignature(
        doc: PDDocument,
        cs: PDPageContentStream,
        item: StampOverlayItem,
        bounds: PdfBoxBounds
    ) {
        val nr = item.rect.normalized()
        val cxNorm = (nr.left + nr.right) * 0.5f
        val cyNorm = (nr.top + nr.bottom) * 0.5f
        val centerPdf = PdfCoordinateMapper.normToPdfPoint(cxNorm, cyNorm, bounds)
        val visW = max(16f, nr.width * bounds.visualWidthPt)
        val visH = max(12f, nr.height * bounds.visualHeightPt)
        val ccwAngle = PdfCoordinateMapper.pdfCcwRotationDegrees(bounds.normalizedRotation, item.rotationDeg)
        val opacity = item.opacity.coerceIn(0.05f, 1f)

        val gs = PDExtendedGraphicsState().apply {
            nonStrokingAlphaConstant = opacity
            strokingAlphaConstant = opacity
        }

        cs.saveGraphicsState()
        cs.setGraphicsStateParameters(gs)
        cs.transform(Matrix.getRotateInstance(Math.toRadians(ccwAngle), centerPdf.x, centerPdf.y))

        if ((item.kind == StampKind.SIGNATURE_IMAGE || item.kind == StampKind.IMAGE) && !item.imagePath.isNullOrBlank()) {
            val bmp = SignatureProcessor.loadBitmap(item.imagePath)
            if (bmp != null) {
                try {
                    val pdImage = LosslessFactory.createFromImage(doc, bmp)
                    cs.drawImage(pdImage, -visW / 2f, -visH / 2f, visW, visH)
                } finally {
                    bmp.recycle()
                }
            }
        } else {
            val label = LigatureHealer.toWinAnsiSafe(item.text.trim().ifEmpty { "APPROVED" }.uppercase())
                .replace(Regex("""[\r\n\t]+"""), " ")
                .trim()
                .ifEmpty { "APPROVED" }
            val font = PDType1Font.HELVETICA_BOLD
            var fontSize = min(item.fontSizePt.coerceIn(8f, 72f), visH * 0.55f)
            var tw = font.getStringWidth(label) / 1000f * fontSize
            val maxTw = visW * 0.88f
            if (tw > maxTw && tw > 0f) {
                fontSize = (fontSize * (maxTw / tw)).coerceAtLeast(6f)
                tw = font.getStringWidth(label) / 1000f * fontSize
            }
            val (r, g, b) = argbToFloats(item.colorArgb)
            cs.setStrokingColor(r, g, b)
            cs.setNonStrokingColor(r, g, b)
            cs.setLineWidth(2.2f)
            cs.addRect(-visW / 2f, -visH / 2f, visW, visH)
            cs.stroke()
            cs.beginText()
            cs.setFont(font, fontSize)
            cs.newLineAtOffset(-tw / 2f, -fontSize * 0.34f)
            cs.showText(label)
            cs.endText()
        }

        cs.restoreGraphicsState()
    }

    private fun addStickyNoteAnnotation(
        doc: PDDocument,
        page: PDPage,
        note: StickyNoteItem,
        bounds: PdfBoxBounds
    ) {
        val pt = PdfCoordinateMapper.normToPdfPoint(note.x, note.y, bounds)
        val (r, g, b) = argbToFloats(note.colorArgb)
        val annot = PDAnnotationText().apply {
            contents = if (note.replies.isEmpty()) {
                note.text
            } else {
                buildString {
                    if (note.text.isNotBlank()) appendLine(note.text.trimEnd())
                    appendLine()
                    appendLine("[Replies]")
                    for (reply in note.replies) {
                        val who = reply.author.trim().ifEmpty { "Reply" }
                        appendLine("- $who: ${reply.text.trim()}")
                    }
                }.trimEnd()
            }
            titlePopup = note.author
            name = PDAnnotationText.NAME_COMMENT
            color = PDColor(floatArrayOf(r, g, b), PDDeviceRGB.INSTANCE)
            rectangle = PDRectangle(pt.x - 10f, pt.y - 10f, 20f, 20f)
            if (note.reviewStatus != com.personal.pdfsuite.model.ReviewStatus.NONE) {
                cosObject.setString(com.tom_roush.pdfbox.cos.COSName.getPDFName("State"), note.reviewStatus.label)
                cosObject.setString(com.tom_roush.pdfbox.cos.COSName.getPDFName("StateModel"), "Review")
            }
            val apStream = com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAppearanceStream(doc).apply {
                bBox = PDRectangle(0f, 0f, 20f, 20f)
                resources = com.tom_roush.pdfbox.pdmodel.PDResources()
            }
            PDPageContentStream(doc, apStream).use { cs ->
                // Draw explicit normal appearance stream (/AP) note icon bubble
                cs.setNonStrokingColor(r, g, b)
                cs.setStrokingColor(r * 0.55f, g * 0.55f, b * 0.55f)
                cs.setLineWidth(1.0f)
                cs.moveTo(3f, 5f)
                cs.lineTo(17f, 5f)
                cs.lineTo(17f, 17f)
                cs.lineTo(3f, 17f)
                cs.closePath()
                cs.fillAndStroke()
                // Tail triangle
                cs.setNonStrokingColor(r, g, b)
                cs.moveTo(5f, 5f)
                cs.lineTo(9f, 5f)
                cs.lineTo(5f, 1.5f)
                cs.closePath()
                cs.fill()
                // Subtle text lines
                cs.setStrokingColor(r * 0.45f, g * 0.45f, b * 0.45f)
                cs.setLineWidth(0.9f)
                cs.moveTo(6f, 13f)
                cs.lineTo(14f, 13f)
                cs.moveTo(6f, 9.5f)
                cs.lineTo(12f, 9.5f)
                cs.stroke()
            }
            val apDict = com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAppearanceDictionary().apply {
                setNormalAppearance(apStream)
            }
            appearance = apDict
        }
        page.annotations.add(annot)
    }

    private fun wrapTextLines(
        text: String,
        font: PDFont,
        fontSizePt: Float,
        maxWidthPt: Float
    ): List<String> {
        val out = mutableListOf<String>()
        for (rawPara in text.replace("\r\n", "\n").replace('\r', '\n').split('\n')) {
            val words = rawPara.split(Regex("""\s+""")).filter { it.isNotEmpty() }
            if (words.isEmpty()) {
                out += ""
                continue
            }
            var current = StringBuilder()
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                val safe = LigatureHealer.toWinAnsiSafe(candidate)
                val w = font.getStringWidth(safe) / 1000f * fontSizePt
                if (w > maxWidthPt) {
                    if (current.isNotEmpty()) {
                        out += current.toString()
                        current = StringBuilder()
                    }
                    val safeWord = LigatureHealer.toWinAnsiSafe(word)
                    if (font.getStringWidth(safeWord) / 1000f * fontSizePt > maxWidthPt) {
                        for (ch in safeWord) {
                            val charCand = "$current$ch"
                            val charW = font.getStringWidth(charCand) / 1000f * fontSizePt
                            if (charW > maxWidthPt && current.isNotEmpty()) {
                                out += current.toString()
                                current = StringBuilder().append(ch)
                            } else {
                                current.append(ch)
                            }
                        }
                    } else {
                        current = StringBuilder(word)
                    }
                } else {
                    current = StringBuilder(candidate)
                }
            }
            if (current.isNotEmpty()) out += current.toString()
        }
        return out
    }

    private fun resolvePdfFont(family: String, isBold: Boolean, isItalic: Boolean): PDFont {
        val f = family.lowercase()
        return when {
            "times" in f || "georgia" in f || "serif" in f || "cambria" in f -> when {
                isBold && isItalic -> PDType1Font.TIMES_BOLD_ITALIC
                isBold -> PDType1Font.TIMES_BOLD
                isItalic -> PDType1Font.TIMES_ITALIC
                else -> PDType1Font.TIMES_ROMAN
            }
            "courier" in f || "mono" in f || "consolas" in f || "code" in f -> when {
                isBold && isItalic -> PDType1Font.COURIER_BOLD_OBLIQUE
                isBold -> PDType1Font.COURIER_BOLD
                isItalic -> PDType1Font.COURIER_OBLIQUE
                else -> PDType1Font.COURIER
            }
            else -> when {
                isBold && isItalic -> PDType1Font.HELVETICA_BOLD_OBLIQUE
                isBold -> PDType1Font.HELVETICA_BOLD
                isItalic -> PDType1Font.HELVETICA_OBLIQUE
                else -> PDType1Font.HELVETICA
            }
        }
    }

    private fun pageBoxBounds(page: PDPage): PdfBoxBounds {
        val box = page.cropBox ?: page.mediaBox ?: PDRectangle.A4
        return PdfBoxBounds(
            lowerLeftX = box.lowerLeftX,
            lowerLeftY = box.lowerLeftY,
            width = box.width.coerceAtLeast(1f),
            height = box.height.coerceAtLeast(1f),
            rotationDeg = page.rotation
        )
    }

    private fun argbToFloats(argb: Long): Triple<Float, Float, Float> {
        val r = ((argb shr 16) and 0xFFL).toFloat() / 255f
        val g = ((argb shr 8) and 0xFFL).toFloat() / 255f
        val b = (argb and 0xFFL).toFloat() / 255f
        return Triple(r, g, b)
    }
}
