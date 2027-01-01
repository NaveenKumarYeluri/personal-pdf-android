package com.personal.pdfsuite.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.personal.pdfsuite.model.AccentPreset
import com.personal.pdfsuite.model.BottomNavTab
import com.personal.pdfsuite.model.FloatingTextItem
import com.personal.pdfsuite.model.MaskBoxItem
import com.personal.pdfsuite.model.ShapeAnnotationItem
import com.personal.pdfsuite.model.StampKind
import com.personal.pdfsuite.model.StampOverlayItem
import com.personal.pdfsuite.model.PageFitMode
import com.personal.pdfsuite.model.ReviewStatus
import com.personal.pdfsuite.model.StickyNoteItem
import com.personal.pdfsuite.model.ThemeMode
import com.personal.pdfsuite.model.ToolMode
import com.personal.pdfsuite.ui.components.AboutDialog
import com.personal.pdfsuite.ui.components.AddFormFieldDialog
import com.personal.pdfsuite.ui.components.AnnotateBottomSheet
import com.personal.pdfsuite.ui.components.AppLogoBadge
import com.personal.pdfsuite.ui.components.AttachmentsDialog
import com.personal.pdfsuite.ui.components.BatesDialog
import com.personal.pdfsuite.ui.components.CommandPaletteDialog
import com.personal.pdfsuite.ui.components.ComparePdfsDialog
import com.personal.pdfsuite.ui.components.ConfirmCloseDocumentDialog
import com.personal.pdfsuite.ui.components.ConfirmDeletePageDialog
import com.personal.pdfsuite.ui.components.ConfirmRedactionDialog
import com.personal.pdfsuite.ui.components.CropPagesDialog
import com.personal.pdfsuite.ui.components.CustomStampDialog
import com.personal.pdfsuite.ui.components.DeletePagesRangeDialog
import com.personal.pdfsuite.ui.components.ExportRangeDialog
import com.personal.pdfsuite.ui.components.DigitalSignaturesDialog
import com.personal.pdfsuite.ui.components.DocumentLinksDialog
import com.personal.pdfsuite.ui.components.DocumentStatsDialog
import com.personal.pdfsuite.ui.components.ExtractTextDialog
import com.personal.pdfsuite.ui.components.FindReplaceDialog
import com.personal.pdfsuite.ui.components.FloatingTextDialog
import com.personal.pdfsuite.ui.components.FormFillerDialog
import com.personal.pdfsuite.ui.components.HeaderFooterDialog
import com.personal.pdfsuite.ui.components.ImpositionDialog
import com.personal.pdfsuite.ui.components.LayersDialog
import com.personal.pdfsuite.ui.components.MeasureDialog
import com.personal.pdfsuite.ui.components.MergeDialog
import com.personal.pdfsuite.ui.components.MetadataDialog
import com.personal.pdfsuite.ui.components.MirrorPagesDialog
import com.personal.pdfsuite.ui.components.OptimizePdfDialog
import com.personal.pdfsuite.ui.components.OrganizerDialog
import com.personal.pdfsuite.ui.components.OutlineEditorDialog
import com.personal.pdfsuite.ui.components.OverlayPropertiesDialog
import com.personal.pdfsuite.ui.components.PageBackgroundDialog
import com.personal.pdfsuite.ui.components.PageBoxesDialog
import com.personal.pdfsuite.ui.components.PageJumpDialog
import com.personal.pdfsuite.ui.components.PasswordUnlockDialog
import com.personal.pdfsuite.ui.components.PdfPageCanvas
import com.personal.pdfsuite.ui.components.PrintPageRangeDialog
import com.personal.pdfsuite.ui.components.ProtectPdfDialog
import com.personal.pdfsuite.ui.components.QuickCommandItem
import com.personal.pdfsuite.ui.components.ResizePagesDialog
import com.personal.pdfsuite.ui.components.RotateAllPagesDialog
import com.personal.pdfsuite.ui.components.SanitizeDocumentDialog
import com.personal.pdfsuite.ui.components.SearchRedactDialog
import com.personal.pdfsuite.ui.components.SecurityInfoDialog
import com.personal.pdfsuite.ui.components.SignEditBottomSheet
import com.personal.pdfsuite.ui.components.SignPdfPkcs12Dialog
import com.personal.pdfsuite.ui.components.SignatureStudioDialog
import com.personal.pdfsuite.ui.components.SplitDialog
import com.personal.pdfsuite.ui.components.SplitResultsDialog
import com.personal.pdfsuite.ui.components.StickyNoteDialog
import com.personal.pdfsuite.ui.components.ToolsHubBottomSheet
import com.personal.pdfsuite.ui.components.WatermarkDialog
import com.personal.pdfsuite.ui.components.ZoomPresetsDialog
import com.personal.pdfsuite.ui.theme.PdfSuiteTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfSuiteApp(viewModel: PdfSuiteViewModel) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var showOverflowMenu by remember { mutableStateOf(false) }
    var showAnnotateSheet by remember { mutableStateOf(false) }
    var showSignEditSheet by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var showSignatureStudio by remember { mutableStateOf(false) }
    var showOrganizer by remember { mutableStateOf(false) }
    var showWatermarkDialog by remember { mutableStateOf(false) }
    var showPageBackgroundDialog by remember { mutableStateOf(false) }
    var showBatesDialog by remember { mutableStateOf(false) }
    var showHeaderFooterDialog by remember { mutableStateOf(false) }
    var showSplitDialog by remember { mutableStateOf(false) }
    var showMergeDialog by remember { mutableStateOf(false) }
    var showProtectDialog by remember { mutableStateOf(false) }
    var showSecurityInfoDialog by remember { mutableStateOf(false) }
    var showSignPkcs12Dialog by remember { mutableStateOf(false) }
    var showSanitizeDialog by remember { mutableStateOf(false) }
    var showSearchRedactDialog by remember { mutableStateOf(false) }
    var showFindReplaceDialog by remember { mutableStateOf(false) }
    var showCropPagesDialog by remember { mutableStateOf(false) }
    var showDeleteRangeDialog by remember { mutableStateOf(false) }
    var showExportRangeDialog by remember { mutableStateOf(false) }
    var showDocStatsDialog by remember { mutableStateOf(false) }
    var showResizePagesDialog by remember { mutableStateOf(false) }
    var showOptimizePdfDialog by remember { mutableStateOf(false) }
    var showImpositionDialog by remember { mutableStateOf(false) }
    var showMeasureDialog by remember { mutableStateOf(false) }
    var showMirrorPagesDialog by remember { mutableStateOf(false) }
    var showRotateAllDialog by remember { mutableStateOf(false) }
    var showMetadataDialog by remember { mutableStateOf(false) }
    var showLinksDialog by remember { mutableStateOf(false) }
    var showFormFillerDialog by remember { mutableStateOf(false) }
    var showAddFormFieldDialog by remember { mutableStateOf(false) }
    var showCustomStampDialog by remember { mutableStateOf(false) }
    var showPageJumpDialog by remember { mutableStateOf(false) }
    var showZoomPresetsDialog by remember { mutableStateOf(false) }
    var showConfirmRedactions by remember { mutableStateOf(false) }
    var showConfirmClearAllAnns by remember { mutableStateOf(false) }
    var showConfirmDeletePage by remember { mutableStateOf(false) }
    var showConfirmCloseDoc by remember { mutableStateOf(false) }
    var showConfirmReloadDoc by remember { mutableStateOf(false) }
    var showBookmarkPrompt by remember { mutableStateOf(false) }
    var showOutlineEditor by remember { mutableStateOf(false) }
    var renamingBookmark by remember { mutableStateOf<com.personal.pdfsuite.model.OutlineNode?>(null) }
    var showOverlayProperties by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrintRangeDialog by remember { mutableStateOf(false) }
    var showCommandPalette by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.openPdfUri(uri)
        }
    }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { destUri ->
        if (destUri != null) {
            viewModel.writePendingFileToUri(destUri)
        } else {
            viewModel.clearPendingCreateDoc()
        }
    }

    val importSettingsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importSettingsBackup(uri)
        }
    }

    val importFormDataLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importFormDataJson(uri)
        }
    }

    val compareDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.compareWithPdfUri(uri)
        }
    }

    val attachFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.attachFileFromUri(uri)
        }
    }

    val insertImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { imgUri ->
        if (imgUri != null) {
            viewModel.prepareImageForPlacement(imgUri)
        }
    }

    // Trigger SAF CreateDocument when VM stages an output file
    val pendingCreate = viewModel.pendingSaveFileForCreateDoc
    LaunchedEffect(pendingCreate) {
        if (pendingCreate != null) {
            createDocLauncher.launch(viewModel.pendingCreateDocTitle)
        }
    }

    // Snackbar delivery
    val snackMsg = viewModel.snackbarMessage
    val snackActionLabel = viewModel.snackbarActionLabel
    LaunchedEffect(snackMsg, snackActionLabel) {
        if (snackMsg != null) {
            val result = snackbarHostState.showSnackbar(
                message = snackMsg,
                actionLabel = snackActionLabel
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.performSnackbarAction()
            } else {
                viewModel.consumeSnackbar()
            }
        }
    }

    val pageRows = remember(viewModel.pages, viewModel.twoUpMode, viewModel.twoUpCoverPage) {
        val list = viewModel.pages
        if (!viewModel.twoUpMode || list.size <= 1) {
            list.map { listOf(it) }
        } else if (viewModel.twoUpCoverPage) {
            val rows = mutableListOf(listOf(list.first()))
            rows.addAll(list.drop(1).chunked(2))
            rows
        } else {
            list.chunked(2)
        }
    }

    // Programmatic scroll to page
    val scrollEvent = viewModel.scrollToPageEvent
    LaunchedEffect(scrollEvent, pageRows) {
        if (scrollEvent != null && pageRows.isNotEmpty()) {
            val targetPage = scrollEvent.first.coerceIn(0, (viewModel.pages.size - 1).coerceAtLeast(0))
            val targetRow = pageRows.indexOfFirst { row -> row.any { it.pageIndex == targetPage } }.coerceAtLeast(0)
            listState.animateScrollToItem(targetRow)
            viewModel.clearScrollEvent()
        }
    }

    // Keep currentPageIndex synced with visible LazyColumn item (and detect end-of-document)
    val visibleRowState by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()
            val lastPageFullyVisible = lastVisible != null &&
                info.totalItemsCount > 0 &&
                lastVisible.index == info.totalItemsCount - 1 &&
                lastVisible.offset + lastVisible.size <= info.viewportEndOffset
            val reachedEnd = info.totalItemsCount > 0 &&
                listState.canScrollBackward &&
                (!listState.canScrollForward || lastPageFullyVisible)
            listState.firstVisibleItemIndex to reachedEnd
        }
    }
    LaunchedEffect(visibleRowState, pageRows, viewModel.hasDocument) {
        if (viewModel.hasDocument && pageRows.isNotEmpty()) {
            val (firstRow, reachedEnd) = visibleRowState
            val targetPageIdx = if (reachedEnd) {
                viewModel.pages.lastIndex
            } else {
                val row = pageRows.getOrNull(firstRow) ?: return@LaunchedEffect
                row.firstOrNull()?.pageIndex ?: return@LaunchedEffect
            }
            viewModel.updateVisiblePage(targetPageIdx)
        }
    }

    LaunchedEffect(viewModel.hasDocument, viewModel.isSearchOpen, viewModel.toolOptions.activeTool) {
        if (!viewModel.hasDocument || viewModel.isSearchOpen || viewModel.toolOptions.activeTool != ToolMode.READ) {
            isFullscreen = false
        }
    }

    val inFullscreenReader = isFullscreen && viewModel.hasDocument
    val enterFullscreen: () -> Unit = {
        viewModel.selectedOverlayId = null
        viewModel.selectTool(ToolMode.READ)
        viewModel.activeTab = BottomNavTab.READ
        viewModel.closeSearch()
        isFullscreen = true
    }

    BackHandler(enabled = viewModel.isSearchOpen) {
        viewModel.closeSearch()
    }

    BackHandler(enabled = inFullscreenReader) {
        isFullscreen = false
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    DisposableEffect(view, viewModel.keepScreenOn, viewModel.hasDocument) {
        val shouldKeep = viewModel.keepScreenOn && viewModel.hasDocument
        view.keepScreenOn = shouldKeep
        onDispose {
            view.keepScreenOn = false
        }
    }

    PdfSuiteTheme(themeMode = viewModel.themeMode, accentPreset = viewModel.accentPreset) {
        val accentColor = MaterialTheme.colorScheme.primary

        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = drawerState.isOpen || (
                viewModel.hasDocument &&
                    !inFullscreenReader &&
                    !viewModel.toolOptions.activeTool.isDragDrawing
                ),
            drawerContent = {
                AppNavigationDrawerContent(
                    viewModel = viewModel,
                    onClose = { scope.launch { drawerState.close() } },
                    onJumpToPage = { idx ->
                        viewModel.jumpToPage(idx)
                        scope.launch { drawerState.close() }
                    },
                    onOpenPdf = {
                        scope.launch { drawerState.close() }
                        openDocLauncher.launch(arrayOf("application/pdf"))
                    },
                    onNewBlank = {
                        scope.launch { drawerState.close() }
                        viewModel.createBlankDocument()
                    },
                    onLoadSample = {
                        scope.launch { drawerState.close() }
                        viewModel.loadSampleDocument()
                    },
                    onOpenMerge = {
                        scope.launch { drawerState.close() }
                        showMergeDialog = true
                    },
                    onAddBookmark = {
                        showBookmarkPrompt = true
                    },
                    onEditOutline = {
                        scope.launch { drawerState.close() }
                        showOutlineEditor = true
                    },
                    onRenameBookmark = { node ->
                        renamingBookmark = node
                    },
                    onShareAnnotationsSummary = {
                        scope.launch { drawerState.close() }
                        viewModel.shareAnnotationsSummary(context)
                    },
                    onOpenMetadata = {
                        scope.launch { drawerState.close() }
                        showMetadataDialog = true
                    },
                    onExportSettings = {
                    scope.launch { drawerState.close() }
                    viewModel.exportSettingsBackup()
                },
                onImportSettings = {
                    scope.launch { drawerState.close() }
                    importSettingsLauncher.launch(arrayOf("application/json", "*/*"))
                },
                onOpenAbout = {
                        scope.launch { drawerState.close() }
                        showAboutDialog = true
                    },
                onOpenQuickCommands = {
                    scope.launch { drawerState.close() }
                    showCommandPalette = true
                }
                )
            }
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!inFullscreenReader) {
                        TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Filled.Menu, contentDescription = "Navigation Drawer")
                            }
                        },
                        title = {
                            Column(
                                modifier = Modifier.clickable(enabled = viewModel.hasDocument) {
                                    showPageJumpDialog = true
                                }
                            ) {
                                Text(
                                    text = if (viewModel.hasDocument) {
                                        val dirtyPrefix = if (viewModel.isDirty) "* " else ""
                                        "$dirtyPrefix${viewModel.displayName}"
                                    } else {
                                        "Personal PDF Suite"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (viewModel.hasDocument && viewModel.pages.isNotEmpty()) {
                                    val pageNum = viewModel.currentPageIndex + 1
                                    val total = viewModel.pages.size
                                    val currLabel = viewModel.pages.getOrNull(viewModel.currentPageIndex)?.displayLabel().orEmpty()
                                    val labelPart = if (currLabel.isNotEmpty() && currLabel != pageNum.toString()) {
                                        "Page $currLabel ($pageNum of $total)"
                                    } else {
                                        "Page $pageNum of $total"
                                    }
                                    val zoomPct = (viewModel.zoomScale * 100).toInt()
                                    val subtitle = if (total > 1) {
                                        val readPct = (pageNum * 100) / total
                                        "$labelPart ($readPct%) • $zoomPct%"
                                    } else {
                                        "$labelPart • $zoomPct%"
                                    }
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        actions = {
                            if (viewModel.hasDocument) {
                                IconButton(onClick = { viewModel.toggleSearch() }) {
                                    Icon(Icons.Filled.Search, contentDescription = "Search")
                                }
                                if (viewModel.canUndo) {
                                    IconButton(onClick = { viewModel.undo() }) {
                                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                                    }
                                }
                                if (viewModel.canRedo) {
                                    IconButton(onClick = { viewModel.redo() }) {
                                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                                    }
                                }
                                IconButton(onClick = { viewModel.prepareSaveToSourceOrPrompt() }) {
                                    Icon(Icons.Filled.Save, contentDescription = "Save")
                                }
                                Box {
                                    IconButton(onClick = { showOverflowMenu = true }) {
                                        Icon(Icons.Filled.MoreVert, contentDescription = "More")
                                    }
                                    DropdownMenu(
                                        expanded = showOverflowMenu,
                                        onDismissRequest = { showOverflowMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Quick Commands...") },
                                            leadingIcon = { Icon(Icons.Filled.Tune, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                showCommandPalette = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Open Another PDF") },
                                            leadingIcon = { Icon(Icons.Filled.FolderOpen, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                openDocLauncher.launch(arrayOf("application/pdf"))
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Save As...") },
                                            leadingIcon = { Icon(Icons.Filled.SaveAs, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                viewModel.prepareSaveAsPrompt()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Share PDF") },
                                            leadingIcon = { Icon(Icons.Filled.Share, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                viewModel.shareCurrentDocument(context)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Print") },
                                            leadingIcon = { Icon(Icons.Filled.Print, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                viewModel.printCurrentDocument(context)
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Document Properties") },
                                            leadingIcon = { Icon(Icons.Filled.Info, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                showMetadataDialog = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Document Statistics") },
                                            leadingIcon = { Icon(Icons.Filled.Info, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                showDocStatsDialog = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Copy File Info") },
                                            leadingIcon = { Icon(Icons.Filled.ContentCopy, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                if (cm != null) {
                                                    val sizeStr = com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(viewModel.metadata.fileSizeBytes)
                                                    val infoText = buildString {
                                                        appendLine("File: ${viewModel.displayName}")
                                                        val currPage = viewModel.currentPageIndex + 1
                                                        val lbl = viewModel.pages.getOrNull(viewModel.currentPageIndex)?.displayLabel().orEmpty()
                                                        val pageStr = if (lbl.isNotBlank() && lbl != currPage.toString()) "$lbl ($currPage)" else currPage.toString()
                                                        appendLine("Pages: ${viewModel.pages.size} (current: $pageStr)")
                                                        appendLine("Size: $sizeStr")
                                                        appendLine("Encrypted: ${if (viewModel.wasEncrypted) "Yes" else "No"}")
                                                        viewModel.sourceUri?.let { append("URI: $it") }
                                                    }.trimEnd()
                                                    cm.setPrimaryClip(ClipData.newPlainText("PDF File Info", infoText))
                                                    viewModel.showMessage("Copied file info")
                                                }
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(if (viewModel.nightPaperMode) "Standard Paper Mode" else "Night Paper Mode")
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    if (viewModel.nightPaperMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                                    null
                                                )
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                viewModel.toggleNightPaperMode()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(if (viewModel.twoUpMode) "Single-Page Scroll" else "Two-Up Spread View")
                                            },
                                            leadingIcon = { Icon(Icons.Filled.GridView, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                viewModel.toggleTwoUpMode()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(if (viewModel.keepScreenOn) "Allow Screen Sleep" else "Keep Screen On")
                                            },
                                            leadingIcon = { Icon(Icons.Filled.Visibility, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                viewModel.toggleKeepScreenOn()
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Bookmark This Page") },
                                            leadingIcon = { Icon(Icons.Filled.BookmarkAdd, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                showBookmarkPrompt = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Zoom Presets (${(viewModel.zoomScale * 100).toInt()}%)") },
                                            leadingIcon = { Icon(Icons.Filled.ZoomIn, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                showZoomPresetsDialog = true
                                            }
                                        )
                                        if (kotlin.math.abs(viewModel.zoomScale - 1f) > 0.03f) {
                                            DropdownMenuItem(
                                                text = { Text("Reset Zoom (${(viewModel.zoomScale * 100).toInt()}%)") },
                                                leadingIcon = { Icon(Icons.Filled.FitScreen, null) },
                                                onClick = {
                                                    showOverflowMenu = false
                                                    viewModel.adjustZoom(1f)
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("Fullscreen Reader") },
                                            leadingIcon = { Icon(Icons.Filled.Fullscreen, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                enterFullscreen()
                                            }
                                        )
                                        if (viewModel.sourceUri != null) {
                                            DropdownMenuItem(
                                                text = { Text("Reload from Source") },
                                                leadingIcon = { Icon(Icons.Filled.Refresh, null) },
                                                onClick = {
                                                    showOverflowMenu = false
                                                    if (viewModel.isDirty) {
                                                        showConfirmReloadDoc = true
                                                    } else {
                                                        viewModel.reloadFromSource()
                                                    }
                                                }
                                            )
                                        }
                                        HorizontalDivider()
                                        DropdownMenuItem(
                                            text = { Text("Close Document") },
                                            leadingIcon = { Icon(Icons.Filled.Close, null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                if (viewModel.isDirty) {
                                                    showConfirmCloseDoc = true
                                                } else {
                                                    viewModel.closeDocument()
                                                }
                                            }
                                        )
                                    }
                                }
                            } else {
                                IconButton(onClick = { openDocLauncher.launch(arrayOf("application/pdf")) }) {
                                    Icon(Icons.Filled.FolderOpen, contentDescription = "Open PDF")
                                }
                            }
                        }
                    )
                    }
                },
                bottomBar = {
                    if (viewModel.hasDocument && !inFullscreenReader) {
                        NavigationBar {
                            NavigationBarItem(
                                selected = viewModel.activeTab == BottomNavTab.READ &&
                                    viewModel.toolOptions.activeTool == ToolMode.READ,
                                onClick = {
                                    viewModel.activeTab = BottomNavTab.READ
                                    viewModel.selectTool(ToolMode.READ)
                                },
                                icon = { Icon(Icons.Filled.Visibility, contentDescription = "Read") },
                                label = { Text("Read") }
                            )
                            NavigationBarItem(
                                selected = viewModel.activeTab == BottomNavTab.ANNOTATE,
                                onClick = {
                                    viewModel.activeTab = BottomNavTab.ANNOTATE
                                    showAnnotateSheet = true
                                },
                                icon = { Icon(Icons.Filled.Draw, contentDescription = "Annotate") },
                                label = { Text("Annotate") }
                            )
                            NavigationBarItem(
                                selected = viewModel.activeTab == BottomNavTab.SIGN_EDIT,
                                onClick = {
                                    viewModel.activeTab = BottomNavTab.SIGN_EDIT
                                    showSignEditSheet = true
                                },
                                icon = { Icon(Icons.Filled.BorderColor, contentDescription = "Sign & Edit") },
                                label = { Text("Sign & Edit") }
                            )
                            NavigationBarItem(
                                selected = viewModel.activeTab == BottomNavTab.TOOLS,
                                onClick = {
                                    viewModel.activeTab = BottomNavTab.TOOLS
                                    showToolsSheet = true
                                },
                                icon = { Icon(Icons.Filled.Build, contentDescription = "Tools") },
                                label = { Text("Tools") }
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (!viewModel.hasDocument) {
                        HomeWelcomeView(
                            recentDocs = viewModel.recentDocuments,
                            getLastPage0 = { entry -> viewModel.getSavedLastPageForUri(entry.uriString) },
                            loadCoverThumb = { uriStr -> viewModel.loadRecentCoverThumbnail(uriStr) },
                            onOpenPdf = { openDocLauncher.launch(arrayOf("application/pdf")) },
                            onCreateBlank = { viewModel.createBlankDocument() },
                            onLoadSample = { viewModel.loadSampleDocument() },
                            onOpenMerge = { showMergeDialog = true },
                            onOpenRecent = { entry ->
                                viewModel.openPdfUri(Uri.parse(entry.uriString))
                            },
                            onCopyRecentName = { entry ->
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                if (cm != null) {
                                    cm.setPrimaryClip(ClipData.newPlainText("PDF Filename", entry.displayName))
                                    viewModel.showMessage("Copied \"${entry.displayName}\"")
                                }
                            },
                            onCopyRecentUri = { entry ->
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                if (cm != null) {
                                    cm.setPrimaryClip(ClipData.newPlainText("PDF URI", entry.uriString))
                                    viewModel.showMessage("Copied document URI")
                                }
                            },
                            onResetRecentPage = { entry -> viewModel.resetSavedLastPage(entry.uriString) },
                            onRemoveRecent = { entry -> viewModel.removeRecentDocument(entry.uriString) },
                            onClearRecents = { viewModel.clearRecentDocuments() }
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (viewModel.pages.size > 1) {
                                val targetProgress = if (visibleRowState.second) {
                                    1f
                                } else {
                                    ((viewModel.currentPageIndex + 1f) / viewModel.pages.size.toFloat()).coerceIn(0f, 1f)
                                }
                                LinearProgressIndicator(
                                    progress = { targetProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(2.5.dp),
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                            // Inline Search Bar
                            AnimatedVisibility(visible = viewModel.isSearchOpen) {
                                SearchTopPanel(
                                    query = viewModel.searchQuery,
                                    caseSensitive = viewModel.searchCaseSensitive,
                                    wholeWord = viewModel.searchWholeWord,
                                    currentPageIndex = viewModel.currentPageIndex,
                                    matchIndex = viewModel.activeMatchIndex,
                                    matchCount = viewModel.searchMatches.size,
                                    matches = viewModel.searchMatches,
                                    history = viewModel.searchHistory,
                                    onQueryChange = { viewModel.runSearch(it) },
                                    onSubmitSearch = { viewModel.submitCurrentSearch() },
                                    onClearHistory = { viewModel.clearSearchHistory() },
                                    onToggleCase = { viewModel.toggleCaseSensitive() },
                                    onToggleWholeWord = { viewModel.toggleWholeWord() },
                                    onPrev = { viewModel.stepSearchMatch(-1) },
                                    onNext = { viewModel.stepSearchMatch(1) },
                                    onSelectMatch = { viewModel.jumpToSearchMatch(it) },
                                    onClose = { viewModel.closeSearch() }
                                )
                            }

                            // Active Tool Strip
                            AnimatedVisibility(visible = viewModel.toolOptions.activeTool != ToolMode.READ) {
                                ActiveToolBanner(
                                    tool = viewModel.toolOptions.activeTool,
                                    toolOptions = viewModel.toolOptions,
                                    hasRedactions = viewModel.annotations.hasRedactions,
                                    onApplyRedactions = { showConfirmRedactions = true },
                                    onDone = {
                                        viewModel.selectTool(ToolMode.READ)
                                        viewModel.activeTab = BottomNavTab.READ
                                    }
                                )
                            }

                            // Selected Item Action Strip
                            val selectedId = viewModel.selectedOverlayId
                            val selectedOverlay = selectedId?.let { viewModel.findOverlayById(it) }
                            AnimatedVisibility(
                                visible = !inFullscreenReader &&
                                    selectedOverlay != null &&
                                    viewModel.toolOptions.activeTool == ToolMode.READ
                            ) {
                                if (selectedOverlay != null) {
                                    SelectedOverlayBar(
                                        overlay = selectedOverlay,
                                        onEdit = { viewModel.editSelectedOverlay() },
                                        onDecreaseFontSize = { viewModel.adjustSelectedFontSize(-2f) },
                                        onIncreaseFontSize = { viewModel.adjustSelectedFontSize(2f) },
                                        onRotateLeft90 = { viewModel.rotateSelectedOverlay(-90f) },
                                        onRotate90 = { viewModel.rotateSelectedOverlay(90f) },
                                        onResetRotation = { viewModel.resetSelectedStampRotation() },
                                        onDuplicate = { viewModel.duplicateSelectedOverlay() },
                                        canCopyToNextPage = selectedOverlay.pageIndex < viewModel.pages.lastIndex,
                                        onCopyToNextPage = { viewModel.copySelectedOverlayToNextPage() },
                                        onOpenProperties = { showOverlayProperties = true },
                                        onToggleLock = { viewModel.toggleLockSelectedOverlay() },
                                        onDelete = { viewModel.deleteSelectedOverlay() },
                                        onDeselect = { viewModel.selectedOverlayId = null }
                                    )
                                }
                            }

                            // Multi-Page Continuous Viewer + Pinch-to-Zoom
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                val hScroll = rememberScrollState()
                                LaunchedEffect(viewModel.zoomScale <= 1.02f) {
                                    if (viewModel.zoomScale <= 1.02f && hScroll.value > 0) {
                                        hScroll.scrollTo(0)
                                    }
                                }
                                val isDragDrawTool = viewModel.toolOptions.activeTool.isDragDrawing ||
                                    viewModel.toolOptions.activeTool.isTextMarkup

                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(Unit) {
                                            awaitEachGesture {
                                                while (true) {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                    val pressedCount = event.changes.count { it.pressed }
                                                    if (pressedCount >= 2) {
                                                        val zoomChange = event.calculateZoom()
                                                        if (zoomChange.isFinite() && zoomChange > 0f && zoomChange != 1f) {
                                                            viewModel.adjustZoom(viewModel.zoomScale * zoomChange)
                                                            event.changes.forEach { it.consume() }
                                                        }
                                                    }
                                                    if (pressedCount == 0) break
                                                }
                                            }
                                        }
                                ) {
                                    val baseWidthDp = maxWidth
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .horizontalScroll(hScroll, enabled = viewModel.zoomScale > 1.02f)
                                    ) {
                                        LazyColumn(
                                            state = listState,
                                            userScrollEnabled = !isDragDrawTool,
                                            contentPadding = PaddingValues(
                                                start = 10.dp,
                                                end = 10.dp,
                                                top = 12.dp,
                                                bottom = 84.dp
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier
                                                .width(baseWidthDp * viewModel.zoomScale)
                                                .fillMaxHeight()
                                        ) {
                                            items(
                                                items = pageRows,
                                                key = { row -> "row_${viewModel.renderRevision}_${row.joinToString("_") { it.pageIndex.toString() }}" }
                                            ) { row ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    if (viewModel.twoUpMode && row.size == 1 && viewModel.pages.size > 1) {
                                                        Spacer(modifier = Modifier.weight(0.5f))
                                                    }
                                                    row.forEach { page ->
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            val pageMatches = remember(viewModel.searchMatches, page.pageIndex) {
                                                                viewModel.searchMatches.mapIndexedNotNull { idx, m ->
                                                                    if (m.pageIndex == page.pageIndex) idx to m else null
                                                                }
                                                            }
                                                            val pageLinks = remember(viewModel.pageLinks, page.pageIndex) {
                                                                viewModel.pageLinks.filter { it.pageIndex == page.pageIndex }
                                                            }
                                                            PdfPageCanvas(
                                                                pageInfo = page,
                                                                renderRevision = viewModel.renderRevision,
                                                                zoomScale = viewModel.zoomScale,
                                                                nightPaperMode = viewModel.nightPaperMode,
                                                                toolOptions = viewModel.toolOptions,
                                                                annotations = viewModel.annotations,
                                                                pageLinks = pageLinks,
                                                                pageMatches = pageMatches,
                                                                activeMatchIndex = viewModel.activeMatchIndex,
                                                                selectedOverlayId = viewModel.selectedOverlayId,
                                                                accentColor = accentColor,
                                                                renderPage = { pIdx, widthPx ->
                                                                    viewModel.renderPageBitmap(pIdx, widthPx)
                                                                },
                                                                onSelectOverlay = { viewModel.selectedOverlayId = it },
                                                                onClickLink = { link -> viewModel.openLinkHotspot(context, link) },
                                                                onDoubleTapZoom = {
                                                                    viewModel.adjustZoom(if (viewModel.zoomScale > 1.25f) 1f else 2f)
                                                                },
                                                                onCommitStroke = { pIdx, pts -> viewModel.addInkStroke(pIdx, pts) },
                                                                onCommitShape = { pIdx, type, s, e -> viewModel.addShape(pIdx, type, s, e) },
                                                                onCommitMask = { pIdx, isRedact, s, e -> viewModel.addMaskBox(pIdx, isRedact, s, e) },
                                                                onCommitTextMarkup = { pIdx, type, r -> viewModel.addTextMarkupFromDrag(pIdx, type, r) },
                                                                onTapStickyNoteTool = { pIdx, pt -> viewModel.addOrEditStickyNoteAt(pIdx, pt) },
                                                                onOpenStickyNote = { note -> viewModel.editingNote = note },
                                                                onTapTextBoxTool = { pIdx, pt -> viewModel.requestNewTextBoxAt(pIdx, pt) },
                                                                onEditFloatingText = { box -> viewModel.editingTextBox = box },
                                                                onTapStampOrSignatureTool = { pIdx, pt -> viewModel.placeStampAt(pIdx, pt) },
                                                                onEraseNear = { pIdx, pt -> viewModel.eraseNear(pIdx, pt) },
                                                                onBeginOverlayTransform = { viewModel.snapshotForGestureUndo() },
                                                                onMoveOverlay = { id, dx, dy -> viewModel.moveOverlayBy(id, dx, dy) },
                                                                onResizeOverlay = { id, dw, dh -> viewModel.resizeOverlayBy(id, dw, dh) }
                                                            )
                                                        }
                                                    }
                                                    if (viewModel.twoUpMode && row.size == 1 && viewModel.pages.size > 1) {
                                                        Spacer(modifier = Modifier.weight(0.5f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Floating Page Navigation & Zoom Pill (or minimal exit pill in Fullscreen Reader)
                                if (!inFullscreenReader) {
                                    FloatingPageZoomPill(
                                        currentPage = viewModel.currentPageIndex,
                                        totalPages = viewModel.pages.size,
                                        currentPageLabel = viewModel.pages.getOrNull(viewModel.currentPageIndex)?.displayLabel().orEmpty(),
                                        zoomScale = viewModel.zoomScale,
                                        onPrevPage = { viewModel.jumpToPage(viewModel.currentPageIndex - 1) },
                                        onNextPage = { viewModel.jumpToPage(viewModel.currentPageIndex + 1) },
                                        onOpenPageJump = { showPageJumpDialog = true },
                                        onZoomOut = { viewModel.adjustZoom(viewModel.zoomScale - 0.25f) },
                                        onZoomReset = { viewModel.adjustZoom(1f) },
                                        onZoomIn = { viewModel.adjustZoom(viewModel.zoomScale + 0.25f) },
                                        onEnterFullscreen = enterFullscreen,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 12.dp)
                                    )
                                } else {
                                    Surface(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(12.dp),
                                        shape = RoundedCornerShape(20.dp),
                                        tonalElevation = 4.dp,
                                        shadowElevation = 4.dp,
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            IconButton(
                                                onClick = { viewModel.jumpToPage(viewModel.currentPageIndex - 1) },
                                                enabled = viewModel.currentPageIndex > 0,
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                    contentDescription = "Previous page",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            val fsLabel = viewModel.pages.getOrNull(viewModel.currentPageIndex)?.displayLabel().orEmpty()
                                            val fsPageText = if (fsLabel.isNotBlank() && fsLabel != (viewModel.currentPageIndex + 1).toString()) {
                                                "$fsLabel (${viewModel.currentPageIndex + 1}/${viewModel.pages.size.coerceAtLeast(1)})"
                                            } else {
                                                "${viewModel.currentPageIndex + 1} / ${viewModel.pages.size.coerceAtLeast(1)}"
                                            }
                                            Text(
                                                text = fsPageText,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier
                                                    .clickable { showPageJumpDialog = true }
                                                    .padding(horizontal = 4.dp)
                                            )
                                            if (viewModel.pages.size > 1) {
                                                val fsPct = ((viewModel.currentPageIndex + 1) * 100) / viewModel.pages.size
                                                Text(
                                                    text = "$fsPct%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(end = 2.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { viewModel.jumpToPage(viewModel.currentPageIndex + 1) },
                                                enabled = viewModel.currentPageIndex < viewModel.pages.lastIndex,
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = "Next page",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            if (kotlin.math.abs(viewModel.zoomScale - 1f) > 0.03f) {
                                                Text(
                                                    text = "${(viewModel.zoomScale * 100).toInt()}%",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier
                                                        .clickable { viewModel.adjustZoom(1f) }
                                                        .padding(horizontal = 4.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { viewModel.toggleNightPaperMode() },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    if (viewModel.nightPaperMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                                    contentDescription = "Toggle night paper mode",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { isFullscreen = false },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Filled.FullscreenExit,
                                                    contentDescription = "Exit Fullscreen",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Busy Overlay
                    if (viewModel.isBusy) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                tonalElevation = 8.dp,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                    Spacer(Modifier.width(16.dp))
                                    Text(viewModel.busyMessage, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Bottom Sheets & Modal Dialogs ---

        if (showAnnotateSheet) {
            AnnotateBottomSheet(
                toolOptions = viewModel.toolOptions,
                canUndo = viewModel.canUndo,
                canRedo = viewModel.canRedo,
                hasAnnotations = !viewModel.annotations.isEmpty,
                currentPage1Based = viewModel.currentPageIndex + 1,
                hasPageAnnotations = viewModel.annotations.hasAnnotationsOnPage(viewModel.currentPageIndex),
                onSelectTool = { viewModel.selectTool(it) },
                onUpdateColor = { viewModel.updateToolColor(it) },
                onUpdateStrokeWidth = { viewModel.updateStrokeWidth(it) },
                onUpdateOpacity = { viewModel.updateOpacity(it) },
                onUndo = { viewModel.undo() },
                onRedo = { viewModel.redo() },
                onClearPage = { viewModel.clearCurrentPageAnnotations() },
                onClearAll = {
                    if (viewModel.annotations.totalCount >= 3) {
                        showConfirmClearAllAnns = true
                    } else {
                        viewModel.clearAllAnnotations()
                    }
                },
                onDismiss = {
                    showAnnotateSheet = false
                    if (viewModel.toolOptions.activeTool == ToolMode.READ) viewModel.activeTab = BottomNavTab.READ
                }
            )
        }

        if (showSignEditSheet) {
            SignEditBottomSheet(
                toolOptions = viewModel.toolOptions,
                savedSignatures = viewModel.savedSignatures,
                savedStampLabels = viewModel.customStampLabels,
                hasRedactions = viewModel.annotations.hasRedactions,
                formFieldCount = viewModel.formFields.size,
                onOpenSignatureStudio = { showSignatureStudio = true },
                onInsertImage = { insertImageLauncher.launch("image/*") },
                onSelectSignature = { viewModel.selectSignatureForPlacement(it) },
                onSelectStamp = { label, color -> viewModel.selectStamp(label, color) },
                onOpenCustomStamp = { showCustomStampDialog = true },
                onSelectTool = { viewModel.selectTool(it) },
                onApplyRedactions = { showConfirmRedactions = true },
                onOpenFormFiller = { showFormFillerDialog = true },
                onFlattenAll = { viewModel.flattenFormsAndAnnotations() },
                onDismiss = {
                    showSignEditSheet = false
                    if (viewModel.toolOptions.activeTool == ToolMode.READ) viewModel.activeTab = BottomNavTab.READ
                }
            )
        }

        if (showToolsSheet) {
            ToolsHubBottomSheet(
                currentPage1Based = viewModel.currentPageIndex + 1,
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                wasEncrypted = viewModel.wasEncrypted,
                linkCount = viewModel.pageLinks.size,
                onRotateCurrentPage = { viewModel.rotateCurrentPage(90) },
                onInsertBlankAfterCurrent = { viewModel.insertBlankPageAfterCurrent() },
                onDuplicateCurrentPage = { viewModel.duplicateCurrentPage() },
                onExportCurrentPagePdf = { viewModel.exportCurrentPageAsPdf() },
                onDeleteCurrentPage = { showConfirmDeletePage = true },
                onCopyCurrentPageText = { viewModel.copyCurrentPageText(context) },
                onSaveUnencryptedCopy = { viewModel.saveUnencryptedCopy() },
                onOpenOrganizer = { showOrganizer = true },
                onOpenSplit = { showSplitDialog = true },
                onOpenMerge = { showMergeDialog = true },
                onOpenWatermark = { showWatermarkDialog = true },
                onOpenPageBackground = { showPageBackgroundDialog = true },
                onOpenBates = { showBatesDialog = true },
                onOpenHeaderFooter = { showHeaderFooterDialog = true },
                onOpenProtect = { showProtectDialog = true },
                onOpenSecurityInfo = { showSecurityInfoDialog = true },
                onOpenDigitalSignatures = { viewModel.inspectDigitalSignatures() },
                onOpenSignPkcs12 = { showSignPkcs12Dialog = true },
                onOpenSanitize = { showSanitizeDialog = true },
                onOpenSearchRedact = { showSearchRedactDialog = true },
                onOpenFindReplace = { showFindReplaceDialog = true },
                onOpenCompare = { compareDocLauncher.launch(arrayOf("application/pdf")) },
                onOpenPageBoxes = { viewModel.inspectCurrentPageBoxes() },
                onOpenLayers = { viewModel.inspectOcgLayers() },
                onOpenAttachments = { viewModel.inspectAttachments() },
                onOpenCropPages = { showCropPagesDialog = true },
                onOpenDeleteRange = { showDeleteRangeDialog = true },
                onExtractOddPages = { viewModel.extractParityPagesAsPdf(odd1Based = true) },
                onExtractEvenPages = { viewModel.extractParityPagesAsPdf(odd1Based = false) },
                onOpenResizePages = { showResizePagesDialog = true },
                onOpenOptimizePdf = { showOptimizePdfDialog = true },
                onOpenImposition = { showImpositionDialog = true },
                onExportContactSheet = { viewModel.exportContactSheetPdf() },
                onExportGrayscalePdf = { viewModel.exportGrayscalePdf() },
                onOpenMeasurements = { showMeasureDialog = true },
                onOpenMirrorPages = { showMirrorPagesDialog = true },
                onOpenRotateAll = { showRotateAllDialog = true },
                onReversePages = { viewModel.reversePageOrder() },
                onOpenFormAuthoring = { showAddFormFieldDialog = true },
                onOpenMetadata = { showMetadataDialog = true },
                onOpenLinks = { showLinksDialog = true },
                onExportCurrentPagePng = { viewModel.exportCurrentPagePng() },
                onShareCurrentPagePng = { viewModel.shareCurrentPagePng(context) },
                onExportAllPagesPng = { viewModel.exportAllPagesPngZip() },
                onExtractText = { viewModel.extractAllTextPreview() },
                onPrint = { viewModel.printCurrentDocument(context) },
                onPrintCurrentPage = { viewModel.printCurrentPage(context) },
                onOpenPrintRange = { showPrintRangeDialog = true },
                onShare = { viewModel.shareCurrentDocument(context) },
                onSaveAs = { viewModel.prepareSaveAsPrompt() },
                onDismiss = {
                    showToolsSheet = false
                    if (viewModel.toolOptions.activeTool == ToolMode.READ) viewModel.activeTab = BottomNavTab.READ
                }
            )
        }

        if (showSignatureStudio) {
            SignatureStudioDialog(
                savedSignatures = viewModel.savedSignatures,
                onSaveAndPlaceSignature = { bmp, label ->
                    showSignatureStudio = false
                    viewModel.saveAndSelectSignature(bmp, label)
                },
                onSelectSavedSignature = { entry ->
                    showSignatureStudio = false
                    viewModel.selectSignatureForPlacement(entry)
                },
                onDeleteSavedSignature = { viewModel.deleteSavedSignature(it) },
                onDeleteAllSavedSignatures = { viewModel.deleteAllSavedSignatures() },
                onDismiss = { showSignatureStudio = false }
            )
        }

        if (showOrganizer) {
            OrganizerDialog(
                pageCount = viewModel.pages.size,
                pageInfos = viewModel.pages,
                renderThumbnail = { viewModel.renderThumbnailBitmap(it) },
                onApply = { ops ->
                    showOrganizer = false
                    viewModel.applyPageOperations(ops)
                },
                onExtractSelected = { ops ->
                    showOrganizer = false
                    viewModel.extractPagesAsNewPdf(ops)
                },
                onDismiss = { showOrganizer = false }
            )
        }

        if (viewModel.pendingPasswordFile != null) {
            PasswordUnlockDialog(
                fileName = viewModel.pendingPasswordName,
                errorMessage = viewModel.passwordErrorMessage,
                onUnlock = { viewModel.submitUnlockPassword(it) },
                onDismiss = { viewModel.dismissPasswordPrompt() }
            )
        }

        viewModel.editingNote?.let { note ->
            StickyNoteDialog(
                initial = note,
                onSave = { viewModel.saveStickyNote(it) },
                onDismiss = { viewModel.editingNote = null }
            )
        }

        viewModel.editingTextBox?.let { box ->
            FloatingTextDialog(
                initial = box,
                onSave = { viewModel.saveFloatingTextBox(it) },
                onDismiss = {
                    viewModel.editingTextBox = null
                    viewModel.pendingNewTextBoxPosition = null
                }
            )
        }

        if (showCustomStampDialog) {
            CustomStampDialog(
                savedLabels = viewModel.customStampLabels,
                onRemoveSavedLabel = { viewModel.removeCustomStampLabel(it) },
                onConfirm = { label, color ->
                    showCustomStampDialog = false
                    viewModel.saveCustomStampLabel(label)
                    viewModel.selectStamp(label, color)
                },
                onDismiss = { showCustomStampDialog = false }
            )
        }

        if (showPageBackgroundDialog) {
            PageBackgroundDialog(
                onApply = { colorArgb, label ->
                    showPageBackgroundDialog = false
                    viewModel.applyPageBackground(colorArgb, label)
                },
                onDismiss = { showPageBackgroundDialog = false }
            )
        }

        if (showWatermarkDialog) {
            WatermarkDialog(
                onApply = { cfg ->
                    showWatermarkDialog = false
                    viewModel.applyWatermark(cfg)
                },
                onDismiss = { showWatermarkDialog = false }
            )
        }

        if (showHeaderFooterDialog) {
            HeaderFooterDialog(
                onApply = { cfg ->
                    showHeaderFooterDialog = false
                    viewModel.applyHeaderFooter(cfg)
                },
                onDismiss = { showHeaderFooterDialog = false }
            )
        }

        if (showBatesDialog) {
            BatesDialog(
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onApply = { cfg ->
                    showBatesDialog = false
                    viewModel.applyBatesNumbering(cfg)
                },
                onDismiss = { showBatesDialog = false }
            )
        }

        if (showSplitDialog) {
            SplitDialog(
                totalPages = viewModel.pages.size,
                onSplit = { byRanges, spec, n ->
                    showSplitDialog = false
                    viewModel.splitDocument(byRanges, spec, n)
                },
                onDismiss = { showSplitDialog = false }
            )
        }

        if (viewModel.pendingSplitOutputs.isNotEmpty()) {
            SplitResultsDialog(
                outputs = viewModel.pendingSplitOutputs,
                onSaveOutput = { viewModel.triggerSaveSplitFile(it) },
                onShareOutput = { viewModel.shareSingleFile(context, it.file, it.suggestedName) },
                onDismiss = { viewModel.dismissSplitResults() }
            )
        }

        if (showMergeDialog) {
            MergeDialog(
                hasCurrentDocument = viewModel.hasDocument,
                currentDocName = viewModel.displayName,
                resolveName = { viewModel.resolveDisplayName(it) },
                onMerge = { uris, includeCurr ->
                    showMergeDialog = false
                    viewModel.mergePdfUris(uris, includeCurr)
                },
                onDismiss = { showMergeDialog = false }
            )
        }

        if (showProtectDialog) {
            ProtectPdfDialog(
                onProtect = { pw, allowPrint, allowCopy ->
                    showProtectDialog = false
                    viewModel.encryptAndExportPdf(pw, allowPrint, allowCopy)
                },
                onDismiss = { showProtectDialog = false }
            )
        }

        if (showSecurityInfoDialog) {
            SecurityInfoDialog(
                security = viewModel.securityInfo,
                onProtect = { showProtectDialog = true },
                onSaveUnencryptedCopy = { viewModel.saveUnencryptedCopy() },
                onDismiss = { showSecurityInfoDialog = false }
            )
        }

        viewModel.attachmentsPreview?.let { atts ->
            AttachmentsDialog(
                attachments = atts,
                onAttachFile = { attachFileLauncher.launch(arrayOf("*/*")) },
                onExportAttachment = { viewModel.exportAttachment(it) },
                onDeleteAttachment = { viewModel.removeAttachment(it) },
                onDismiss = { viewModel.attachmentsPreview = null }
            )
        }

        viewModel.ocgLayersPreview?.let { layers ->
            LayersDialog(
                layers = layers,
                onApply = { map -> viewModel.applyOcgLayers(map) },
                onDismiss = { viewModel.ocgLayersPreview = null }
            )
        }

        viewModel.compareReport?.let { report ->
            ComparePdfsDialog(
                report = report,
                onJumpToPage = { p -> viewModel.jumpToPage(p) },
                onDismiss = { viewModel.compareReport = null }
            )
        }

        if (showSignPkcs12Dialog) {
            SignPdfPkcs12Dialog(
                onSign = { uri, pw, reason, loc ->
                    showSignPkcs12Dialog = false
                    viewModel.signPdfWithPkcs12(uri, pw, reason, loc)
                },
                onDismiss = { showSignPkcs12Dialog = false }
            )
        }

        viewModel.digitalSignaturesPreview?.let { sigs ->
            DigitalSignaturesDialog(
                signatures = sigs,
                onDismiss = { viewModel.digitalSignaturesPreview = null }
            )
        }

        viewModel.pageBoxesPreview?.let { info ->
            PageBoxesDialog(
                info = info,
                onDismiss = { viewModel.pageBoxesPreview = null }
            )
        }

        if (showFindReplaceDialog) {
            FindReplaceDialog(
                pageTexts = viewModel.pageTexts,
                onReplace = { f, r, cs, ww ->
                    showFindReplaceDialog = false
                    viewModel.findAndReplaceText(f, r, cs, ww)
                },
                onDismiss = { showFindReplaceDialog = false }
            )
        }

        if (showSearchRedactDialog) {
            SearchRedactDialog(
                pageTexts = viewModel.pageTexts,
                onMarkRedactions = { found ->
                    showSearchRedactDialog = false
                    viewModel.markRedactionMatches(found)
                },
                onDismiss = { showSearchRedactDialog = false }
            )
        }

        if (showMeasureDialog) {
            MeasureDialog(
                pages = viewModel.pages,
                shapes = viewModel.annotations.shapes,
                onExportCsv = { scale, unit ->
                    showMeasureDialog = false
                    viewModel.exportMeasurementsCsv(scale, unit)
                },
                onDismiss = { showMeasureDialog = false }
            )
        }

        if (showRotateAllDialog) {
            RotateAllPagesDialog(
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onApply = { deg, scope ->
                    showRotateAllDialog = false
                    viewModel.rotatePagesByScope(deg, scope)
                },
                onDismiss = { showRotateAllDialog = false }
            )
        }

        if (showMirrorPagesDialog) {
            MirrorPagesDialog(
                currentPage1Based = viewModel.currentPageIndex + 1,
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onApply = { horiz, all ->
                    showMirrorPagesDialog = false
                    viewModel.applyMirrorPages(horiz, all)
                },
                onDismiss = { showMirrorPagesDialog = false }
            )
        }

        if (showImpositionDialog) {
            ImpositionDialog(
                onExport = { mode ->
                    showImpositionDialog = false
                    viewModel.exportImposedPdf(mode)
                },
                onDismiss = { showImpositionDialog = false }
            )
        }

        if (showOptimizePdfDialog) {
            OptimizePdfDialog(
                currentSizeBytes = viewModel.metadata.fileSizeBytes,
                onOptimize = { maxDim, quality ->
                    showOptimizePdfDialog = false
                    viewModel.applyOptimizePdf(maxDim, quality)
                },
                onDismiss = { showOptimizePdfDialog = false }
            )
        }

        if (showResizePagesDialog) {
            ResizePagesDialog(
                onResize = { preset ->
                    showResizePagesDialog = false
                    viewModel.applyResizePages(preset)
                },
                onDismiss = { showResizePagesDialog = false }
            )
        }

        if (showCropPagesDialog) {
            CropPagesDialog(
                currentPage1Based = viewModel.currentPageIndex + 1,
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onApply = { cfg ->
                    showCropPagesDialog = false
                    viewModel.applyCropPages(cfg)
                },
                onDismiss = { showCropPagesDialog = false }
            )
        }

        if (showSanitizeDialog) {
            SanitizeDocumentDialog(
                onSanitize = { opts ->
                    showSanitizeDialog = false
                    viewModel.sanitizeDocument(opts)
                },
                onDismiss = { showSanitizeDialog = false }
            )
        }

        if (showPrintRangeDialog) {
            PrintPageRangeDialog(
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                currentPage1Based = viewModel.currentPageIndex + 1,
                onPrint = { rangeSpec ->
                    showPrintRangeDialog = false
                    viewModel.printPageRange(context, rangeSpec)
                },
                onDismiss = { showPrintRangeDialog = false }
            )
        }

        if (showCommandPalette) {
            val commands = remember(
                viewModel.hasDocument,
                viewModel.pages.size,
                viewModel.currentPageIndex,
                viewModel.canUndo,
                viewModel.canRedo,
                viewModel.nightPaperMode,
                viewModel.twoUpMode,
                viewModel.keepScreenOn,
                viewModel.isDirty,
                viewModel.sourceUri,
                viewModel.pageLinks.size,
                viewModel.formFields.size,
                viewModel.outline.size,
                viewModel.customBookmarks.size,
                viewModel.annotations
            ) {
                buildList {
                    add(QuickCommandItem("Search Text", "Find words or phrases in the document") { viewModel.toggleSearch() })
                    if (viewModel.pages.size > 1) {
                        add(QuickCommandItem("Jump to Page...", "Go to a specific page number") { showPageJumpDialog = true })
                    }
                    if (viewModel.annotations.annotatedPageIndices().isNotEmpty()) {
                        add(QuickCommandItem("Jump to Next Annotated Page", "Cycle forward through pages with pending annotations") { viewModel.jumpToAdjacentAnnotatedPage(true) })
                        add(QuickCommandItem("Jump to Previous Annotated Page", "Cycle backward through pages with pending annotations") { viewModel.jumpToAdjacentAnnotatedPage(false) })
                    }
                    add(QuickCommandItem("Bookmark This Page", "Add a custom bookmark on page ${viewModel.currentPageIndex + 1}") { showBookmarkPrompt = true })
                    add(QuickCommandItem("Edit Outline Tree", "Reorder, indent/outdent, rename & edit bookmark pages") { showOutlineEditor = true })
                    add(QuickCommandItem("Fullscreen Reader", "Hide bars for distraction-free reading") { enterFullscreen() })
                    add(QuickCommandItem(if (viewModel.nightPaperMode) "Standard Paper Mode" else "Night Paper Mode", "Toggle inverted dark reading paper") { viewModel.toggleNightPaperMode() })
                    add(QuickCommandItem("Fit Width", "Default zoom to page width") { viewModel.updatePageFitMode(PageFitMode.FIT_WIDTH) })
                    add(QuickCommandItem("Zoom Presets...", "Jump directly to 60%–300% zoom") { showZoomPresetsDialog = true })
                    add(QuickCommandItem("Fit Page", "Zoom out to see full page height") { viewModel.updatePageFitMode(PageFitMode.FIT_PAGE) })
                    add(QuickCommandItem("Actual Size (100%)", "Set reading scale to 125%") { viewModel.updatePageFitMode(PageFitMode.ACTUAL_SIZE) })
                    add(QuickCommandItem(if (viewModel.twoUpMode) "Single-Page View" else "Two-Up Spread View", "Toggle side-by-side two-page spreads") { viewModel.toggleTwoUpMode() })
                    add(QuickCommandItem(if (viewModel.keepScreenOn) "Allow Screen Sleep" else "Keep Screen On", "Prevent screen timeout while reading") { viewModel.toggleKeepScreenOn() })
                    if (viewModel.canUndo) add(QuickCommandItem("Undo", "Revert last annotation change") { viewModel.undo() })
                    if (viewModel.canRedo) add(QuickCommandItem("Redo", "Reapply undone annotation change") { viewModel.redo() })
                    add(QuickCommandItem("Visual Page Organizer", "Reorder, rotate, duplicate, blank, extract & delete pages") { showOrganizer = true })
                    add(QuickCommandItem("Split PDF", "Split by ranges or every N pages") { showSplitDialog = true })
                    add(QuickCommandItem("Merge PDFs", "Combine multiple PDF documents") { showMergeDialog = true })
                    add(QuickCommandItem("Add Watermark", "Diagonal or horizontal text watermark") { showWatermarkDialog = true })
                    add(QuickCommandItem("Page Background Tint", "Prepend Cream, Gray, Mint, or White background") { showPageBackgroundDialog = true })
                    add(QuickCommandItem("Page Numbers / Bates", "Header or footer page numbering") { showBatesDialog = true })
                    add(QuickCommandItem("Header & Footer", "Left/center/right header and footer text") { showHeaderFooterDialog = true })
                    if (viewModel.formFields.isNotEmpty()) {
                        add(QuickCommandItem("Fill Form Fields (${viewModel.formFields.size})", "Edit interactive AcroForm fields") { showFormFillerDialog = true })
                    }
                    add(QuickCommandItem("Add Form Field", "Author a new Text or CheckBox AcroForm field") { showAddFormFieldDialog = true })
                    add(QuickCommandItem("Document Properties", "View or edit PDF metadata & stats") { showMetadataDialog = true })
                    if (viewModel.pageLinks.isNotEmpty()) {
                        add(QuickCommandItem("Document Links (${viewModel.pageLinks.size})", "Browse, open, or copy links") { showLinksDialog = true })
                    }
                    add(QuickCommandItem("Extract Full Text", "View, copy, save, or share text") { viewModel.extractAllTextPreview() })
                    add(QuickCommandItem("Export Page as PNG", "Save current page as high-DPI PNG") { viewModel.exportCurrentPagePng() })
                    add(QuickCommandItem("Export All Pages (PNG ZIP)", "Save all pages as PNG images in ZIP") { viewModel.exportAllPagesPngZip() })
                    add(QuickCommandItem("Print Document", "Send full document to Android Print") { viewModel.printCurrentDocument(context) })
                    if (viewModel.pages.size > 1) {
                        add(QuickCommandItem("Print Current Page", "Print only page ${viewModel.currentPageIndex + 1}") { viewModel.printCurrentPage(context) })
                        add(QuickCommandItem("Print Page Range...", "Print specific pages or ranges") { showPrintRangeDialog = true })
                    }
                    add(QuickCommandItem("Protect PDF (AES-256)", "Encrypt copy with password & permissions") { showProtectDialog = true })
                    add(QuickCommandItem("Security & Permissions", "Inspect encryption and permission flags") { showSecurityInfoDialog = true })
                    add(QuickCommandItem("Digital Signatures", "Inspect /Sig fields, signer details & byte ranges") { viewModel.inspectDigitalSignatures() })
                    add(QuickCommandItem("Sign PDF (PKCS#12 .pfx)", "Digitally sign offline with a .pfx/.p12 certificate") { showSignPkcs12Dialog = true })
                    add(QuickCommandItem("Sanitize Document", "Strip metadata, scripts, attachments or annotations") { showSanitizeDialog = true })
                    add(QuickCommandItem("Search & Redact Patterns", "Find emails, phones, URLs, SSNs or custom regex") { showSearchRedactDialog = true })
                    add(QuickCommandItem("Find & Replace Text", "Whiteout and replace matched text with overlays") { showFindReplaceDialog = true })
                    add(QuickCommandItem("Compare with Another PDF", "Page-by-page text diff summary") { compareDocLauncher.launch(arrayOf("application/pdf")) })
                    add(QuickCommandItem("Page Boxes Inspector", "Inspect MediaBox, CropBox, Bleed/Trim/Art boxes") { viewModel.inspectCurrentPageBoxes() })
                    add(QuickCommandItem("PDF Layers (OCG)", "Toggle optional content group visibility") { viewModel.inspectOcgLayers() })
                    add(QuickCommandItem("Embedded Attachments", "Inspect, attach, extract, or delete files") { viewModel.inspectAttachments() })
                    add(QuickCommandItem("Crop Pages", "Trim margins or reset CropBox to MediaBox") { showCropPagesDialog = true })
                    if (viewModel.pages.size > 1) {
                        add(QuickCommandItem("Delete Pages by Range", "Batch delete specific pages or ranges") { showDeleteRangeDialog = true })
                        add(QuickCommandItem("Export Page Range as PDF", "Save selected pages (e.g. 1-3, 5) as one PDF") { showExportRangeDialog = true })
                        add(QuickCommandItem("Extract Odd Pages", "Export pages 1, 3, 5... as a new PDF") { viewModel.extractParityPagesAsPdf(true) })
                        add(QuickCommandItem("Extract Even Pages", "Export pages 2, 4, 6... as a new PDF") { viewModel.extractParityPagesAsPdf(false) })
                    }
                    add(QuickCommandItem("Resize / Scale Pages", "Normalize pages to A4, Letter, Legal or A5") { showResizePagesDialog = true })
                    add(QuickCommandItem("Optimize / Compress PDF", "Downsample embedded images to shrink size") { showOptimizePdfDialog = true })
                    add(QuickCommandItem("Booklet & N-Up Export", "Export 2-Up, 4-Up, or folded booklet PDF") { showImpositionDialog = true })
                    add(QuickCommandItem("Contact Sheet PDF (3×4)", "Export labeled thumbnail overview grid PDF") { viewModel.exportContactSheetPdf() })
                    add(QuickCommandItem("Export Grayscale PDF", "Save black-and-white PDF copy for printing") { viewModel.exportGrayscalePdf() })
                    add(QuickCommandItem("Measure Shapes (2D CSV)", "Calculate calibrated distances/areas and export CSV") { showMeasureDialog = true })
                    add(QuickCommandItem("Mirror / Flip Pages", "Flip pages horizontally or vertically") { showMirrorPagesDialog = true })
                    add(QuickCommandItem("Rotate Multiple Pages", "Rotate all, odd, or even pages by ±90° or 180°") { showRotateAllDialog = true })
                    add(QuickCommandItem("Rotate Current Page 90° CW", "Rotate page ${viewModel.currentPageIndex + 1} clockwise") { viewModel.rotateCurrentPage(90) })
                    add(QuickCommandItem("Rotate Current Page 90° CCW", "Rotate page ${viewModel.currentPageIndex + 1} counter-clockwise") { viewModel.rotateCurrentPage(-90) })
                    add(QuickCommandItem("Rotate Current Page 180°", "Flip upside-down page ${viewModel.currentPageIndex + 1} upright") { viewModel.rotateCurrentPage(180) })
                    if (viewModel.pages.size > 1) {
                        add(QuickCommandItem("Reverse Page Order", "Reorder document from last page to first") { viewModel.reversePageOrder() })
                    }
                    add(QuickCommandItem("Insert Blank Page at Start", "Prepend a blank A4 cover page") { viewModel.insertBlankPageAtStart() })
                    add(QuickCommandItem("Insert Blank Page Before Current", "Insert a blank A4 page before page ${viewModel.currentPageIndex + 1}") { viewModel.insertBlankPageBeforeCurrent() })
                    add(QuickCommandItem("Insert Blank Page at End", "Append a blank A4 page") { viewModel.insertBlankPageAtEnd() })
                    add(QuickCommandItem("Duplicate Current Page", "Insert a copy of page ${viewModel.currentPageIndex + 1} right after it") { viewModel.duplicateCurrentPage() })
                    add(QuickCommandItem("Export Current Page as PDF", "Save page ${viewModel.currentPageIndex + 1} alone as a new PDF") { viewModel.exportCurrentPageAsPdf() })
                    add(QuickCommandItem("Export Current Page as PNG", "Save page ${viewModel.currentPageIndex + 1} as a high-DPI image") { viewModel.exportCurrentPagePng() })
                    add(QuickCommandItem("Print Current Page", "Send page ${viewModel.currentPageIndex + 1} to Android Print") { viewModel.printCurrentPage(context) })
                    if (viewModel.currentPageIndex > 0) {
                        add(QuickCommandItem("Move Current Page Earlier", "Swap page ${viewModel.currentPageIndex + 1} with page ${viewModel.currentPageIndex}") { viewModel.moveCurrentPage(-1) })
                    }
                    if (viewModel.currentPageIndex < viewModel.pages.lastIndex) {
                        add(QuickCommandItem("Move Current Page Later", "Swap page ${viewModel.currentPageIndex + 1} with page ${viewModel.currentPageIndex + 2}") { viewModel.moveCurrentPage(1) })
                    }
                    if (viewModel.pages.size > 1) {
                        add(QuickCommandItem("Remove Blank Pages", "Detect and remove empty pages automatically") { viewModel.removeBlankPages() })
                    }
                    add(QuickCommandItem("Document Statistics", "Pages, sizes, words, links, forms & annotations") { showDocStatsDialog = true })
                    if (viewModel.customBookmarks.isNotEmpty() || viewModel.outline.isNotEmpty()) {
                        val allToc = (viewModel.outline + viewModel.customBookmarks).sortedBy { it.pageIndex }
                        val firstToc = allToc.first()
                        val lastToc = allToc.last()
                        add(QuickCommandItem("Jump to First Bookmark", "${firstToc.title} (p. ${firstToc.pageIndex + 1})") { viewModel.jumpToPage(firstToc.pageIndex) })
                        if (lastToc.pageIndex != firstToc.pageIndex) {
                            add(QuickCommandItem("Jump to Last Bookmark", "${lastToc.title} (p. ${lastToc.pageIndex + 1})") { viewModel.jumpToPage(lastToc.pageIndex) })
                        }
                    }
                    add(QuickCommandItem("Save As...", "Save a copy via Storage Access Framework") { viewModel.prepareSaveAsPrompt() })
                    add(QuickCommandItem("Share PDF", "Send document via Android Share sheet") { viewModel.shareCurrentDocument(context) })
                    if (viewModel.sourceUri != null) {
                        add(QuickCommandItem("Reload from Source", "Re-read document from storage URI") {
                            if (viewModel.isDirty) showConfirmReloadDoc = true else viewModel.reloadFromSource()
                        })
                    }
                }
            }
            CommandPaletteDialog(
                commands = commands,
                onDismiss = { showCommandPalette = false }
            )
        }

        if (showMetadataDialog) {
            val stats = remember(viewModel.pageTexts) {
                com.personal.pdfsuite.model.DocumentTextStats.fromPageTexts(viewModel.pageTexts.map { it.plainText })
            }
            MetadataDialog(
                metadata = viewModel.metadata,
                suggestedTitle = com.personal.pdfsuite.pdf.PdfFileNames.stripPdfExtension(viewModel.displayName, ""),
                wordCount = stats.wordCount,
                charCount = stats.charCount,
                linkCount = viewModel.pageLinks.size,
                onSave = { updated ->
                    showMetadataDialog = false
                    viewModel.updateMetadata(updated)
                },
                onDismiss = { showMetadataDialog = false }
            )
        }

        if (showLinksDialog) {
            DocumentLinksDialog(
                links = viewModel.pageLinks,
                onClickLink = { link ->
                    if (link.targetPageIndex != null) {
                        showLinksDialog = false
                    }
                    viewModel.openLinkHotspot(context, link)
                },
                onDismiss = { showLinksDialog = false }
            )
        }

        if (showAddFormFieldDialog) {
            AddFormFieldDialog(
                currentPage1Based = viewModel.currentPageIndex + 1,
                onAdd = { name, isChk, req, tip, def ->
                    showAddFormFieldDialog = false
                    viewModel.addFormField(name, isChk, req, tip, def)
                },
                onDismiss = { showAddFormFieldDialog = false }
            )
        }

        if (showFormFillerDialog) {
            FormFillerDialog(
                fields = viewModel.formFields,
                onExportJson = { current -> viewModel.exportFormDataJson(current) },
                onImportJson = {
                    showFormFillerDialog = false
                    importFormDataLauncher.launch(arrayOf("application/json", "*/*"))
                },
                onUpdateFieldProperties = { updated -> viewModel.updateFormFieldProperties(updated) },
                onSaveFields = { updated ->
                    showFormFillerDialog = false
                    viewModel.updateFormFields(updated)
                },
                onDismiss = { showFormFillerDialog = false }
            )
        }

        viewModel.extractedTextPreview?.let { txt ->
            ExtractTextDialog(
                extractedText = txt,
                onSaveTxt = {
                    viewModel.extractedTextPreview = null
                    viewModel.saveExtractedTextAsTxt(it)
                },
                onSaveMarkdown = {
                    viewModel.extractedTextPreview = null
                    viewModel.saveExtractedTextAsMarkdown()
                },
                onShareTxt = { viewModel.shareExtractedText(context, it) },
                onDismiss = { viewModel.extractedTextPreview = null }
            )
        }

        if (showZoomPresetsDialog) {
            ZoomPresetsDialog(
                currentZoom = viewModel.zoomScale,
                onSelectZoom = { z ->
                    showZoomPresetsDialog = false
                    viewModel.adjustZoom(z)
                },
                onDismiss = { showZoomPresetsDialog = false }
            )
        }

        if (showPageJumpDialog) {
            PageJumpDialog(
                currentPage1Based = viewModel.currentPageIndex + 1,
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onJump = { idx ->
                    showPageJumpDialog = false
                    viewModel.jumpToPage(idx)
                },
                onDismiss = { showPageJumpDialog = false }
            )
        }

        if (showConfirmRedactions) {
            val count = viewModel.annotations.masks.count { it.isRedaction }
            ConfirmRedactionDialog(
                redactionCount = count,
                onConfirm = {
                    showConfirmRedactions = false
                    viewModel.applyRedactionsPermanently()
                },
                onDismiss = { showConfirmRedactions = false }
            )
        }

        if (showConfirmClearAllAnns) {
            AlertDialog(
                onDismissRequest = { showConfirmClearAllAnns = false },
                title = { Text("Clear All Annotations?") },
                text = {
                    Text("Remove all ${viewModel.annotations.totalCount} pending annotations? You can still restore them with Undo.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showConfirmClearAllAnns = false
                            viewModel.clearAllAnnotations()
                        }
                    ) { Text("Clear All") }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmClearAllAnns = false }) { Text("Cancel") }
                }
            )
        }

        if (showDeleteRangeDialog) {
            DeletePagesRangeDialog(
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onDeleteRange = { spec ->
                    showDeleteRangeDialog = false
                    viewModel.deletePagesByRange(spec)
                },
                onDismiss = { showDeleteRangeDialog = false }
            )
        }
        if (showExportRangeDialog) {
            ExportRangeDialog(
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onExportRange = { spec ->
                    showExportRangeDialog = false
                    viewModel.exportPageRangeAsPdf(spec)
                },
                onDismiss = { showExportRangeDialog = false }
            )
        }
        if (showDocStatsDialog) {
            val stats = remember(viewModel.pageTexts) {
                com.personal.pdfsuite.model.DocumentTextStats.fromPageTexts(viewModel.pageTexts.map { it.plainText })
            }
            val sizesSummary = remember(viewModel.pages) {
                val distinct = viewModel.pages.map {
                    "${it.visualWidthPt.toInt()}×${it.visualHeightPt.toInt()} pt"
                }.distinct()
                when {
                    distinct.isEmpty() -> "-"
                    distinct.size == 1 -> distinct.first()
                    else -> "Mixed (${distinct.size} sizes)"
                }
            }
            val currentPageWords = remember(viewModel.pageTexts, viewModel.currentPageIndex) {
                val txt = viewModel.pageTexts.firstOrNull { it.pageIndex == viewModel.currentPageIndex }?.plainText.orEmpty()
                com.personal.pdfsuite.model.DocumentTextStats.fromPageTexts(listOf(txt)).wordCount
            }
            val remainingWords = remember(viewModel.pageTexts, viewModel.currentPageIndex) {
                val rem = viewModel.pageTexts.filter { it.pageIndex > viewModel.currentPageIndex }.map { it.plainText }
                com.personal.pdfsuite.model.DocumentTextStats.fromPageTexts(rem).wordCount
            }
            val orientationSummary = remember(viewModel.pages) {
                val land = viewModel.pages.count { it.visualWidthPt > it.visualHeightPt }
                val port = viewModel.pages.size - land
                when {
                    viewModel.pages.isEmpty() -> "-"
                    land == 0 -> "$port Portrait"
                    port == 0 -> "$land Landscape"
                    else -> "$port Portrait, $land Landscape"
                }
            }
            DocumentStatsDialog(
                fileName = viewModel.displayName,
                pageCount = viewModel.pages.size,
                currentPage1Based = viewModel.currentPageIndex + 1,
                currentPageWordCount = currentPageWords,
                remainingWordCount = remainingWords,
                pageSizesSummary = sizesSummary,
                orientationSummary = orientationSummary,
                fileSizeBytes = viewModel.metadata.fileSizeBytes,
                wordCount = stats.wordCount,
                charCount = stats.charCount,
                readingMinutes = stats.estimatedReadingMinutes,
                linkCount = viewModel.pageLinks.size,
                outlineCount = viewModel.outline.size,
                bookmarkCount = viewModel.customBookmarks.size,
                formFieldCount = viewModel.formFields.size,
                pendingAnnotationCount = remember(viewModel.annotations) { viewModel.annotations.summaryItems().size },
                wasEncrypted = viewModel.wasEncrypted,
                onDismiss = { showDocStatsDialog = false }
            )
        }

        if (showConfirmDeletePage) {
            ConfirmDeletePageDialog(
                page1Based = viewModel.currentPageIndex + 1,
                onConfirm = {
                    showConfirmDeletePage = false
                    viewModel.deleteCurrentPage()
                },
                onDismiss = { showConfirmDeletePage = false }
            )
        }

        if (showConfirmReloadDoc) {
            AlertDialog(
                onDismissRequest = { showConfirmReloadDoc = false },
                title = { Text("Reload from Source?") },
                text = {
                    Text("Reloading will discard unsaved edits and re-read \"${viewModel.displayName}\" from storage.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showConfirmReloadDoc = false
                            viewModel.reloadFromSource()
                        }
                    ) { Text("Reload") }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmReloadDoc = false }) { Text("Cancel") }
                }
            )
        }

        if (showConfirmCloseDoc) {
            ConfirmCloseDocumentDialog(
                documentName = viewModel.displayName,
                onSaveAndKeepOpen = {
                    showConfirmCloseDoc = false
                    viewModel.prepareSaveToSourceOrPrompt()
                },
                onDiscardAndClose = {
                    showConfirmCloseDoc = false
                    viewModel.closeDocument()
                },
                onDismiss = { showConfirmCloseDoc = false }
            )
        }

        if (showOutlineEditor) {
            OutlineEditorDialog(
                initialNodes = viewModel.outline + viewModel.customBookmarks,
                currentPageIndex = viewModel.currentPageIndex,
                totalPages = viewModel.pages.size.coerceAtLeast(1),
                onApply = { nodes ->
                    showOutlineEditor = false
                    viewModel.applyOutlineEdits(nodes)
                },
                onDismiss = { showOutlineEditor = false }
            )
        }

        if (showBookmarkPrompt) {
            var bmTitle by remember { mutableStateOf("Page ${viewModel.currentPageIndex + 1} Bookmark") }
            AlertDialog(
                onDismissRequest = { showBookmarkPrompt = false },
                title = { Text("Add Bookmark") },
                text = {
                    OutlinedTextField(
                        value = bmTitle,
                        onValueChange = { bmTitle = it },
                        label = { Text("Bookmark Label") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                viewModel.addCustomBookmark(bmTitle, viewModel.currentPageIndex)
                                showBookmarkPrompt = false
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.addCustomBookmark(bmTitle, viewModel.currentPageIndex)
                        showBookmarkPrompt = false
                    }) { Text("Add") }
                },
                dismissButton = {
                    TextButton(onClick = { showBookmarkPrompt = false }) { Text("Cancel") }
                }
            )
        }

        renamingBookmark?.let { target ->
            var bmTitle by remember(target.id) { mutableStateOf(target.title) }
            AlertDialog(
                onDismissRequest = { renamingBookmark = null },
                title = { Text("Rename Bookmark") },
                text = {
                    OutlinedTextField(
                        value = bmTitle,
                        onValueChange = { bmTitle = it },
                        label = { Text("Bookmark Label") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (bmTitle.isNotBlank()) {
                                    viewModel.renameCustomBookmark(target.id, bmTitle)
                                    renamingBookmark = null
                                }
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(
                        enabled = bmTitle.isNotBlank(),
                        onClick = {
                            viewModel.renameCustomBookmark(target.id, bmTitle)
                            renamingBookmark = null
                        }
                    ) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { renamingBookmark = null }) { Text("Cancel") }
                }
            )
        }

        if (showAboutDialog) {
            AboutDialog(onDismiss = { showAboutDialog = false })
        }

        if (showOverlayProperties) {
            val activeSelected = viewModel.selectedOverlayId?.let { viewModel.findOverlayById(it) }
            if (activeSelected != null) {
                OverlayPropertiesDialog(
                    overlay = activeSelected,
                    onApply = { color, opacity, stroke, rot, fontSize ->
                        showOverlayProperties = false
                        viewModel.updateSelectedOverlayProperties(color, opacity, stroke, rot, fontSize)
                    },
                    onBringToFront = { viewModel.bringSelectedToFront() },
                    onSendToBack = { viewModel.sendSelectedToBack() },
                    onDismiss = { showOverlayProperties = false }
                )
            } else {
                showOverlayProperties = false
            }
        }
    }
}

@Composable
private fun HomeWelcomeView(
    recentDocs: List<com.personal.pdfsuite.model.RecentDocumentEntry>,
    getLastPage0: (com.personal.pdfsuite.model.RecentDocumentEntry) -> Int = { 0 },
    loadCoverThumb: suspend (String) -> Bitmap? = { null },
    onOpenPdf: () -> Unit,
    onCreateBlank: () -> Unit,
    onLoadSample: () -> Unit,
    onOpenMerge: () -> Unit,
    onOpenRecent: (com.personal.pdfsuite.model.RecentDocumentEntry) -> Unit,
    onCopyRecentName: (com.personal.pdfsuite.model.RecentDocumentEntry) -> Unit,
    onCopyRecentUri: (com.personal.pdfsuite.model.RecentDocumentEntry) -> Unit,
    onResetRecentPage: (com.personal.pdfsuite.model.RecentDocumentEntry) -> Unit = {},
    onRemoveRecent: (com.personal.pdfsuite.model.RecentDocumentEntry) -> Unit,
    onClearRecents: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppLogoBadge(size = 48.dp, cornerRadius = 14.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Personal PDF Suite",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Private, offline mobile PDF editor & signer",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = onOpenPdf, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.FolderOpen, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open PDF Document")
                }
                if (recentDocs.isNotEmpty()) {
                    val latest = recentDocs.first()
                    val latestPage = getLastPage0(latest)
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { onOpenRecent(latest) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val resumeSuffix = if (latestPage > 0) " • p. ${latestPage + 1}" else ""
                        Text(
                            text = "Resume: ${latest.displayName}$resumeSuffix",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onCreateBlank, modifier = Modifier.weight(1f)) {
                        Icon(Icons.AutoMirrored.Filled.NoteAdd, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Blank A4", maxLines = 1)
                    }
                    OutlinedButton(onClick = onOpenMerge, modifier = Modifier.weight(1f)) {
                        Icon(Icons.AutoMirrored.Filled.CallMerge, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Merge", maxLines = 1)
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onLoadSample, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Load Interactive Sample PDF")
                }
            }
        }

        if (recentDocs.isNotEmpty()) {
            var recentFilter by remember { mutableStateOf("") }
            var confirmClearRecents by remember { mutableStateOf(false) }
            if (confirmClearRecents) {
                AlertDialog(
                    onDismissRequest = { confirmClearRecents = false },
                    title = { Text("Clear Recent Documents?") },
                    text = { Text("Remove all ${recentDocs.size} recent documents and saved reading positions?") },
                    confirmButton = {
                        Button(onClick = {
                            confirmClearRecents = false
                            onClearRecents()
                        }) { Text("Clear") }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmClearRecents = false }) { Text("Cancel") }
                    }
                )
            }
            val filteredRecents = remember(recentDocs, recentFilter) {
                val q = recentFilter.trim()
                if (q.isEmpty()) recentDocs
                else recentDocs.filter { it.displayName.contains(q, ignoreCase = true) }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recent Documents (${recentDocs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (recentDocs.size >= 2) {
                    val ctx = LocalContext.current
                    TextButton(onClick = {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (cm != null) {
                            val listText = recentDocs.joinToString("\n") { it.displayName }
                            cm.setPrimaryClip(ClipData.newPlainText("Recent PDF Names", listText))
                        }
                    }) {
                        Text("Copy")
                    }
                }
                TextButton(onClick = {
                    if (recentDocs.size >= 4) {
                        confirmClearRecents = true
                    } else {
                        onClearRecents()
                    }
                }) {
                    Text("Clear")
                }
            }
            if (recentDocs.size >= 4) {
                OutlinedTextField(
                    value = recentFilter,
                    onValueChange = { recentFilter = it },
                    placeholder = { Text("Filter recent PDFs...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = if (recentFilter.isNotEmpty()) {
                        {
                            IconButton(onClick = { recentFilter = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear filter")
                            }
                        }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (filteredRecents.isEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "No matching recent documents",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { recentFilter = "" }) {
                        Text("Clear Filter")
                    }
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column {
                        filteredRecents.forEachIndexed { idx, entry ->
                            var savedPage0 by remember(entry.uriString) { mutableIntStateOf(getLastPage0(entry)) }
                            ListItem(
                                headlineContent = {
                                    Text(entry.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                },
                                supportingContent = {
                                    val sizeLabel = com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(entry.fileSizeBytes)
                                    val pagePart = if (savedPage0 > 0) " • p. ${savedPage0 + 1}" else ""
                                    Text(
                                        "$sizeLabel$pagePart • ${dateFmt.format(Date(entry.lastOpenedMs))}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingContent = {
                                    var cover by remember(entry.uriString) { mutableStateOf<ImageBitmap?>(null) }
                                    LaunchedEffect(entry.uriString) {
                                        cover = loadCoverThumb(entry.uriString)?.asImageBitmap()
                                    }
                                    val bmp = cover
                                    if (bmp != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 34.dp, height = 44.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.White)
                                        ) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = entry.displayName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    } else {
                                        Icon(Icons.Filled.Description, null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                trailingContent = {
                                    var showMenu by remember(entry.uriString) { mutableStateOf(false) }
                                    Box {
                                        IconButton(onClick = { showMenu = true }) {
                                            Icon(Icons.Filled.MoreVert, contentDescription = "More actions")
                                        }
                                        DropdownMenu(
                                            expanded = showMenu,
                                            onDismissRequest = { showMenu = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Open") },
                                                leadingIcon = { Icon(Icons.Filled.FolderOpen, null) },
                                                onClick = {
                                                    showMenu = false
                                                    onOpenRecent(entry)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Copy Name") },
                                                leadingIcon = { Icon(Icons.Filled.ContentCopy, null) },
                                                onClick = {
                                                    showMenu = false
                                                    onCopyRecentName(entry)
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Copy URI") },
                                                leadingIcon = { Icon(Icons.Filled.Link, null) },
                                                onClick = {
                                                    showMenu = false
                                                    onCopyRecentUri(entry)
                                                }
                                            )
                                            if (savedPage0 > 0) {
                                                DropdownMenuItem(
                                                    text = { Text("Reset to Page 1") },
                                                    leadingIcon = { Icon(Icons.Filled.Refresh, null) },
                                                    onClick = {
                                                        showMenu = false
                                                        savedPage0 = 0
                                                        onResetRecentPage(entry)
                                                    }
                                                )
                                            }
                                            HorizontalDivider()
                                            DropdownMenuItem(
                                                text = { Text("Remove") },
                                                leadingIcon = { Icon(Icons.Filled.Delete, null) },
                                                onClick = {
                                                    showMenu = false
                                                    onRemoveRecent(entry)
                                                }
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.clickable { onOpenRecent(entry) }
                            )
                            if (idx < filteredRecents.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchTopPanel(
    query: String,
    caseSensitive: Boolean,
    wholeWord: Boolean,
    currentPageIndex: Int = -1,
    matchIndex: Int,
    matchCount: Int,
    matches: List<com.personal.pdfsuite.model.SearchMatch>,
    history: List<String>,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: () -> Unit,
    onClearHistory: () -> Unit,
    onToggleCase: () -> Unit,
    onToggleWholeWord: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSelectMatch: (Int) -> Unit,
    onClose: () -> Unit
) {
    var showMatches by remember(query) { mutableStateOf(false) }
    var copiedMatches by remember(query, matches) { mutableStateOf(false) }
    val context = LocalContext.current

    Surface(tonalElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search in PDF...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (matchCount == 0) "0/0" else "${matchIndex.coerceIn(0, matchCount - 1) + 1}/$matchCount",
                    style = MaterialTheme.typography.labelMedium
                )
                IconButton(onClick = onPrev, enabled = matchCount > 0) {
                    Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Previous")
                }
                IconButton(onClick = onNext, enabled = matchCount > 0) {
                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Next")
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Search")
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                FilterChip(selected = caseSensitive, onClick = onToggleCase, label = { Text("Match Case") })
                FilterChip(selected = wholeWord, onClick = onToggleWholeWord, label = { Text("Whole Word") })
                if (matches.isNotEmpty()) {
                    FilterChip(
                        selected = showMatches,
                        onClick = { showMatches = !showMatches },
                        label = { Text("Matches (${matches.size})") }
                    )
                    FilterChip(
                        selected = copiedMatches,
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (cm != null) {
                                val text = matches.joinToString("\n") { m ->
                                    "P.${m.pageIndex + 1}: ${m.snippet.ifBlank { query }}"
                                }
                                cm.setPrimaryClip(ClipData.newPlainText("Search Results", text))
                                copiedMatches = true
                            }
                        },
                        label = { Text(if (copiedMatches) "Copied" else "Copy Hits") }
                    )
                    if (currentPageIndex >= 0) {
                        val onPage = remember(matches, currentPageIndex) { matches.count { it.pageIndex == currentPageIndex } }
                        if (onPage > 0) {
                            Text(
                                text = "$onPage on p.${currentPageIndex + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 2.dp)
                            )
                        }
                    }
                } else if (query.isNotBlank()) {
                    Text(
                        text = "No matches",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 4.dp)
                    )
                }
            }
            if (query.isBlank() && history.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Recent:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    history.forEach { term ->
                        AssistChip(
                            onClick = { onQueryChange(term) },
                            label = { Text(term, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                    TextButton(onClick = onClearHistory) {
                        Text("Clear")
                    }
                }
            }
            if (showMatches && matches.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 170.dp)
                ) {
                    itemsIndexed(matches) { idx, match ->
                        val isActive = idx == matchIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    else Color.Transparent
                                )
                                .clickable {
                                    onSelectMatch(idx)
                                    showMatches = false
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "P.${match.pageIndex + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(42.dp)
                            )
                            Text(
                                text = match.snippet.ifBlank { query },
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (idx < matches.lastIndex) HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveToolBanner(
    tool: ToolMode,
    toolOptions: com.personal.pdfsuite.model.ToolOptions,
    hasRedactions: Boolean,
    onApplyRedactions: () -> Unit,
    onDone: () -> Unit
) {
    val activeColorArgb: Long? = when (tool) {
        ToolMode.PEN, ToolMode.TEXT_BOX, ToolMode.RECTANGLE,
        ToolMode.ELLIPSE, ToolMode.LINE, ToolMode.ARROW -> toolOptions.colorArgb
        ToolMode.HIGHLIGHTER, ToolMode.HIGHLIGHT_TEXT -> toolOptions.highlighterColorArgb
        ToolMode.STAMP -> toolOptions.activeStampColorArgb
        else -> null
    }
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeColorArgb != null) {
                        Surface(
                            modifier = Modifier.size(12.dp),
                            shape = CircleShape,
                            color = Color(activeColorArgb),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.5f))
                        ) {}
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = "Active: ${tool.label}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                val hint = when {
                    tool.isDragDrawing -> "Drag on page to draw • Use ◀ ▶ below to switch pages"
                    tool.isTextMarkup -> "Drag across text on page to mark up"
                    else -> "Tap anywhere on page to place"
                }
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (tool == ToolMode.REDACT && hasRedactions) {
                    AssistChip(onClick = onApplyRedactions, label = { Text("Apply Redact") })
                }
                AssistChip(onClick = onDone, label = { Text("Done") })
            }
        }
    }
}

@Composable
private fun SelectedOverlayBar(
    overlay: com.personal.pdfsuite.model.SelectableOverlay,
    onEdit: () -> Unit,
    onDecreaseFontSize: () -> Unit = {},
    onIncreaseFontSize: () -> Unit = {},
    onRotateLeft90: () -> Unit,
    onRotate90: () -> Unit,
    onResetRotation: () -> Unit = {},
    onDuplicate: () -> Unit,
    canCopyToNextPage: Boolean = false,
    onCopyToNextPage: () -> Unit = {},
    onOpenProperties: () -> Unit,
    onToggleLock: () -> Unit,
    onDelete: () -> Unit,
    onDeselect: () -> Unit
) {
    val label = when (overlay) {
        is StampOverlayItem -> when (overlay.kind) {
            StampKind.SIGNATURE_IMAGE -> "Signature"
            StampKind.IMAGE -> "Image"
            StampKind.TEXT_STAMP -> "Stamp"
        }
        is FloatingTextItem -> "Text Box"
        is StickyNoteItem -> "Note"
        is ShapeAnnotationItem -> "Shape"
        is MaskBoxItem -> if (overlay.isRedaction) "Redaction" else "Whiteout"
    }
    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("$label:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            if (overlay is StickyNoteItem || overlay is FloatingTextItem) {
                AssistChip(
                    enabled = !overlay.locked,
                    onClick = onEdit,
                    label = { Text("Edit") },
                    leadingIcon = { Icon(Icons.Filled.Edit, null, Modifier.size(16.dp)) }
                )
            }
            if (overlay is FloatingTextItem || (overlay is StampOverlayItem && overlay.kind == StampKind.TEXT_STAMP)) {
                val currPt = when (overlay) {
                    is FloatingTextItem -> overlay.fontSizePt.toInt()
                    is StampOverlayItem -> overlay.fontSizePt.toInt()
                    else -> 14
                }
                AssistChip(
                    enabled = !overlay.locked && currPt > 8,
                    onClick = onDecreaseFontSize,
                    label = { Text("A-") }
                )
                Text(
                    "${currPt}pt",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                AssistChip(
                    enabled = !overlay.locked && currPt < 72,
                    onClick = onIncreaseFontSize,
                    label = { Text("A+") }
                )
            }
            if (overlay is StampOverlayItem) {
                AssistChip(
                    enabled = !overlay.locked,
                    onClick = onRotateLeft90,
                    label = { Text("Rotate -90°") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.RotateLeft, null, Modifier.size(16.dp)) }
                )
                AssistChip(
                    enabled = !overlay.locked,
                    onClick = onRotate90,
                    label = { Text("Rotate 90°") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.RotateRight, null, Modifier.size(16.dp)) }
                )
                if (overlay.rotationDeg != 0f) {
                    AssistChip(
                        enabled = !overlay.locked,
                        onClick = onResetRotation,
                        label = { Text("0°") }
                    )
                }
            }
            AssistChip(
                onClick = onDuplicate,
                label = { Text("Duplicate") },
                leadingIcon = { Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp)) }
            )
            if (canCopyToNextPage) {
                AssistChip(
                    onClick = onCopyToNextPage,
                    label = { Text("Next Page") }
                )
            }
            AssistChip(
                onClick = onOpenProperties,
                label = { Text("Props") },
                leadingIcon = { Icon(Icons.Filled.Tune, null, Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick = onToggleLock,
                label = { Text(if (overlay.locked) "Unlock" else "Lock") },
                leadingIcon = {
                    Icon(if (overlay.locked) Icons.Filled.LockOpen else Icons.Filled.Lock, null, Modifier.size(16.dp))
                }
            )
            AssistChip(
                enabled = !overlay.locked,
                onClick = onDelete,
                label = {
                    Text(
                        "Delete",
                        color = if (overlay.locked) Color.Unspecified else MaterialTheme.colorScheme.error
                    )
                },
                leadingIcon = {
                    Icon(
                        Icons.Filled.Delete,
                        null,
                        Modifier.size(16.dp),
                        tint = if (overlay.locked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                    )
                }
            )
            IconButton(onClick = onDeselect, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Deselect", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun FloatingPageZoomPill(
    currentPage: Int,
    totalPages: Int,
    currentPageLabel: String = "",
    zoomScale: Float,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onOpenPageJump: () -> Unit,
    onZoomOut: () -> Unit,
    onZoomReset: () -> Unit,
    onZoomIn: () -> Unit,
    onEnterFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPrevPage,
                enabled = currentPage > 0,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Previous page", Modifier.size(20.dp))
            }
            val pageText = if (currentPageLabel.isNotBlank() && currentPageLabel != (currentPage + 1).toString()) {
                "$currentPageLabel (${currentPage + 1}/${totalPages.coerceAtLeast(1)})"
            } else {
                "${currentPage + 1} / ${totalPages.coerceAtLeast(1)}"
            }
            Text(
                text = pageText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable(onClick = onOpenPageJump)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
            IconButton(
                onClick = onNextPage,
                enabled = currentPage < totalPages - 1,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Next page", Modifier.size(20.dp))
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(18.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            IconButton(
                onClick = onZoomOut,
                enabled = zoomScale > 0.601f,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Filled.ZoomOut, "Zoom out", Modifier.size(18.dp))
            }
            val zoomPct = kotlin.math.round(zoomScale * 100f).toInt().coerceAtLeast(10)
            Text(
                text = "$zoomPct%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable(onClick = onZoomReset)
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
            IconButton(
                onClick = onZoomIn,
                enabled = zoomScale < 3.499f,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Filled.ZoomIn, "Zoom in", Modifier.size(18.dp))
            }
            IconButton(onClick = onEnterFullscreen, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.Fullscreen, "Fullscreen reader", Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun AppNavigationDrawerContent(
    viewModel: PdfSuiteViewModel,
    onClose: () -> Unit,
    onJumpToPage: (Int) -> Unit,
    onOpenPdf: () -> Unit,
    onNewBlank: () -> Unit,
    onLoadSample: () -> Unit,
    onOpenMerge: () -> Unit,
    onAddBookmark: () -> Unit,
    onEditOutline: () -> Unit = {},
    onRenameBookmark: (com.personal.pdfsuite.model.OutlineNode) -> Unit,
    onShareAnnotationsSummary: () -> Unit,
    onOpenMetadata: () -> Unit,
    onExportSettings: () -> Unit = {},
    onImportSettings: () -> Unit = {},
    onOpenAbout: () -> Unit,
    onOpenQuickCommands: () -> Unit = {}
) {
    val context = LocalContext.current
    var drawerTab by remember { mutableIntStateOf(0) }
    ModalDrawerSheet(
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .widthIn(max = 310.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppLogoBadge(size = 38.dp, cornerRadius = 11.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Personal PDF Suite", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (viewModel.hasDocument) "${viewModel.displayName} (${viewModel.pages.size} pages)" else "No document open",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.Close, contentDescription = "Close sidebar")
                }
            }
            val pendingAnnotationCount = remember(viewModel.annotations) {
                viewModel.annotations.summaryItems().size
            }
            val outlineItemCount = viewModel.outline.size + viewModel.customBookmarks.size
            PrimaryTabRow(selectedTabIndex = drawerTab) {
                Tab(
                    selected = drawerTab == 0,
                    onClick = { drawerTab = 0 },
                    text = {
                        Text(
                            "Pages",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
                Tab(
                    selected = drawerTab == 1,
                    onClick = { drawerTab = 1 },
                    text = {
                        Text(
                            if (outlineItemCount > 0) "Outline ($outlineItemCount)" else "Outline",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
                Tab(
                    selected = drawerTab == 2,
                    onClick = { drawerTab = 2 },
                    text = {
                        Text(
                            if (pendingAnnotationCount > 0) "Notes ($pendingAnnotationCount)" else "Notes",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
                Tab(
                    selected = drawerTab == 3,
                    onClick = { drawerTab = 3 },
                    text = {
                        Text(
                            "Theme",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }

            when (drawerTab) {
                0 -> {
                    Column(modifier = Modifier.weight(1f)) {
                        if (viewModel.pages.size > 4) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    enabled = viewModel.currentPageIndex > 0,
                                    onClick = { onJumpToPage(0) }
                                ) { Text("First (1)") }
                                if (viewModel.pages.size > 6) {
                                    val midIdx = (viewModel.pages.size - 1) / 2
                                    TextButton(
                                        enabled = viewModel.currentPageIndex != midIdx,
                                        onClick = { onJumpToPage(midIdx) }
                                    ) { Text("Mid (${midIdx + 1})") }
                                }
                                TextButton(
                                    enabled = viewModel.currentPageIndex < viewModel.pages.lastIndex,
                                    onClick = { onJumpToPage(viewModel.pages.lastIndex) }
                                ) { Text("Last (${viewModel.pages.size})") }
                            }
                            HorizontalDivider()
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                        items(viewModel.pages, key = { "thumb_${viewModel.renderRevision}_${it.pageIndex}" }) { page ->
                            var thumb by remember(page.pageIndex, viewModel.renderRevision) {
                                mutableStateOf<ImageBitmap?>(null)
                            }
                            LaunchedEffect(page.pageIndex, viewModel.renderRevision) {
                                thumb = viewModel.renderThumbnailBitmap(page.pageIndex)?.asImageBitmap()
                            }
                            val isCurrent = page.pageIndex == viewModel.currentPageIndex
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onJumpToPage(page.pageIndex) },
                                border = if (isCurrent) {
                                    BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(0.72f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val t = thumb
                                        if (t != null) {
                                            Image(
                                                bitmap = t,
                                                contentDescription = "Page ${page.pageIndex + 1}",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    val pageLabel = page.displayLabel()
                                    val physical = (page.pageIndex + 1).toString()
                                    Text(
                                        if (pageLabel != physical) "Page $pageLabel ($physical)" else "Page $physical",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                        }
                    }
                }

                1 -> {
                    Column(modifier = Modifier.weight(1f)) {
                        val tocCount = viewModel.outline.size + viewModel.customBookmarks.size
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                if (tocCount > 0) "Table of Contents ($tocCount)" else "Table of Contents",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                TextButton(onClick = onAddBookmark, enabled = viewModel.hasDocument) {
                                    Icon(Icons.Filled.BookmarkAdd, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add", maxLines = 1, softWrap = false)
                                }
                                TextButton(onClick = onEditOutline, enabled = viewModel.hasDocument) {
                                    Text("Edit", maxLines = 1, softWrap = false)
                                }
                                if (tocCount > 0) {
                                    TextButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            if (cm != null) {
                                                val allNodes = viewModel.outline + viewModel.customBookmarks
                                                val tocText = allNodes.joinToString("\n") { node ->
                                                    val indent = "  ".repeat((node.level - 1).coerceIn(0, 5))
                                                    "$indent- ${node.title} (p. ${node.pageIndex + 1})"
                                                }
                                                cm.setPrimaryClip(ClipData.newPlainText("Table of Contents", tocText))
                                                viewModel.showMessage("Copied outline (${allNodes.size} items)")
                                            }
                                        }
                                    ) {
                                        Text("Copy", maxLines = 1, softWrap = false)
                                    }
                                    TextButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            if (cm != null) {
                                                val allNodes = viewModel.outline + viewModel.customBookmarks
                                                val mdText = com.personal.pdfsuite.pdf.PdfOutlineHelper.formatTocMarkdown(allNodes)
                                                cm.setPrimaryClip(ClipData.newPlainText("Table of Contents (Markdown)", mdText))
                                                viewModel.showMessage("Copied Markdown outline (${allNodes.size} items)")
                                            }
                                        }
                                    ) {
                                        Text("Copy MD", maxLines = 1, softWrap = false)
                                    }
                                }
                                if (viewModel.customBookmarks.isNotEmpty()) {
                                    TextButton(onClick = { viewModel.clearCustomBookmarks() }) {
                                        Text("Clear", color = MaterialTheme.colorScheme.error, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                        val allNodes = viewModel.outline + viewModel.customBookmarks
                        var outlineFilter by remember(viewModel.displayName) { mutableStateOf("") }
                        var bookmarksOnly by remember(viewModel.displayName) { mutableStateOf(false) }
                        val showBookmarksFilter = viewModel.outline.isNotEmpty() && viewModel.customBookmarks.isNotEmpty()
                        val filteredNodes = remember(allNodes, outlineFilter, bookmarksOnly, showBookmarksFilter) {
                            val scoped = if (bookmarksOnly && showBookmarksFilter) allNodes.filter { it.isCustomBookmark } else allNodes
                            com.personal.pdfsuite.pdf.PdfOutlineHelper.filterNodes(scoped, outlineFilter)
                        }
                        val activeNodeId = remember(allNodes, viewModel.currentPageIndex) {
                            com.personal.pdfsuite.pdf.PdfOutlineHelper.findActiveNodeId(allNodes, viewModel.currentPageIndex)
                        }
                        if (showBookmarksFilter) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = !bookmarksOnly,
                                    onClick = { bookmarksOnly = false },
                                    label = { Text("All (${allNodes.size})") }
                                )
                                FilterChip(
                                    selected = bookmarksOnly,
                                    onClick = { bookmarksOnly = true },
                                    label = { Text("Bookmarks (${viewModel.customBookmarks.size})") }
                                )
                            }
                        }
                        if (allNodes.size >= 6) {
                            OutlinedTextField(
                                value = outlineFilter,
                                onValueChange = { outlineFilter = it },
                                placeholder = { Text("Filter by title or page...") },
                                singleLine = true,
                                trailingIcon = if (outlineFilter.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { outlineFilter = "" }) {
                                            Icon(Icons.Filled.Close, contentDescription = "Clear outline filter")
                                        }
                                    }
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        if (allNodes.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    "No outline or bookmarks yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (filteredNodes.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "No matching chapters or bookmarks.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = { outlineFilter = "" }) {
                                        Text("Clear Filter")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(filteredNodes, key = { it.id }) { node ->
                                    val isActiveChapter = node.id == activeNodeId
                                    ListItem(
                                        headlineContent = {
                                            Text(
                                                node.title,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                fontWeight = if (isActiveChapter) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isActiveChapter) MaterialTheme.colorScheme.primary else Color.Unspecified,
                                                modifier = Modifier.padding(start = ((node.level - 1) * 12).dp)
                                            )
                                        },
                                        supportingContent = {
                                            val nodeLabel = viewModel.pages.getOrNull(node.pageIndex)?.displayLabel().orEmpty()
                                            val phys = (node.pageIndex + 1).toString()
                                            val pageStr = if (nodeLabel.isNotBlank() && nodeLabel != phys) "Page $nodeLabel ($phys)" else "Page $phys"
                                            Text(if (isActiveChapter) "$pageStr • Current" else pageStr)
                                        },
                                        leadingContent = {
                                            Icon(
                                                Icons.Filled.Bookmark,
                                                null,
                                                tint = if (node.isCustomBookmark) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        trailingContent = if (node.isCustomBookmark) {
                                            {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { onRenameBookmark(node) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Edit, "Rename bookmark", Modifier.size(16.dp))
                                                    }
                                                    IconButton(
                                                        onClick = { viewModel.removeCustomBookmark(node.id) },
                                                        modifier = Modifier.size(32.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Delete, "Delete bookmark", Modifier.size(18.dp))
                                                    }
                                                }
                                            }
                                        } else null,
                                        modifier = Modifier.clickable { onJumpToPage(node.pageIndex) }
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    val items = remember(viewModel.annotations) { viewModel.annotations.summaryItems() }
                    var noteFilter by remember { mutableStateOf("All") }
                    var statusFilter by remember { mutableStateOf<ReviewStatus?>(null) }
                    var currentPageOnly by remember { mutableStateOf(false) }
                    val hasStatusTags = remember(items) { items.any { it.reviewStatus != ReviewStatus.NONE } }
                    var confirmClearAllAnnotations by remember { mutableStateOf(false) }
                    if (confirmClearAllAnnotations) {
                        AlertDialog(
                            onDismissRequest = { confirmClearAllAnnotations = false },
                            title = { Text("Clear All Annotations?") },
                            text = { Text("Remove all ${items.size} pending annotations? You can still restore them with Undo.") },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        confirmClearAllAnnotations = false
                                        viewModel.clearAllAnnotations()
                                    }
                                ) { Text("Clear All") }
                            },
                            dismissButton = {
                                TextButton(onClick = { confirmClearAllAnnotations = false }) { Text("Cancel") }
                            }
                        )
                    }
                    val filteredItems = remember(items, noteFilter, statusFilter, currentPageOnly, viewModel.currentPageIndex) {
                        val byType = when (noteFilter) {
                            "Notes" -> items.filter { it.title.startsWith("Sticky Note") || it.title == "Text Box" }
                            "Stamps" -> items.filter {
                                it.title.startsWith("Stamp:") || it.title == "Signature" || it.title == "Inserted Image"
                            }
                            "Shapes" -> items.filter {
                                it.title.startsWith("Shape") ||
                                    it.title == "Redaction Box" ||
                                    it.title == "Whiteout Box"
                            }
                            "Marks" -> items.filter { it.title.startsWith("Text ") || it.title.contains("Stroke") }
                            else -> items
                        }
                        val byStatus = if (statusFilter == null) byType else byType.filter { it.reviewStatus == statusFilter }
                        if (currentPageOnly) byStatus.filter { it.pageIndex == viewModel.currentPageIndex } else byStatus
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val lockedCount = remember(items, viewModel.annotations) {
                                    items.count { viewModel.findOverlayById(it.id)?.locked == true }
                                }
                                val markedPagesCount = remember(viewModel.annotations) {
                                    viewModel.annotations.countByPage().size
                                }
                                val headerParts = buildList {
                                    add("${items.size}")
                                    if (markedPagesCount > 1) add("$markedPagesCount pp.")
                                    if (lockedCount > 0) add("$lockedCount locked")
                                }.joinToString(" • ")
                                Text(
                                    "Pending Annotations ($headerParts)",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (items.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                if (cm != null) {
                                                    val report = viewModel.annotations.formatSummaryReport(viewModel.displayName)
                                                    cm.setPrimaryClip(ClipData.newPlainText("Annotations Summary", report))
                                                    viewModel.showMessage("Copied annotations summary")
                                                }
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, "Copy annotations summary", Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = onShareAnnotationsSummary,
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Filled.Share, "Share annotations summary", Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            if (items.isNotEmpty()) {
                                val currentPageAnnCount = remember(viewModel.annotations, viewModel.currentPageIndex) {
                                    viewModel.annotations.countOnPage(viewModel.currentPageIndex)
                                }
                                val markedPageCount = remember(viewModel.annotations) {
                                    viewModel.annotations.annotatedPageIndices().size
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (markedPageCount > 1) {
                                        TextButton(onClick = { viewModel.jumpToAdjacentAnnotatedPage(true) }) {
                                            Text("Next Marked", maxLines = 1, softWrap = false)
                                        }
                                    }
                                    if (currentPageAnnCount > 0) {
                                        TextButton(onClick = { viewModel.clearCurrentPageAnnotations() }) {
                                            Text(
                                                "Clear P.${viewModel.currentPageIndex + 1} ($currentPageAnnCount)",
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                    val selectableTotal = remember(viewModel.annotations) {
                                        viewModel.annotations.shapes.size +
                                            viewModel.annotations.notes.size +
                                            viewModel.annotations.textBoxes.size +
                                            viewModel.annotations.stamps.size +
                                            viewModel.annotations.masks.size
                                    }
                                    val lockedTotal = remember(viewModel.annotations) {
                                        viewModel.annotations.lockedCount()
                                    }
                                    if (lockedTotal > 0) {
                                        TextButton(onClick = { viewModel.setAllOverlaysLocked(false) }) {
                                            Text("Unlock All", maxLines = 1, softWrap = false)
                                        }
                                    }
                                    if (selectableTotal > lockedTotal) {
                                        TextButton(onClick = { viewModel.setAllOverlaysLocked(true) }) {
                                            Text("Lock All", maxLines = 1, softWrap = false)
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            if (items.size >= 3) {
                                                confirmClearAllAnnotations = true
                                            } else {
                                                viewModel.clearAllAnnotations()
                                            }
                                        }
                                    ) {
                                        Text(
                                            "Clear All",
                                            color = MaterialTheme.colorScheme.error,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                        if (items.size > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = currentPageOnly,
                                    onClick = { currentPageOnly = !currentPageOnly },
                                    label = { Text("P.${viewModel.currentPageIndex + 1} Only") }
                                )
                                listOf("All", "Notes", "Stamps", "Shapes", "Marks").forEach { category ->
                                    FilterChip(
                                        selected = noteFilter == category,
                                        onClick = { noteFilter = category },
                                        label = { Text(category) }
                                    )
                                }
                            }
                        }
                        if (hasStatusTags) {
                            val statusCounts = remember(viewModel.annotations) {
                                viewModel.annotations.reviewStatusCounts()
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = statusFilter == null,
                                    onClick = { statusFilter = null },
                                    label = { Text("Any Status") }
                                )
                                ReviewStatus.entries.filter { it != ReviewStatus.NONE }.forEach { st ->
                                    val count = statusCounts[st] ?: 0
                                    FilterChip(
                                        selected = statusFilter == st,
                                        onClick = { statusFilter = if (statusFilter == st) null else st },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(Color(st.badgeColorArgb()), CircleShape)
                                            )
                                        },
                                        label = { Text(if (count > 0) "${st.label} ($count)" else st.label) }
                                    )
                                }
                            }
                        }
                        HorizontalDivider()
                        if (items.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    "No annotations on this document yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else if (filteredItems.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val activeStatus = statusFilter
                                    Text(
                                        if (currentPageOnly) "No matching items on Page ${viewModel.currentPageIndex + 1}."
                                        else if (activeStatus != null) "No items with status ${activeStatus.label}."
                                        else "No $noteFilter items on this document.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(onClick = {
                                        noteFilter = "All"
                                        statusFilter = null
                                        currentPageOnly = false
                                    }) {
                                        Text("Show All")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(filteredItems, key = { it.id }) { item ->
                                    ListItem(
                                        headlineContent = {
                                            Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        },
                                        supportingContent = {
                                            val rawLabel = viewModel.pages.getOrNull(item.pageIndex)?.displayLabel().orEmpty()
                                            val phys = (item.pageIndex + 1).toString()
                                            val pageLabel = if (rawLabel.isNotBlank() && rawLabel != phys) "Page $rawLabel ($phys)" else "Page $phys"
                                            val detail = item.subtitle.takeIf { it.isNotBlank() && it != "Page $phys" && it != pageLabel }
                                            Text(
                                                if (detail != null) "$pageLabel • $detail" else pageLabel,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        leadingContent = {
                                            Icon(Icons.AutoMirrored.Filled.Comment, null, tint = MaterialTheme.colorScheme.primary)
                                        },
                                        trailingContent = {
                                            val isLocked = viewModel.findOverlayById(item.id)?.locked == true
                                            IconButton(
                                                enabled = !isLocked,
                                                onClick = { viewModel.deleteAnnotationById(item.id) }
                                            ) {
                                                Icon(
                                                    if (isLocked) Icons.Filled.Lock else Icons.Filled.Delete,
                                                    if (isLocked) "Locked annotation" else "Delete annotation",
                                                    Modifier.size(18.dp)
                                                )
                                            }
                                        },
                                        modifier = Modifier.clickable {
                                            viewModel.jumpToAndSelectAnnotation(item.pageIndex, item.id, item.selectable)
                                            onJumpToPage(item.pageIndex)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            "Theme Mode",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = viewModel.themeMode == mode,
                                    onClick = { viewModel.setTheme(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Default Page Fit",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PageFitMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = viewModel.pageFitMode == mode,
                                    onClick = { viewModel.updatePageFitMode(mode) },
                                    label = { Text(mode.label) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Accent Color • ${viewModel.accentPreset.label}",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AccentPreset.entries.forEach { preset ->
                                Surface(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable { viewModel.setAccent(preset) },
                                    shape = CircleShape,
                                    color = Color(preset.colorArgb),
                                    border = if (viewModel.accentPreset == preset) {
                                        BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface)
                                    } else null
                                ) {}
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleNightPaperMode() }
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Night Reading Mode", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Invert PDF pages to dark low-glare paper",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = viewModel.nightPaperMode,
                                onCheckedChange = { viewModel.toggleNightPaperMode() }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleTwoUpMode() }
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Two-Up Spread View", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Display pages side by side (tablets / landscape)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = viewModel.twoUpMode,
                                onCheckedChange = { viewModel.toggleTwoUpMode() }
                            )
                        }
                        if (viewModel.twoUpMode) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleTwoUpCoverPage() }
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Separate Cover Page", style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        "Show page 1 centered alone before spreads",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = viewModel.twoUpCoverPage,
                                    onCheckedChange = { viewModel.toggleTwoUpCoverPage() }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleKeepScreenOn() }
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Keep Screen On", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Prevent display sleep while reading a PDF",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = viewModel.keepScreenOn,
                                onCheckedChange = { viewModel.toggleKeepScreenOn() }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.toggleSaveIncrementalMode() }
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Incremental Save Mode", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Append updates when safe to preserve original bytes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = viewModel.saveIncrementalMode,
                                onCheckedChange = { viewModel.toggleSaveIncrementalMode() }
                            )
                        }
                        val hasCustomPrefs = viewModel.themeMode != ThemeMode.LIGHT ||
                            viewModel.accentPreset != AccentPreset.CRIMSON ||
                            viewModel.nightPaperMode ||
                            viewModel.keepScreenOn ||
                            viewModel.pageFitMode != PageFitMode.FIT_WIDTH ||
                            viewModel.twoUpMode ||
                            !viewModel.twoUpCoverPage ||
                            viewModel.saveIncrementalMode ||
                            viewModel.zoomScale != 1f
                        TextButton(
                            enabled = hasCustomPrefs,
                            onClick = { viewModel.resetReadingPreferences() },
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Text("Reset Reading Preferences")
                        }
                        Spacer(Modifier.height(4.dp))
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text("Open PDF Document") },
                            leadingContent = { Icon(Icons.Filled.FolderOpen, null) },
                            modifier = Modifier.clickable(onClick = onOpenPdf)
                        )
                        ListItem(
                            headlineContent = { Text("Create Blank A4 PDF") },
                            leadingContent = { Icon(Icons.AutoMirrored.Filled.NoteAdd, null) },
                            modifier = Modifier.clickable(onClick = onNewBlank)
                        )
                        ListItem(
                            headlineContent = { Text("Load Sample PDF") },
                            leadingContent = { Icon(Icons.Filled.PictureAsPdf, null) },
                            modifier = Modifier.clickable(onClick = onLoadSample)
                        )
                        ListItem(
                            headlineContent = { Text("Merge PDFs") },
                            leadingContent = { Icon(Icons.AutoMirrored.Filled.CallMerge, null) },
                            modifier = Modifier.clickable(onClick = onOpenMerge)
                        )
                        if (viewModel.hasDocument) {
                            ListItem(
                                headlineContent = { Text("Quick Commands") },
                                leadingContent = { Icon(Icons.Filled.Search, null) },
                                modifier = Modifier.clickable(onClick = onOpenQuickCommands)
                            )
                            ListItem(
                                headlineContent = { Text("Document Properties") },
                                leadingContent = { Icon(Icons.Filled.Info, null) },
                                modifier = Modifier.clickable(onClick = onOpenMetadata)
                            )
                        }
                        ListItem(
                            headlineContent = { Text("Export Settings Backup (JSON)") },
                            leadingContent = { Icon(Icons.Filled.Save, null) },
                            modifier = Modifier.clickable(onClick = onExportSettings)
                        )
                        ListItem(
                            headlineContent = { Text("Restore Settings Backup") },
                            leadingContent = { Icon(Icons.Filled.FolderOpen, null) },
                            modifier = Modifier.clickable(onClick = onImportSettings)
                        )
                        ListItem(
                            headlineContent = { Text("About Personal PDF Suite") },
                            leadingContent = { Icon(Icons.Filled.Info, null) },
                            modifier = Modifier.clickable(onClick = onOpenAbout)
                        )
                    }
                }
            }
        }
    }
}
