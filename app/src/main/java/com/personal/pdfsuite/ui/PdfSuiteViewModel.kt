package com.personal.pdfsuite.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.pdfsuite.model.AccentPreset
import com.personal.pdfsuite.model.BatesConfig
import com.personal.pdfsuite.model.BottomNavTab
import com.personal.pdfsuite.model.CompareDiffReport
import com.personal.pdfsuite.model.ComparePageDiff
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
import com.personal.pdfsuite.model.NormPoint
import com.personal.pdfsuite.model.NormRect
import com.personal.pdfsuite.model.OcgLayerItem
import com.personal.pdfsuite.model.OutlineNode
import com.personal.pdfsuite.model.PageBoxesInfo
import com.personal.pdfsuite.model.PageDiffStatus
import com.personal.pdfsuite.model.PageFitMode
import com.personal.pdfsuite.model.PageInfo
import com.personal.pdfsuite.model.PageLinkHotspot
import com.personal.pdfsuite.model.PageOperation
import com.personal.pdfsuite.model.PageSizePreset
import com.personal.pdfsuite.model.PdfAttachmentItem
import com.personal.pdfsuite.model.RecentDocumentEntry
import com.personal.pdfsuite.model.SanitizeOptions
import com.personal.pdfsuite.model.SavedSignatureEntry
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
import com.personal.pdfsuite.model.ThemeMode
import com.personal.pdfsuite.model.ToolMode
import com.personal.pdfsuite.model.ToolOptions
import com.personal.pdfsuite.model.WatermarkConfig
import com.personal.pdfsuite.model.computeShapeMeasurements
import com.personal.pdfsuite.model.newItemId
import com.personal.pdfsuite.pdf.ExtractedPageText
import com.personal.pdfsuite.pdf.InspectResult
import com.personal.pdfsuite.pdf.PdfBoxBootstrap
import com.personal.pdfsuite.pdf.PdfCoordinateMapper
import com.personal.pdfsuite.pdf.PdfDigitalSigner
import com.personal.pdfsuite.pdf.PdfDocumentProcessor
import com.personal.pdfsuite.pdf.PdfFileNames
import com.personal.pdfsuite.pdf.PdfOutlineHelper
import com.personal.pdfsuite.pdf.PdfPrintAdapter
import com.personal.pdfsuite.pdf.PdfRenderManager
import com.personal.pdfsuite.pdf.PdfTextExtractor
import com.personal.pdfsuite.pdf.PdfTextSearch
import com.personal.pdfsuite.pdf.SignatureProcessor
import com.personal.pdfsuite.pdf.SplitOutputFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.math.abs

class PdfSuiteViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext: Context = application.applicationContext
    private val prefs = appContext.getSharedPreferences("pdf_suite_prefs", Context.MODE_PRIVATE)
    private val renderManager = PdfRenderManager()
    private val workDir = File(appContext.cacheDir, "pdf_work").apply { mkdirs() }
    private val thumbsDir = File(appContext.filesDir, "recent_thumbs").apply { mkdirs() }

    // Theme & Preferences
    var themeMode by mutableStateOf(
        ThemeMode.entries.firstOrNull { it.name == prefs.getString("theme_mode", ThemeMode.LIGHT.name) }
            ?: ThemeMode.LIGHT
    )
        private set

    var accentPreset by mutableStateOf(
        AccentPreset.fromKey(prefs.getString("accent_key", AccentPreset.CRIMSON.key))
    )
        private set

    var nightPaperMode by mutableStateOf(prefs.getBoolean("night_paper_mode", false))
        private set

    var keepScreenOn by mutableStateOf(prefs.getBoolean("keep_screen_on", false))
        private set

    var pageFitMode by mutableStateOf(
        PageFitMode.fromKey(prefs.getString("page_fit_mode", PageFitMode.FIT_WIDTH.key))
    )
        private set

    var twoUpMode by mutableStateOf(prefs.getBoolean("two_up_mode", false))
        private set

    var twoUpCoverPage by mutableStateOf(prefs.getBoolean("two_up_cover_page", true))
        private set

    var saveIncrementalMode by mutableStateOf(prefs.getBoolean("save_incremental_mode", false))
        private set

    var recentDocuments by mutableStateOf(loadRecentDocuments())
        private set

    var savedSignatures by mutableStateOf(SignatureProcessor.listSavedSignatures(appContext))
        private set

    // Active Document State
    var hasDocument by mutableStateOf(false)
        private set
    var displayName by mutableStateOf("No Document Open")
        private set
    var sourceUri by mutableStateOf<Uri?>(null)
        private set
    var workingFile by mutableStateOf<File?>(null)
        private set
    var pages by mutableStateOf<List<PageInfo>>(emptyList())
        private set
    var metadata by mutableStateOf(DocumentMetadata())
        private set
    var securityInfo by mutableStateOf(DocumentSecurityInfo())
        private set
    var outline by mutableStateOf<List<OutlineNode>>(emptyList())
        private set
    var customBookmarks by mutableStateOf<List<OutlineNode>>(emptyList())
        private set
    var pageTexts by mutableStateOf<List<ExtractedPageText>>(emptyList())
        private set
    var formFields by mutableStateOf<List<FormFieldItem>>(emptyList())
        private set
    var pageLinks by mutableStateOf<List<PageLinkHotspot>>(emptyList())
        private set
    var wasEncrypted by mutableStateOf(false)
        private set
    var hasBaseModifications by mutableStateOf(false)
        private set

    // Viewer Navigation & Zoom
    var currentPageIndex by mutableIntStateOf(0)
    var zoomScale by mutableFloatStateOf(1f)
    var renderRevision by mutableIntStateOf(0)
        private set
    var scrollToPageEvent by mutableStateOf<Pair<Int, Long>?>(null)
        private set

    // Annotations + Undo/Redo
    var annotations by mutableStateOf(DocumentAnnotationState())
        private set
    private val undoStack = mutableListOf<DocumentAnnotationState>()
    private val redoStack = mutableListOf<DocumentAnnotationState>()
    var canUndo by mutableStateOf(false)
        private set
    var canRedo by mutableStateOf(false)
        private set

    val isDirty: Boolean
        get() = hasBaseModifications || !annotations.isEmpty || customBookmarks.isNotEmpty()

    // Tool & Selection State
    var activeTab by mutableStateOf(BottomNavTab.READ)
    var toolOptions by mutableStateOf(ToolOptions())
        private set
    var selectedOverlayId by mutableStateOf<String?>(null)

    // Search State
    var isSearchOpen by mutableStateOf(false)
    var searchQuery by mutableStateOf("")
    var searchCaseSensitive by mutableStateOf(false)
    var searchWholeWord by mutableStateOf(false)
    var searchMatches by mutableStateOf<List<SearchMatch>>(emptyList())
        private set
    var activeMatchIndex by mutableIntStateOf(-1)
        private set
    var searchHistory by mutableStateOf(loadSearchHistory())
        private set
    var customStampLabels by mutableStateOf(loadCustomStampLabels())
        private set

    // Async / Dialog / Feedback State
    var isBusy by mutableStateOf(false)
        private set
    var busyMessage by mutableStateOf("Processing PDF...")
        private set
    var snackbarMessage by mutableStateOf<String?>(null)
        private set
    var snackbarActionLabel by mutableStateOf<String?>(null)
        private set
    private var snackbarAction: (() -> Unit)? = null

    var pendingPasswordFile by mutableStateOf<File?>(null)
        private set
    var pendingPasswordUri by mutableStateOf<Uri?>(null)
        private set
    var pendingPasswordName by mutableStateOf("")
        private set
    var passwordErrorMessage by mutableStateOf<String?>(null)
        private set

    // Pending Text/Note editors triggered from canvas
    var editingNote by mutableStateOf<StickyNoteItem?>(null)
    var editingTextBox by mutableStateOf<FloatingTextItem?>(null)
    var pendingNewTextBoxPosition by mutableStateOf<Pair<Int, NormPoint>?>(null)

    // Pending split/extracted PDFs awaiting user save or share
    var pendingSplitOutputs by mutableStateOf<List<SplitOutputFile>>(emptyList())
    var extractedTextPreview by mutableStateOf<String?>(null)
    var pageBoxesPreview by mutableStateOf<PageBoxesInfo?>(null)
    var digitalSignaturesPreview by mutableStateOf<List<DigitalSignatureInfo>?>(null)
    var compareReport by mutableStateOf<CompareDiffReport?>(null)
    var ocgLayersPreview by mutableStateOf<List<OcgLayerItem>?>(null)
    var attachmentsPreview by mutableStateOf<List<PdfAttachmentItem>?>(null)

    // Pending document action needing user SAF CreateDocument destination
    var pendingSaveFileForCreateDoc by mutableStateOf<File?>(null)
    var pendingCreateDocMime by mutableStateOf("application/pdf")
    var pendingCreateDocTitle by mutableStateOf("document.pdf")
    private var pendingSaveUpdatesCurrentDoc = false

    fun consumeSnackbar() {
        snackbarMessage = null
        snackbarActionLabel = null
        snackbarAction = null
    }

    fun performSnackbarAction() {
        val action = snackbarAction
        consumeSnackbar()
        action?.invoke()
    }

    fun showMessage(msg: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
        snackbarMessage = msg
        snackbarActionLabel = actionLabel
        snackbarAction = onAction
    }

    fun setTheme(mode: ThemeMode) {
        themeMode = mode
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun setAccent(preset: AccentPreset) {
        accentPreset = preset
        prefs.edit().putString("accent_key", preset.key).apply()
    }

    fun toggleNightPaperMode() {
        nightPaperMode = !nightPaperMode
        prefs.edit().putBoolean("night_paper_mode", nightPaperMode).apply()
    }

    fun toggleKeepScreenOn() {
        keepScreenOn = !keepScreenOn
        prefs.edit().putBoolean("keep_screen_on", keepScreenOn).apply()
    }

    fun updatePageFitMode(mode: PageFitMode) {
        pageFitMode = mode
        prefs.edit().putString("page_fit_mode", mode.key).apply()
        adjustZoom(mode.zoomScale)
        showMessage("View mode: ${mode.label}")
    }

    fun toggleTwoUpMode() {
        twoUpMode = !twoUpMode
        prefs.edit().putBoolean("two_up_mode", twoUpMode).apply()
        showMessage(if (twoUpMode) "Two-Up spread view enabled" else "Single-page scroll enabled")
    }

    fun toggleTwoUpCoverPage() {
        twoUpCoverPage = !twoUpCoverPage
        prefs.edit().putBoolean("two_up_cover_page", twoUpCoverPage).apply()
    }

    fun toggleSaveIncrementalMode() {
        saveIncrementalMode = !saveIncrementalMode
        prefs.edit().putBoolean("save_incremental_mode", saveIncrementalMode).apply()
    }

    fun resetReadingPreferences() {
        themeMode = ThemeMode.LIGHT
        accentPreset = AccentPreset.CRIMSON
        nightPaperMode = false
        keepScreenOn = false
        pageFitMode = PageFitMode.FIT_WIDTH
        twoUpMode = false
        twoUpCoverPage = true
        saveIncrementalMode = false
        zoomScale = 1f
        prefs.edit()
            .remove("theme_mode")
            .remove("accent_key")
            .remove("night_paper_mode")
            .remove("keep_screen_on")
            .remove("page_fit_mode")
            .remove("two_up_mode")
            .remove("two_up_cover_page")
            .remove("save_incremental_mode")
            .apply()
        showMessage("Reading preferences reset to defaults")
    }

    fun selectTool(mode: ToolMode) {
        if (mode != ToolMode.READ) {
            selectedOverlayId = null
        }
        toolOptions = toolOptions.copy(activeTool = mode)
    }

    fun updateToolColor(colorArgb: Long) {
        toolOptions = if (toolOptions.activeTool == ToolMode.HIGHLIGHTER ||
            toolOptions.activeTool == ToolMode.HIGHLIGHT_TEXT
        ) {
            toolOptions.copy(highlighterColorArgb = colorArgb)
        } else {
            toolOptions.copy(colorArgb = colorArgb)
        }
    }

    fun updateStrokeWidth(widthPt: Float) {
        if (!widthPt.isFinite()) return
        toolOptions = if (toolOptions.activeTool == ToolMode.HIGHLIGHTER) {
            toolOptions.copy(highlighterWidthPt = widthPt.coerceIn(8f, 36f))
        } else {
            toolOptions.copy(strokeWidthPt = widthPt.coerceIn(1f, 20f))
        }
    }

    fun updateOpacity(opacity: Float) {
        if (!opacity.isFinite()) return
        val safeOpacity = opacity.coerceIn(0.1f, 1f)
        toolOptions = if (toolOptions.activeTool == ToolMode.HIGHLIGHTER ||
            toolOptions.activeTool == ToolMode.HIGHLIGHT_TEXT
        ) {
            toolOptions.copy(highlighterOpacity = safeOpacity)
        } else {
            toolOptions.copy(opacity = safeOpacity)
        }
    }

    fun updateFontSettings(fontFamily: String = toolOptions.fontFamily, fontSizePt: Float = toolOptions.fontSizePt) {
        val safeSize = if (fontSizePt.isFinite()) fontSizePt.coerceIn(8f, 72f) else toolOptions.fontSizePt
        toolOptions = toolOptions.copy(fontFamily = fontFamily, fontSizePt = safeSize)
    }

    fun selectStamp(label: String, colorArgb: Long) {
        selectedOverlayId = null
        toolOptions = toolOptions.copy(
            activeTool = ToolMode.STAMP,
            activeStampText = label,
            activeStampColorArgb = colorArgb
        )
    }

    fun selectSignatureForPlacement(entry: SavedSignatureEntry) {
        selectedOverlayId = null
        toolOptions = toolOptions.copy(
            activeTool = ToolMode.SIGNATURE,
            activeSignaturePath = entry.filePath
        )
        showMessage("Tap anywhere on a page to place signature")
    }

    fun jumpToPage(pageIdx: Int) {
        if (pages.isEmpty()) return
        val clamped = pageIdx.coerceIn(0, pages.lastIndex)
        currentPageIndex = clamped
        scrollToPageEvent = clamped to System.nanoTime()
        saveLastPageForUri(sourceUri?.toString(), clamped)
    }

    fun jumpToAdjacentAnnotatedPage(forward: Boolean) {
        val marked = annotations.annotatedPageIndices()
        if (marked.isEmpty()) {
            showMessage("No pending annotations to jump to.")
            return
        }
        val target = if (forward) {
            marked.firstOrNull { it > currentPageIndex } ?: marked.first()
        } else {
            marked.lastOrNull { it < currentPageIndex } ?: marked.last()
        }
        jumpToPage(target)
    }

    fun updateVisiblePage(pageIdx: Int) {
        if (!hasDocument || pages.isEmpty() || scrollToPageEvent != null) return
        val clamped = pageIdx.coerceIn(0, pages.lastIndex)
        if (clamped != currentPageIndex) {
            currentPageIndex = clamped
            saveLastPageForUri(sourceUri?.toString(), clamped)
        }
    }

    fun clearScrollEvent() {
        scrollToPageEvent = null
    }

    fun adjustZoom(newZoom: Float) {
        if (!newZoom.isFinite()) return
        zoomScale = newZoom.coerceIn(0.6f, 3.5f)
    }

    fun openLinkHotspot(activityContext: Context, link: PageLinkHotspot) {
        val targetPage = link.targetPageIndex
        if (targetPage != null && targetPage in pages.indices) {
            jumpToPage(targetPage)
            showMessage("Jumped to page ${targetPage + 1}")
            return
        }
        val rawUri = link.uri?.trim()
        if (!rawUri.isNullOrEmpty()) {
            val lower = rawUri.lowercase()
            if (lower.startsWith("http://") || lower.startsWith("https://") ||
                lower.startsWith("mailto:") || lower.startsWith("tel:")
            ) {
                runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rawUri))
                    activityContext.startActivity(intent)
                }.onFailure {
                    showMessage("Cannot open link: $rawUri")
                }
            } else {
                showMessage("Unsupported link scheme: $rawUri")
            }
        }
    }

    // --- Document Opening / Creation ---

    fun openPdfUri(uri: Uri) {
        try {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        } catch (_: Exception) {
            try {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
        }

        viewModelScope.launch {
            runBusy("Opening PDF...") {
                val resolvedName = resolveDisplayName(uri) ?: "Document.pdf"
                val srcCopy = File(workDir, "src_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        appContext.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(srcCopy).use { out -> input.copyTo(out) }
                        } ?: throw IllegalStateException("Unable to read selected PDF.")
                    }
                    loadLocalPdf(srcCopy, resolvedName, uri, password = null)
                } catch (t: Throwable) {
                    if (pendingPasswordFile?.absolutePath != srcCopy.absolutePath) {
                        srcCopy.delete()
                    }
                    throw t
                }
            }
        }
    }

    fun reloadFromSource() {
        val uri = sourceUri
        if (uri == null) {
            showMessage("No source file URI to reload.")
            return
        }
        val prevPage = currentPageIndex
        saveLastPageForUri(uri.toString(), prevPage)
        openPdfUri(uri)
    }

    fun submitUnlockPassword(password: String) {
        val file = pendingPasswordFile ?: return
        val name = pendingPasswordName
        val uri = pendingPasswordUri
        viewModelScope.launch {
            runBusy("Unlocking PDF...") {
                loadLocalPdf(file, name, uri, password = password)
            }
        }
    }

    fun dismissPasswordPrompt() {
        pendingPasswordFile?.delete()
        pendingPasswordFile = null
        pendingPasswordUri = null
        pendingPasswordName = ""
        passwordErrorMessage = null
    }

    fun createBlankDocument() {
        viewModelScope.launch {
            runBusy("Creating Blank A4 PDF...") {
                val blank = File(workDir, "blank_${System.nanoTime()}.pdf")
                withContext(Dispatchers.IO) { PdfDocumentProcessor.createBlankA4Pdf(blank) }
                loadLocalPdf(blank, "Untitled.pdf", null, password = null, markModified = true)
            }
        }
    }

    fun loadSampleDocument() {
        viewModelScope.launch {
            runBusy("Generating Sample PDF...") {
                val sample = File(workDir, "sample_${System.nanoTime()}.pdf")
                withContext(Dispatchers.IO) { PdfDocumentProcessor.createSamplePdf(sample) }
                loadLocalPdf(sample, "Sample_Document.pdf", null, password = null, markModified = false)
            }
        }
    }

    fun closeDocument() {
        saveLastPageForUri(sourceUri?.toString(), currentPageIndex)
        viewModelScope.launch {
            renderManager.close()
            workingFile?.delete()
            workingFile = null
            hasDocument = false
            sourceUri = null
            displayName = "No Document Open"
            pages = emptyList()
            metadata = DocumentMetadata()
            securityInfo = DocumentSecurityInfo()
            outline = emptyList()
            customBookmarks = emptyList()
            pageTexts = emptyList()
            formFields = emptyList()
            pageLinks = emptyList()
            annotations = DocumentAnnotationState()
            undoStack.clear()
            redoStack.clear()
            syncUndoFlags()
            selectedOverlayId = null
            hasBaseModifications = false
            wasEncrypted = false
            searchQuery = ""
            searchMatches = emptyList()
            activeMatchIndex = -1
            isSearchOpen = false
            zoomScale = 1f
            currentPageIndex = 0
            scrollToPageEvent = null
            editingNote = null
            editingTextBox = null
            pendingNewTextBoxPosition = null
            extractedTextPreview = null
            pageBoxesPreview = null
            digitalSignaturesPreview = null
            compareReport = null
            ocgLayersPreview = null
            attachmentsPreview = null
            pendingSplitOutputs.forEach { it.file.delete() }
            pendingSplitOutputs = emptyList()
            clearPendingCreateDoc()
            dismissPasswordPrompt()
        }
    }

    private suspend fun loadLocalPdf(
        sourceCopy: File,
        docName: String,
        originUri: Uri?,
        password: String?,
        markModified: Boolean = false
    ) {
        val workingTarget = File(workDir, "work_${System.nanoTime()}.pdf")
        val inspect = withContext(Dispatchers.IO) {
            PdfDocumentProcessor.inspectAndPrepareWorkingFile(sourceCopy, workingTarget, password)
        }
        when (inspect) {
            InspectResult.PasswordRequired -> {
                if (pendingPasswordFile != null && pendingPasswordFile?.absolutePath != sourceCopy.absolutePath) {
                    pendingPasswordFile?.delete()
                }
                pendingPasswordFile = sourceCopy
                pendingPasswordUri = originUri
                pendingPasswordName = docName
                passwordErrorMessage = null
            }
            InspectResult.InvalidPassword -> {
                passwordErrorMessage = "Incorrect password. Please try again."
            }
            is InspectResult.Success -> {
                if (sourceCopy.absolutePath != inspect.unlockedWorkingFile.absolutePath) {
                    sourceCopy.delete()
                }
                pendingPasswordFile = null
                pendingPasswordUri = null
                pendingPasswordName = ""
                passwordErrorMessage = null

                val oldWorkingFile = workingFile
                val renderedPages = try {
                    renderManager.openDocument(inspect.unlockedWorkingFile)
                } catch (t: Throwable) {
                    inspect.unlockedWorkingFile.delete()
                    throw t
                }
                if (oldWorkingFile != null && oldWorkingFile.absolutePath != inspect.unlockedWorkingFile.absolutePath) {
                    oldWorkingFile.delete()
                }
                val mergedPages = if (inspect.pages.size == renderedPages.size) {
                    inspect.pages
                } else {
                    renderedPages
                }

                workingFile = inspect.unlockedWorkingFile
                sourceUri = originUri
                displayName = docName
                pages = mergedPages
                metadata = inspect.metadata
                securityInfo = inspect.securityInfo
                outline = inspect.outline
                customBookmarks = emptyList()
                pageTexts = inspect.pageTexts
                formFields = inspect.formFields
                pageLinks = inspect.links
                wasEncrypted = inspect.wasEncrypted
                hasBaseModifications = markModified
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                currentPageIndex = 0
                zoomScale = pageFitMode.zoomScale
                searchMatches = emptyList()
                activeMatchIndex = -1
                isSearchOpen = false
                editingNote = null
                editingTextBox = null
                pendingNewTextBoxPosition = null
                extractedTextPreview = null
                pageBoxesPreview = null
                digitalSignaturesPreview = null
                compareReport = null
                ocgLayersPreview = null
                attachmentsPreview = null
                hasDocument = true
                renderRevision++

                if (originUri != null) {
                    recordRecentDocument(originUri.toString(), docName, inspect.metadata.fileSizeBytes)
                    cacheRecentCoverThumbnail(originUri.toString(), inspect.unlockedWorkingFile)
                    val savedPage = getSavedLastPage(originUri.toString())
                    if (savedPage in 1..mergedPages.lastIndex) {
                        jumpToPage(savedPage)
                        showMessage("Resumed at page ${savedPage + 1}", actionLabel = "Start from 1") {
                            jumpToPage(0)
                        }
                    }
                }
            }
        }
    }

    private suspend fun reloadWorkingFile(newWorkingFile: File, markModified: Boolean = true) {
        val inspect = withContext(Dispatchers.IO) {
            PdfDocumentProcessor.inspectAndPrepareWorkingFile(newWorkingFile, newWorkingFile, null)
        }
        if (inspect !is InspectResult.Success) {
            if (workingFile?.absolutePath != newWorkingFile.absolutePath) {
                newWorkingFile.delete()
            }
            throw IllegalStateException("Unable to reload updated PDF.")
        }
        val oldFile = workingFile
        val renderedPages = try {
            renderManager.openDocument(newWorkingFile)
        } catch (t: Throwable) {
            if (oldFile?.absolutePath != newWorkingFile.absolutePath) {
                newWorkingFile.delete()
            }
            throw t
        }
        if (oldFile != null && oldFile.absolutePath != newWorkingFile.absolutePath) {
            oldFile.delete()
        }
        workingFile = newWorkingFile
        pages = if (inspect.pages.size == renderedPages.size) inspect.pages else renderedPages
        metadata = inspect.metadata
        securityInfo = inspect.securityInfo
        outline = inspect.outline
        pageTexts = inspect.pageTexts
        formFields = inspect.formFields
        pageLinks = inspect.links
        hasBaseModifications = markModified
        currentPageIndex = currentPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
        renderRevision++
        if (isSearchOpen && searchQuery.isNotBlank()) {
            runSearch(searchQuery)
        }
    }

    // --- Page Rendering ---

    suspend fun renderPageBitmap(pageIndex: Int, targetWidthPx: Int): Bitmap? =
        renderManager.renderPage(pageIndex, targetWidthPx, isThumbnail = false)

    suspend fun renderThumbnailBitmap(pageIndex: Int): Bitmap? =
        renderManager.renderPage(pageIndex, 220, isThumbnail = true)

    // --- Search ---

    fun runSearch(query: String = searchQuery) {
        searchQuery = query
        if (query.isBlank()) {
            searchMatches = emptyList()
            activeMatchIndex = -1
            return
        }
        val matches = PdfTextSearch.searchPages(
            pages = pageTexts,
            query = query,
            caseSensitive = searchCaseSensitive,
            wholeWord = searchWholeWord
        )
        searchMatches = matches
        activeMatchIndex = if (matches.isNotEmpty()) 0 else -1
        if (matches.isNotEmpty()) {
            jumpToPage(matches.first().pageIndex)
        }
    }

    fun stepSearchMatch(delta: Int) {
        if (searchMatches.isEmpty()) return
        recordSearchHistory(searchQuery)
        val next = ((activeMatchIndex + delta) % searchMatches.size + searchMatches.size) % searchMatches.size
        activeMatchIndex = next
        jumpToPage(searchMatches[next].pageIndex)
    }

    fun jumpToSearchMatch(index: Int) {
        if (index !in searchMatches.indices) return
        recordSearchHistory(searchQuery)
        activeMatchIndex = index
        jumpToPage(searchMatches[index].pageIndex)
    }

    fun submitCurrentSearch() {
        val q = searchQuery.trim()
        if (q.isEmpty()) return
        recordSearchHistory(q)
        if (searchMatches.isNotEmpty()) {
            stepSearchMatch(1)
        } else {
            runSearch(q)
        }
    }

    fun recordSearchHistory(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        val updated = (listOf(clean) + searchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(6)
        if (updated == searchHistory) return
        searchHistory = updated
        val arr = JSONArray()
        updated.forEach { arr.put(it) }
        prefs.edit().putString("search_history_json", arr.toString()).apply()
    }

    fun clearSearchHistory() {
        if (searchHistory.isEmpty()) return
        searchHistory = emptyList()
        prefs.edit().remove("search_history_json").apply()
        showMessage("Search history cleared")
    }

    fun exportSettingsBackup() {
        viewModelScope.launch {
            runBusy("Preparing settings backup...") {
                val backupFile = File(workDir, "settings_backup_${System.nanoTime()}.json")
                try {
                    val root = JSONObject().apply {
                        put("version", 1)
                        put("theme_mode", themeMode.name)
                        put("accent_key", accentPreset.key)
                        put("night_paper_mode", nightPaperMode)
                        put("keep_screen_on", keepScreenOn)
                        put("page_fit_mode", pageFitMode.key)
                        put("two_up_mode", twoUpMode)
                        put("two_up_cover_page", twoUpCoverPage)
                        put("save_incremental_mode", saveIncrementalMode)
                        put("custom_stamps", JSONArray().apply { customStampLabels.forEach { put(it) } })
                        put("search_history", JSONArray().apply { searchHistory.forEach { put(it) } })
                    }
                    withContext(Dispatchers.IO) {
                        backupFile.writeText(root.toString(2), Charsets.UTF_8)
                    }
                } catch (t: Throwable) {
                    backupFile.delete()
                    throw t
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = backupFile
                pendingCreateDocMime = "application/json"
                pendingCreateDocTitle = "personal_pdf_settings.json"
            }
        }
    }

    fun importSettingsBackup(uri: Uri) {
        viewModelScope.launch {
            runBusy("Restoring settings backup...") {
                val raw = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = readBoundedBytes(input, 1_048_576, "Settings file is too large.")
                        String(bytes, Charsets.UTF_8)
                    } ?: throw IllegalStateException("Unable to read selected settings file.")
                }
                val root = JSONObject(raw)
                val editor = prefs.edit()
                var appliedCount = 0
                if (root.has("theme_mode")) {
                    val tm = ThemeMode.entries.firstOrNull { it.name == root.optString("theme_mode") }
                    if (tm != null) {
                        themeMode = tm
                        editor.putString("theme_mode", tm.name)
                        appliedCount++
                    }
                }
                if (root.has("accent_key")) {
                    val key = root.optString("accent_key")
                    val preset = AccentPreset.entries.firstOrNull { it.key == key }
                    if (preset != null) {
                        accentPreset = preset
                        editor.putString("accent_key", preset.key)
                        appliedCount++
                    }
                }
                if (root.has("night_paper_mode")) {
                    nightPaperMode = root.optBoolean("night_paper_mode", false)
                    editor.putBoolean("night_paper_mode", nightPaperMode)
                    appliedCount++
                }
                if (root.has("keep_screen_on")) {
                    keepScreenOn = root.optBoolean("keep_screen_on", false)
                    editor.putBoolean("keep_screen_on", keepScreenOn)
                    appliedCount++
                }
                if (root.has("page_fit_mode")) {
                    val pfm = PageFitMode.fromKey(root.optString("page_fit_mode"))
                    pageFitMode = pfm
                    editor.putString("page_fit_mode", pfm.key)
                    adjustZoom(pfm.zoomScale)
                    appliedCount++
                }
                if (root.has("two_up_mode")) {
                    twoUpMode = root.optBoolean("two_up_mode", false)
                    editor.putBoolean("two_up_mode", twoUpMode)
                    appliedCount++
                }
                if (root.has("two_up_cover_page")) {
                    twoUpCoverPage = root.optBoolean("two_up_cover_page", true)
                    editor.putBoolean("two_up_cover_page", twoUpCoverPage)
                    appliedCount++
                }
                if (root.has("save_incremental_mode")) {
                    saveIncrementalMode = root.optBoolean("save_incremental_mode", false)
                    editor.putBoolean("save_incremental_mode", saveIncrementalMode)
                    appliedCount++
                }
                root.optJSONArray("custom_stamps")?.let { arr ->
                    val restored = mutableListOf<String>()
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i).trim()
                        if (s.isNotEmpty() && restored.none { it.equals(s, ignoreCase = true) }) {
                            restored += s
                        }
                        if (restored.size >= 6) break
                    }
                    customStampLabels = restored
                    editor.putString("custom_stamps_json", JSONArray(restored).toString())
                    appliedCount++
                }
                root.optJSONArray("search_history")?.let { arr ->
                    val restored = mutableListOf<String>()
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i).trim()
                        if (s.length >= 2 && restored.none { it.equals(s, ignoreCase = true) }) {
                            restored += s
                        }
                        if (restored.size >= 6) break
                    }
                    searchHistory = restored
                    editor.putString("search_history_json", JSONArray(restored).toString())
                    appliedCount++
                }
                editor.apply()
                showMessage("Restored $appliedCount setting group${if (appliedCount == 1) "" else "s"} from backup")
            }
        }
    }

    fun saveCustomStampLabel(label: String) {
        val clean = label.trim()
        val builtIns = setOf(
            "REVIEWED", "APPROVED", "REJECTED", "DRAFT",
            "CONFIDENTIAL", "FINAL", "VOID", "PAID", "COPY"
        )
        if (clean.isEmpty() || builtIns.contains(clean.uppercase())) return
        val updated = (listOf(clean) + customStampLabels.filterNot { it.equals(clean, ignoreCase = true) }).take(6)
        if (updated == customStampLabels) return
        customStampLabels = updated
        val arr = JSONArray()
        updated.forEach { arr.put(it) }
        prefs.edit().putString("custom_stamps_json", arr.toString()).apply()
    }

    fun removeCustomStampLabel(label: String) {
        val updated = customStampLabels.filterNot { it.equals(label, ignoreCase = true) }
        if (updated.size == customStampLabels.size) return
        val removed = customStampLabels.firstOrNull { it.equals(label, ignoreCase = true) } ?: label
        customStampLabels = updated
        val arr = JSONArray()
        updated.forEach { arr.put(it) }
        prefs.edit().putString("custom_stamps_json", arr.toString()).apply()
        showMessage(
            "Removed stamp \"$removed\"",
            actionLabel = "Undo",
            onAction = { saveCustomStampLabel(removed) }
        )
    }

    private fun loadCustomStampLabels(): List<String> {
        val raw = prefs.getString("custom_stamps_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }.take(6)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun loadSearchHistory(): List<String> {
        val raw = prefs.getString("search_history_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i).trim()
                    if (value.isNotEmpty()) add(value)
                }
            }.take(6)
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun toggleCaseSensitive() {
        searchCaseSensitive = !searchCaseSensitive
        if (searchQuery.isNotBlank()) runSearch(searchQuery)
    }

    fun toggleWholeWord() {
        searchWholeWord = !searchWholeWord
        if (searchQuery.isNotBlank()) runSearch(searchQuery)
    }

    fun toggleSearch() {
        if (isSearchOpen) {
            closeSearch()
        } else {
            isSearchOpen = true
            if (searchQuery.isNotBlank()) runSearch(searchQuery)
        }
    }

    fun closeSearch() {
        isSearchOpen = false
        searchMatches = emptyList()
        activeMatchIndex = -1
    }

    // --- Bookmarks ---

    fun addCustomBookmark(title: String, pageIndex: Int = currentPageIndex) {
        val clampedPage = pageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
        val clean = title.trim().ifEmpty { "Bookmark (Page ${clampedPage + 1})" }
        val exists = customBookmarks.any {
            it.pageIndex == clampedPage && it.title.equals(clean, ignoreCase = true)
        }
        if (exists) {
            showMessage("Bookmark already exists on page ${clampedPage + 1}")
            return
        }
        customBookmarks = (customBookmarks + OutlineNode(
            title = clean,
            pageIndex = clampedPage,
            level = 1,
            isCustomBookmark = true
        )).sortedBy { it.pageIndex }
        showMessage("Bookmark added on page ${clampedPage + 1}")
    }

    fun removeCustomBookmark(id: String) {
        val target = customBookmarks.firstOrNull { it.id == id } ?: return
        customBookmarks = customBookmarks.filterNot { it.id == id }
        showMessage(
            "Removed bookmark \"${target.title}\"",
            actionLabel = "Undo",
            onAction = {
                customBookmarks = (customBookmarks + target).distinctBy { it.id }.sortedBy { it.pageIndex }
            }
        )
    }

    fun clearCustomBookmarks() {
        val snapshot = customBookmarks
        val count = snapshot.size
        if (count == 0) return
        customBookmarks = emptyList()
        showMessage(
            "Cleared $count bookmark${if (count == 1) "" else "s"}",
            actionLabel = "Undo",
            onAction = { customBookmarks = (customBookmarks + snapshot).distinctBy { it.id }.sortedBy { it.pageIndex } }
        )
    }

    fun applyOutlineEdits(nodes: List<OutlineNode>) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Saving outline tree...") {
                val outFile = File(workDir, "outline_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.saveOutlineBookmarks(
                            currentFile,
                            outFile,
                            PdfOutlineHelper.normalizeLevels(nodes)
                        )
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                reloadWorkingFile(outFile, markModified = true)
                customBookmarks = emptyList()
                showMessage("Outline updated (${nodes.size} item${if (nodes.size == 1) "" else "s"}).")
            }
        }
    }

    fun renameCustomBookmark(id: String, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        val existing = customBookmarks.firstOrNull { it.id == id } ?: return
        if (existing.title == clean) return
        customBookmarks = customBookmarks.map {
            if (it.id == id) it.copy(title = clean) else it
        }
        showMessage("Bookmark renamed")
    }

    // --- Annotation Mutations & Undo/Redo ---

    private fun pushState(newState: DocumentAnnotationState) {
        undoStack += annotations
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
        annotations = newState
        syncUndoFlags()
    }

    private fun syncUndoFlags() {
        canUndo = undoStack.isNotEmpty()
        canRedo = redoStack.isNotEmpty()
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = annotations
        val previous = undoStack.removeAt(undoStack.lastIndex)
        redoStack += current
        annotations = previous
        val selId = selectedOverlayId
        if (selId != null && findOverlayById(selId) == null) {
            selectedOverlayId = null
        }
        syncUndoFlags()
        showMessage("Undid: ${current.describeDeltaFrom(previous)}")
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = annotations
        val next = redoStack.removeAt(redoStack.lastIndex)
        undoStack += current
        annotations = next
        val selId = selectedOverlayId
        if (selId != null && findOverlayById(selId) == null) {
            selectedOverlayId = null
        }
        syncUndoFlags()
        showMessage("Redid: ${next.describeDeltaFrom(current)}")
    }

    fun clearAllAnnotations() {
        if (annotations.isEmpty) return
        pushState(DocumentAnnotationState())
        selectedOverlayId = null
        showMessage("Cleared pending annotations", actionLabel = "Undo", onAction = { undo() })
    }

    fun clearCurrentPageAnnotations() {
        val pageIdx = currentPageIndex
        if (!annotations.hasAnnotationsOnPage(pageIdx)) return
        pushState(annotations.removeByPage(pageIdx))
        val sel = selectedOverlayId?.let { findOverlayById(it) }
        if (sel == null) {
            selectedOverlayId = null
        }
        showMessage("Cleared page ${pageIdx + 1} annotations", actionLabel = "Undo", onAction = { undo() })
    }

    fun addInkStroke(pageIndex: Int, points: List<NormPoint>) {
        if (points.isEmpty()) return
        val isHi = toolOptions.activeTool == ToolMode.HIGHLIGHTER
        val item = InkStrokeItem(
            pageIndex = pageIndex,
            points = points,
            colorArgb = if (isHi) toolOptions.highlighterColorArgb else toolOptions.colorArgb,
            strokeWidthPt = if (isHi) toolOptions.highlighterWidthPt else toolOptions.strokeWidthPt,
            opacity = if (isHi) toolOptions.highlighterOpacity else toolOptions.opacity,
            isHighlighter = isHi
        )
        pushState(annotations.copy(strokes = annotations.strokes + item))
    }

    fun addShape(pageIndex: Int, shapeType: ShapeType, start: NormPoint, end: NormPoint) {
        val rawRect = NormRect(start.x, start.y, end.x, end.y)
        val rect = if (shapeType == ShapeType.LINE || shapeType == ShapeType.ARROW) rawRect else rawRect.normalized()
        if (abs(end.x - start.x) < 0.008f && abs(end.y - start.y) < 0.008f) return
        val item = ShapeAnnotationItem(
            pageIndex = pageIndex,
            type = shapeType,
            rect = rect,
            colorArgb = toolOptions.colorArgb,
            strokeWidthPt = toolOptions.strokeWidthPt.coerceIn(1f, 16f),
            opacity = toolOptions.opacity
        )
        pushState(annotations.copy(shapes = annotations.shapes + item))
    }

    fun addMaskBox(pageIndex: Int, isRedaction: Boolean, start: NormPoint, end: NormPoint) {
        val rect = NormRect(start.x, start.y, end.x, end.y).normalized()
        if (rect.width < 0.01f && rect.height < 0.01f) return
        val item = MaskBoxItem(
            pageIndex = pageIndex,
            isRedaction = isRedaction,
            rect = rect
        )
        pushState(annotations.copy(masks = annotations.masks + item))
    }

    fun addTextMarkupFromDrag(pageIndex: Int, type: TextMarkupType, dragRect: NormRect) {
        val words = pageTexts.getOrNull(pageIndex)?.words.orEmpty()
        val normDrag = dragRect.normalized()
        val hitWords = words.filter { it.rect.intersects(normDrag) }
        val rects = if (hitWords.isNotEmpty()) {
            PdfTextSearch.mergeLineRects(hitWords.map { it.rect })
        } else {
            if (normDrag.width < 0.015f) return
            listOf(normDrag)
        }
        val color = when (type) {
            TextMarkupType.HIGHLIGHT -> toolOptions.highlighterColorArgb
            TextMarkupType.UNDERLINE -> 0xFF2563EB
            TextMarkupType.STRIKETHROUGH -> 0xFFDC2626
        }
        val opacity = if (type == TextMarkupType.HIGHLIGHT) toolOptions.highlighterOpacity else 1f
        val item = TextMarkupItem(
            pageIndex = pageIndex,
            type = type,
            rects = rects,
            colorArgb = color,
            opacity = opacity
        )
        pushState(annotations.copy(markups = annotations.markups + item))
    }

    fun addOrEditStickyNoteAt(pageIndex: Int, point: NormPoint) {
        val note = StickyNoteItem(
            pageIndex = pageIndex,
            x = point.x.coerceIn(0.03f, 0.97f),
            y = point.y.coerceIn(0.03f, 0.97f),
            text = "",
            colorArgb = 0xFFFACC15
        )
        editingNote = note
    }

    fun saveStickyNote(note: StickyNoteItem) {
        if (note.text.isBlank()) {
            editingNote = null
            return
        }
        val existingIdx = annotations.notes.indexOfFirst { it.id == note.id }
        val nextNotes = if (existingIdx >= 0) {
            annotations.notes.toMutableList().apply { set(existingIdx, note) }
        } else {
            annotations.notes + note
        }
        val next = annotations.copy(notes = nextNotes)
        if (next != annotations) {
            pushState(next)
        }
        editingNote = null
    }

    fun requestNewTextBoxAt(pageIndex: Int, point: NormPoint) {
        pendingNewTextBoxPosition = pageIndex to point
        editingTextBox = FloatingTextItem(
            pageIndex = pageIndex,
            rect = NormRect(
                left = (point.x - 0.16f).coerceIn(0.04f, 0.65f),
                top = (point.y - 0.03f).coerceIn(0.04f, 0.88f),
                right = (point.x + 0.24f).coerceIn(0.28f, 0.96f),
                bottom = (point.y + 0.07f).coerceIn(0.10f, 0.95f)
            ),
            text = "",
            fontFamily = toolOptions.fontFamily,
            fontSizePt = toolOptions.fontSizePt,
            colorArgb = toolOptions.colorArgb
        )
    }

    fun saveFloatingTextBox(item: FloatingTextItem) {
        if (item.text.isBlank()) {
            editingTextBox = null
            pendingNewTextBoxPosition = null
            return
        }
        val existingIdx = annotations.textBoxes.indexOfFirst { it.id == item.id }
        val nextBoxes = if (existingIdx >= 0) {
            annotations.textBoxes.toMutableList().apply { set(existingIdx, item) }
        } else {
            annotations.textBoxes + item
        }
        val next = annotations.copy(textBoxes = nextBoxes)
        if (next != annotations) {
            pushState(next)
        }
        selectedOverlayId = item.id
        editingTextBox = null
        pendingNewTextBoxPosition = null
    }

    fun prepareImageForPlacement(uri: Uri) {
        viewModelScope.launch {
            runBusy("Preparing image...") {
                val imgFile = File(workDir, "img_${newItemId()}.png")
                try {
                    withContext(Dispatchers.IO) {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        appContext.contentResolver.openInputStream(uri)?.use { input ->
                            BitmapFactory.decodeStream(input, null, bounds)
                        } ?: throw IllegalStateException("Unable to read selected image.")
                        val maxSrc = maxOf(bounds.outWidth, bounds.outHeight)
                        if (maxSrc <= 0) throw IllegalStateException("Unable to decode selected image.")
                        var sample = 1
                        while (maxSrc / (sample * 2) >= 1600) {
                            sample *= 2
                        }
                        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                        val decoded = appContext.contentResolver.openInputStream(uri)?.use { input ->
                            BitmapFactory.decodeStream(input, null, opts)
                        } ?: throw IllegalStateException("Unable to decode selected image.")
                        val longest = maxOf(decoded.width, decoded.height)
                        val scaled = if (longest > 1600) {
                            val ratio = 1600f / longest.toFloat()
                            try {
                                Bitmap.createScaledBitmap(
                                    decoded,
                                    (decoded.width * ratio).toInt().coerceAtLeast(1),
                                    (decoded.height * ratio).toInt().coerceAtLeast(1),
                                    true
                                )
                            } catch (t: Throwable) {
                                decoded.recycle()
                                throw t
                            }
                        } else {
                            decoded
                        }
                        if (scaled !== decoded) {
                            decoded.recycle()
                        }
                        try {
                            FileOutputStream(imgFile).use { out ->
                                check(scaled.compress(Bitmap.CompressFormat.PNG, 95, out)) {
                                    "Unable to encode selected image."
                                }
                            }
                        } finally {
                            scaled.recycle()
                        }
                    }
                } catch (t: Throwable) {
                    imgFile.delete()
                    throw t
                }
                toolOptions = toolOptions.copy(
                    activeTool = ToolMode.IMAGE,
                    activeImagePath = imgFile.absolutePath
                )
                showMessage("Tap anywhere on a page to insert image")
            }
        }
    }

    fun placeStampAt(pageIndex: Int, point: NormPoint) {
        val isSig = toolOptions.activeTool == ToolMode.SIGNATURE
        val isImg = toolOptions.activeTool == ToolMode.IMAGE
        val mediaPath = when {
            isSig -> toolOptions.activeSignaturePath
            isImg -> toolOptions.activeImagePath
            else -> null
        }
        if ((isSig || isImg) && mediaPath.isNullOrBlank()) {
            showMessage(if (isSig) "Create or choose a signature first" else "Select an image first")
            return
        }
        var halfW = 0.14f
        var halfH = 0.045f
        if ((isSig || isImg) && mediaPath != null) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(mediaPath, bounds)
            if (bounds.outWidth > 0 && bounds.outHeight > 0) {
                val pageInfo = pages.getOrNull(pageIndex)
                val pageAspect = pageInfo?.aspectRatio ?: 0.707f
                val imgAspect = bounds.outWidth.toFloat() / bounds.outHeight.toFloat()
                halfW = if (isImg) 0.22f else 0.16f
                halfH = (halfW * pageAspect / imgAspect).coerceIn(0.03f, 0.28f)
            }
        }
        val safeHalfW = halfW.coerceIn(0.03f, 0.45f)
        val safeHalfH = halfH.coerceIn(0.03f, 0.45f)
        val cx = point.x.coerceIn(safeHalfW + 0.02f, 0.98f - safeHalfW)
        val cy = point.y.coerceIn(safeHalfH + 0.02f, 0.98f - safeHalfH)
        val kind = when {
            isSig -> StampKind.SIGNATURE_IMAGE
            isImg -> StampKind.IMAGE
            else -> StampKind.TEXT_STAMP
        }
        val item = StampOverlayItem(
            pageIndex = pageIndex,
            kind = kind,
            rect = NormRect(cx - safeHalfW, cy - safeHalfH, cx + safeHalfW, cy + safeHalfH),
            text = if (isSig || isImg) "" else toolOptions.activeStampText,
            colorArgb = toolOptions.activeStampColorArgb,
            fontSizePt = 18f,
            opacity = if (isSig || isImg) 1f else 0.9f,
            rotationDeg = if (isSig || isImg) 0f else -8f,
            imagePath = mediaPath
        )
        pushState(annotations.copy(stamps = annotations.stamps + item))
        selectedOverlayId = item.id
        toolOptions = toolOptions.copy(activeTool = ToolMode.READ)
    }

    fun eraseNear(pageIndex: Int, point: NormPoint) {
        val radius = 0.025f
        val newStrokes = annotations.strokes.filterNot { stroke ->
            stroke.pageIndex == pageIndex && stroke.points.any {
                abs(it.x - point.x) <= radius && abs(it.y - point.y) <= radius
            }
        }
        val newMarkups = annotations.markups.filterNot { markup ->
            markup.pageIndex == pageIndex && markup.rects.any { it.contains(point.x, point.y, pad = 0.012f) }
        }
        val newShapes = annotations.shapes.filterNot { shape ->
            shape.pageIndex == pageIndex && !shape.locked && shape.rect.normalized().contains(point.x, point.y, pad = 0.015f)
        }
        if (newStrokes.size != annotations.strokes.size ||
            newMarkups.size != annotations.markups.size ||
            newShapes.size != annotations.shapes.size
        ) {
            pushState(annotations.copy(strokes = newStrokes, markups = newMarkups, shapes = newShapes))
            val selId = selectedOverlayId
            if (selId != null && findOverlayById(selId) == null) {
                selectedOverlayId = null
            }
        }
    }

    fun findOverlayById(id: String): SelectableOverlay? =
        annotations.shapes.firstOrNull { it.id == id }
            ?: annotations.notes.firstOrNull { it.id == id }
            ?: annotations.textBoxes.firstOrNull { it.id == id }
            ?: annotations.stamps.firstOrNull { it.id == id }
            ?: annotations.masks.firstOrNull { it.id == id }

    fun moveOverlayBy(id: String, dx: Float, dy: Float) {
        val current = findOverlayById(id) ?: return
        if (current.locked) return
        val next = when (current) {
            is ShapeAnnotationItem -> {
                val moved = if (current.type == ShapeType.LINE || current.type == ShapeType.ARROW) {
                    current.rect.shiftPreservingDirection(dx, dy)
                } else {
                    shiftRect(current.rect, dx, dy)
                }
                annotations.copy(shapes = annotations.shapes.map { if (it.id == id) it.copy(rect = moved) else it })
            }
            is StickyNoteItem -> annotations.copy(
                notes = annotations.notes.map {
                    if (it.id == id) it.copy(
                        x = (it.x + dx).coerceIn(0.02f, 0.98f),
                        y = (it.y + dy).coerceIn(0.02f, 0.98f)
                    ) else it
                }
            )
            is FloatingTextItem -> {
                val moved = shiftRect(current.rect, dx, dy)
                annotations.copy(textBoxes = annotations.textBoxes.map { if (it.id == id) it.copy(rect = moved) else it })
            }
            is StampOverlayItem -> {
                val moved = shiftRect(current.rect, dx, dy)
                annotations.copy(stamps = annotations.stamps.map { if (it.id == id) it.copy(rect = moved) else it })
            }
            is MaskBoxItem -> {
                val moved = shiftRect(current.rect, dx, dy)
                annotations.copy(masks = annotations.masks.map { if (it.id == id) it.copy(rect = moved) else it })
            }
        }
        annotations = next
    }

    fun resizeOverlayBy(id: String, dw: Float, dh: Float) {
        val current = findOverlayById(id) ?: return
        if (current.locked) return
        fun resizeRect(r: NormRect): NormRect {
            val n = r.normalized()
            val minRight = (n.left + 0.04f).coerceAtMost(0.99f)
            val minBottom = (n.top + 0.025f).coerceAtMost(0.99f)
            return NormRect(
                left = n.left,
                top = n.top,
                right = (n.right + dw).coerceIn(minRight, 0.99f),
                bottom = (n.bottom + dh).coerceIn(minBottom, 0.99f)
            )
        }
        annotations = when (current) {
            is ShapeAnnotationItem -> annotations.copy(
                shapes = annotations.shapes.map {
                    if (it.id == id) {
                        val resized = if (it.type == ShapeType.LINE || it.type == ShapeType.ARROW) {
                            it.rect.resizeCornerPreservingDirection(dw, dh)
                        } else {
                            resizeRect(it.rect)
                        }
                        it.copy(rect = resized)
                    } else {
                        it
                    }
                }
            )
            is FloatingTextItem -> annotations.copy(
                textBoxes = annotations.textBoxes.map { if (it.id == id) it.copy(rect = resizeRect(it.rect)) else it }
            )
            is StampOverlayItem -> annotations.copy(
                stamps = annotations.stamps.map { if (it.id == id) it.copy(rect = resizeRect(it.rect)) else it }
            )
            is MaskBoxItem -> annotations.copy(
                masks = annotations.masks.map { if (it.id == id) it.copy(rect = resizeRect(it.rect)) else it }
            )
            is StickyNoteItem -> annotations
        }
    }

    fun snapshotForGestureUndo() {
        undoStack += annotations
        if (undoStack.size > 40) undoStack.removeAt(0)
        redoStack.clear()
        syncUndoFlags()
    }

    fun rotateSelectedOverlay(deltaDeg: Float = 90f) {
        val id = selectedOverlayId ?: return
        val item = annotations.stamps.firstOrNull { it.id == id } ?: return
        if (item.locked) return
        val newRot = (((item.rotationDeg + deltaDeg) % 360f) + 360f) % 360f
        pushState(
            annotations.copy(
                stamps = annotations.stamps.map { if (it.id == id) it.copy(rotationDeg = newRot) else it }
            )
        )
    }

    fun resetSelectedStampRotation() {
        val id = selectedOverlayId ?: return
        val item = annotations.stamps.firstOrNull { it.id == id } ?: return
        if (item.locked || item.rotationDeg == 0f) return
        pushState(
            annotations.copy(
                stamps = annotations.stamps.map { if (it.id == id) it.copy(rotationDeg = 0f) else it }
            )
        )
    }

    fun toggleLockSelectedOverlay() {
        val id = selectedOverlayId ?: return
        val current = findOverlayById(id) ?: return
        val locked = !current.locked
        val next = when (current) {
            is ShapeAnnotationItem -> annotations.copy(shapes = annotations.shapes.map { if (it.id == id) it.copy(locked = locked) else it })
            is StickyNoteItem -> annotations.copy(notes = annotations.notes.map { if (it.id == id) it.copy(locked = locked) else it })
            is FloatingTextItem -> annotations.copy(textBoxes = annotations.textBoxes.map { if (it.id == id) it.copy(locked = locked) else it })
            is StampOverlayItem -> annotations.copy(stamps = annotations.stamps.map { if (it.id == id) it.copy(locked = locked) else it })
            is MaskBoxItem -> annotations.copy(masks = annotations.masks.map { if (it.id == id) it.copy(locked = locked) else it })
        }
        pushState(next)
    }

    fun setAllOverlaysLocked(locked: Boolean) {
        val next = annotations.copy(
            shapes = annotations.shapes.map { it.copy(locked = locked) },
            notes = annotations.notes.map { it.copy(locked = locked) },
            textBoxes = annotations.textBoxes.map { it.copy(locked = locked) },
            stamps = annotations.stamps.map { it.copy(locked = locked) },
            masks = annotations.masks.map { it.copy(locked = locked) }
        )
        if (next == annotations) return
        pushState(next)
        showMessage(
            if (locked) "Locked all selectable annotations" else "Unlocked all annotations",
            actionLabel = "Undo",
            onAction = { undo() }
        )
    }

    fun deleteSelectedOverlay() {
        val id = selectedOverlayId ?: return
        val current = findOverlayById(id) ?: return
        if (current.locked) {
            showMessage("Unlock this item to delete it")
            return
        }
        pushState(annotations.removeById(id))
        selectedOverlayId = null
    }

    fun duplicateSelectedOverlay() {
        val id = selectedOverlayId ?: return
        val (next, newId) = annotations.duplicateById(id)
        if (newId != null) {
            pushState(next)
            selectedOverlayId = newId
            showMessage("Duplicated item")
        }
    }

    fun copySelectedOverlayToNextPage() {
        val id = selectedOverlayId ?: return
        val current = findOverlayById(id) ?: return
        val nextPage = current.pageIndex + 1
        if (nextPage !in pages.indices) {
            showMessage("Already on the last page.")
            return
        }
        val newId = newItemId()
        val next = when (current) {
            is ShapeAnnotationItem -> annotations.copy(shapes = annotations.shapes + current.copy(id = newId, pageIndex = nextPage, locked = false))
            is StickyNoteItem -> annotations.copy(notes = annotations.notes + current.copy(id = newId, pageIndex = nextPage, locked = false))
            is FloatingTextItem -> annotations.copy(textBoxes = annotations.textBoxes + current.copy(id = newId, pageIndex = nextPage, locked = false))
            is StampOverlayItem -> annotations.copy(stamps = annotations.stamps + current.copy(id = newId, pageIndex = nextPage, locked = false))
            is MaskBoxItem -> annotations.copy(masks = annotations.masks + current.copy(id = newId, pageIndex = nextPage, locked = false))
        }
        pushState(next)
        selectedOverlayId = newId
        jumpToPage(nextPage)
        showMessage("Copied item to page ${nextPage + 1}")
    }

    fun deleteAnnotationById(id: String) {
        val target = findOverlayById(id)
        if (target?.locked == true) {
            showMessage("Unlock this item to delete it")
            return
        }
        val next = annotations.removeById(id)
        if (next != annotations) {
            pushState(next)
        }
        if (selectedOverlayId == id) selectedOverlayId = null
    }

    fun bringSelectedToFront() {
        val id = selectedOverlayId ?: return
        if (findOverlayById(id)?.locked == true) return
        val next = annotations.reorderZOrder(id, toFront = true)
        if (next != annotations) pushState(next)
    }

    fun sendSelectedToBack() {
        val id = selectedOverlayId ?: return
        if (findOverlayById(id)?.locked == true) return
        val next = annotations.reorderZOrder(id, toFront = false)
        if (next != annotations) pushState(next)
    }

    fun adjustSelectedFontSize(deltaPt: Float) {
        val id = selectedOverlayId ?: return
        val current = findOverlayById(id) ?: return
        if (current.locked) return
        val next = when (current) {
            is FloatingTextItem -> annotations.copy(
                textBoxes = annotations.textBoxes.map {
                    if (it.id == id) it.copy(fontSizePt = (it.fontSizePt + deltaPt).coerceIn(8f, 72f)) else it
                }
            )
            is StampOverlayItem -> if (current.kind == StampKind.TEXT_STAMP) {
                annotations.copy(
                    stamps = annotations.stamps.map {
                        if (it.id == id) it.copy(fontSizePt = (it.fontSizePt + deltaPt).coerceIn(8f, 72f)) else it
                    }
                )
            } else {
                annotations
            }
            else -> annotations
        }
        if (next != annotations) {
            pushState(next)
        }
    }

    fun updateSelectedOverlayProperties(
        colorArgb: Long? = null,
        opacity: Float? = null,
        strokeWidthPt: Float? = null,
        rotationDeg: Float? = null,
        fontSizePt: Float? = null
    ) {
        val id = selectedOverlayId ?: return
        val current = findOverlayById(id) ?: return
        if (current.locked) return
        val next = when (current) {
            is ShapeAnnotationItem -> annotations.copy(
                shapes = annotations.shapes.map {
                    if (it.id == id) it.copy(
                        colorArgb = colorArgb ?: it.colorArgb,
                        opacity = opacity ?: it.opacity,
                        strokeWidthPt = strokeWidthPt ?: it.strokeWidthPt
                    ) else it
                }
            )
            is StampOverlayItem -> annotations.copy(
                stamps = annotations.stamps.map {
                    if (it.id == id) it.copy(
                        colorArgb = colorArgb ?: it.colorArgb,
                        opacity = opacity ?: it.opacity,
                        rotationDeg = rotationDeg ?: it.rotationDeg,
                        fontSizePt = if (it.kind == StampKind.TEXT_STAMP && fontSizePt != null) {
                            fontSizePt.coerceIn(8f, 72f)
                        } else {
                            it.fontSizePt
                        }
                    ) else it
                }
            )
            is StickyNoteItem -> annotations.copy(
                notes = annotations.notes.map {
                    if (it.id == id) it.copy(colorArgb = colorArgb ?: it.colorArgb) else it
                }
            )
            is FloatingTextItem -> annotations.copy(
                textBoxes = annotations.textBoxes.map {
                    if (it.id == id) it.copy(
                        colorArgb = colorArgb ?: it.colorArgb,
                        fontSizePt = fontSizePt?.coerceIn(8f, 72f) ?: it.fontSizePt
                    ) else it
                }
            )
            is MaskBoxItem -> annotations
        }
        if (next != annotations) {
            pushState(next)
        }
    }

    fun jumpToAndSelectAnnotation(pageIndex: Int, id: String, selectable: Boolean) {
        selectTool(ToolMode.READ)
        activeTab = BottomNavTab.READ
        jumpToPage(pageIndex)
        selectedOverlayId = if (selectable) id else null
    }

    fun editSelectedOverlay() {
        val id = selectedOverlayId ?: return
        val item = findOverlayById(id) ?: return
        if (item.locked) {
            showMessage("Unlock this item to edit it")
            return
        }
        when (item) {
            is StickyNoteItem -> editingNote = item
            is FloatingTextItem -> editingTextBox = item
            else -> Unit
        }
    }

    // --- Signatures ---

    fun saveAndSelectSignature(bitmap: Bitmap, label: String) {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) {
                SignatureProcessor.saveSignature(appContext, bitmap, label)
            }
            savedSignatures = SignatureProcessor.listSavedSignatures(appContext)
            selectSignatureForPlacement(saved)
        }
    }

    fun deleteSavedSignature(entry: SavedSignatureEntry) {
        SignatureProcessor.deleteSignature(entry)
        savedSignatures = SignatureProcessor.listSavedSignatures(appContext)
        if (toolOptions.activeSignaturePath == entry.filePath) {
            toolOptions = toolOptions.copy(activeSignaturePath = null, activeTool = ToolMode.READ)
        }
    }

    fun deleteAllSavedSignatures() {
        val current = savedSignatures.toList()
        if (current.isEmpty()) return
        current.forEach { SignatureProcessor.deleteSignature(it) }
        savedSignatures = SignatureProcessor.listSavedSignatures(appContext)
        if (toolOptions.activeSignaturePath != null) {
            toolOptions = toolOptions.copy(activeSignaturePath = null, activeTool = ToolMode.READ)
        }
        showMessage("Deleted ${current.size} saved signature${if (current.size == 1) "" else "s"}.")
    }

    // --- Document Operations (Bake, Redact, Organize, Split, Merge, Watermark, Bates, Security, Export, Print, Share) ---

    fun findAndReplaceText(
        findQuery: String,
        replaceWith: String,
        caseSensitive: Boolean,
        wholeWord: Boolean
    ) {
        val cleanFind = findQuery.trim()
        if (cleanFind.isEmpty()) {
            showMessage("Enter text to find.")
            return
        }
        val matches = PdfTextSearch.searchPages(
            pages = pageTexts,
            query = cleanFind,
            caseSensitive = caseSensitive,
            wholeWord = wholeWord
        )
        val newMasks = mutableListOf<MaskBoxItem>()
        val newBoxes = mutableListOf<FloatingTextItem>()
        for (match in matches) {
            val pageInfo = pages.getOrNull(match.pageIndex)
            val pageH = pageInfo?.visualHeightPt ?: 841.89f
            for (r in match.rects) {
                val nr = r.normalized()
                val vPad = (nr.height * 0.08f).coerceAtLeast(0.002f)
                val padRect = NormRect(
                    left = (nr.left - 0.002f).coerceAtLeast(0f),
                    top = (nr.top - vPad).coerceAtLeast(0f),
                    right = (nr.right + 0.004f).coerceAtMost(1f),
                    bottom = (nr.bottom + vPad).coerceAtMost(1f)
                )
                newMasks += MaskBoxItem(
                    pageIndex = match.pageIndex,
                    isRedaction = false,
                    rect = padRect
                )
                if (replaceWith.isNotEmpty()) {
                    val estPt = (nr.height * pageH * 0.78f).coerceIn(8f, 36f)
                    val boxRight = maxOf(nr.right, (nr.right + 0.14f).coerceAtMost(0.98f)).coerceAtMost(1f)
                    val boxBottom = maxOf(nr.bottom, (nr.bottom + 0.008f).coerceAtMost(0.98f)).coerceAtMost(1f)
                    newBoxes += FloatingTextItem(
                        pageIndex = match.pageIndex,
                        rect = NormRect(
                            left = nr.left,
                            top = nr.top,
                            right = boxRight,
                            bottom = boxBottom
                        ),
                        text = replaceWith,
                        fontFamily = "Helvetica",
                        fontSizePt = estPt,
                        colorArgb = 0xFF000000
                    )
                }
            }
        }
        if (newMasks.isEmpty()) {
            showMessage("No matches with bounding boxes found for \"$cleanFind\".")
            return
        }
        pushState(
            annotations.copy(
                masks = annotations.masks + newMasks,
                textBoxes = annotations.textBoxes + newBoxes
            )
        )
        if (pages.isNotEmpty()) jumpToPage(matches.first().pageIndex)
        showMessage("Replaced ${newMasks.size} occurrence${if (newMasks.size == 1) "" else "s"} (overlay; Undo available).")
    }

    fun markRedactionMatches(matches: List<SearchMatch>) {
        val newMasks = mutableListOf<MaskBoxItem>()
        for (match in matches) {
            for (r in match.rects) {
                newMasks += MaskBoxItem(
                    pageIndex = match.pageIndex,
                    isRedaction = true,
                    rect = r.normalized()
                )
            }
        }
        if (newMasks.isEmpty()) {
            showMessage("No bounding boxes found for those matches.")
            return
        }
        pushState(annotations.copy(masks = annotations.masks + newMasks))
        val firstPage = matches.first().pageIndex
        if (pages.isNotEmpty()) jumpToPage(firstPage)
        showMessage("Marked ${newMasks.size} redaction box${if (newMasks.size == 1) "" else "es"}. Use Apply Redactions to burn permanently.")
    }

    fun applyRedactionsPermanently() {
        val currentFile = workingFile ?: return
        if (!annotations.hasRedactions) {
            showMessage("Draw one or more Redaction boxes first.")
            return
        }
        viewModelScope.launch {
            runBusy("Applying permanent redactions...") {
                val outFile = File(workDir, "redacted_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.burnAnnotationsAndFlatten(
                            sourceFile = currentFile,
                            outputFile = outFile,
                            annotations = annotations,
                            applyRedactions = true,
                            flattenForms = false,
                            tempDir = workDir
                        )
                    }
                    reloadWorkingFile(outFile, markModified = true)
                    annotations = DocumentAnnotationState()
                    undoStack.clear()
                    redoStack.clear()
                    syncUndoFlags()
                    selectedOverlayId = null
                    showMessage("Redactions permanently applied.")
                } catch (t: Throwable) {
                    if (workingFile?.absolutePath != outFile.absolutePath) outFile.delete()
                    throw t
                }
            }
        }
    }

    fun flattenFormsAndAnnotations() {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Flattening forms & annotations...") {
                val outFile = File(workDir, "flattened_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.burnAnnotationsAndFlatten(
                            sourceFile = currentFile,
                            outputFile = outFile,
                            annotations = annotations,
                            applyRedactions = annotations.hasRedactions,
                            flattenForms = true,
                            tempDir = workDir
                        )
                    }
                    reloadWorkingFile(outFile, markModified = true)
                    annotations = DocumentAnnotationState()
                    undoStack.clear()
                    redoStack.clear()
                    syncUndoFlags()
                    selectedOverlayId = null
                    showMessage("Document & form fields flattened.")
                } catch (t: Throwable) {
                    if (workingFile?.absolutePath != outFile.absolutePath) outFile.delete()
                    throw t
                }
            }
        }
    }

    fun applyPageOperations(operations: List<PageOperation>, jumpToPageAfter: Int? = null) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Reorganizing pages...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "organized_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.organizePages(burned, outFile, operations)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                customBookmarks = PdfOutlineHelper.remapForOperations(customBookmarks, operations)
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                if (jumpToPageAfter != null && pages.isNotEmpty()) {
                    jumpToPage(jumpToPageAfter.coerceIn(0, pages.lastIndex))
                }
                showMessage("Page changes applied.")
            }
        }
    }

    fun rotateCurrentPage(deltaDeg: Int = 90) {
        if (pages.isEmpty()) return
        val ops = PdfOutlineHelper.buildRotatePageOps(pages.size, currentPageIndex, deltaDeg)
        applyPageOperations(ops)
    }

    fun reversePageOrder() {
        if (pages.size <= 1) {
            showMessage("At least 2 pages are required to reverse order.")
            return
        }
        val ops = pages.indices.reversed().map { PageOperation(originalIndex = it) }
        applyPageOperations(ops, jumpToPageAfter = 0)
    }

    fun rotatePagesByScope(deltaDeg: Int, scope: String) {
        if (pages.isEmpty()) return
        val ops = pages.indices.map { idx ->
            val rotate = when (scope) {
                "Odd" -> (idx + 1) % 2 == 1
                "Even" -> (idx + 1) % 2 == 0
                else -> true
            }
            PageOperation(originalIndex = idx, rotationDelta = if (rotate) deltaDeg else 0)
        }
        applyPageOperations(ops)
    }

    fun insertBlankPageAfterCurrent() {
        if (pages.isEmpty()) return
        val targetIdx = currentPageIndex + 1
        val ops = PdfOutlineHelper.buildInsertBlankAfterOps(pages.size, currentPageIndex)
        applyPageOperations(ops, jumpToPageAfter = targetIdx)
    }

    fun insertBlankPageBeforeCurrent() {
        if (pages.isEmpty()) return
        val targetIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        val ops = PdfOutlineHelper.buildInsertBlankAfterOps(pages.size, targetIdx - 1)
        applyPageOperations(ops, jumpToPageAfter = targetIdx)
    }

    fun insertBlankPageAtStart() {
        if (pages.isEmpty()) return
        val ops = PdfOutlineHelper.buildInsertBlankAfterOps(pages.size, -1)
        applyPageOperations(ops, jumpToPageAfter = 0)
    }

    fun insertBlankPageAtEnd() {
        if (pages.isEmpty()) return
        val targetIdx = pages.size
        val ops = PdfOutlineHelper.buildInsertBlankAfterOps(pages.size, pages.lastIndex)
        applyPageOperations(ops, jumpToPageAfter = targetIdx)
    }

    fun moveCurrentPage(delta: Int) {
        if (pages.size <= 1) return
        val from = currentPageIndex.coerceIn(0, pages.lastIndex)
        val to = from + delta
        if (to !in pages.indices) return
        val ops = pages.indices.map { PageOperation(originalIndex = it) }.toMutableList()
        val moved = ops.removeAt(from)
        ops.add(to, moved)
        applyPageOperations(ops, jumpToPageAfter = to)
    }

    fun duplicateCurrentPage() {
        if (pages.isEmpty()) return
        val targetIdx = currentPageIndex + 1
        val ops = PdfOutlineHelper.buildDuplicatePageOps(pages.size, currentPageIndex)
        applyPageOperations(ops, jumpToPageAfter = targetIdx)
    }

    fun exportCurrentPageAsPdf() {
        if (pages.isEmpty()) return
        extractPagesAsNewPdf(listOf(PageOperation(originalIndex = currentPageIndex)))
    }

    fun extractParityPagesAsPdf(odd1Based: Boolean) {
        if (pages.isEmpty()) return
        val ops = pages.indices
            .filter { ((it + 1) % 2 == 1) == odd1Based }
            .map { PageOperation(originalIndex = it) }
        if (ops.isEmpty()) {
            showMessage(if (odd1Based) "No odd pages to extract." else "No even pages to extract.")
            return
        }
        extractPagesAsNewPdf(ops)
    }

    fun exportPageRangeAsPdf(rangeSpec: String) {
        if (pages.isEmpty()) return
        val ranges = try {
            PdfCoordinateMapper.parsePageRanges(rangeSpec, pages.size)
        } catch (e: IllegalArgumentException) {
            showMessage(e.message ?: "Invalid page range.")
            return
        }
        val selectedIndices = linkedSetOf<Int>()
        for (r in ranges) for (p in r) selectedIndices += (p - 1)
        if (selectedIndices.isEmpty()) {
            showMessage("No pages selected.")
            return
        }
        val ops = selectedIndices.map { PageOperation(originalIndex = it) }
        extractPagesAsNewPdf(ops)
    }

    fun deletePagesByRange(rangeSpec: String) {
        if (pages.size <= 1) {
            showMessage("Cannot delete the last remaining page.")
            return
        }
        val ranges = try {
            PdfCoordinateMapper.parsePageRanges(rangeSpec, pages.size)
        } catch (e: IllegalArgumentException) {
            showMessage(e.message ?: "Invalid page range.")
            return
        }
        val toDelete = HashSet<Int>()
        for (r in ranges) {
            for (p1 in r) toDelete += (p1 - 1)
        }
        val keepOps = (0 until pages.size)
            .filter { it !in toDelete }
            .map { PageOperation(originalIndex = it) }
        if (keepOps.isEmpty()) {
            showMessage("Cannot delete every page in the document.")
            return
        }
        if (keepOps.size == pages.size) {
            showMessage("No pages matched that range.")
            return
        }
        applyPageOperations(keepOps)
    }

    fun deleteCurrentPage() {
        if (pages.size <= 1) {
            showMessage("Cannot delete the last remaining page.")
            return
        }
        val ops = PdfOutlineHelper.buildDeletePageOps(pages.size, currentPageIndex)
        applyPageOperations(ops)
    }

    fun saveUnencryptedCopy() {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Preparing unencrypted PDF copy...") {
                val outFile = bakeFinalForSave(currentFile)
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_unlocked.pdf"
            }
        }
    }

    fun extractPagesAsNewPdf(operations: List<PageOperation>) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Extracting selected pages...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "extracted_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.organizePages(burned, outFile, operations)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_extracted.pdf"
            }
        }
    }

    fun splitDocument(byRanges: Boolean, rangeSpec: String, pagesPerChunk: Int) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Splitting PDF...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outDir = File(workDir, "splits_${System.nanoTime()}").apply { mkdirs() }
                val outputs = try {
                    withContext(Dispatchers.IO) {
                        if (byRanges) {
                            PdfDocumentProcessor.splitByRanges(burned, outDir, rangeSpec, displayName)
                        } else {
                            PdfDocumentProcessor.splitEveryN(burned, outDir, pagesPerChunk, displayName)
                        }
                    }
                } catch (t: Throwable) {
                    outDir.deleteRecursively()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                dismissSplitResults()
                pendingSplitOutputs = outputs
            }
        }
    }

    fun mergePdfUris(uris: List<Uri>, includeCurrentDocumentFirst: Boolean) {
        viewModelScope.launch {
            runBusy("Merging PDFs...") {
                val tempSources = mutableListOf<File>()
                val merged = File(workDir, "merged_${System.nanoTime()}.pdf")
                try {
                    val currentFile = workingFile
                    if (includeCurrentDocumentFirst && currentFile != null) {
                        tempSources += bakePendingIfNeeded(currentFile)
                    }
                    withContext(Dispatchers.IO) {
                        for ((idx, uri) in uris.withIndex()) {
                            val f = File(workDir, "merge_in_${idx}_${System.nanoTime()}.pdf")
                            try {
                                appContext.contentResolver.openInputStream(uri)?.use { input ->
                                    FileOutputStream(f).use { out -> input.copyTo(out) }
                                } ?: throw IllegalStateException("Unable to read one of the selected PDFs.")
                                tempSources += f
                            } catch (t: Throwable) {
                                f.delete()
                                throw t
                            }
                        }
                    }
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.mergePdfFiles(tempSources, merged)
                    }
                    loadLocalPdf(merged, "Merged_Document.pdf", null, password = null, markModified = true)
                    showMessage("Merged ${tempSources.size} PDFs.")
                } catch (t: Throwable) {
                    if (workingFile?.absolutePath != merged.absolutePath) merged.delete()
                    throw t
                } finally {
                    tempSources.forEach { if (it.absolutePath != workingFile?.absolutePath) it.delete() }
                }
            }
        }
    }

    fun applyPageBackground(colorArgb: Long, label: String) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Applying $label background...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "bg_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.applyPageBackground(burned, outFile, colorArgb)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                showMessage("Applied $label page background.")
            }
        }
    }

    fun applyWatermark(config: WatermarkConfig) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Applying watermark...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "wm_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.applyWatermark(burned, outFile, config)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                showMessage("Watermark applied across all pages.")
            }
        }
    }

    fun applyHeaderFooter(config: HeaderFooterConfig) {
        val currentFile = workingFile ?: return
        if (!config.hasContent) {
            showMessage("Enter at least one header or footer field.")
            return
        }
        viewModelScope.launch {
            runBusy("Applying header & footer...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "hf_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.applyHeaderFooter(burned, outFile, config, displayName)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                showMessage("Header & footer applied across all pages.")
            }
        }
    }

    fun applyBatesNumbering(config: BatesConfig) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Applying page / Bates numbering...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "bates_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.applyBatesNumbering(burned, outFile, config)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                showMessage("Page numbering applied.")
            }
        }
    }

    fun updateMetadata(updated: DocumentMetadata) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Updating document properties...") {
                val outFile = File(workDir, "meta_${System.nanoTime()}.pdf")
                val usedIncremental = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.updateMetadata(
                            currentFile,
                            outFile,
                            updated,
                            preferIncremental = saveIncrementalMode && !wasEncrypted
                        )
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                reloadWorkingFile(outFile, markModified = true)
                showMessage(
                    if (usedIncremental) "Document properties updated (incremental save)."
                    else "Document properties updated."
                )
            }
        }
    }

    fun addFormField(
        fieldName: String,
        isCheckBox: Boolean,
        isRequired: Boolean,
        tooltip: String,
        defaultValue: String
    ) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val pageIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        viewModelScope.launch {
            runBusy("Adding form field...") {
                val outFile = File(workDir, "addfield_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.addAcroFormField(
                            sourceFile = currentFile,
                            outputFile = outFile,
                            pageIndex = pageIdx,
                            fieldName = fieldName,
                            isCheckBox = isCheckBox,
                            isRequired = isRequired,
                            tooltip = tooltip,
                            defaultValue = defaultValue
                        )
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                reloadWorkingFile(outFile, markModified = true)
                showMessage("Added ${if (isCheckBox) "checkbox" else "text field"} \"$fieldName\" on page ${pageIdx + 1}.")
            }
        }
    }

    fun updateFormFieldProperties(updated: FormFieldItem) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Updating field properties...") {
                val outFile = File(workDir, "formprops_${System.nanoTime()}.pdf")
                val ok = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.updateFormFieldProperties(currentFile, outFile, updated)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                if (!ok) {
                    outFile.delete()
                    showMessage("Field \"${updated.qualifiedName}\" not found.")
                    return@runBusy
                }
                reloadWorkingFile(outFile, markModified = true)
                showMessage("Updated properties for \"${updated.qualifiedName}\".")
            }
        }
    }

    fun updateFormFields(updatedFields: List<FormFieldItem>) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Updating form fields...") {
                val outFile = File(workDir, "form_${System.nanoTime()}.pdf")
                val skipped = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.updateFormFields(currentFile, outFile, updatedFields)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                reloadWorkingFile(outFile, markModified = true)
                if (skipped > 0) {
                    showMessage("Form fields updated ($skipped skipped).")
                } else {
                    showMessage("Form field values updated.")
                }
            }
        }
    }

    fun exportMeasurementsCsv(unitsPerInch: Float, unitLabel: String) {
        val rows = computeShapeMeasurements(pages, annotations.shapes, unitsPerInch, unitLabel)
        if (rows.isEmpty()) {
            showMessage("Draw Line, Arrow, Rectangle, or Ellipse shapes to measure.")
            return
        }
        viewModelScope.launch {
            runBusy("Exporting measurements CSV...") {
                val csvFile = File(workDir, "measurements_${System.nanoTime()}.csv")
                try {
                    val sb = StringBuilder()
                    fun csvCell(raw: String): String {
                        val cleaned = raw.replace('\r', ' ').replace('\n', ' ')
                        return if (cleaned.contains(',') || cleaned.contains('"')) {
                            "\"${cleaned.replace("\"", "\"\"")}\""
                        } else cleaned
                    }
                    sb.appendLine("Page,Shape,Metric,Value,Area,Unit")
                    for (m in rows) {
                        val areaStr = if (m.areaValue != null) String.format(java.util.Locale.US, "%.2f", m.areaValue) else ""
                        sb.appendLine(
                            "${m.pageIndex + 1},${csvCell(m.kind)},${csvCell(m.lengthLabel)},${String.format(java.util.Locale.US, "%.2f", m.lengthValue)},$areaStr,${csvCell(m.unit)}"
                        )
                    }
                    withContext(Dispatchers.IO) {
                        csvFile.writeText(sb.toString(), Charsets.UTF_8)
                    }
                } catch (t: Throwable) {
                    csvFile.delete()
                    throw t
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = csvFile
                pendingCreateDocMime = "text/csv"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_measurements.csv"
            }
        }
    }

    fun exportFormDataJson(fields: List<FormFieldItem> = formFields) {
        if (fields.isEmpty()) {
            showMessage("No form fields to export.")
            return
        }
        viewModelScope.launch {
            runBusy("Exporting form data JSON...") {
                val outFile = File(workDir, "form_data_${System.nanoTime()}.json")
                try {
                    val valuesObj = JSONObject()
                    for (field in fields) {
                        if (field.isCheckBox) {
                            valuesObj.put(field.qualifiedName, field.isChecked)
                        } else {
                            valuesObj.put(field.qualifiedName, field.value)
                        }
                    }
                    val root = JSONObject().apply {
                        put("version", 1)
                        put("document", displayName)
                        put("fields", valuesObj)
                    }
                    withContext(Dispatchers.IO) {
                        outFile.writeText(root.toString(2), Charsets.UTF_8)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/json"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_form_data.json"
            }
        }
    }

    fun importFormDataJson(uri: Uri) {
        if (formFields.isEmpty()) {
            showMessage("This PDF has no interactive form fields.")
            return
        }
        viewModelScope.launch {
            runBusy("Importing form data JSON...") {
                val raw = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = readBoundedBytes(input, 2_097_152, "Form data file is too large.")
                        String(bytes, Charsets.UTF_8)
                    } ?: throw IllegalStateException("Unable to read selected form data file.")
                }
                val root = JSONObject(raw)
                val fieldsObj = root.optJSONObject("fields") ?: root
                var matched = 0
                val updated = formFields.map { field ->
                    if (field.isReadOnly || !fieldsObj.has(field.qualifiedName)) {
                        field
                    } else if (field.isCheckBox) {
                        val rawVal = fieldsObj.opt(field.qualifiedName)
                        val checked = when (rawVal) {
                            is Boolean -> rawVal
                            is String -> rawVal.equals("true", true) || rawVal.equals("yes", true) || rawVal == "1"
                            else -> false
                        }
                        matched++
                        field.copy(isChecked = checked, value = if (checked) "Yes" else "Off")
                    } else {
                        matched++
                        field.copy(value = fieldsObj.optString(field.qualifiedName, ""))
                    }
                }
                if (matched == 0) {
                    showMessage("No matching editable form fields found in JSON.")
                    return@runBusy
                }
                val currentFile = workingFile ?: return@runBusy
                val outFile = File(workDir, "form_import_${System.nanoTime()}.pdf")
                val skipped = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.updateFormFields(currentFile, outFile, updated)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                reloadWorkingFile(outFile, markModified = true)
                if (skipped > 0) {
                    showMessage("Imported $matched field${if (matched == 1) "" else "s"} ($skipped skipped).")
                } else {
                    showMessage("Imported $matched form field${if (matched == 1) "" else "s"}.")
                }
            }
        }
    }

    fun removeBlankPages() {
        val currentFile = workingFile ?: return
        if (pages.size <= 1) {
            showMessage("At least 2 pages are required to remove blank pages.")
            return
        }
        viewModelScope.launch {
            runBusy("Scanning for blank pages...") {
                val blanks = withContext(Dispatchers.IO) {
                    PdfDocumentProcessor.findBlankPageIndices(currentFile, pageTexts)
                }
                if (blanks.isEmpty()) {
                    showMessage("No blank pages detected.")
                    return@runBusy
                }
                val blankSet = blanks.toSet()
                val keptOps = pages.indices.filterNot { it in blankSet }.map { PageOperation(originalIndex = it) }
                if (keptOps.isEmpty()) {
                    showMessage("All pages appear blank — kept document unchanged.")
                    return@runBusy
                }
                val outFile = File(workDir, "noblanks_${System.nanoTime()}.pdf")
                val burned = bakePendingIfNeeded(currentFile)
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.organizePages(burned, outFile, keptOps)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                val remappedBookmarks = PdfOutlineHelper.remapForOperations(customBookmarks, keptOps)
                reloadWorkingFile(outFile, markModified = true)
                customBookmarks = remappedBookmarks
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                showMessage("Removed ${blanks.size} blank page${if (blanks.size == 1) "" else "s"} (p. ${blanks.joinToString { (it + 1).toString() }}).")
            }
        }
    }

    fun exportGrayscalePdf() {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        viewModelScope.launch {
            runBusy("Converting PDF to grayscale...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "gray_${System.nanoTime()}.pdf")
                val count = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.exportGrayscalePdf(burned, outFile)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_grayscale.pdf"
                showMessage("Prepared $count grayscale page${if (count == 1) "" else "s"} to save.")
            }
        }
    }

    fun exportContactSheetPdf() {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        viewModelScope.launch {
            runBusy("Generating contact sheet PDF...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "contact_${System.nanoTime()}.pdf")
                val sheets = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.exportContactSheetPdf(burned, outFile, columns = 3, rows = 4)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_contact_sheet.pdf"
                showMessage("Prepared $sheets contact sheet page${if (sheets == 1) "" else "s"} to save.")
            }
        }
    }

    fun applyMirrorPages(horizontal: Boolean, applyAllPages: Boolean) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val pageIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        viewModelScope.launch {
            runBusy(if (horizontal) "Flipping pages horizontally..." else "Flipping pages vertically...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "mirror_${System.nanoTime()}.pdf")
                val count = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.mirrorPages(burned, outFile, pageIdx, horizontal, applyAllPages)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                val dirLabel = if (horizontal) "horizontally" else "vertically"
                showMessage("Mirrored $count page${if (count == 1) "" else "s"} $dirLabel.")
            }
        }
    }

    fun exportImposedPdf(mode: ImpositionMode) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        viewModelScope.launch {
            runBusy("Creating ${mode.name.lowercase().replace('_', '-')} PDF...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "imposed_${System.nanoTime()}.pdf")
                val sheets = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.imposePages(burned, outFile, mode)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                val suffix = mode.name.lowercase()
                pendingCreateDocTitle = "${base}_${suffix}.pdf"
                showMessage("Prepared $sheets imposed sheet${if (sheets == 1) "" else "s"} to save.")
            }
        }
    }

    fun applyOptimizePdf(maxDimensionPx: Int, jpegQuality: Float) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Optimizing PDF images...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "opt_${System.nanoTime()}.pdf")
                val (beforeBytes, afterBytes) = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.optimizePdfImages(burned, outFile, maxDimensionPx, jpegQuality)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                if (afterBytes >= beforeBytes && burned.absolutePath == currentFile.absolutePath) {
                    outFile.delete()
                    showMessage("PDF is already compact (${PdfFileNames.formatFileSize(beforeBytes)}).")
                    return@runBusy
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                if (afterBytes < beforeBytes) {
                    showMessage(
                        "Optimized: ${PdfFileNames.formatFileSize(beforeBytes)} → ${PdfFileNames.formatFileSize(afterBytes)}"
                    )
                } else {
                    showMessage(
                        "Rewritten with edits applied (${PdfFileNames.formatFileSize(afterBytes)}; images already compact)."
                    )
                }
            }
        }
    }

    fun applyResizePages(preset: PageSizePreset) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        viewModelScope.launch {
            runBusy("Resizing pages to ${preset.name}...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "resized_${System.nanoTime()}.pdf")
                val count = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.resizePages(burned, outFile, preset)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                showMessage("Resized $count page${if (count == 1) "" else "s"} to ${preset.label}.")
            }
        }
    }

    fun applyCropPages(config: CropPagesConfig) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val pageIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        viewModelScope.launch {
            runBusy(if (config.resetToMediaBox) "Resetting crop box..." else "Cropping pages...") {
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "cropped_${System.nanoTime()}.pdf")
                val count = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.cropPages(burned, outFile, pageIdx, config)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                annotations = DocumentAnnotationState()
                undoStack.clear()
                redoStack.clear()
                syncUndoFlags()
                selectedOverlayId = null
                showMessage(
                    if (config.resetToMediaBox) "Reset crop box on $count page${if (count == 1) "" else "s"}."
                    else "Cropped $count page${if (count == 1) "" else "s"}."
                )
            }
        }
    }

    fun inspectAttachments() {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Reading PDF attachments...") {
                val list = withContext(Dispatchers.IO) {
                    PdfDocumentProcessor.listAttachments(currentFile)
                }
                attachmentsPreview = list
            }
        }
    }

    fun attachFileFromUri(uri: Uri) {
        val currentFile = workingFile ?: return
        val name = resolveDisplayName(uri) ?: "attachment.bin"
        val mime = appContext.contentResolver.getType(uri) ?: "application/octet-stream"
        viewModelScope.launch {
            runBusy("Attaching $name...") {
                val bytes = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(uri)?.use { input ->
                        val maxBytes = 25 * 1024 * 1024
                        val out = java.io.ByteArrayOutputStream()
                        val buf = ByteArray(16 * 1024)
                        var total = 0
                        while (true) {
                            val read = input.read(buf)
                            if (read < 0) break
                            total += read
                            require(total <= maxBytes) { "Attachment exceeds 25 MB limit." }
                            out.write(buf, 0, read)
                        }
                        out.toByteArray()
                    } ?: throw IllegalStateException("Unable to read selected file.")
                }
                val outFile = File(workDir, "attached_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.attachFile(currentFile, outFile, name, bytes, mime)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                reloadWorkingFile(outFile, markModified = true)
                attachmentsPreview = withContext(Dispatchers.IO) {
                    PdfDocumentProcessor.listAttachments(outFile)
                }
                showMessage("Attached \"$name\" (${PdfFileNames.formatFileSize(bytes.size.toLong())}).")
            }
        }
    }

    fun exportAttachment(item: PdfAttachmentItem) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Extracting ${item.name}...") {
                val safeName = PdfFileNames.sanitize(item.name, "attachment.bin")
                val outFile = File(workDir, "att_${System.nanoTime()}_$safeName")
                val ok = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.extractAttachment(currentFile, item.name, outFile)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                if (!ok) {
                    outFile.delete()
                    showMessage("Attachment not found.")
                    return@runBusy
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/octet-stream"
                pendingCreateDocTitle = safeName
            }
        }
    }

    fun removeAttachment(item: PdfAttachmentItem) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Removing ${item.name}...") {
                val outFile = File(workDir, "noatt_${System.nanoTime()}.pdf")
                val ok = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.deleteAttachment(currentFile, outFile, item.name)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                if (!ok) {
                    outFile.delete()
                    showMessage("Attachment not found.")
                    return@runBusy
                }
                reloadWorkingFile(outFile, markModified = true)
                attachmentsPreview = withContext(Dispatchers.IO) {
                    PdfDocumentProcessor.listAttachments(outFile)
                }
                showMessage("Removed attachment \"${item.name}\".")
            }
        }
    }

    fun inspectOcgLayers() {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Reading PDF layers...") {
                val layers = withContext(Dispatchers.IO) {
                    PdfDocumentProcessor.listOcgLayers(currentFile)
                }
                ocgLayersPreview = layers
            }
        }
    }

    fun applyOcgLayers(enabledByName: Map<String, Boolean>) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Updating PDF layer visibility...") {
                val outFile = File(workDir, "layers_${System.nanoTime()}.pdf")
                val changed = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.applyOcgLayerVisibility(currentFile, outFile, enabledByName)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                }
                reloadWorkingFile(outFile, markModified = true)
                ocgLayersPreview = null
                showMessage("Updated $changed layer${if (changed == 1) "" else "s"}.")
            }
        }
    }

    fun compareWithPdfUri(uri: Uri) {
        if (!hasDocument) return
        val otherName = resolveDisplayName(uri) ?: "Second.pdf"
        viewModelScope.launch {
            runBusy("Comparing with $otherName...") {
                val otherFile = File(workDir, "cmp_${System.nanoTime()}.pdf")
                val otherPages = try {
                    withContext(Dispatchers.IO) {
                        appContext.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(otherFile).use { out -> input.copyTo(out) }
                        } ?: throw IllegalStateException("Unable to read comparison PDF.")
                        com.tom_roush.pdfbox.pdmodel.PDDocument.load(
                            otherFile,
                            com.tom_roush.pdfbox.io.MemoryUsageSetting.setupTempFileOnly()
                        ).use { doc ->
                            PdfTextExtractor.extractAllPages(doc)
                        }
                    }
                } finally {
                    otherFile.delete()
                }
                val ws = Regex("""\s+""")
                val maxLen = maxOf(pageTexts.size, otherPages.size)
                val diffs = mutableListOf<ComparePageDiff>()
                var same = 0
                var changed = 0
                var added = 0
                var removed = 0
                for (idx in 0 until maxLen) {
                    val a = pageTexts.getOrNull(idx)?.plainText?.trim()?.replace(ws, " ")
                    val b = otherPages.getOrNull(idx)?.plainText?.trim()?.replace(ws, " ")
                    val status = when {
                        a == null -> { added++; PageDiffStatus.ADDED }
                        b == null -> { removed++; PageDiffStatus.REMOVED }
                        a == b -> { same++; PageDiffStatus.IDENTICAL }
                        else -> { changed++; PageDiffStatus.CHANGED }
                    }
                    diffs += ComparePageDiff(
                        pageIndex = idx,
                        status = status,
                        previewA = a.orEmpty().take(120),
                        previewB = b.orEmpty().take(120)
                    )
                }
                compareReport = CompareDiffReport(
                    otherName = otherName,
                    currentPageCount = pageTexts.size,
                    otherPageCount = otherPages.size,
                    identicalCount = same,
                    changedCount = changed,
                    addedCount = added,
                    removedCount = removed,
                    diffs = diffs
                )
            }
        }
    }

    fun signPdfWithPkcs12(pfxUri: Uri, password: String, reason: String, location: String) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Signing PDF digitally...") {
                val pfxBytes = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(pfxUri)?.use { input ->
                        readBoundedBytes(input, 2 * 1024 * 1024, "Certificate file exceeds 2 MB limit.")
                    } ?: throw IllegalStateException("Unable to read selected certificate file.")
                }
                val burned = bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "signed_${System.nanoTime()}.pdf")
                val signerName = try {
                    withContext(Dispatchers.IO) {
                        PdfDigitalSigner.signPdfPkcs12(burned, outFile, pfxBytes, password, reason, location)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    pfxBytes.fill(0)
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_signed.pdf"
                showMessage("Signed as $signerName. Choose destination to save.")
            }
        }
    }

    fun inspectDigitalSignatures() {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Inspecting digital signatures...") {
                val list = withContext(Dispatchers.IO) {
                    PdfDocumentProcessor.inspectDigitalSignatures(currentFile)
                }
                digitalSignaturesPreview = list
            }
        }
    }

    fun inspectCurrentPageBoxes() {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val pageIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        viewModelScope.launch {
            runBusy("Inspecting page boxes...") {
                val info = withContext(Dispatchers.IO) {
                    PdfDocumentProcessor.inspectPageBoxes(currentFile, pageIdx)
                }
                pageBoxesPreview = info
            }
        }
    }

    fun sanitizeDocument(options: SanitizeOptions) {
        val currentFile = workingFile ?: return
        if (!options.hasSelection) {
            showMessage("Select at least one sanitize option.")
            return
        }
        viewModelScope.launch {
            runBusy("Sanitizing PDF...") {
                val baseSource = if (options.stripAnnotations) currentFile else bakePendingIfNeeded(currentFile)
                val outFile = File(workDir, "sanitized_${System.nanoTime()}.pdf")
                val removed = try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.sanitizeDocument(baseSource, outFile, options)
                    }
                } catch (t: Throwable) {
                    outFile.delete()
                    throw t
                } finally {
                    if (baseSource.absolutePath != currentFile.absolutePath) baseSource.delete()
                }
                reloadWorkingFile(outFile, markModified = true)
                if (options.stripAnnotations || baseSource.absolutePath != currentFile.absolutePath) {
                    annotations = DocumentAnnotationState()
                    undoStack.clear()
                    redoStack.clear()
                    syncUndoFlags()
                    selectedOverlayId = null
                }
                showMessage("Sanitized document ($removed item${if (removed == 1) "" else "s"} cleaned).")
            }
        }
    }

    fun encryptAndExportPdf(password: String, allowPrint: Boolean, allowCopy: Boolean) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Encrypting PDF with AES-256...") {
                val burned = bakePendingIfNeeded(currentFile)
                val encrypted = File(workDir, "aes256_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.encryptPdfAes256(burned, encrypted, password, allowPrint, allowCopy)
                    }
                } catch (t: Throwable) {
                    encrypted.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = encrypted
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_protected.pdf"
            }
        }
    }

    fun exportCurrentPagePng() {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val pageIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        viewModelScope.launch {
            runBusy("Rendering page ${pageIdx + 1} to PNG...") {
                val png = File(workDir, "page_${pageIdx + 1}_${System.nanoTime()}.png")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.exportPageToPng(currentFile, pageIdx, png, annotations)
                    }
                } catch (t: Throwable) {
                    png.delete()
                    throw t
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = png
                pendingCreateDocMime = "image/png"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_page_${pageIdx + 1}.png"
            }
        }
    }

    fun shareCurrentPagePng(activityContext: Context) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val pageIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        viewModelScope.launch {
            runBusy("Rendering page ${pageIdx + 1} to share as PNG...") {
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                val fileName = "${base}_page_${pageIdx + 1}.png"
                val shareDir = File(workDir, "share_exports")
                val png = File(shareDir, fileName)
                try {
                    withContext(Dispatchers.IO) {
                        shareDir.mkdirs()
                        PdfDocumentProcessor.exportPageToPng(currentFile, pageIdx, png, annotations)
                    }
                } catch (t: Throwable) {
                    png.delete()
                    throw t
                }
                shareSingleFile(activityContext, png, fileName, mimeType = "image/png")
            }
        }
    }

    fun exportAllPagesPngZip() {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        viewModelScope.launch {
            runBusy("Exporting all pages as PNG archive...") {
                val zip = File(workDir, "pages_${System.nanoTime()}.zip")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.exportAllPagesToPngZip(currentFile, zip, annotations, displayName)
                    }
                } catch (t: Throwable) {
                    zip.delete()
                    throw t
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = zip
                pendingCreateDocMime = "application/zip"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_pages_png.zip"
            }
        }
    }

    fun extractAllTextPreview() {
        if (!hasDocument) return
        val joined = if (pageTexts.all { it.plainText.isBlank() }) {
            ""
        } else {
            pageTexts.joinToString("\n\n") {
                "--- Page ${it.pageIndex + 1} ---\n${it.plainText}"
            }
        }
        extractedTextPreview = joined
    }

    fun copyCurrentPageText(context: Context) {
        val text = pageTexts.firstOrNull { it.pageIndex == currentPageIndex }?.plainText?.trim().orEmpty()
        if (text.isEmpty()) {
            showMessage("No selectable text found on page ${currentPageIndex + 1}")
            return
        }
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        if (clipboard == null) {
            showMessage("Clipboard service unavailable")
            return
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("Page ${currentPageIndex + 1} Text", text))
        showMessage("Copied page ${currentPageIndex + 1} text (${text.length} chars)")
    }

    fun saveExtractedTextAsTxt(text: String) {
        viewModelScope.launch {
            runBusy("Preparing text file...") {
                val txtFile = File(workDir, "extracted_${System.nanoTime()}.txt")
                try {
                    withContext(Dispatchers.IO) {
                        txtFile.writeText(text, Charsets.UTF_8)
                    }
                } catch (t: Throwable) {
                    txtFile.delete()
                    throw t
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = txtFile
                pendingCreateDocMime = "text/plain"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = "${base}_text.txt"
            }
        }
    }

    fun saveExtractedTextAsMarkdown() {
        if (pageTexts.isEmpty()) {
            showMessage("No extracted text available.")
            return
        }
        viewModelScope.launch {
            runBusy("Preparing Markdown file...") {
                val mdFile = File(workDir, "extracted_${System.nanoTime()}.md")
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                try {
                    val md = buildString {
                        appendLine("# $base")
                        appendLine()
                        for (page in pageTexts) {
                            appendLine("## Page ${page.pageIndex + 1}")
                            appendLine()
                            appendLine(page.plainText.ifBlank { "_(No selectable text)_" })
                            appendLine()
                        }
                    }
                    withContext(Dispatchers.IO) {
                        mdFile.writeText(md, Charsets.UTF_8)
                    }
                } catch (t: Throwable) {
                    mdFile.delete()
                    throw t
                }
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = false
                pendingSaveFileForCreateDoc = mdFile
                pendingCreateDocMime = "text/markdown"
                pendingCreateDocTitle = "${base}_text.md"
            }
        }
    }

    fun shareExtractedText(activityContext: Context, text: String) {
        viewModelScope.launch {
            val base = PdfFileNames.stripPdfExtension(displayName, "document")
            val shareDir = File(workDir, "share_exports")
            val txtFile = File(shareDir, "${base}_text.txt")
            val writeOk = try {
                withContext(Dispatchers.IO) {
                    shareDir.mkdirs()
                    txtFile.writeText(text, Charsets.UTF_8)
                }
                true
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                false
            }
            if (!writeOk) {
                showMessage("Unable to prepare text file for sharing")
                return@launch
            }
            shareSingleFile(activityContext, txtFile, txtFile.name, mimeType = "text/plain")
        }
    }

    fun shareAnnotationsSummary(activityContext: Context) {
        if (annotations.isEmpty) {
            showMessage("No pending annotations to share")
            return
        }
        val report = annotations.formatSummaryReport(displayName)
        viewModelScope.launch {
            val base = PdfFileNames.stripPdfExtension(displayName, "document")
            val shareDir = File(workDir, "share_exports")
            val txtFile = File(shareDir, "${base}_annotations.txt")
            val writeOk = try {
                withContext(Dispatchers.IO) {
                    shareDir.mkdirs()
                    txtFile.writeText(report, Charsets.UTF_8)
                }
                true
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                false
            }
            if (!writeOk) {
                showMessage("Unable to prepare annotations summary")
                return@launch
            }
            shareSingleFile(activityContext, txtFile, txtFile.name, mimeType = "text/plain")
        }
    }

    fun prepareSaveToSourceOrPrompt() {
        val currentFile = workingFile ?: return
        val targetUri = sourceUri
        if (targetUri == null || wasEncrypted) {
            prepareSaveAsPrompt()
            return
        }
        viewModelScope.launch {
            runBusy("Saving PDF...") {
                val outFile = bakeFinalForSave(currentFile)
                val wrote = try {
                    withContext(Dispatchers.IO) {
                        val stream = appContext.contentResolver.openOutputStream(targetUri, "wt")
                            ?: return@withContext false
                        stream.use { out ->
                            FileInputStream(outFile).use { input -> input.copyTo(out) }
                        }
                        true
                    }
                } catch (ce: CancellationException) {
                    outFile.delete()
                    throw ce
                } catch (_: Throwable) {
                    false
                }
                if (wrote) {
                    reloadWorkingFile(outFile, markModified = false)
                    annotations = DocumentAnnotationState()
                    undoStack.clear()
                    redoStack.clear()
                    syncUndoFlags()
                    selectedOverlayId = null
                    showMessage("Saved changes to $displayName")
                } else {
                    clearPendingCreateDoc()
                    pendingSaveUpdatesCurrentDoc = true
                    pendingSaveFileForCreateDoc = outFile
                    pendingCreateDocMime = "application/pdf"
                    pendingCreateDocTitle = PdfFileNames.sanitize(displayName, "document.pdf")
                }
            }
        }
    }

    fun prepareSaveAsPrompt() {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Preparing PDF for Save As...") {
                val outFile = bakeFinalForSave(currentFile)
                clearPendingCreateDoc()
                pendingSaveUpdatesCurrentDoc = true
                pendingSaveFileForCreateDoc = outFile
                pendingCreateDocMime = "application/pdf"
                val base = PdfFileNames.stripPdfExtension(displayName, "document")
                pendingCreateDocTitle = if (isDirty) "${base}_edited.pdf" else PdfFileNames.sanitize(displayName, "document.pdf")
            }
        }
    }

    fun writePendingFileToUri(destUri: Uri) {
        val pending = pendingSaveFileForCreateDoc ?: return
        val updatesCurrent = pendingSaveUpdatesCurrentDoc
        val fallbackTitle = pendingCreateDocTitle
        viewModelScope.launch {
            runBusy("Writing file...") {
                withContext(Dispatchers.IO) {
                    appContext.contentResolver.openOutputStream(destUri)?.use { out ->
                        FileInputStream(pending).use { input -> input.copyTo(out) }
                    } ?: throw IllegalStateException("Unable to open destination file.")
                }
                if (updatesCurrent) {
                    val resolved = resolveDisplayName(destUri) ?: fallbackTitle
                    try {
                        reloadWorkingFile(pending, markModified = false)
                    } finally {
                        pendingSaveUpdatesCurrentDoc = false
                        pendingSaveFileForCreateDoc = null
                    }
                    sourceUri = destUri
                    displayName = resolved
                    wasEncrypted = false
                    annotations = DocumentAnnotationState()
                    undoStack.clear()
                    redoStack.clear()
                    syncUndoFlags()
                    selectedOverlayId = null
                    recordRecentDocument(destUri.toString(), resolved, pending.length())
                } else {
                    pending.delete()
                    pendingSaveUpdatesCurrentDoc = false
                    pendingSaveFileForCreateDoc = null
                }
                showMessage("File saved successfully.")
            }
        }
    }

    fun clearPendingCreateDoc() {
        pendingSaveUpdatesCurrentDoc = false
        val pending = pendingSaveFileForCreateDoc
        if (pending != null && pendingSplitOutputs.none { it.file.absolutePath == pending.absolutePath }) {
            pending.delete()
        }
        pendingSaveFileForCreateDoc = null
    }

    fun printCurrentDocument(activityContext: Context) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Preparing document for printing...") {
                val printable = bakePendingIfNeeded(currentFile)
                val isTempCopy = printable.absolutePath != currentFile.absolutePath
                val started = withContext(Dispatchers.Main) {
                    PdfPrintAdapter.startPrintJob(
                        context = activityContext,
                        pdfFile = printable,
                        title = displayName,
                        pageCount = pages.size,
                        deleteOnFinish = isTempCopy
                    )
                }
                if (!started) {
                    if (isTempCopy) printable.delete()
                    showMessage("Print service is unavailable on this device.")
                }
            }
        }
    }

    fun printCurrentPage(activityContext: Context) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val pageIdx = currentPageIndex.coerceIn(0, pages.lastIndex)
        viewModelScope.launch {
            runBusy("Preparing page ${pageIdx + 1} for printing...") {
                val burned = bakePendingIfNeeded(currentFile)
                val singlePageFile = File(workDir, "print_p${pageIdx + 1}_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.organizePages(
                            burned,
                            singlePageFile,
                            listOf(PageOperation(originalIndex = pageIdx))
                        )
                    }
                } catch (t: Throwable) {
                    singlePageFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                val base = PdfFileNames.stripPdfExtension(displayName, "Document")
                val started = withContext(Dispatchers.Main) {
                    PdfPrintAdapter.startPrintJob(
                        context = activityContext,
                        pdfFile = singlePageFile,
                        title = "${base}_page_${pageIdx + 1}.pdf",
                        pageCount = 1,
                        deleteOnFinish = true
                    )
                }
                if (!started) {
                    singlePageFile.delete()
                    showMessage("Print service is unavailable on this device.")
                }
            }
        }
    }

    fun printPageRange(activityContext: Context, rangeSpec: String) {
        val currentFile = workingFile ?: return
        if (pages.isEmpty()) return
        val ops = try {
            val ranges = PdfCoordinateMapper.parsePageRanges(rangeSpec, pages.size)
            val indices = LinkedHashSet<Int>()
            for (r in ranges) {
                for (p1 in r) indices += (p1 - 1)
            }
            indices.map { PageOperation(originalIndex = it) }
        } catch (e: IllegalArgumentException) {
            showMessage(e.message ?: "Invalid page range.")
            return
        }
        if (ops.isEmpty()) {
            showMessage("No pages matched that range.")
            return
        }
        viewModelScope.launch {
            runBusy("Preparing ${ops.size} page${if (ops.size == 1) "" else "s"} for printing...") {
                val burned = bakePendingIfNeeded(currentFile)
                val rangeFile = File(workDir, "print_range_${System.nanoTime()}.pdf")
                try {
                    withContext(Dispatchers.IO) {
                        PdfDocumentProcessor.organizePages(burned, rangeFile, ops)
                    }
                } catch (t: Throwable) {
                    rangeFile.delete()
                    throw t
                } finally {
                    if (burned.absolutePath != currentFile.absolutePath) burned.delete()
                }
                val base = PdfFileNames.stripPdfExtension(displayName, "Document")
                val started = withContext(Dispatchers.Main) {
                    PdfPrintAdapter.startPrintJob(
                        context = activityContext,
                        pdfFile = rangeFile,
                        title = "${base}_selected.pdf",
                        pageCount = ops.size,
                        deleteOnFinish = true
                    )
                }
                if (!started) {
                    rangeFile.delete()
                    showMessage("Print service is unavailable on this device.")
                }
            }
        }
    }

    fun shareCurrentDocument(activityContext: Context) {
        val currentFile = workingFile ?: return
        viewModelScope.launch {
            runBusy("Preparing PDF to share...") {
                val baked = bakePendingIfNeeded(currentFile)
                val safeBase = PdfFileNames.stripPdfExtension(displayName, "Document")
                val safeName = "$safeBase.pdf"
                val shareDir = File(workDir, "share_exports")
                val shareCopy = File(shareDir, safeName)
                try {
                    withContext(Dispatchers.IO) {
                        shareDir.mkdirs()
                        baked.copyTo(shareCopy, overwrite = true)
                    }
                } catch (t: Throwable) {
                    shareCopy.delete()
                    throw t
                } finally {
                    if (baked.absolutePath != currentFile.absolutePath) baked.delete()
                }
                val contentUri = FileProvider.getUriForFile(
                    appContext,
                    "${appContext.packageName}.fileprovider",
                    shareCopy
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_SUBJECT, safeName)
                    clipData = ClipData.newRawUri(safeName, contentUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    runCatching {
                        activityContext.startActivity(Intent.createChooser(shareIntent, "Share PDF"))
                    }.onFailure {
                        showMessage("No app available to share PDF")
                    }
                }
            }
        }
    }

    fun shareSingleFile(activityContext: Context, file: File, suggestedName: String, mimeType: String = "application/pdf") {
        viewModelScope.launch {
            val safeName = PdfFileNames.sanitize(suggestedName, "shared_file")
            val shareDir = File(workDir, "share_exports")
            val copy = File(shareDir, safeName)
            val prepOk = try {
                withContext(Dispatchers.IO) {
                    shareDir.mkdirs()
                    if (file.canonicalPath != copy.canonicalPath) {
                        file.copyTo(copy, overwrite = true)
                    }
                }
                true
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                false
            }
            if (!prepOk) {
                showMessage("Unable to prepare $safeName for sharing")
                return@launch
            }
            val uri = try {
                FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", copy)
            } catch (_: Throwable) {
                showMessage("Unable to share $safeName")
                return@launch
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                clipData = ClipData.newRawUri(safeName, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching {
                activityContext.startActivity(Intent.createChooser(intent, "Share $safeName"))
            }.onFailure {
                showMessage("No app available to share $safeName")
            }
        }
    }

    fun triggerSaveSplitFile(split: SplitOutputFile) {
        clearPendingCreateDoc()
        pendingSaveUpdatesCurrentDoc = false
        pendingSaveFileForCreateDoc = split.file
        pendingCreateDocMime = "application/pdf"
        pendingCreateDocTitle = split.suggestedName
    }

    fun dismissSplitResults() {
        val activePendingPath = pendingSaveFileForCreateDoc?.absolutePath
        val dirs = pendingSplitOutputs.mapNotNull { it.file.parentFile }.distinct()
        pendingSplitOutputs.forEach { split ->
            if (split.file.absolutePath != activePendingPath) {
                split.file.delete()
            }
        }
        dirs.forEach { dir ->
            if (dir.listFiles().isNullOrEmpty()) {
                dir.delete()
            }
        }
        pendingSplitOutputs = emptyList()
    }

    private fun mergedOutlineForSave(): List<OutlineNode> {
        if (customBookmarks.isEmpty()) return outline
        val existingKeys = outline.map { it.title.trim() to it.pageIndex }.toHashSet()
        val additions = customBookmarks.filter { (it.title.trim() to it.pageIndex) !in existingKeys }
        return outline + additions
    }

    private suspend fun bakePendingIfNeeded(currentFile: File): File {
        val pendingOutline = if (customBookmarks.isNotEmpty()) {
            val existingKeys = outline.map { it.title.trim() to it.pageIndex }.toHashSet()
            customBookmarks.filter { (it.title.trim() to it.pageIndex) !in existingKeys }
        } else {
            emptyList()
        }
        if (annotations.isEmpty && pendingOutline.isEmpty()) return currentFile
        val outFile = File(workDir, "baked_${System.nanoTime()}.pdf")
        try {
            withContext(Dispatchers.IO) {
                if (!annotations.isEmpty) {
                    PdfDocumentProcessor.burnAnnotationsAndFlatten(
                        sourceFile = currentFile,
                        outputFile = outFile,
                        annotations = annotations,
                        applyRedactions = false,
                        flattenForms = false,
                        tempDir = workDir
                    )
                } else {
                    currentFile.copyTo(outFile, overwrite = true)
                }
                if (pendingOutline.isNotEmpty()) {
                    val mergedOutline = mergedOutlineForSave()
                    val outBookmarks = File(workDir, "bm_${System.nanoTime()}.pdf")
                    try {
                        PdfDocumentProcessor.saveOutlineBookmarks(outFile, outBookmarks, mergedOutline)
                        outBookmarks.copyTo(outFile, overwrite = true)
                    } finally {
                        outBookmarks.delete()
                    }
                }
            }
            return outFile
        } catch (t: Throwable) {
            outFile.delete()
            throw t
        }
    }

    private suspend fun bakeFinalForSave(currentFile: File): File {
        val outFile = File(workDir, "save_${System.nanoTime()}.pdf")
        val mergedOutline = mergedOutlineForSave()
        val hasNewBookmarks = mergedOutline.size > outline.size
        try {
            withContext(Dispatchers.IO) {
                if (!annotations.isEmpty) {
                    PdfDocumentProcessor.burnAnnotationsAndFlatten(
                        sourceFile = currentFile,
                        outputFile = outFile,
                        annotations = annotations,
                        applyRedactions = annotations.hasRedactions,
                        flattenForms = false,
                        tempDir = workDir
                    )
                } else {
                    currentFile.copyTo(outFile, overwrite = true)
                }
                if (hasNewBookmarks) {
                    val outBm = File(workDir, "bm_${System.nanoTime()}.pdf")
                    try {
                        PdfDocumentProcessor.saveOutlineBookmarks(outFile, outBm, mergedOutline)
                        outBm.copyTo(outFile, overwrite = true)
                    } finally {
                        outBm.delete()
                    }
                }
            }
            return outFile
        } catch (t: Throwable) {
            outFile.delete()
            throw t
        }
    }

    private suspend fun runBusy(message: String, block: suspend () -> Unit) {
        busyMessage = message
        isBusy = true
        try {
            withContext(Dispatchers.IO) {
                PdfBoxBootstrap.ensureInitialized(appContext)
            }
            block()
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            showMessage(t.message ?: "Operation failed")
        } finally {
            isBusy = false
        }
    }

    private fun readBoundedBytes(
        input: java.io.InputStream,
        maxBytes: Int,
        errorMessage: String
    ): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read < 0) break
            total += read
            require(total <= maxBytes) { errorMessage }
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    fun resolveDisplayName(uri: Uri): String? {
        try {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx)
                }
            }
        } catch (_: Exception) {
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }

    private fun shiftRect(r: NormRect, dx: Float, dy: Float): NormRect {
        val n = r.normalized()
        val w = n.width
        val h = n.height
        val newLeft = (n.left + dx).coerceIn(0f, (1f - w).coerceAtLeast(0f))
        val newTop = (n.top + dy).coerceIn(0f, (1f - h).coerceAtLeast(0f))
        return NormRect(newLeft, newTop, newLeft + w, newTop + h)
    }

    private fun loadRecentDocuments(): List<RecentDocumentEntry> {
        val raw = prefs.getString("recent_docs_json", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val uri = obj.optString("uri").trim()
                    val name = obj.optString("name").trim()
                    if (uri.isEmpty() || name.isEmpty()) continue
                    add(
                        RecentDocumentEntry(
                            uriString = uri,
                            displayName = name,
                            lastOpenedMs = obj.optLong("ts", 0L),
                            fileSizeBytes = obj.optLong("size", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun recentThumbFile(uriStr: String): File {
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(uriStr.toByteArray(Charsets.UTF_8))
        val hex = digest.take(16).joinToString("") { "%02x".format(it) }
        return File(thumbsDir, "thumb_$hex.png")
    }

    private fun cacheRecentCoverThumbnail(uriStr: String, pdfFile: File) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!pdfFile.isFile || pdfFile.length() <= 0L) return@launch
            val outFile = recentThumbFile(uriStr)
            try {
                thumbsDir.mkdirs()
                val bmp = PdfRenderManager.renderSinglePageSync(pdfFile, 0, targetWidthPx = 180)
                try {
                    FileOutputStream(outFile).use { out ->
                        if (!bmp.compress(Bitmap.CompressFormat.PNG, 90, out)) {
                            outFile.delete()
                        }
                    }
                } finally {
                    bmp.recycle()
                }
            } catch (_: Throwable) {
                outFile.delete()
            }
        }
    }

    suspend fun loadRecentCoverThumbnail(uriStr: String): Bitmap? = withContext(Dispatchers.IO) {
        val f = recentThumbFile(uriStr)
        if (!f.isFile || f.length() <= 0L) return@withContext null
        try {
            BitmapFactory.decodeFile(f.absolutePath)
        } catch (_: Throwable) {
            null
        }
    }

    fun resetSavedLastPage(uriStr: String) {
        if (getSavedLastPage(uriStr) <= 0) return
        removeSavedLastPage(uriStr)
        showMessage("Reset saved reading position to page 1")
    }

    fun removeRecentDocument(uriStr: String) {
        val removed = recentDocuments.firstOrNull { it.uriString == uriStr } ?: return
        val savedPage = getSavedLastPage(uriStr)
        val updated = recentDocuments.filterNot { it.uriString == uriStr }
        recentDocuments = updated
        persistRecentDocuments(updated)
        removeSavedLastPage(uriStr)
        showMessage(
            "Removed \"${removed.displayName}\"",
            actionLabel = "Undo",
            onAction = {
                val restored = (listOf(removed) + recentDocuments.filterNot { it.uriString == removed.uriString })
                    .sortedByDescending { it.lastOpenedMs }
                    .take(8)
                recentDocuments = restored
                persistRecentDocuments(restored)
                if (savedPage > 0) saveLastPageForUri(removed.uriString, savedPage)
            }
        )
    }

    fun clearRecentDocuments() {
        val count = recentDocuments.size
        recentDocuments = emptyList()
        prefs.edit()
            .remove("recent_docs_json")
            .remove("last_pages_json")
            .apply()
        try {
            thumbsDir.listFiles()?.forEach { it.delete() }
        } catch (_: Exception) {
        }
        if (count > 0) {
            showMessage("Cleared $count recent document${if (count == 1) "" else "s"}")
        }
    }

    private fun recordRecentDocument(uriStr: String, name: String, size: Long) {
        val updated = (listOf(
            RecentDocumentEntry(uriStr, name, System.currentTimeMillis(), size)
        ) + recentDocuments.filterNot { it.uriString == uriStr }).take(8)
        recentDocuments = updated
        persistRecentDocuments(updated)
    }

    private fun persistRecentDocuments(entries: List<RecentDocumentEntry>) {
        val arr = JSONArray()
        entries.forEach {
            arr.put(
                JSONObject().apply {
                    put("uri", it.uriString)
                    put("name", it.displayName)
                    put("ts", it.lastOpenedMs)
                    put("size", it.fileSizeBytes)
                }
            )
        }
        prefs.edit().putString("recent_docs_json", arr.toString()).apply()
    }

    fun getSavedLastPageForUri(uriStr: String): Int = getSavedLastPage(uriStr)

    private fun getSavedLastPage(uriStr: String): Int {
        val raw = prefs.getString("last_pages_json", null) ?: return 0
        return try {
            JSONObject(raw).optInt(uriStr, 0).coerceAtLeast(0)
        } catch (_: Exception) {
            0
        }
    }

    private fun removeSavedLastPage(uriStr: String) {
        val raw = prefs.getString("last_pages_json", null) ?: return
        try {
            val obj = JSONObject(raw)
            if (obj.has(uriStr)) {
                obj.remove(uriStr)
                prefs.edit().putString("last_pages_json", obj.toString()).apply()
            }
        } catch (_: Exception) {
        }
    }

    private fun saveLastPageForUri(uriStr: String?, pageIndex: Int) {
        if (uriStr.isNullOrBlank()) return
        val raw = prefs.getString("last_pages_json", null)
        val map = LinkedHashMap<String, Int>()
        if (raw != null) {
            try {
                val obj = JSONObject(raw)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    map[k] = obj.optInt(k, 0)
                }
            } catch (_: Exception) {
            }
        }
        val safePage = pageIndex.coerceAtLeast(0)
        if (map[uriStr] == safePage) return
        map.remove(uriStr)
        map[uriStr] = safePage
        while (map.size > 30) {
            val oldest = map.keys.firstOrNull() ?: break
            map.remove(oldest)
        }
        val out = JSONObject()
        map.forEach { (k, v) -> out.put(k, v) }
        prefs.edit().putString("last_pages_json", out.toString()).apply()
    }

    override fun onCleared() {
        super.onCleared()
        workDir.deleteRecursively()
    }
}
