package com.personal.pdfsuite.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CallMerge
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.TextSnippet
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixOff
import androidx.compose.material.icons.filled.BorderColor
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SaveAs
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.personal.pdfsuite.R
import com.personal.pdfsuite.model.BatesConfig
import com.personal.pdfsuite.model.BatesPosition
import com.personal.pdfsuite.model.CompareDiffReport
import com.personal.pdfsuite.model.CropPagesConfig
import com.personal.pdfsuite.model.DigitalSignatureInfo
import com.personal.pdfsuite.model.DocumentMetadata
import com.personal.pdfsuite.model.DocumentSecurityInfo
import com.personal.pdfsuite.model.FloatingTextItem
import com.personal.pdfsuite.model.FormFieldItem
import com.personal.pdfsuite.model.HeaderFooterConfig
import com.personal.pdfsuite.model.ImpositionMode
import com.personal.pdfsuite.model.MaskBoxItem
import com.personal.pdfsuite.model.NoteReply
import com.personal.pdfsuite.model.OcgLayerItem
import com.personal.pdfsuite.model.OutlineNode
import com.personal.pdfsuite.model.PageBoxesInfo
import com.personal.pdfsuite.model.PageDiffStatus
import com.personal.pdfsuite.model.PageLinkHotspot
import com.personal.pdfsuite.model.PageSizePreset
import com.personal.pdfsuite.model.PdfAttachmentItem
import com.personal.pdfsuite.model.ReviewStatus
import com.personal.pdfsuite.model.SanitizeOptions
import com.personal.pdfsuite.model.SavedSignatureEntry
import com.personal.pdfsuite.model.SearchMatch
import com.personal.pdfsuite.model.SelectableOverlay
import com.personal.pdfsuite.model.ShapeAnnotationItem
import com.personal.pdfsuite.model.StampKind
import com.personal.pdfsuite.model.StampOverlayItem
import com.personal.pdfsuite.model.StickyNoteItem
import com.personal.pdfsuite.model.TextBoxAlign
import com.personal.pdfsuite.model.ToolMode
import com.personal.pdfsuite.model.ToolOptions
import com.personal.pdfsuite.model.WatermarkConfig
import com.personal.pdfsuite.model.computeShapeMeasurements
import com.personal.pdfsuite.pdf.ExtractedPageText
import com.personal.pdfsuite.pdf.PdfCoordinateMapper
import com.personal.pdfsuite.pdf.PdfTextSearch
import com.personal.pdfsuite.pdf.SplitOutputFile

val ColorSwatches = listOf(
    0xFFEF4444L,
    0xFF2563EBL,
    0xFF10B981L,
    0xFFFACC15L,
    0xFF7C3AEDL,
    0xFF000000L
)

private val StampPresets = listOf(
    "APPROVED" to 0xFF16A34AL,
    "REJECTED" to 0xFFDC2626L,
    "CONFIDENTIAL" to 0xFFB91C1CL,
    "DRAFT" to 0xFFD97706L,
    "FINAL" to 0xFF2563EBL,
    "VOID" to 0xFF475569L,
    "PAID" to 0xFF059669L
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Suppress("DEPRECATION")
@Composable
fun AnnotateBottomSheet(
    toolOptions: ToolOptions,
    canUndo: Boolean,
    canRedo: Boolean,
    hasAnnotations: Boolean,
    currentPage1Based: Int = 1,
    hasPageAnnotations: Boolean = false,
    onSelectTool: (ToolMode) -> Unit,
    onUpdateColor: (Long) -> Unit,
    onUpdateStrokeWidth: (Float) -> Unit,
    onUpdateOpacity: (Float) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClearPage: () -> Unit = {},
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isHighlighter = toolOptions.activeTool == ToolMode.HIGHLIGHTER ||
        toolOptions.activeTool == ToolMode.HIGHLIGHT_TEXT
    val activeColor = if (isHighlighter) toolOptions.highlighterColorArgb else toolOptions.colorArgb
    val activeWidth = if (toolOptions.activeTool == ToolMode.HIGHLIGHTER) toolOptions.highlighterWidthPt else toolOptions.strokeWidthPt
    val activeOpacity = if (isHighlighter) toolOptions.highlighterOpacity else toolOptions.opacity

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Annotate & Markup", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row {
                    IconButton(onClick = onUndo, enabled = canUndo) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                    }
                    IconButton(onClick = onRedo, enabled = canRedo) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToolChip(ToolMode.PEN, Icons.Filled.Draw, "Pen", toolOptions.activeTool) {
                    onSelectTool(ToolMode.PEN); onDismiss()
                }
                ToolChip(ToolMode.HIGHLIGHTER, Icons.Filled.BorderColor, "Highlighter", toolOptions.activeTool) {
                    onSelectTool(ToolMode.HIGHLIGHTER); onDismiss()
                }
                ToolChip(ToolMode.ERASER, Icons.Filled.CleaningServices, "Eraser", toolOptions.activeTool) {
                    onSelectTool(ToolMode.ERASER); onDismiss()
                }
                ToolChip(ToolMode.HIGHLIGHT_TEXT, Icons.Filled.EditNote, "Highlight Text", toolOptions.activeTool) {
                    onSelectTool(ToolMode.HIGHLIGHT_TEXT); onDismiss()
                }
                ToolChip(ToolMode.UNDERLINE_TEXT, Icons.Filled.FormatUnderlined, "Underline", toolOptions.activeTool) {
                    onSelectTool(ToolMode.UNDERLINE_TEXT); onDismiss()
                }
                ToolChip(ToolMode.STRIKETHROUGH_TEXT, Icons.Filled.FormatStrikethrough, "Strike", toolOptions.activeTool) {
                    onSelectTool(ToolMode.STRIKETHROUGH_TEXT); onDismiss()
                }
                ToolChip(ToolMode.STICKY_NOTE, Icons.AutoMirrored.Filled.Comment, "Sticky Note", toolOptions.activeTool) {
                    onSelectTool(ToolMode.STICKY_NOTE); onDismiss()
                }
                ToolChip(ToolMode.TEXT_BOX, Icons.Filled.TextFields, "Text Box", toolOptions.activeTool) {
                    onSelectTool(ToolMode.TEXT_BOX); onDismiss()
                }
                ToolChip(ToolMode.RECTANGLE, Icons.Filled.CropSquare, "Rectangle", toolOptions.activeTool) {
                    onSelectTool(ToolMode.RECTANGLE); onDismiss()
                }
                ToolChip(ToolMode.ELLIPSE, Icons.Filled.RadioButtonUnchecked, "Ellipse", toolOptions.activeTool) {
                    onSelectTool(ToolMode.ELLIPSE); onDismiss()
                }
                ToolChip(ToolMode.LINE, Icons.Filled.HorizontalRule, "Line", toolOptions.activeTool) {
                    onSelectTool(ToolMode.LINE); onDismiss()
                }
                ToolChip(ToolMode.ARROW, Icons.AutoMirrored.Filled.ArrowForward, "Arrow", toolOptions.activeTool) {
                    onSelectTool(ToolMode.ARROW); onDismiss()
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Color", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                ColorSwatches.forEach { argb ->
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { onUpdateColor(argb) },
                        shape = CircleShape,
                        color = Color(argb),
                        border = if (activeColor == argb) {
                            BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
                        }
                    ) {}
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            val widthRange = if (toolOptions.activeTool == ToolMode.HIGHLIGHTER) 8f..36f else 1f..20f
            Text("Stroke Thickness (${activeWidth.toInt()} pt)", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = activeWidth.coerceIn(widthRange.start, widthRange.endInclusive),
                onValueChange = onUpdateStrokeWidth,
                valueRange = widthRange
            )
            val widthPresets = if (toolOptions.activeTool == ToolMode.HIGHLIGHTER) listOf(10, 16, 22, 30) else listOf(2, 4, 8, 12)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                widthPresets.forEach { pt ->
                    FilterChip(
                        selected = activeWidth.toInt() == pt,
                        onClick = { onUpdateStrokeWidth(pt.toFloat()) },
                        label = { Text("${pt}pt") }
                    )
                }
            }

            Text("Opacity (${(activeOpacity * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge)
            Slider(
                value = activeOpacity.coerceIn(0.1f, 1f),
                onValueChange = onUpdateOpacity,
                valueRange = 0.1f..1f
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        enabled = hasPageAnnotations,
                        onClick = { onClearPage(); onDismiss() }
                    ) {
                        Text("Clear P.$currentPage1Based", maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        enabled = hasAnnotations,
                        onClick = { onClearAll(); onDismiss() },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Filled.Delete, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("All", maxLines = 1, softWrap = false)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onDismiss) { Text("Done", maxLines = 1, softWrap = false) }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SignEditBottomSheet(
    toolOptions: ToolOptions,
    savedSignatures: List<SavedSignatureEntry>,
    savedStampLabels: List<String> = emptyList(),
    hasRedactions: Boolean,
    formFieldCount: Int,
    onOpenSignatureStudio: () -> Unit,
    onInsertImage: () -> Unit,
    onSelectSignature: (SavedSignatureEntry) -> Unit,
    onSelectStamp: (String, Long) -> Unit,
    onOpenCustomStamp: () -> Unit,
    onSelectTool: (ToolMode) -> Unit,
    onApplyRedactions: () -> Unit,
    onOpenFormFiller: () -> Unit,
    onFlattenAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text("Fill, Sign & Content Edit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { onDismiss(); onOpenSignatureStudio() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Draw, null)
                Spacer(Modifier.width(8.dp))
                Text("Open Signature Studio (Draw / Type / Upload)")
            }

            if (savedSignatures.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Quick Saved Signatures", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    savedSignatures.forEach { sig ->
                        FilterChip(
                            selected = toolOptions.activeTool == ToolMode.SIGNATURE && toolOptions.activeSignaturePath == sig.filePath,
                            onClick = { onSelectSignature(sig); onDismiss() },
                            label = { Text(sig.label) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Content, Forms & Redaction", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ToolChip(ToolMode.TEXT_BOX, Icons.Filled.TextFields, "Add Text Box", toolOptions.activeTool) {
                    onSelectTool(ToolMode.TEXT_BOX); onDismiss()
                }
                FilterChip(
                    selected = toolOptions.activeTool == ToolMode.IMAGE,
                    onClick = { onDismiss(); onInsertImage() },
                    label = { Text("Insert Image") },
                    leadingIcon = { Icon(Icons.Filled.Image, null, modifier = Modifier.size(16.dp)) }
                )
                ToolChip(ToolMode.WHITEOUT, Icons.Filled.AutoFixOff, "Whiteout Box", toolOptions.activeTool) {
                    onSelectTool(ToolMode.WHITEOUT); onDismiss()
                }
                ToolChip(ToolMode.REDACT, Icons.Filled.Security, "Mark Redaction", toolOptions.activeTool) {
                    onSelectTool(ToolMode.REDACT); onDismiss()
                }
            }

            if (hasRedactions) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onDismiss(); onApplyRedactions() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Security, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Apply Redactions Permanently")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Stamps", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StampPresets.forEach { (label, color) ->
                    FilterChip(
                        selected = toolOptions.activeTool == ToolMode.STAMP &&
                            toolOptions.activeStampText.equals(label, ignoreCase = true),
                        onClick = { onSelectStamp(label, color); onDismiss() },
                        label = { Text(label, color = Color(color), fontWeight = FontWeight.Bold) }
                    )
                }
                savedStampLabels.forEach { label ->
                    FilterChip(
                        selected = toolOptions.activeTool == ToolMode.STAMP &&
                            toolOptions.activeStampText.equals(label, ignoreCase = true),
                        onClick = { onSelectStamp(label, 0xFF2563EBL); onDismiss() },
                        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = { onDismiss(); onOpenCustomStamp() },
                    label = { Text("+ Custom Stamp") }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            val hasForms = formFieldCount > 0
            ListItem(
                headlineContent = {
                    Text(
                        "Fill Interactive Form Fields ($formFieldCount)",
                        color = if (hasForms) Color.Unspecified else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                supportingContent = {
                    Text(
                        if (hasForms) "Edit AcroForm text inputs and checkboxes" else "No interactive form fields in this PDF"
                    )
                },
                leadingContent = {
                    Icon(
                        Icons.Filled.EditNote,
                        null,
                        tint = if (hasForms) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.clickable(enabled = hasForms) {
                    onDismiss(); onOpenFormFiller()
                }
            )
            ListItem(
                headlineContent = { Text("Flatten Forms & Burn Annotations") },
                supportingContent = { Text("Permanently bake annotations and form fields into PDF") },
                leadingContent = { Icon(Icons.Filled.Layers, null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.clickable {
                    onDismiss(); onFlattenAll()
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ToolsHubBottomSheet(
    currentPage1Based: Int,
    totalPages: Int,
    wasEncrypted: Boolean,
    linkCount: Int = 0,
    onRotateCurrentPage: () -> Unit,
    onInsertBlankAfterCurrent: () -> Unit,
    onDuplicateCurrentPage: () -> Unit = {},
    onExportCurrentPagePdf: () -> Unit = {},
    onDeleteCurrentPage: () -> Unit,
    onCopyCurrentPageText: () -> Unit,
    onSaveUnencryptedCopy: () -> Unit,
    onOpenOrganizer: () -> Unit,
    onOpenSplit: () -> Unit,
    onOpenMerge: () -> Unit,
    onOpenWatermark: () -> Unit,
    onOpenPageBackground: () -> Unit = {},
    onOpenBates: () -> Unit,
    onOpenHeaderFooter: () -> Unit = {},
    onOpenProtect: () -> Unit,
    onOpenSecurityInfo: () -> Unit = {},
    onOpenDigitalSignatures: () -> Unit = {},
    onOpenSignPkcs12: () -> Unit = {},
    onOpenSanitize: () -> Unit = {},
    onOpenSearchRedact: () -> Unit = {},
    onOpenFindReplace: () -> Unit = {},
    onOpenCompare: () -> Unit = {},
    onOpenPageBoxes: () -> Unit = {},
    onOpenLayers: () -> Unit = {},
    onOpenAttachments: () -> Unit = {},
    onOpenCropPages: () -> Unit = {},
    onOpenDeleteRange: () -> Unit = {},
    onExtractOddPages: () -> Unit = {},
    onExtractEvenPages: () -> Unit = {},
    onOpenResizePages: () -> Unit = {},
    onOpenOptimizePdf: () -> Unit = {},
    onOpenImposition: () -> Unit = {},
    onExportContactSheet: () -> Unit = {},
    onExportGrayscalePdf: () -> Unit = {},
    onOpenMeasurements: () -> Unit = {},
    onOpenMirrorPages: () -> Unit = {},
    onOpenRotateAll: () -> Unit = {},
    onReversePages: () -> Unit = {},
    onOpenFormAuthoring: () -> Unit = {},
    onOpenMetadata: () -> Unit,
    onOpenLinks: () -> Unit = {},
    onExportCurrentPagePng: () -> Unit,
    onShareCurrentPagePng: () -> Unit,
    onExportAllPagesPng: () -> Unit,
    onExtractText: () -> Unit,
    onPrint: () -> Unit,
    onPrintCurrentPage: () -> Unit = {},
    onOpenPrintRange: () -> Unit = {},
    onShare: () -> Unit,
    onSaveAs: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Current Page ($currentPage1Based / $totalPages)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = { onDismiss(); onRotateCurrentPage() },
                    label = { Text("Rotate 90° ↻") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.RotateRight, null, Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = false,
                    onClick = { onDismiss(); onInsertBlankAfterCurrent() },
                    label = { Text("+ Blank After") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.NoteAdd, null, Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = false,
                    onClick = { onDismiss(); onDuplicateCurrentPage() },
                    label = { Text("Duplicate") },
                    leadingIcon = { Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = false,
                    onClick = { onDismiss(); onExportCurrentPagePdf() },
                    label = { Text("Export PDF") },
                    leadingIcon = { Icon(Icons.Filled.FileDownload, null, Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = false,
                    onClick = { onDismiss(); onCopyCurrentPageText() },
                    label = { Text("Copy Text") },
                    leadingIcon = { Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp)) }
                )
                if (totalPages > 1) {
                    FilterChip(
                        selected = false,
                        onClick = { onDismiss(); onDeleteCurrentPage() },
                        label = { Text("Delete Page", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(Icons.Filled.Delete, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                        }
                    )
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            Text(
                text = "Organize, Security & Export Tools",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
            ToolTile(Icons.Filled.GridView, "Visual Page Organizer", "Reorder, rotate, duplicate, blank page, extract & delete") {
                onDismiss(); onOpenOrganizer()
            }
            ToolTile(Icons.AutoMirrored.Filled.CallSplit, "Split PDF", "Split by page ranges or every N pages") {
                onDismiss(); onOpenSplit()
            }
            ToolTile(Icons.AutoMirrored.Filled.CallMerge, "Merge / Combine PDFs", "Concatenate multiple PDF documents") {
                onDismiss(); onOpenMerge()
            }
            ToolTile(Icons.Filled.WaterDrop, "Add Watermark", "Diagonal or horizontal text watermark across all pages") {
                onDismiss(); onOpenWatermark()
            }
            ToolTile(Icons.Filled.Image, "Page Background Tint", "Prepend Cream, Gray, Mint, or White paper background") {
                onDismiss(); onOpenPageBackground()
            }
            ToolTile(Icons.Filled.Pin, "Page Numbers / Bates", "Header or footer numbering with custom prefix & format") {
                onDismiss(); onOpenBates()
            }
            ToolTile(Icons.Filled.TextFields, "Header & Footer", "Left/center/right headers & footers with {page}, {date}, {title}") {
                onDismiss(); onOpenHeaderFooter()
            }
            ToolTile(Icons.Filled.Lock, "Protect PDF (AES-256)", "Encrypt document with password and permissions") {
                onDismiss(); onOpenProtect()
            }
            ToolTile(Icons.Filled.Security, "Security & Permissions", "Inspect encryption scheme and permission flags") {
                onDismiss(); onOpenSecurityInfo()
            }
            ToolTile(Icons.Filled.Verified, "Digital Signatures", "Inspect /Sig fields, signer details & byte ranges") {
                onDismiss(); onOpenDigitalSignatures()
            }
            ToolTile(Icons.Filled.Security, "Sign PDF (PKCS#12 .pfx)", "Digitally sign offline using your .pfx/.p12 certificate") {
                onDismiss(); onOpenSignPkcs12()
            }
            ToolTile(Icons.Filled.CleaningServices, "Sanitize Document", "Strip metadata, scripts/actions, attachments or annotations") {
                onDismiss(); onOpenSanitize()
            }
            ToolTile(Icons.Filled.AutoFixOff, "Search & Redact Patterns", "Find emails, phones, URLs, SSNs or custom regex to redact") {
                onDismiss(); onOpenSearchRedact()
            }
            ToolTile(Icons.Filled.TextFields, "Find & Replace Text", "Cover matched text with whiteout and overlay replacement") {
                onDismiss(); onOpenFindReplace()
            }
            ToolTile(Icons.AutoMirrored.Filled.TextSnippet, "Compare with Another PDF", "Page-by-page text diff summary against a second PDF") {
                onDismiss(); onOpenCompare()
            }
            ToolTile(Icons.Filled.CropSquare, "Page Boxes Inspector", "Inspect MediaBox, CropBox, BleedBox, TrimBox & ArtBox") {
                onDismiss(); onOpenPageBoxes()
            }
            ToolTile(Icons.Filled.Layers, "PDF Layers (OCG)", "Inspect and toggle optional content group visibility") {
                onDismiss(); onOpenLayers()
            }
            ToolTile(Icons.Filled.FileDownload, "Embedded Attachments", "Inspect, attach, extract, or delete embedded files") {
                onDismiss(); onOpenAttachments()
            }
            ToolTile(Icons.Filled.CropSquare, "Crop Pages", "Trim page margins or reset CropBox to MediaBox") {
                onDismiss(); onOpenCropPages()
            }
            if (totalPages > 1) {
                ToolTile(Icons.Filled.Delete, "Delete Pages by Range", "Remove multiple pages at once (e.g. 2-4, 7)") {
                    onDismiss(); onOpenDeleteRange()
                }
                ToolTile(Icons.Filled.FileDownload, "Extract Odd Pages", "Export pages 1, 3, 5... into a new PDF") {
                    onDismiss(); onExtractOddPages()
                }
                ToolTile(Icons.Filled.FileDownload, "Extract Even Pages", "Export pages 2, 4, 6... into a new PDF") {
                    onDismiss(); onExtractEvenPages()
                }
            }
            ToolTile(Icons.Filled.GridView, "Resize / Scale Pages", "Normalize pages to A4, Letter, Legal or A5") {
                onDismiss(); onOpenResizePages()
            }
            ToolTile(Icons.Filled.FolderZip, "Optimize / Compress PDF", "Downsample oversized embedded images to shrink file size") {
                onDismiss(); onOpenOptimizePdf()
            }
            ToolTile(Icons.Filled.GridView, "Booklet & N-Up Export", "Export 2-Up, 4-Up grid, or center-fold booklet PDF") {
                onDismiss(); onOpenImposition()
            }
            ToolTile(Icons.Filled.GridView, "Contact Sheet PDF (3×4)", "Export labeled thumbnail grid sheets for quick overview") {
                onDismiss(); onExportContactSheet()
            }
            ToolTile(Icons.Filled.Image, "Export Grayscale PDF", "Save a black-and-white copy for printing or archiving") {
                onDismiss(); onExportGrayscalePdf()
            }
            ToolTile(Icons.Filled.HorizontalRule, "Measure Shapes (2D CSV)", "Calibrated distance, perimeter & area from drawn shapes") {
                onDismiss(); onOpenMeasurements()
            }
            ToolTile(Icons.AutoMirrored.Filled.RotateRight, "Mirror / Flip Pages", "Flip current page or all pages horizontally/vertically") {
                onDismiss(); onOpenMirrorPages()
            }
            ToolTile(Icons.AutoMirrored.Filled.RotateRight, "Rotate Multiple Pages", "Rotate all, odd, or even pages by ±90° or 180°") {
                onDismiss(); onOpenRotateAll()
            }
            if (totalPages > 1) {
                ToolTile(Icons.Filled.GridView, "Reverse Page Order", "Flip the entire document order from last page to first") {
                    onDismiss(); onReversePages()
                }
            }
            if (wasEncrypted) {
                ToolTile(Icons.Filled.LockOpen, "Save Unencrypted Copy", "Export an unlocked PDF without password protection") {
                    onDismiss(); onSaveUnencryptedCopy()
                }
            }
            ToolTile(Icons.Filled.Info, "Document Properties", "View or update Title, Author, Subject & Keywords") {
                onDismiss(); onOpenMetadata()
            }
            ToolTile(Icons.Filled.EditNote, "Add Form Field", "Author a new Text or CheckBox AcroForm field on this page") {
                onDismiss(); onOpenFormAuthoring()
            }
            if (linkCount > 0) {
                ToolTile(Icons.Filled.Link, "Document Links ($linkCount)", "Browse, jump to, open, or copy links in this PDF") {
                    onDismiss(); onOpenLinks()
                }
            }
            ToolTile(Icons.Filled.Image, "Export Current Page to PNG", "High-DPI PNG image export") {
                onDismiss(); onExportCurrentPagePng()
            }
            ToolTile(Icons.Filled.Share, "Share Current Page as PNG", "Send the current page as an image via Share sheet") {
                onDismiss(); onShareCurrentPagePng()
            }
            ToolTile(Icons.Filled.FolderZip, "Export All Pages (PNG ZIP)", "Render every page to PNG inside a ZIP archive") {
                onDismiss(); onExportAllPagesPng()
            }
            ToolTile(Icons.AutoMirrored.Filled.TextSnippet, "Extract Full Text (.txt)", "Clean ligature-healed document text") {
                onDismiss(); onExtractText()
            }
            ToolTile(Icons.Filled.Print, "Print Document", "Native Android Print Spooler") {
                onDismiss(); onPrint()
            }
            if (totalPages > 1) {
                ToolTile(Icons.Filled.Print, "Print Current Page ($currentPage1Based)", "Send only page $currentPage1Based to Print Spooler") {
                    onDismiss(); onPrintCurrentPage()
                }
                ToolTile(Icons.Filled.Print, "Print Page Range...", "Print specific pages (e.g. 1-3, 5)") {
                    onDismiss(); onOpenPrintRange()
                }
            }
            ToolTile(Icons.Filled.Share, "Share PDF", "Send current PDF via Android Share sheet") {
                onDismiss(); onShare()
            }
            ToolTile(Icons.Filled.SaveAs, "Save As New PDF Copy", "Save via Storage Access Framework") {
                onDismiss(); onSaveAs()
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToolChip(
    mode: ToolMode,
    icon: ImageVector,
    label: String,
    activeTool: ToolMode,
    onClick: () -> Unit
) {
    FilterChip(
        selected = activeTool == mode,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) }
    )
}

@Composable
private fun ToolTile(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.Medium) },
        supportingContent = { Text(subtitle, style = MaterialTheme.typography.bodySmall) },
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        modifier = Modifier.clickable(onClick = onClick)
    )
}

// --- Modal Dialogs ---

@Composable
fun PasswordUnlockDialog(
    fileName: String,
    errorMessage: String?,
    onUnlock: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var showPw by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Password Required") },
        text = {
            Column {
                Text("\"$fileName\" is encrypted. Enter the password to open it.")
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Document Password") },
                    singleLine = true,
                    visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPw = !showPw }) {
                            Icon(if (showPw) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
                        }
                    },
                    isError = errorMessage != null,
                    supportingText = errorMessage?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(enabled = password.isNotEmpty(), onClick = { onUnlock(password) }) {
                Text("Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PageBackgroundDialog(
    onApply: (colorArgb: Long, label: String) -> Unit,
    onDismiss: () -> Unit
) {
    val swatches = listOf(
        Triple("Warm Cream", 0xFFFBF3E4L, "warm cream paper"),
        Triple("Soft Gray", 0xFFF1F5F9L, "soft gray paper"),
        Triple("Sage Mint", 0xFFECFDF5L, "soft mint paper"),
        Triple("Pure White", 0xFFFFFFFFL, "white paper")
    )
    var selectedIdx by remember { mutableIntStateOf(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Page Background Tint") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Adds a solid background tint behind existing page contents across all pages:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                swatches.forEachIndexed { idx, (label, argb, _) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedIdx = idx }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(28.dp),
                            shape = CircleShape,
                            color = Color(argb),
                            border = BorderStroke(
                                if (selectedIdx == idx) 2.5.dp else 1.dp,
                                if (selectedIdx == idx) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {}
                        Text(label, fontWeight = if (selectedIdx == idx) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val chosen = swatches[selectedIdx]
                onApply(chosen.second, chosen.first)
            }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Suppress("DEPRECATION")
@Composable
fun WatermarkDialog(
    onApply: (WatermarkConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("CONFIDENTIAL") }
    var angle by remember { mutableFloatStateOf(45f) }
    var opacity by remember { mutableFloatStateOf(0.25f) }
    var fontSize by remember { mutableFloatStateOf(48f) }
    var colorArgb by remember { mutableLongStateOf(0xFFDC2626L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Watermark") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Watermark Text") },
                    supportingText = if (text.isBlank()) ({ Text("Blank defaults to CONFIDENTIAL") }) else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    listOf("CONFIDENTIAL", "DRAFT", "SAMPLE", "COPY").forEach { preset ->
                        FilterChip(
                            selected = text.equals(preset, ignoreCase = true),
                            onClick = { text = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Angle (${angle.toInt()}°)", style = MaterialTheme.typography.labelMedium)
                Slider(value = angle, onValueChange = { angle = it }, valueRange = -90f..90f)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(-45, 0, 45, 90).forEach { presetDeg ->
                        FilterChip(
                            selected = angle.toInt() == presetDeg,
                            onClick = { angle = presetDeg.toFloat() },
                            label = { Text("${presetDeg}°") }
                        )
                    }
                }
                Text("Opacity (${(opacity * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
                Slider(value = opacity, onValueChange = { opacity = it }, valueRange = 0.08f..0.9f)
                Text("Font Size (${fontSize.toInt()} pt)", style = MaterialTheme.typography.labelMedium)
                Slider(value = fontSize, onValueChange = { fontSize = it }, valueRange = 18f..96f)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ColorSwatches.forEach { argb ->
                        Surface(
                            modifier = Modifier.size(28.dp).clickable { colorArgb = argb },
                            shape = CircleShape,
                            color = Color(argb),
                            border = if (colorArgb == argb) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onApply(
                    WatermarkConfig(
                        text = text.trim().ifBlank { "CONFIDENTIAL" },
                        angleDeg = angle.toInt(),
                        opacity = opacity,
                        fontSizePt = fontSize.toInt(),
                        colorArgb = colorArgb
                    )
                )
            }) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeaderFooterDialog(
    onApply: (HeaderFooterConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var hLeft by remember { mutableStateOf("") }
    var hCenter by remember { mutableStateOf("") }
    var hRight by remember { mutableStateOf("") }
    var fLeft by remember { mutableStateOf("") }
    var fCenter by remember { mutableStateOf("Page {page} of {total}") }
    var fRight by remember { mutableStateOf("") }
    var fontSize by remember { mutableStateOf("9") }
    val parsedSize = fontSize.toIntOrNull()
    val sizeValid = parsedSize != null && parsedSize in 7..24
    val cfg = HeaderFooterConfig(hLeft, hCenter, hRight, fLeft, fCenter, fRight, parsedSize?.coerceIn(7, 24) ?: 9)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Header & Footer") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Placeholders: {page}, {total}, {date}, {title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = false,
                        onClick = { hLeft = "{title}"; hCenter = ""; hRight = "{date}"; fLeft = ""; fCenter = "Page {page} of {total}"; fRight = "" },
                        label = { Text("Title + Date + Page") }
                    )
                }
                Text("Header", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(value = hLeft, onValueChange = { hLeft = it }, label = { Text("Left") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hCenter, onValueChange = { hCenter = it }, label = { Text("Center") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = hRight, onValueChange = { hRight = it }, label = { Text("Right") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Text("Footer", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(value = fLeft, onValueChange = { fLeft = it }, label = { Text("Left") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fCenter, onValueChange = { fCenter = it }, label = { Text("Center") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fRight, onValueChange = { fRight = it }, label = { Text("Right") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = fontSize,
                    onValueChange = { fontSize = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Font Size (7–24 pt)") },
                    isError = !sizeValid,
                    supportingText = if (!sizeValid) ({ Text("Enter a font size between 7 and 24 pt") }) else null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(enabled = cfg.hasContent && sizeValid, onClick = { onApply(cfg) }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BatesDialog(
    totalPages: Int = 1,
    onApply: (BatesConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var format by remember { mutableStateOf("Page {page} of {total}") }
    var prefix by remember { mutableStateOf("") }
    var startNumber by remember { mutableStateOf("1") }
    var fontSize by remember { mutableStateOf("10") }
    var position by remember { mutableStateOf(BatesPosition.BOTTOM_CENTER) }

    val parsedStart = startNumber.toIntOrNull()
    val startValid = parsedStart != null && parsedStart >= 1
    val parsedFont = fontSize.toIntOrNull()
    val fontValid = parsedFont != null && parsedFont in 7..36
    val safeStart = parsedStart?.coerceAtLeast(1) ?: 1
    val safeLast = safeStart + (totalPages.coerceAtLeast(1) - 1)
    val safeFmt = format.ifBlank { "Page {page} of {total}" }
    val cleanPrefix = prefix.trim()
    val firstSample = safeFmt.replace("{page}", safeStart.toString()).replace("{total}", safeLast.toString())
    val lastSample = safeFmt.replace("{page}", safeLast.toString()).replace("{total}", safeLast.toString())
    val previewFirst = if (cleanPrefix.isNotEmpty()) "$cleanPrefix $firstSample" else firstSample
    val previewLast = if (cleanPrefix.isNotEmpty()) "$cleanPrefix $lastSample" else lastSample

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Page & Bates Numbering") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = format,
                    onValueChange = { format = it },
                    label = { Text("Format ({page}, {total})") },
                    supportingText = {
                        Text(
                            if (totalPages > 1) "Preview: $previewFirst  →  $previewLast" else "Preview: $previewFirst"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    listOf("Page {page} of {total}", "{page}/{total}", "Page {page}").forEach { preset ->
                        FilterChip(
                            selected = format == preset,
                            onClick = { format = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    label = { Text("Optional Prefix (e.g. EXH-)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startNumber,
                        onValueChange = { startNumber = it.filter(Char::isDigit) },
                        label = { Text("Start #") },
                        singleLine = true,
                        isError = !startValid,
                        supportingText = if (!startValid) ({ Text(">= 1") }) else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fontSize,
                        onValueChange = { fontSize = it.filter(Char::isDigit) },
                        label = { Text("Font pt (7–36)") },
                        singleLine = true,
                        isError = !fontValid,
                        supportingText = if (!fontValid) ({ Text("7–36 pt") }) else null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("Anchor Position", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BatesPosition.entries.forEach { pos ->
                        FilterChip(
                            selected = position == pos,
                            onClick = { position = pos },
                            label = { Text(pos.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = startValid && fontValid,
                onClick = {
                    onApply(
                        BatesConfig(
                            format = safeFmt,
                            position = position,
                            startNumber = safeStart,
                            prefix = cleanPrefix,
                            fontSizePt = parsedFont?.coerceIn(7, 36) ?: 10
                        )
                    )
                }
            ) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SplitDialog(
    totalPages: Int,
    onSplit: (byRanges: Boolean, rangeSpec: String, pagesPerChunk: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var byRanges by remember { mutableStateOf(true) }
    var rangeSpec by remember { mutableStateOf(if (totalPages > 1) "1-1, 2-$totalPages" else "1") }
    var pagesPerChunk by remember { mutableStateOf("1") }

    val rangePreview = remember(rangeSpec, totalPages) {
        runCatching { PdfCoordinateMapper.parsePageRanges(rangeSpec, totalPages) }
    }
    val rangeError = rangePreview.exceptionOrNull()?.message
    val rangeCount = rangePreview.getOrNull()?.size ?: 0
    val chunkValue = pagesPerChunk.toIntOrNull()?.takeIf { it >= 1 }
    val chunkCount = if (chunkValue != null && totalPages > 0) (totalPages + chunkValue - 1) / chunkValue else 0
    val canSplit = if (byRanges) (rangeError == null && rangeCount > 0) else (chunkValue != null && totalPages > 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Split PDF ($totalPages pages)") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { byRanges = true }) {
                    RadioButton(selected = byRanges, onClick = { byRanges = true })
                    Text("Split by page ranges (e.g. 1-3, 5)")
                }
                if (byRanges) {
                    if (totalPages >= 2) {
                        val firstRestSpec = "1-1, 2-$totalPages"
                        val mid = (totalPages + 1) / 2
                        val halvesSpec = "1-$mid, ${mid + 1}-$totalPages"
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            FilterChip(
                                selected = rangeSpec.trim() == firstRestSpec,
                                onClick = { rangeSpec = firstRestSpec },
                                label = { Text("First & Rest") }
                            )
                            if (totalPages >= 3) {
                                val lastRestSpec = "1-${totalPages - 1}, $totalPages-$totalPages"
                                FilterChip(
                                    selected = rangeSpec.trim() == lastRestSpec,
                                    onClick = { rangeSpec = lastRestSpec },
                                    label = { Text("Rest & Last") }
                                )
                                FilterChip(
                                    selected = rangeSpec.trim() == halvesSpec,
                                    onClick = { rangeSpec = halvesSpec },
                                    label = { Text("Halves") }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = rangeSpec,
                        onValueChange = { rangeSpec = it },
                        label = { Text("Page ranges") },
                        isError = rangeError != null,
                        supportingText = {
                            Text(
                                rangeError ?: "Will create $rangeCount PDF file${if (rangeCount == 1) "" else "s"}"
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { if (canSplit) onSplit(byRanges, rangeSpec, chunkValue ?: 1) }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { byRanges = false }) {
                    RadioButton(selected = !byRanges, onClick = { byRanges = false })
                    Text("Split every N pages")
                }
                if (!byRanges) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        listOf(1, 2, 5, 10).forEach { preset ->
                            FilterChip(
                                selected = chunkValue == preset,
                                onClick = { pagesPerChunk = preset.toString() },
                                label = { Text("$preset") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = pagesPerChunk,
                        onValueChange = { pagesPerChunk = it.filter(Char::isDigit) },
                        label = { Text("Pages per file") },
                        isError = chunkValue == null,
                        supportingText = {
                            Text(
                                if (chunkValue == null) {
                                    "Enter 1 or more pages per file"
                                } else {
                                    "Will create $chunkCount PDF file${if (chunkCount == 1) "" else "s"}"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (canSplit) onSplit(byRanges, rangeSpec, chunkValue ?: 1) }
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = canSplit,
                onClick = {
                    onSplit(byRanges, rangeSpec, chunkValue ?: 1)
                }
            ) { Text("Split") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun SplitResultsDialog(
    outputs: List<SplitOutputFile>,
    onSaveOutput: (SplitOutputFile) -> Unit,
    onShareOutput: (SplitOutputFile) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copiedList by remember(outputs) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Split Ready (${outputs.size} files)") },
        text = {
            Column {
                Text(
                    "Save or share each generated PDF below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    itemsIndexed(outputs) { idx, item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${idx + 1}. ${item.suggestedName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(item.file.length()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onShareOutput(item) }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share")
                            }
                            TextButton(onClick = { onSaveOutput(item) }) {
                                Text("Save")
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        },
        dismissButton = if (outputs.isNotEmpty()) {
            {
                TextButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (cm != null) {
                            val listText = outputs.mapIndexed { idx, it ->
                                "${idx + 1}. ${it.suggestedName} (${com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(it.file.length())})"
                            }.joinToString("\n")
                            cm.setPrimaryClip(ClipData.newPlainText("Split PDF Files", listText))
                            copiedList = true
                        }
                    }
                ) {
                    Text(if (copiedList) "Copied" else "Copy List")
                }
            }
        } else null
    )
}

@Composable
fun MergeDialog(
    hasCurrentDocument: Boolean,
    currentDocName: String,
    resolveName: (Uri) -> String?,
    onMerge: (uris: List<Uri>, includeCurrentFirst: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var includeCurrentFirst by remember { mutableStateOf(hasCurrentDocument) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedUris = (selectedUris + uris).distinct()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Merge PDFs") },
        text = {
            Column {
                if (hasCurrentDocument) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { includeCurrentFirst = !includeCurrentFirst }
                    ) {
                        Checkbox(checked = includeCurrentFirst, onCheckedChange = { includeCurrentFirst = it })
                        Text("Start with \"$currentDocName\"", style = MaterialTheme.typography.bodySmall)
                    }
                }
                OutlinedButton(
                    onClick = { picker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Add PDF Files...")
                }
                Spacer(Modifier.height(8.dp))
                if (selectedUris.isEmpty()) {
                    Text("No additional PDF files queued.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${selectedUris.size} file${if (selectedUris.size == 1) "" else "s"} queued",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selectedUris.size > 1) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                TextButton(onClick = { selectedUris = selectedUris.reversed() }) {
                                    Text("Reverse")
                                }
                                TextButton(onClick = { selectedUris = emptyList() }) {
                                    Text("Clear All")
                                }
                            }
                        }
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                        itemsIndexed(selectedUris) { idx, uri ->
                            val name = remember(uri) { resolveName(uri) ?: "Document_${idx + 1}.pdf" }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "${idx + 1}. $name",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                IconButton(
                                    enabled = idx > 0,
                                    onClick = {
                                        val m = selectedUris.toMutableList()
                                        val tmp = m[idx - 1]; m[idx - 1] = m[idx]; m[idx] = tmp
                                        selectedUris = m
                                    }
                                ) { Icon(Icons.Filled.ArrowUpward, null, Modifier.size(16.dp)) }
                                IconButton(
                                    enabled = idx < selectedUris.lastIndex,
                                    onClick = {
                                        val m = selectedUris.toMutableList()
                                        val tmp = m[idx + 1]; m[idx + 1] = m[idx]; m[idx] = tmp
                                        selectedUris = m
                                    }
                                ) { Icon(Icons.Filled.ArrowDownward, null, Modifier.size(16.dp)) }
                                IconButton(onClick = {
                                    selectedUris = selectedUris.toMutableList().apply { removeAt(idx) }
                                }) { Icon(Icons.Filled.Delete, null, Modifier.size(16.dp)) }
                            }
                        }
                    }
                }
                val totalSources = selectedUris.size + (if (includeCurrentFirst && hasCurrentDocument) 1 else 0)
                if (totalSources < 2) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Add at least ${2 - totalSources} more PDF to merge.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            val totalSources = selectedUris.size + (if (includeCurrentFirst && hasCurrentDocument) 1 else 0)
            Button(
                enabled = totalSources >= 2,
                onClick = { onMerge(selectedUris, includeCurrentFirst) }
            ) { Text("Merge ($totalSources)") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ProtectPdfDialog(
    onProtect: (password: String, allowPrint: Boolean, allowCopy: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var allowPrint by remember { mutableStateOf(true) }
    var allowCopy by remember { mutableStateOf(true) }

    val passwordsMatch = password.isNotEmpty() && password == confirm
    val strengthScore = remember(password) {
        var score = 0
        if (password.length >= 6) score++
        if (password.length >= 10) score++
        if (password.any { it.isDigit() } && password.any { it.isLetter() }) score++
        if (password.any { !it.isLetterOrDigit() } || (password.any { it.isUpperCase() } && password.any { it.isLowerCase() })) score++
        score
    }
    val strengthLabel = when (strengthScore) {
        0, 1 -> "Weak"
        2 -> "Fair"
        3 -> "Strong"
        else -> "Very Strong"
    }
    val strengthColor = when (strengthScore) {
        0, 1 -> Color(0xFFDC2626)
        2 -> Color(0xFFD97706)
        3 -> Color(0xFF2563EB)
        else -> Color(0xFF16A34A)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Protect PDF (AES-256)") },
        text = {
            Column {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (password.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { (strengthScore / 4f).coerceIn(0.15f, 1f) },
                            color = strengthColor,
                            modifier = Modifier.weight(1f).height(5.dp)
                        )
                        Text(
                            strengthLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = strengthColor
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirm Password") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (passwordsMatch) {
                                onProtect(password, allowPrint, allowCopy)
                            }
                        }
                    ),
                    visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                    isError = confirm.isNotEmpty() && !passwordsMatch,
                    supportingText = if (confirm.isNotEmpty()) {
                        { Text(if (passwordsMatch) "Passwords match" else "Passwords do not match") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showPasswords = !showPasswords }) {
                    Checkbox(checked = showPasswords, onCheckedChange = { showPasswords = it })
                    Text("Show Passwords", style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = !allowPrint && !allowCopy,
                        onClick = { allowPrint = false; allowCopy = false },
                        label = { Text("View Only") }
                    )
                    FilterChip(
                        selected = allowPrint && !allowCopy,
                        onClick = { allowPrint = true; allowCopy = false },
                        label = { Text("Print Only") }
                    )
                    FilterChip(
                        selected = allowPrint && allowCopy,
                        onClick = { allowPrint = true; allowCopy = true },
                        label = { Text("Full Access") }
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { allowPrint = !allowPrint }) {
                    Checkbox(checked = allowPrint, onCheckedChange = { allowPrint = it })
                    Text("Allow Printing", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { allowCopy = !allowCopy }) {
                    Checkbox(checked = allowCopy, onCheckedChange = { allowCopy = it })
                    Text("Allow Copying Text", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(enabled = passwordsMatch, onClick = { onProtect(password, allowPrint, allowCopy) }) {
                Text("Encrypt & Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun MetadataDialog(
    metadata: DocumentMetadata,
    suggestedTitle: String = "",
    wordCount: Int = 0,
    charCount: Int = 0,
    linkCount: Int = 0,
    onSave: (DocumentMetadata) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember(metadata) { mutableStateOf(metadata.title) }
    var author by remember(metadata) { mutableStateOf(metadata.author) }
    var subject by remember(metadata) { mutableStateOf(metadata.subject) }
    var keywords by remember(metadata) { mutableStateOf(metadata.keywords) }
    val context = LocalContext.current
    var copiedInfo by remember(metadata) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Document Properties") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = "${metadata.pageCount} pages • ${com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(metadata.fileSizeBytes)} • Encrypted: ${if (metadata.isEncrypted) "Yes" else "No"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val readTimeSuffix = if (wordCount > 0) " • ~${(wordCount + 199) / 200} min read" else ""
                Text(
                    text = "Words: $wordCount • Characters: $charCount • Links: $linkCount$readTimeSuffix",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (cm != null) {
                                val summary = buildString {
                                    if (title.isNotBlank()) appendLine("Title: ${title.trim()}")
                                    if (author.isNotBlank()) appendLine("Author: ${author.trim()}")
                                    if (subject.isNotBlank()) appendLine("Subject: ${subject.trim()}")
                                    if (keywords.isNotBlank()) appendLine("Keywords: ${keywords.trim()}")
                                    appendLine("Pages: ${metadata.pageCount}")
                                    appendLine("Size: ${com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(metadata.fileSizeBytes)}")
                                    appendLine("Encrypted: ${if (metadata.isEncrypted) "Yes" else "No"}")
                                    append("Words: $wordCount | Characters: $charCount | Links: $linkCount")
                                }
                                cm.setPrimaryClip(ClipData.newPlainText("Document Properties", summary))
                                copiedInfo = true
                            }
                        }
                    ) {
                        Icon(if (copiedInfo) Icons.Filled.Check else Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (copiedInfo) "Copied Info" else "Copy Info")
                    }
                    if (suggestedTitle.isNotBlank() && title.trim() != suggestedTitle) {
                        TextButton(onClick = { title = suggestedTitle }) {
                            Text("Use Filename")
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Author") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = keywords, onValueChange = { keywords = it }, label = { Text("Keywords") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val updated = metadata.copy(
                    title = title.trim(),
                    author = author.trim(),
                    subject = subject.trim(),
                    keywords = keywords.trim()
                )
                if (updated != metadata) onSave(updated) else onDismiss()
            }) { Text("Save") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (title.isNotEmpty() || author.isNotEmpty() || subject.isNotEmpty() || keywords.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            title = ""
                            author = ""
                            subject = ""
                            keywords = ""
                        }
                    ) { Text("Clear") }
                }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@Composable
fun FormFillerDialog(
    fields: List<FormFieldItem>,
    onExportJson: (List<FormFieldItem>) -> Unit = {},
    onImportJson: () -> Unit = {},
    onUpdateFieldProperties: (FormFieldItem) -> Unit = {},
    onSaveFields: (List<FormFieldItem>) -> Unit,
    onDismiss: () -> Unit
) {
    var editable by remember(fields) { mutableStateOf(fields) }
    var filterQuery by remember(fields) { mutableStateOf("") }
    var inspectingField by remember(fields) { mutableStateOf<FormFieldItem?>(null) }
    val context = LocalContext.current
    var copiedValues by remember(fields) { mutableStateOf(false) }
    inspectingField?.let { target ->
        FormFieldPropertiesDialog(
            field = target,
            onSave = { updated ->
                inspectingField = null
                onUpdateFieldProperties(updated)
            },
            onDismiss = { inspectingField = null }
        )
    }
    val hasChanges = editable != fields
    val readOnlyCount = remember(fields) { fields.count { it.isReadOnly } }
    val missingRequiredCount = remember(editable) {
        editable.count { f ->
            f.isRequired && !f.isReadOnly && if (f.isCheckBox) !f.isChecked else f.value.isBlank()
        }
    }
    val canResetDefaults = remember(editable) {
        editable.any { f ->
            !f.isReadOnly && if (f.isCheckBox) f.isChecked != f.defaultChecked else f.value != f.defaultValue
        }
    }
    val filteredEntries = remember(editable, filterQuery) {
        val q = filterQuery.trim()
        editable.mapIndexedNotNull { idx, field ->
            if (q.isEmpty() || field.qualifiedName.contains(q, ignoreCase = true)) idx to field else null
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (fields.isNotEmpty()) "Fill PDF Form Fields (${fields.size})" else "Fill PDF Form Fields")
        },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = false,
                        enabled = fields.isNotEmpty(),
                        onClick = { onExportJson(editable) },
                        label = { Text("Export JSON") }
                    )
                    FilterChip(
                        selected = false,
                        enabled = fields.isNotEmpty(),
                        onClick = onImportJson,
                        label = { Text("Import JSON") }
                    )
                    FilterChip(
                        selected = copiedValues,
                        enabled = editable.isNotEmpty(),
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (cm != null) {
                                val text = editable.joinToString("\n") { f ->
                                    val v = if (f.isCheckBox) (if (f.isChecked) "Yes" else "Off") else f.value
                                    "${f.qualifiedName}: $v"
                                }
                                cm.setPrimaryClip(ClipData.newPlainText("Form Values", text))
                                copiedValues = true
                            }
                        },
                        label = { Text(if (copiedValues) "Copied" else "Copy Values") }
                    )
                    val hasAnyFilled = editable.any { f -> !f.isReadOnly && if (f.isCheckBox) f.isChecked else f.value.isNotEmpty() }
                    FilterChip(
                        selected = false,
                        enabled = hasAnyFilled,
                        onClick = {
                            editable = editable.map { f ->
                                if (f.isReadOnly) f
                                else if (f.isCheckBox) f.copy(isChecked = false, value = "Off")
                                else f.copy(value = "")
                            }
                        },
                        label = { Text("Clear Values") }
                    )
                }
                if (readOnlyCount > 0 || missingRequiredCount > 0) {
                    val parts = buildList {
                        if (readOnlyCount > 0) {
                            add("${fields.size - readOnlyCount} editable")
                            add("$readOnlyCount read-only")
                        }
                        if (missingRequiredCount > 0) {
                            add("$missingRequiredCount required empty")
                        }
                    }
                    Text(
                        text = parts.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (missingRequiredCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                if (fields.size >= 6) {
                    OutlinedTextField(
                        value = filterQuery,
                        onValueChange = { filterQuery = it },
                        placeholder = { Text("Filter fields...") },
                        singleLine = true,
                        trailingIcon = if (filterQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { filterQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear filter")
                                }
                            }
                        } else null,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                    )
                }
                if (filteredEntries.isEmpty()) {
                    Text(
                        "No matching form fields.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        itemsIndexed(filteredEntries) { _, (idx, field) ->
                            val isMissingReq = field.isRequired && !field.isReadOnly &&
                                if (field.isCheckBox) !field.isChecked else field.value.isBlank()
                            val displayName = if (field.isRequired) "${field.qualifiedName} *" else field.qualifiedName
                            if (field.isCheckBox) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !field.isReadOnly) {
                                            editable = editable.toMutableList().apply {
                                                set(idx, field.copy(isChecked = !field.isChecked))
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = field.isChecked,
                                        enabled = !field.isReadOnly,
                                        onCheckedChange = { chk ->
                                            editable = editable.toMutableList().apply {
                                                set(idx, field.copy(isChecked = chk))
                                            }
                                        }
                                    )
                                    Text(
                                        text = if (field.isReadOnly) "$displayName (Read-only)" else displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = when {
                                            isMissingReq -> MaterialTheme.colorScheme.error
                                            field.isReadOnly -> MaterialTheme.colorScheme.onSurfaceVariant
                                            else -> Color.Unspecified
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { inspectingField = field },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Info, contentDescription = "Field properties", modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = field.value,
                                        onValueChange = { v ->
                                            val clamped = if (field.maxLength > 0) v.take(field.maxLength) else v
                                            editable = editable.toMutableList().apply {
                                                set(idx, field.copy(value = clamped))
                                            }
                                        },
                                        enabled = !field.isReadOnly,
                                        isError = isMissingReq,
                                        label = { Text(displayName) },
                                        supportingText = when {
                                            field.isReadOnly -> ({ Text("Read-only field") })
                                            isMissingReq -> ({ Text("Required field") })
                                            field.maxLength > 0 && field.tooltip.isNotBlank() -> ({ Text("${field.tooltip} (${field.value.length}/${field.maxLength})") })
                                            field.maxLength > 0 -> ({ Text("${field.value.length}/${field.maxLength} chars") })
                                            field.tooltip.isNotBlank() -> ({ Text(field.tooltip) })
                                            else -> null
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { inspectingField = field },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Info, contentDescription = "Field properties", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = hasChanges, onClick = { onSaveFields(editable) }) { Text("Apply Fields") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (canResetDefaults) {
                    TextButton(onClick = {
                        editable = editable.map { f ->
                            if (f.isReadOnly) f
                            else if (f.isCheckBox) f.copy(isChecked = f.defaultChecked, value = if (f.defaultChecked) "Yes" else "Off")
                            else f.copy(value = f.defaultValue)
                        }
                    }) { Text("Defaults") }
                }
                if (hasChanges) {
                    TextButton(onClick = { editable = fields }) { Text("Reset") }
                }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun AddFormFieldDialog(
    currentPage1Based: Int,
    onAdd: (name: String, isCheckBox: Boolean, isRequired: Boolean, tooltip: String, defaultValue: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isCheckBox by remember { mutableStateOf(false) }
    var isRequired by remember { mutableStateOf(false) }
    var tooltip by remember { mutableStateOf("") }
    var defaultValue by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Form Field (Page $currentPage1Based)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !isCheckBox,
                        onClick = { isCheckBox = false },
                        label = { Text("Text Field") }
                    )
                    FilterChip(
                        selected = isCheckBox,
                        onClick = { isCheckBox = true },
                        label = { Text("CheckBox") }
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Field Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tooltip,
                    onValueChange = { tooltip = it },
                    label = { Text("Tooltip (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!isCheckBox) {
                    OutlinedTextField(
                        value = defaultValue,
                        onValueChange = { defaultValue = it },
                        label = { Text("Default Value (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { isRequired = !isRequired },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = isRequired, onCheckedChange = { isRequired = it })
                    Text("Required field")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onAdd(name.trim(), isCheckBox, isRequired, tooltip.trim(), defaultValue) }
            ) { Text("Add Field") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun FormFieldPropertiesDialog(
    field: FormFieldItem,
    onSave: (FormFieldItem) -> Unit,
    onDismiss: () -> Unit
) {
    var tooltip by remember(field.qualifiedName) { mutableStateOf(field.tooltip) }
    var isReadOnly by remember(field.qualifiedName) { mutableStateOf(field.isReadOnly) }
    var isRequired by remember(field.qualifiedName) { mutableStateOf(field.isRequired) }
    var maxLenText by remember(field.qualifiedName) { mutableStateOf(if (field.maxLength > 0) field.maxLength.toString() else "") }
    var optionsText by remember(field.qualifiedName) { mutableStateOf(field.options.joinToString("\n")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Field Properties") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(field.qualifiedName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Type: ${field.fieldType}" +
                        if (field.defaultValue.isNotBlank()) " • Default: ${field.defaultValue}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = tooltip,
                    onValueChange = { tooltip = it },
                    label = { Text("Tooltip (/TU)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { isRequired = !isRequired },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = isRequired, onCheckedChange = { isRequired = it })
                    Text("Required field")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { isReadOnly = !isReadOnly },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = isReadOnly, onCheckedChange = { isReadOnly = it })
                    Text("Read-only field")
                }
                if (field.fieldType == "Text") {
                    OutlinedTextField(
                        value = maxLenText,
                        onValueChange = { maxLenText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Max Length (0 = unlimited)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (field.fieldType == "Choice") {
                    OutlinedTextField(
                        value = optionsText,
                        onValueChange = { optionsText = it },
                        label = { Text("Options (one per line)") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            val parsedOpts = if (field.fieldType == "Choice") {
                optionsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            } else {
                field.options
            }
            val candidate = field.copy(
                tooltip = tooltip.trim(),
                isReadOnly = isReadOnly,
                isRequired = isRequired,
                maxLength = maxLenText.toIntOrNull() ?: 0,
                options = parsedOpts
            )
            Button(enabled = candidate != field, onClick = { onSave(candidate) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun FloatingTextDialog(
    initial: FloatingTextItem,
    onSave: (FloatingTextItem) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(initial.id) { mutableStateOf(initial.text) }
    var fontFamily by remember(initial.id) { mutableStateOf(initial.fontFamily) }
    var fontSize by remember(initial.id) { mutableFloatStateOf(initial.fontSizePt) }
    var isBold by remember(initial.id) { mutableStateOf(initial.isBold) }
    var isItalic by remember(initial.id) { mutableStateOf(initial.isItalic) }
    var align by remember(initial.id) { mutableStateOf(initial.align) }
    var colorArgb by remember(initial.id) { mutableLongStateOf(initial.colorArgb) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Text Box") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Text Content") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    listOf("Helvetica", "Times", "Courier").forEach { f ->
                        FilterChip(selected = fontFamily == f, onClick = { fontFamily = f }, label = { Text(f) })
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    FilterChip(selected = isBold, onClick = { isBold = !isBold }, label = { Icon(Icons.Filled.FormatBold, contentDescription = "Bold") })
                    FilterChip(selected = isItalic, onClick = { isItalic = !isItalic }, label = { Icon(Icons.Filled.FormatItalic, contentDescription = "Italic") })
                    FilterChip(selected = align == TextBoxAlign.LEFT, onClick = { align = TextBoxAlign.LEFT }, label = { Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, contentDescription = "Align left") })
                    FilterChip(selected = align == TextBoxAlign.CENTER, onClick = { align = TextBoxAlign.CENTER }, label = { Icon(Icons.Filled.FormatAlignCenter, contentDescription = "Align center") })
                    FilterChip(selected = align == TextBoxAlign.RIGHT, onClick = { align = TextBoxAlign.RIGHT }, label = { Icon(Icons.AutoMirrored.Filled.FormatAlignRight, contentDescription = "Align right") })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Size: ${fontSize.toInt()} pt", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { fontSize = (fontSize - 2f).coerceAtLeast(8f) }) { Text("-2") }
                        TextButton(onClick = { fontSize = (fontSize + 2f).coerceAtMost(72f) }) { Text("+2") }
                    }
                }
                @Suppress("DEPRECATION")
                Slider(value = fontSize.coerceIn(8f, 72f), onValueChange = { fontSize = it }, valueRange = 8f..72f)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    listOf(12, 16, 20, 24, 36).forEach { pt ->
                        FilterChip(
                            selected = fontSize.toInt() == pt,
                            onClick = { fontSize = pt.toFloat() },
                            label = { Text("${pt}pt") }
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ColorSwatches.forEach { argb ->
                        Surface(
                            modifier = Modifier.size(26.dp).clickable { colorArgb = argb },
                            shape = CircleShape,
                            color = Color(argb),
                            border = if (colorArgb == argb) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            val candidate = initial.copy(
                text = text.trim(),
                fontFamily = fontFamily,
                fontSizePt = fontSize,
                isBold = isBold,
                isItalic = isItalic,
                align = align,
                colorArgb = colorArgb
            )
            val unchangedExisting = initial.text.isNotEmpty() && candidate == initial
            Button(enabled = text.isNotBlank() && !unchangedExisting, onClick = {
                onSave(candidate)
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun StickyNoteDialog(
    initial: StickyNoteItem,
    onSave: (StickyNoteItem) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember(initial.id) { mutableStateOf(initial.text) }
    var author by remember(initial.id) { mutableStateOf(initial.author) }
    var colorArgb by remember(initial.id) { mutableLongStateOf(initial.colorArgb) }
    var reviewStatus by remember(initial.id) { mutableStateOf(initial.reviewStatus) }
    var replies by remember(initial.id) { mutableStateOf(initial.replies) }
    var draftReply by remember(initial.id) { mutableStateOf("") }
    val noteColors = listOf(0xFFFACC15L, 0xFF60A5FAL, 0xFF4ADE80L, 0xFFF472B6L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sticky Note") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Author") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Comment") },
                    supportingText = if (text.isNotEmpty()) ({ Text("${text.length} chars") }) else null,
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    noteColors.forEach { c ->
                        Surface(
                            modifier = Modifier.size(28.dp).clickable { colorArgb = c },
                            shape = CircleShape,
                            color = Color(c),
                            border = if (colorArgb == c) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {}
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Review Status", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReviewStatus.entries.forEach { status ->
                        FilterChip(
                            selected = reviewStatus == status,
                            onClick = { reviewStatus = status },
                            label = { Text(status.label) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                Text(
                    if (replies.isEmpty()) "Replies" else "Replies (${replies.size})",
                    style = MaterialTheme.typography.labelMedium
                )
                replies.forEach { reply ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                reply.author.ifBlank { "Note" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(reply.text, style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(
                            onClick = { replies = replies.filterNot { it.id == reply.id } },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Delete reply", modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = draftReply,
                        onValueChange = { draftReply = it },
                        placeholder = { Text("Add reply...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (draftReply.isNotBlank()) {
                                    replies = replies + NoteReply(
                                        author = author.trim().ifEmpty { "Personal PDF Suite" },
                                        text = draftReply.trim()
                                    )
                                    draftReply = ""
                                }
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        enabled = draftReply.isNotBlank(),
                        onClick = {
                            replies = replies + NoteReply(
                                author = author.trim().ifEmpty { "Personal PDF Suite" },
                                text = draftReply.trim()
                            )
                            draftReply = ""
                        }
                    ) { Text("Add") }
                }
            }
        },
        confirmButton = {
            val isUnchangedExisting = initial.text.isNotEmpty() &&
                draftReply.isBlank() &&
                text.trim() == initial.text &&
                author.trim() == initial.author &&
                colorArgb == initial.colorArgb &&
                reviewStatus == initial.reviewStatus &&
                replies == initial.replies
            Button(enabled = text.isNotBlank() && !isUnchangedExisting, onClick = {
                val finalReplies = if (draftReply.isNotBlank()) {
                    replies + NoteReply(
                        author = author.trim().ifEmpty { "Personal PDF Suite" },
                        text = draftReply.trim()
                    )
                } else {
                    replies
                }
                onSave(
                    initial.copy(
                        text = text.trim(),
                        author = author.trim(),
                        colorArgb = colorArgb,
                        reviewStatus = reviewStatus,
                        replies = finalReplies
                    )
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun CustomStampDialog(
    savedLabels: List<String> = emptyList(),
    onRemoveSavedLabel: (String) -> Unit = {},
    onConfirm: (String, Long) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf("REVIEWED") }
    var colorArgb by remember { mutableLongStateOf(0xFF2563EBL) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Stamp") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Stamp Label") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { if (text.isNotBlank()) onConfirm(text.trim(), colorArgb) }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    listOf("REVIEWED", "APPROVED", "DRAFT", "CONFIDENTIAL", "PAID", "COPY").forEach { preset ->
                        FilterChip(
                            selected = text.trim().equals(preset, ignoreCase = true),
                            onClick = { text = preset },
                            label = { Text(preset) }
                        )
                    }
                }
                val todayStr = remember {
                    java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    listOf(
                        "Today" to todayStr,
                        "APPROVED + Date" to "APPROVED $todayStr",
                        "RECEIVED + Date" to "RECEIVED $todayStr",
                        "PAID + Date" to "PAID $todayStr"
                    ).forEach { (chipLabel, stampVal) ->
                        FilterChip(
                            selected = text.trim().equals(stampVal, ignoreCase = true),
                            onClick = { text = stampVal },
                            label = { Text(chipLabel) }
                        )
                    }
                }
                if (savedLabels.isNotEmpty()) {
                    Text(
                        text = "Saved Stamps",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        savedLabels.forEach { saved ->
                            FilterChip(
                                selected = text.trim().equals(saved, ignoreCase = true),
                                onClick = { text = saved },
                                label = { Text(saved, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Remove $saved",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onRemoveSavedLabel(saved) }
                                    )
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ColorSwatches.forEach { c ->
                        Surface(
                            modifier = Modifier.size(28.dp).clickable { colorArgb = c },
                            shape = CircleShape,
                            color = Color(c),
                            border = if (colorArgb == c) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = text.isNotBlank(), onClick = { onConfirm(text.trim(), colorArgb) }) {
                Text("Place Stamp")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ExtractTextDialog(
    extractedText: String,
    onSaveTxt: (String) -> Unit,
    onSaveMarkdown: (() -> Unit)? = null,
    onShareTxt: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    val stats = remember(extractedText) {
        com.personal.pdfsuite.model.DocumentTextStats.fromPageTexts(listOf(extractedText))
    }
    var showTopWords by remember { mutableStateOf(false) }
    val topWords = remember(extractedText) {
        if (extractedText.isBlank()) emptyList()
        else {
            val stop = setOf(
                "the", "and", "for", "that", "with", "this", "from", "are", "was", "were",
                "have", "has", "had", "not", "but", "you", "your", "can", "will", "page",
                "into", "its", "all", "one", "two", "may", "pdf", "also", "been", "more"
            )
            Regex("""[A-Za-z]{3,}""")
                .findAll(extractedText.lowercase())
                .map { it.value }
                .filter { it !in stop }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(10)
                .map { it.key to it.value }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Extracted Document Text") },
        text = {
            Column {
                if (extractedText.isNotBlank()) {
                    val lineCount = remember(extractedText) { extractedText.lines().size }
                    val readPart = if (stats.estimatedReadingMinutes > 0) " • ~${stats.estimatedReadingMinutes} min read" else ""
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stats.wordCount} words • ${stats.charCount} chars • $lineCount lines$readPart",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        if (topWords.isNotEmpty()) {
                            TextButton(onClick = { showTopWords = !showTopWords }) {
                                Text(if (showTopWords) "Hide Words" else "Top Words", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    if (showTopWords && topWords.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            topWords.forEach { (word, count) ->
                                AssistChip(onClick = {}, label = { Text("$word ($count)") })
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 320.dp)
                ) {
                    Text(
                        text = extractedText.ifBlank { "(No selectable text found on these pages)" },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        enabled = extractedText.isNotBlank(),
                        onClick = { onSaveTxt(extractedText) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Save, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save .txt")
                    }
                    OutlinedButton(
                        enabled = extractedText.isNotBlank(),
                        onClick = { onShareTxt(extractedText) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Share, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share")
                    }
                }
                if (onSaveMarkdown != null) {
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(
                        enabled = extractedText.isNotBlank(),
                        onClick = onSaveMarkdown,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Save, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Export Markdown (.md)")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = extractedText.isNotBlank(),
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Extracted PDF Text", extractedText))
                        copied = true
                    }
                }
            ) {
                Icon(if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (copied) "Copied" else "Copy All")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Suppress("DEPRECATION")
@Composable
fun ZoomPresetsDialog(
    currentZoom: Float,
    onSelectZoom: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var zoom by remember(currentZoom) { mutableFloatStateOf(currentZoom.coerceIn(0.6f, 3.5f)) }
    val presets = listOf(0.6f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Zoom Level (${(zoom * 100).toInt()}%)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 0.6f..3.5f
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    presets.forEach { p ->
                        FilterChip(
                            selected = kotlin.math.abs(zoom - p) < 0.03f,
                            onClick = { onSelectZoom(p) },
                            label = { Text("${(p * 100).toInt()}%") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = kotlin.math.abs(zoom - currentZoom.coerceIn(0.6f, 3.5f)) >= 0.005f,
                onClick = { onSelectZoom(zoom) }
            ) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun PageJumpDialog(
    currentPage1Based: Int,
    totalPages: Int,
    onJump: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf(currentPage1Based.toString()) }
    var sliderPage by remember { mutableFloatStateOf(currentPage1Based.toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Go to Page (1 – $totalPages)") },
        text = {
            Column {
                if (totalPages > 1) {
                    val previewPage = kotlin.math.round(sliderPage).toInt().coerceIn(1, totalPages)
                    val pct = (previewPage * 100) / totalPages
                    Text(
                        text = "Page $previewPage of $totalPages ($pct%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = sliderPage,
                        onValueChange = { v ->
                            val snapped = kotlin.math.round(v).toInt().coerceIn(1, totalPages)
                            sliderPage = snapped.toFloat()
                            input = snapped.toString()
                        },
                        valueRange = 1f..totalPages.toFloat()
                    )
                    if (totalPages > 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(enabled = currentPage1Based > 1, onClick = { onJump(0) }) { Text("First (1)") }
                            val mid = (totalPages + 1) / 2
                            TextButton(
                                enabled = currentPage1Based != mid,
                                onClick = { onJump(mid - 1) }
                            ) { Text("Mid ($mid)") }
                            TextButton(enabled = currentPage1Based < totalPages, onClick = { onJump(totalPages - 1) }) { Text("Last ($totalPages)") }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
                val targetInput = input.toIntOrNull()
                val hasInvalidInput = input.isNotEmpty() && (targetInput == null || targetInput !in 1..totalPages)
                OutlinedTextField(
                    value = input,
                    onValueChange = { raw ->
                        val digits = raw.filter(Char::isDigit)
                        input = digits
                        digits.toIntOrNull()?.let { n ->
                            sliderPage = n.coerceIn(1, totalPages).toFloat()
                        }
                    },
                    label = { Text("Page Number") },
                    isError = hasInvalidInput,
                    supportingText = if (hasInvalidInput) {
                        { Text("Enter a page between 1 and $totalPages") }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            val target = input.toIntOrNull()
                            if (target != null && target in 1..totalPages) {
                                onJump(target - 1)
                            }
                        }
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val target = input.toIntOrNull()
            Button(
                enabled = target != null && target in 1..totalPages,
                onClick = { onJump(target!! - 1) }
            ) { Text("Go") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConfirmRedactionDialog(
    redactionCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apply Permanent Redactions?") },
        text = {
            Text(
                "This will permanently burn $redactionCount black redaction box(es) and flatten the affected page(s) so underlying text and graphics cannot be recovered."
            )
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = onConfirm
            ) { Text("Apply Permanently") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun DocumentStatsDialog(
    fileName: String,
    pageCount: Int,
    currentPage1Based: Int = 1,
    currentPageWordCount: Int = 0,
    remainingWordCount: Int = 0,
    pageSizesSummary: String,
    orientationSummary: String = "-",
    fileSizeBytes: Long,
    wordCount: Int,
    charCount: Int,
    readingMinutes: Int,
    linkCount: Int,
    outlineCount: Int,
    bookmarkCount: Int,
    formFieldCount: Int,
    pendingAnnotationCount: Int,
    wasEncrypted: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    val sizeStr = remember(fileSizeBytes) { com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(fileSizeBytes) }
    val remainingPages = (pageCount - currentPage1Based).coerceAtLeast(0)
    val remainingMin = if (remainingWordCount > 0) (remainingWordCount + 199) / 200 else 0
    val rows = listOf(
        "File" to fileName,
        "Pages" to "$pageCount (reading p.$currentPage1Based, $remainingPages left)",
        "Page Sizes" to pageSizesSummary,
        "Orientation" to orientationSummary,
        "File Size" to sizeStr,
        "Words / Characters" to "$wordCount / $charCount",
        "Current Page Words" to currentPageWordCount.toString(),
        "Est. Reading Time" to if (readingMinutes > 0) "~$readingMinutes min ($remainingMin min left)" else "< 1 min",
        "Links" to linkCount.toString(),
        "Outline / Bookmarks" to "$outlineCount / $bookmarkCount",
        "Form Fields" to formFieldCount.toString(),
        "Pending Annotations" to pendingAnnotationCount.toString(),
        "Encrypted" to if (wasEncrypted) "Yes" else "No"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Document Statistics") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rows.forEach { (label, value) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            value,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                    HorizontalDivider()
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                if (cm != null) {
                    val report = rows.joinToString("\n") { "${it.first}: ${it.second}" }
                    cm.setPrimaryClip(ClipData.newPlainText("PDF Statistics", report))
                    copied = true
                }
            }) {
                Icon(if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (copied) "Copied" else "Copy")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun ExportRangeDialog(
    totalPages: Int,
    onExportRange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var rangeText by remember { mutableStateOf("1-${minOf(totalPages, 2)}") }
    val previewResult = remember(rangeText, totalPages) {
        if (rangeText.isBlank()) null
        else try {
            val ranges = PdfCoordinateMapper.parsePageRanges(rangeText, totalPages)
            val set = LinkedHashSet<Int>()
            for (r in ranges) for (p in r) set += p
            Result.success(set.size)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
    }
    val exportCount = previewResult?.getOrNull() ?: 0
    val errMsg = previewResult?.exceptionOrNull()?.message
    val canExport = exportCount >= 1
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Page Range as PDF") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Enter 1-based pages or ranges to extract into one PDF ($totalPages pages total):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = rangeText,
                    onValueChange = { rangeText = it },
                    label = { Text("Page range") },
                    placeholder = { Text("e.g. 1-3, 5") },
                    singleLine = true,
                    isError = errMsg != null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { if (canExport) onExportRange(rangeText) }),
                    supportingText = {
                        Text(
                            errMsg ?: if (exportCount > 0) "Exports $exportCount page${if (exportCount == 1) "" else "s"} to a new PDF"
                            else "Use commas and hyphens"
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(enabled = canExport, onClick = { onExportRange(rangeText) }) { Text("Export") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun DeletePagesRangeDialog(
    totalPages: Int,
    onDeleteRange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var rangeText by remember { mutableStateOf("") }
    val previewResult = remember(rangeText, totalPages) {
        if (rangeText.isBlank()) null
        else try {
            val ranges = PdfCoordinateMapper.parsePageRanges(rangeText, totalPages)
            val set = HashSet<Int>()
            for (r in ranges) for (p in r) set += p
            Result.success(set.size)
        } catch (e: IllegalArgumentException) {
            Result.failure(e)
        }
    }
    val deleteCount = previewResult?.getOrNull() ?: 0
    val errMsg = previewResult?.exceptionOrNull()?.message
    val canDelete = deleteCount in 1 until totalPages
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Pages by Range") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Enter 1-based pages or ranges to remove from this $totalPages-page PDF (e.g. 2-4, 7):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = rangeText,
                    onValueChange = { rangeText = it },
                    label = { Text("Pages to delete") },
                    placeholder = { Text("e.g. 2-4, 7") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { if (canDelete) onDeleteRange(rangeText) }
                    ),
                    isError = errMsg != null || deleteCount >= totalPages,
                    supportingText = when {
                        errMsg != null -> ({ Text(errMsg) })
                        deleteCount >= totalPages -> ({ Text("At least 1 page must remain.") })
                        deleteCount > 0 -> ({ Text("Deletes $deleteCount page(s); ${totalPages - deleteCount} will remain.") })
                        else -> null
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(enabled = canDelete, onClick = { onDeleteRange(rangeText) }) {
                Text(if (canDelete) "Delete ($deleteCount)" else "Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ConfirmDeletePageDialog(
    page1Based: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Page $page1Based?") },
        text = { Text("Page $page1Based will be removed from the document. Pending overlays on other pages will be baked.") },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = onConfirm
            ) { Text("Delete Page") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ConfirmCloseDocumentDialog(
    documentName: String,
    onSaveAndKeepOpen: () -> Unit,
    onDiscardAndClose: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Discard Unsaved Changes?") },
        text = { Text("\"$documentName\" has unsaved edits. Closing now will discard them.") },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                onClick = onDiscardAndClose
            ) { Text("Discard & Close") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onSaveAndKeepOpen) { Text("Save") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun AppLogoBadge(size: Dp = 48.dp, cornerRadius: Dp = 14.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = "Personal PDF Suite Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun DocumentLinksDialog(
    links: List<PageLinkHotspot>,
    onClickLink: (PageLinkHotspot) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sorted = remember(links) { links.sortedBy { it.pageIndex } }
    val externalCount = remember(sorted) { sorted.count { !it.uri.isNullOrBlank() } }
    val internalCount = remember(sorted) { sorted.size - externalCount }
    var filterMode by remember(links) { mutableIntStateOf(0) }
    val filtered = remember(sorted, filterMode) {
        when (filterMode) {
            1 -> sorted.filter { !it.uri.isNullOrBlank() }
            2 -> sorted.filter { it.uri.isNullOrBlank() }
            else -> sorted
        }
    }
    var copiedUri by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Document Links (${sorted.size})") },
        text = {
            if (sorted.isEmpty()) {
                Text("No clickable links were found in this document.")
            } else {
                Column {
                    if (externalCount > 0 && internalCount > 0) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 6.dp)
                        ) {
                            FilterChip(
                                selected = filterMode == 0,
                                onClick = { filterMode = 0 },
                                label = { Text("All (${sorted.size})") }
                            )
                            FilterChip(
                                selected = filterMode == 1,
                                onClick = { filterMode = 1 },
                                label = { Text("Web ($externalCount)") }
                            )
                            FilterChip(
                                selected = filterMode == 2,
                                onClick = { filterMode = 2 },
                                label = { Text("Pages ($internalCount)") }
                            )
                        }
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        itemsIndexed(filtered) { idx, link ->
                            val uri = link.uri?.trim().orEmpty()
                            val isExternal = uri.isNotEmpty()
                            val label = if (isExternal) uri else "Jump to Page ${(link.targetPageIndex ?: 0) + 1}"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onClickLink(link) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Link,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Page ${link.pageIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isExternal) {
                                    IconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            if (cm != null) {
                                                cm.setPrimaryClip(ClipData.newPlainText("PDF Link", uri))
                                                copiedUri = uri
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            if (copiedUri == uri) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                            contentDescription = "Copy link",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            if (idx < filtered.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = if (externalCount > 0) {
            {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    TextButton(
                        onClick = {
                            val md = sorted.mapNotNull { h ->
                                val u = h.uri?.trim()?.takeIf(String::isNotEmpty) ?: return@mapNotNull null
                                "- [Page ${h.pageIndex + 1}]($u)"
                            }.distinct().joinToString("\n")
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (cm != null && md.isNotEmpty()) {
                                cm.setPrimaryClip(ClipData.newPlainText("PDF Web Links (Markdown)", md))
                                copiedUri = "__MD__"
                            }
                        }
                    ) {
                        Text(if (copiedUri == "__MD__") "Copied MD" else "Copy MD")
                    }
                    TextButton(
                        onClick = {
                            val urls = sorted.mapNotNull { it.uri?.trim()?.takeIf(String::isNotEmpty) }
                                .distinct()
                                .joinToString("\n")
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            if (cm != null && urls.isNotEmpty()) {
                                cm.setPrimaryClip(ClipData.newPlainText("PDF Web Links", urls))
                                copiedUri = "__ALL__"
                            }
                        }
                    ) {
                        Icon(
                            if (copiedUri == "__ALL__") Icons.Filled.Check else Icons.Filled.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (copiedUri == "__ALL__") "Copied URLs" else "Copy All URLs")
                    }
                }
            }
        } else null
    )
}

@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { AppLogoBadge(size = 56.dp, cornerRadius = 16.dp) },
        title = { Text("Personal PDF Suite v2.2.0") },
        text = {
            Text(
                "Native Android PDF Suite built with Kotlin, Jetpack Compose, Material 3, Android PdfRenderer, and Apache PDFBox.\n\n100% offline & private — all PDF viewing, annotating, signing, redacting, organizing, and AES-256 encryption happen directly on your device."
            )
        },
        confirmButton = { Button(onClick = onDismiss) { Text("OK") } },
        dismissButton = {
            TextButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    if (cm != null) {
                        val diag = buildString {
                            appendLine("Personal PDF Suite v2.2.0")
                            appendLine("Android: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})")
                            append("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                        }
                        cm.setPrimaryClip(ClipData.newPlainText("App Diagnostics", diag))
                        copied = true
                    }
                }
            ) {
                Icon(
                    if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(if (copied) "Copied" else "Copy Diagnostics")
            }
        }
    )
}

@Composable
fun PrintPageRangeDialog(
    totalPages: Int,
    currentPage1Based: Int,
    onPrint: (rangeSpec: String) -> Unit,
    onDismiss: () -> Unit
) {
    val safeCurrent = currentPage1Based.coerceIn(1, totalPages.coerceAtLeast(1))
    var rangeSpec by remember { mutableStateOf(if (totalPages > 1) "1-$totalPages" else "1") }
    val preview = remember(rangeSpec, totalPages) {
        try {
            val ranges = PdfCoordinateMapper.parsePageRanges(rangeSpec, totalPages)
            val count = ranges.flatMap { it.toList() }.toSet().size
            count to null
        } catch (e: IllegalArgumentException) {
            0 to (e.message ?: "Invalid page range.")
        }
    }
    val pageCount = preview.first
    val errorMsg = preview.second

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Print Page Range") },
        text = {
            Column {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    FilterChip(
                        selected = rangeSpec.trim() == "$safeCurrent",
                        onClick = { rangeSpec = "$safeCurrent" },
                        label = { Text("Current ($safeCurrent)") }
                    )
                    if (totalPages >= 2) {
                        val mid = (totalPages + 1) / 2
                        FilterChip(
                            selected = rangeSpec.trim() == "1-$mid",
                            onClick = { rangeSpec = "1-$mid" },
                            label = { Text("First Half") }
                        )
                        if (totalPages >= 3) {
                            FilterChip(
                                selected = rangeSpec.trim() == "${mid + 1}-$totalPages",
                                onClick = { rangeSpec = "${mid + 1}-$totalPages" },
                                label = { Text("Second Half") }
                            )
                            FilterChip(
                                selected = rangeSpec.trim() == "$totalPages",
                                onClick = { rangeSpec = "$totalPages" },
                                label = { Text("Last ($totalPages)") }
                            )
                        }
                        FilterChip(
                            selected = rangeSpec.trim() == "1-$totalPages",
                            onClick = { rangeSpec = "1-$totalPages" },
                            label = { Text("All (1-$totalPages)") }
                        )
                        val oddSpec = (1..totalPages step 2).joinToString(", ")
                        val evenSpec = (2..totalPages step 2).joinToString(", ")
                        FilterChip(
                            selected = rangeSpec.trim() == oddSpec,
                            onClick = { rangeSpec = oddSpec },
                            label = { Text("Odd") }
                        )
                        FilterChip(
                            selected = rangeSpec.trim() == evenSpec,
                            onClick = { rangeSpec = evenSpec },
                            label = { Text("Even") }
                        )
                    }
                }
                OutlinedTextField(
                    value = rangeSpec,
                    onValueChange = { rangeSpec = it },
                    label = { Text("Pages (e.g. 1-3, 5)") },
                    isError = errorMsg != null,
                    supportingText = {
                        Text(errorMsg ?: "Will print $pageCount unique page${if (pageCount == 1) "" else "s"}")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (errorMsg == null && pageCount > 0) {
                                onPrint(rangeSpec)
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = errorMsg == null && pageCount > 0,
                onClick = { onPrint(rangeSpec) }
            ) { Text("Print") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Suppress("DEPRECATION")
data class QuickCommandItem(
    val title: String,
    val subtitle: String,
    val action: () -> Unit
)

@Composable
fun CommandPaletteDialog(
    commands: List<QuickCommandItem>,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(commands, query) {
        val q = query.trim()
        if (q.isEmpty()) commands
        else commands.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (query.isBlank()) "Quick Commands (${commands.size})"
                else "Quick Commands (${filtered.size}/${commands.size})"
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search actions...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            filtered.firstOrNull()?.let { first ->
                                onDismiss()
                                first.action()
                            }
                        }
                    ),
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                if (filtered.isEmpty()) {
                    Text(
                        "No matching commands.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                        itemsIndexed(filtered) { idx, cmd ->
                            ListItem(
                                headlineContent = { Text(cmd.title, fontWeight = FontWeight.Medium) },
                                supportingContent = { Text(cmd.subtitle, style = MaterialTheme.typography.bodySmall) },
                                modifier = Modifier.clickable {
                                    onDismiss()
                                    cmd.action()
                                }
                            )
                            if (idx < filtered.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun SecurityInfoDialog(
    security: DocumentSecurityInfo,
    onProtect: () -> Unit,
    onSaveUnencryptedCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember(security) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Security & Permissions") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    if (security.isEncrypted) "Encrypted PDF (${security.encryptionFilter})"
                    else "Unencrypted PDF",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                if (security.isEncrypted) {
                    Text(
                        "Key Length: ${security.keyLengthBits}-bit • Version: ${security.encryptionVersion} • " +
                            if (security.isOwnerUnlocked) "Owner Access" else "User Access",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                val flags = listOf(
                    "Printing" to security.canPrint,
                    "Modifying Content" to security.canModify,
                    "Copying / Extracting Text" to security.canExtractContent,
                    "Annotations" to security.canModifyAnnotations,
                    "Form Filling" to security.canFillInForm,
                    "Accessibility Extraction" to security.canExtractForAccessibility,
                    "Page Assembly" to security.canAssembleDocument
                )
                flags.forEach { (label, allowed) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Text(
                            if (allowed) "Allowed" else "Restricted",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = if (allowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (security.isEncrypted) {
                Button(onClick = { onDismiss(); onSaveUnencryptedCopy() }) {
                    Text("Save Unencrypted")
                }
            } else {
                Button(onClick = { onDismiss(); onProtect() }) {
                    Text("Protect (AES-256)")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (cm != null) {
                            cm.setPrimaryClip(ClipData.newPlainText("PDF Security Info", security.formatSummary()))
                            copied = true
                        }
                    }
                ) { Text(if (copied) "Copied" else "Copy") }
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}

@Composable
fun SanitizeDocumentDialog(
    onSanitize: (SanitizeOptions) -> Unit,
    onDismiss: () -> Unit
) {
    var stripMetadata by remember { mutableStateOf(true) }
    var stripJs by remember { mutableStateOf(true) }
    var stripAttachments by remember { mutableStateOf(true) }
    var stripAnnotations by remember { mutableStateOf(false) }
    val options = SanitizeOptions(
        stripMetadata = stripMetadata,
        stripJavaScriptAndActions = stripJs,
        stripAttachments = stripAttachments,
        stripAnnotations = stripAnnotations
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sanitize Document") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Remove hidden or sensitive PDF contents and rewrite cleanly:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = stripMetadata && !stripJs && !stripAttachments && !stripAnnotations,
                        onClick = { stripMetadata = true; stripJs = false; stripAttachments = false; stripAnnotations = false },
                        label = { Text("Metadata Only") }
                    )
                    FilterChip(
                        selected = stripMetadata && stripJs && stripAttachments && !stripAnnotations,
                        onClick = { stripMetadata = true; stripJs = true; stripAttachments = true; stripAnnotations = false },
                        label = { Text("Safe Share") }
                    )
                    FilterChip(
                        selected = stripMetadata && stripJs && stripAttachments && stripAnnotations,
                        onClick = { stripMetadata = true; stripJs = true; stripAttachments = true; stripAnnotations = true },
                        label = { Text("Strip All") }
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { stripMetadata = !stripMetadata },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = stripMetadata, onCheckedChange = { stripMetadata = it })
                    Text("Document metadata & XMP info")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { stripJs = !stripJs },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = stripJs, onCheckedChange = { stripJs = it })
                    Text("JavaScript, OpenActions & triggers")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { stripAttachments = !stripAttachments },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = stripAttachments, onCheckedChange = { stripAttachments = it })
                    Text("Embedded file attachments")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { stripAnnotations = !stripAnnotations },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = stripAnnotations, onCheckedChange = { stripAnnotations = it })
                    Text("Existing & pending annotations")
                }
                if (stripAnnotations) {
                    Text(
                        "Warning: removes all PDF comments, highlights, and unsaved annotations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(enabled = options.hasSelection, onClick = { onSanitize(options) }) {
                Text("Sanitize")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun FindReplaceDialog(
    pageTexts: List<ExtractedPageText>,
    onReplace: (find: String, replace: String, caseSensitive: Boolean, wholeWord: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var findText by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var caseSensitive by remember { mutableStateOf(false) }
    var wholeWord by remember { mutableStateOf(false) }
    val matches = remember(pageTexts, findText, caseSensitive, wholeWord) {
        if (findText.isBlank()) emptyList()
        else PdfTextSearch.searchPages(pageTexts, findText, caseSensitive, wholeWord).filter { it.rects.isNotEmpty() }
    }
    val matchCount = matches.size
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Find & Replace Text") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Covers matches with whiteout and places replacement text overlays (undoable; uses standard Helvetica font):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = findText,
                    onValueChange = { findText = it },
                    label = { Text("Find") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = replaceText,
                    onValueChange = { replaceText = it },
                    label = { Text("Replace With (blank deletes)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = { if (matchCount > 0) onReplace(findText, replaceText, caseSensitive, wholeWord) }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = caseSensitive,
                        onClick = { caseSensitive = !caseSensitive },
                        label = { Text("Match Case") }
                    )
                    FilterChip(
                        selected = wholeWord,
                        onClick = { wholeWord = !wholeWord },
                        label = { Text("Whole Word") }
                    )
                }
                if (findText.isNotBlank()) {
                    Text(
                        if (matchCount == 0) "No matching text locations found."
                        else "$matchCount match${if (matchCount == 1) "" else "es"} ready to replace",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (matchCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = matchCount > 0,
                onClick = { onReplace(findText, replaceText, caseSensitive, wholeWord) }
            ) { Text("Replace All ($matchCount)") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SearchRedactDialog(
    pageTexts: List<ExtractedPageText>,
    onMarkRedactions: (List<SearchMatch>) -> Unit,
    onDismiss: () -> Unit
) {
    val presets = remember {
        listOf(
            "Emails" to """[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}""",
            "Phones" to """(?:\+?\d{1,3}[\s.-]?)?(?:\(\d{3}\)|\d{3})[\s.-]?\d{3}[\s.-]?\d{4}""",
            "URLs" to """https?://[^\s<>()]+""",
            "SSN" to """\b\d{3}-\d{2}-\d{4}\b""",
            "Cards" to """\b(?:\d{4}[-\s]?){3}\d{4}\b"""
        )
    }
    var patternText by remember { mutableStateOf(presets.first().second) }
    val regexResult = remember(patternText) {
        if (patternText.isBlank()) null
        else runCatching { Regex(patternText, RegexOption.IGNORE_CASE) }
    }
    val regexError = regexResult?.exceptionOrNull()?.message
    val matches = remember(pageTexts, regexResult) {
        val rx = regexResult?.getOrNull() ?: return@remember emptyList<SearchMatch>()
        PdfTextSearch.searchRegexPages(pageTexts, rx)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Search & Redact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Pick a pattern preset or enter a custom regex to mark redaction boxes:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (label, rx) ->
                        FilterChip(
                            selected = patternText == rx,
                            onClick = { patternText = rx },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = patternText,
                    onValueChange = { patternText = it },
                    label = { Text("Regex Pattern") },
                    singleLine = true,
                    isError = regexError != null,
                    supportingText = if (regexError != null) ({ Text("Invalid regex") }) else null,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    if (matches.isEmpty()) "No matches found."
                    else "${matches.size} match${if (matches.size == 1) "" else "es"} across ${matches.map { it.pageIndex }.distinct().size} page(s)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (matches.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (matches.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.heightIn(max = 180.dp)) {
                        itemsIndexed(matches.take(30)) { idx, m ->
                            Text(
                                "P.${m.pageIndex + 1}: ${m.snippet}",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                            if (idx < minOf(matches.size, 30) - 1) HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = matches.isNotEmpty(), onClick = { onMarkRedactions(matches) }) {
                Text("Mark Redactions (${matches.size})")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ResizePagesDialog(
    onResize: (PageSizePreset) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(PageSizePreset.A4) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Resize / Scale Pages") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Scale all pages with aspect-fit centering (landscape orientation preserved):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                PageSizePreset.entries.forEach { preset ->
                    val wMm = (preset.widthPt * 25.4f / 72f).toInt()
                    val hMm = (preset.heightPt * 25.4f / 72f).toInt()
                    FilterChip(
                        selected = selected == preset,
                        onClick = { selected = preset },
                        label = { Text("${preset.label} ($wMm×$hMm mm)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onResize(selected) }) { Text("Resize All Pages") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun sanitizeDecimalInput(raw: String): String {
    val sb = StringBuilder(raw.length)
    var seenDot = false
    for (ch in raw) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == '.' && !seenDot) {
            sb.append(ch)
            seenDot = true
        }
    }
    return sb.toString()
}

@Composable
fun CropPagesDialog(
    currentPage1Based: Int,
    totalPages: Int,
    onApply: (CropPagesConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var top by remember { mutableStateOf("36") }
    var right by remember { mutableStateOf("36") }
    var bottom by remember { mutableStateOf("36") }
    var left by remember { mutableStateOf("36") }
    var applyAll by remember { mutableStateOf(false) }

    fun setAll(v: String) {
        top = v; right = v; bottom = v; left = v
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crop Pages") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Uniform or custom margins trimmed from MediaBox (pt; 72 pt = 1 in):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("18", "36", "72").forEach { preset ->
                        FilterChip(
                            selected = top == preset && right == preset && bottom == preset && left == preset,
                            onClick = { setAll(preset) },
                            label = { Text("$preset pt") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = top,
                        onValueChange = { top = sanitizeDecimalInput(it) },
                        label = { Text("Top") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bottom,
                        onValueChange = { bottom = sanitizeDecimalInput(it) },
                        label = { Text("Bottom") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = left,
                        onValueChange = { left = sanitizeDecimalInput(it) },
                        label = { Text("Left") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = right,
                        onValueChange = { right = sanitizeDecimalInput(it) },
                        label = { Text("Right") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                if (totalPages > 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !applyAll,
                            onClick = { applyAll = false },
                            label = { Text("Page $currentPage1Based") }
                        )
                        FilterChip(
                            selected = applyAll,
                            onClick = { applyAll = true },
                            label = { Text("All ($totalPages)") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(
                        CropPagesConfig(
                            topPt = top.toFloatOrNull() ?: 0f,
                            rightPt = right.toFloatOrNull() ?: 0f,
                            bottomPt = bottom.toFloatOrNull() ?: 0f,
                            leftPt = left.toFloatOrNull() ?: 0f,
                            applyAllPages = applyAll,
                            resetToMediaBox = false
                        )
                    )
                }
            ) { Text("Apply Crop") }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        onApply(CropPagesConfig(applyAllPages = applyAll, resetToMediaBox = true))
                    }
                ) { Text("Reset Box") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}

@Composable
fun MeasureDialog(
    pages: List<com.personal.pdfsuite.model.PageInfo>,
    shapes: List<ShapeAnnotationItem>,
    onExportCsv: (unitsPerInch: Float, unitLabel: String) -> Unit,
    onDismiss: () -> Unit
) {
    val presets = listOf(
        Triple("1:1 in", 1f, "in"),
        Triple("1:1 mm", 25.4f, "mm"),
        Triple("1in=10ft", 10f, "ft"),
        Triple("1cm=1m", 2.54f, "m")
    )
    var scaleText by remember { mutableStateOf("1") }
    var unitLabel by remember { mutableStateOf("in") }
    val parsedScale = scaleText.toFloatOrNull()
    val scaleValid = parsedScale != null && parsedScale.isFinite() && parsedScale > 0f
    val scaleVal = parsedScale?.takeIf { it.isFinite() && it > 0f } ?: 1f
    val measurements = remember(pages, shapes, scaleVal, unitLabel) {
        computeShapeMeasurements(pages, shapes, scaleVal, unitLabel)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Calibrated Measurements") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presets.forEach { (label, s, u) ->
                        FilterChip(
                            selected = unitLabel == u && kotlin.math.abs(scaleVal - s) < 0.01f,
                            onClick = { scaleText = s.toString(); unitLabel = u },
                            label = { Text(label) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = scaleText,
                        onValueChange = { scaleText = sanitizeDecimalInput(it) },
                        label = { Text("Units / inch") },
                        isError = !scaleValid,
                        supportingText = if (!scaleValid) ({ Text("Must be > 0") }) else null,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitLabel,
                        onValueChange = { unitLabel = it.take(6) },
                        label = { Text("Unit") },
                        singleLine = true,
                        modifier = Modifier.width(88.dp)
                    )
                }
                HorizontalDivider()
                if (measurements.isEmpty()) {
                    Text(
                        "Draw Line, Arrow, Rectangle, or Ellipse shapes to calculate calibrated lengths and areas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                        itemsIndexed(measurements) { idx, m ->
                            val line = if (m.areaValue != null) {
                                String.format(java.util.Locale.US, "P.%d %s • %s: %.2f %s • Area: %.2f %s²", m.pageIndex + 1, m.kind, m.lengthLabel, m.lengthValue, m.unit, m.areaValue, m.unit)
                            } else {
                                String.format(java.util.Locale.US, "P.%d %s • %s: %.2f %s", m.pageIndex + 1, m.kind, m.lengthLabel, m.lengthValue, m.unit)
                            }
                            Text(line, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 3.dp))
                            if (idx < measurements.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = measurements.isNotEmpty() && scaleValid, onClick = { onExportCsv(scaleVal, unitLabel.ifBlank { "in" }) }) {
                Text("Export CSV")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun RotateAllPagesDialog(
    totalPages: Int,
    onApply: (deltaDeg: Int, scope: String) -> Unit,
    onDismiss: () -> Unit
) {
    var angle by remember { mutableIntStateOf(90) }
    var scope by remember { mutableStateOf("All") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rotate Multiple Pages") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Angle", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(90 to "90° CW", -90 to "90° CCW", 180 to "180°").forEach { (deg, label) ->
                        FilterChip(
                            selected = angle == deg,
                            onClick = { angle = deg },
                            label = { Text(label) }
                        )
                    }
                }
                if (totalPages > 1) {
                    Text("Pages", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Odd", "Even").forEach { s ->
                            FilterChip(
                                selected = scope == s,
                                onClick = { scope = s },
                                label = { Text(s) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(angle, scope) }) { Text("Rotate") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun MirrorPagesDialog(
    currentPage1Based: Int,
    totalPages: Int,
    onApply: (horizontal: Boolean, applyAll: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var horizontal by remember { mutableStateOf(true) }
    var applyAll by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mirror / Flip Pages") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Direction", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = horizontal,
                        onClick = { horizontal = true },
                        label = { Text("Horizontal (↔)") }
                    )
                    FilterChip(
                        selected = !horizontal,
                        onClick = { horizontal = false },
                        label = { Text("Vertical (↕)") }
                    )
                }
                if (totalPages > 1) {
                    Text("Scope", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = !applyAll,
                            onClick = { applyAll = false },
                            label = { Text("Page $currentPage1Based") }
                        )
                        FilterChip(
                            selected = applyAll,
                            onClick = { applyAll = true },
                            label = { Text("All ($totalPages)") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onApply(horizontal, applyAll) }) { Text("Flip") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ImpositionDialog(
    onExport: (ImpositionMode) -> Unit,
    onDismiss: () -> Unit
) {
    var selected by remember { mutableStateOf(ImpositionMode.TWO_UP) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Booklet & N-Up Imposition") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Export a new landscape A4 PDF arranged for compact printing or booklet folding:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                ImpositionMode.entries.forEach { mode ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { selected = mode },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            if (selected == mode) 2.dp else 1.dp,
                            if (selected == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(mode.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Text(mode.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onExport(selected) }) { Text("Export PDF") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun OutlineEditorDialog(
    initialNodes: List<OutlineNode>,
    currentPageIndex: Int,
    totalPages: Int,
    onApply: (List<OutlineNode>) -> Unit,
    onDismiss: () -> Unit
) {
    var items by remember(initialNodes) {
        mutableStateOf(initialNodes.map { it.copy(isCustomBookmark = false) })
    }
    var newTitle by remember { mutableStateOf("") }
    val maxPage = (totalPages - 1).coerceAtLeast(0)
    val initialNormalized = remember(initialNodes) {
        initialNodes.map { it.copy(isCustomBookmark = false) }
    }
    val hasChanges = remember(items, initialNormalized) {
        items.filter { it.title.isNotBlank() } != initialNormalized
    }
    fun addNewBookmark() {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        items = items + OutlineNode(
            title = trimmed,
            pageIndex = currentPageIndex.coerceIn(0, maxPage),
            level = 1
        )
        newTitle = ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Outline (${items.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        placeholder = { Text("New bookmark title...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { addNewBookmark() }),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        enabled = newTitle.isNotBlank(),
                        onClick = { addNewBookmark() }
                    ) { Text("Add") }
                }
                HorizontalDivider()
                if (items.isEmpty()) {
                    Text(
                        "Outline is empty. Add bookmarks above and tap Apply.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                        itemsIndexed(items) { idx, node ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = ((node.level - 1).coerceIn(0, 5) * 10).dp, top = 4.dp, bottom = 4.dp)
                            ) {
                                OutlinedTextField(
                                    value = node.title,
                                    onValueChange = { v ->
                                        items = items.toMutableList().apply {
                                            set(idx, node.copy(title = v))
                                        }
                                    },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            enabled = node.pageIndex > 0,
                                            onClick = {
                                                items = items.toMutableList().apply {
                                                    set(idx, node.copy(pageIndex = node.pageIndex - 1))
                                                }
                                            }
                                        ) { Text("-") }
                                        Text("p.${node.pageIndex + 1}", style = MaterialTheme.typography.labelSmall)
                                        TextButton(
                                            enabled = node.pageIndex < maxPage,
                                            onClick = {
                                                items = items.toMutableList().apply {
                                                    set(idx, node.copy(pageIndex = node.pageIndex + 1))
                                                }
                                            }
                                        ) { Text("+") }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            enabled = node.level > 1,
                                            onClick = {
                                                items = items.toMutableList().apply {
                                                    set(idx, node.copy(level = node.level - 1))
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.FormatAlignLeft, "Outdent", Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            enabled = node.level < 6 && idx > 0,
                                            onClick = {
                                                items = items.toMutableList().apply {
                                                    set(idx, node.copy(level = node.level + 1))
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.FormatAlignRight, "Indent", Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            enabled = idx > 0,
                                            onClick = {
                                                items = items.toMutableList().apply {
                                                    val tmp = this[idx - 1]
                                                    this[idx - 1] = this[idx]
                                                    this[idx] = tmp
                                                    if (idx - 1 == 0 && this[0].level > 1) {
                                                        this[0] = this[0].copy(level = 1)
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Filled.ArrowUpward, "Move up", Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            enabled = idx < items.lastIndex,
                                            onClick = {
                                                items = items.toMutableList().apply {
                                                    val tmp = this[idx + 1]
                                                    this[idx + 1] = this[idx]
                                                    this[idx] = tmp
                                                }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Filled.ArrowDownward, "Move down", Modifier.size(16.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                items = items.toMutableList().apply { removeAt(idx) }
                                            },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(Icons.Filled.Delete, "Delete item", Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                            if (idx < items.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(enabled = hasChanges, onClick = { onApply(items.filter { it.title.isNotBlank() }) }) { Text("Apply") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun OptimizePdfDialog(
    currentSizeBytes: Long,
    onOptimize: (Int, Float) -> Unit,
    onDismiss: () -> Unit
) {
    val presets = listOf(
        Triple("Light (1800 px • 85%)", 1800, 0.85f),
        Triple("Balanced (1400 px • 72%)", 1400, 0.72f),
        Triple("Small (960 px • 55%)", 960, 0.55f)
    )
    var selectedIdx by remember { mutableIntStateOf(1) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Optimize / Compress PDF") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Current size: ${com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(currentSizeBytes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "Downsample oversized opaque embedded images while leaving vector text crisp:",
                    style = MaterialTheme.typography.bodySmall
                )
                presets.forEachIndexed { idx, (label, _, _) ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(label) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val p = presets[selectedIdx]
                onOptimize(p.second, p.third)
            }) { Text("Optimize") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AttachmentsDialog(
    attachments: List<PdfAttachmentItem>,
    onAttachFile: () -> Unit,
    onExportAttachment: (PdfAttachmentItem) -> Unit,
    onDeleteAttachment: (PdfAttachmentItem) -> Unit,
    onDismiss: () -> Unit
) {
    var pendingDelete by remember { mutableStateOf<PdfAttachmentItem?>(null) }
    val targetDelete = pendingDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete Attachment?") },
            text = { Text("Remove \"${targetDelete.name}\" from this PDF?") },
            confirmButton = {
                Button(onClick = {
                    pendingDelete = null
                    onDeleteAttachment(targetDelete)
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (attachments.isEmpty()) "Attachments" else "Attachments (${attachments.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (attachments.isEmpty()) {
                    Text(
                        "No embedded file attachments in this PDF.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        itemsIndexed(attachments) { idx, item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(item.sizeBytes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onExportAttachment(item) }) {
                                    Icon(Icons.Filled.FileDownload, contentDescription = "Save attachment")
                                }
                                IconButton(onClick = { pendingDelete = item }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete attachment")
                                }
                            }
                            if (idx < attachments.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onAttachFile) { Text("Attach File") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun LayersDialog(
    layers: List<OcgLayerItem>,
    onApply: (Map<String, Boolean>) -> Unit,
    onDismiss: () -> Unit
) {
    var states by remember(layers) { mutableStateOf(layers.associate { it.name to it.isEnabled }) }
    val hasChanges = remember(layers, states) { layers.any { states[it.name] != it.isEnabled } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (layers.isEmpty()) "PDF Layers" else "PDF Layers (${layers.size})") },
        text = {
            if (layers.isEmpty()) {
                Text(
                    "No Optional Content Groups (OCG layers) were found in this PDF.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val allOn = states.values.all { it }
                        val allOff = states.values.none { it }
                        FilterChip(
                            selected = allOn,
                            enabled = !allOn,
                            onClick = { states = layers.associate { it.name to true } },
                            label = { Text("All On") }
                        )
                        FilterChip(
                            selected = allOff,
                            enabled = !allOff,
                            onClick = { states = layers.associate { it.name to false } },
                            label = { Text("All Off") }
                        )
                    }
                    HorizontalDivider()
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        itemsIndexed(layers) { _, layer ->
                            val checked = states[layer.name] ?: layer.isEnabled
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { states = states + (layer.name to !checked) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { states = states + (layer.name to it) }
                                )
                                Text(layer.name, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (layers.isNotEmpty()) {
                Button(enabled = hasChanges, onClick = { onApply(states) }) { Text("Apply") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
fun ComparePdfsDialog(
    report: CompareDiffReport,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copiedReport by remember(report) { mutableStateOf(false) }
    var changesOnly by remember(report) { mutableStateOf(report.changedCount + report.addedCount + report.removedCount > 0) }
    val visibleDiffs = remember(report, changesOnly) {
        if (changesOnly) report.diffs.filter { it.status != PageDiffStatus.IDENTICAL } else report.diffs
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Compare PDFs") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "vs ${report.otherName} (${report.currentPageCount} vs ${report.otherPageCount} pages)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${report.identicalCount} same • ${report.changedCount} changed • ${report.addedCount} added • ${report.removedCount} removed",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = changesOnly,
                        onClick = { changesOnly = true },
                        label = { Text("Differences") }
                    )
                    FilterChip(
                        selected = !changesOnly,
                        onClick = { changesOnly = false },
                        label = { Text("All Pages") }
                    )
                }
                HorizontalDivider()
                if (visibleDiffs.isEmpty()) {
                    Text(
                        "No text differences found across compared pages.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        itemsIndexed(visibleDiffs) { idx, d ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = d.pageIndex < report.currentPageCount) {
                                        onJumpToPage(d.pageIndex)
                                        onDismiss()
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    "Page ${d.pageIndex + 1} • ${d.status.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (d.status == PageDiffStatus.IDENTICAL) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                                )
                                if (d.status == PageDiffStatus.CHANGED || d.status == PageDiffStatus.REMOVED) {
                                    Text(
                                        "A: ${d.previewA.ifBlank { "(empty)" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (d.status == PageDiffStatus.CHANGED || d.status == PageDiffStatus.ADDED) {
                                    Text(
                                        "B: ${d.previewB.ifBlank { "(empty)" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (idx < visibleDiffs.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                if (cm != null) {
                    val text = buildString {
                        appendLine("PDF Comparison vs ${report.otherName}")
                        appendLine("Pages: ${report.currentPageCount} vs ${report.otherPageCount}")
                        appendLine("Summary: ${report.identicalCount} same, ${report.changedCount} changed, ${report.addedCount} added, ${report.removedCount} removed")
                        for (d in report.diffs.filter { it.status != PageDiffStatus.IDENTICAL }) {
                            appendLine("- Page ${d.pageIndex + 1}: ${d.status.label}")
                        }
                    }.trimEnd()
                    cm.setPrimaryClip(ClipData.newPlainText("PDF Comparison Report", text))
                    copiedReport = true
                }
            }) {
                Icon(if (copiedReport) Icons.Filled.Check else Icons.Filled.ContentCopy, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (copiedReport) "Copied" else "Copy Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun SignPdfPkcs12Dialog(
    onSign: (pfxUri: Uri, password: String, reason: String, location: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var pfxUri by remember { mutableStateOf<Uri?>(null) }
    var pfxName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pfxUri = uri
            pfxName = uri.lastPathSegment?.substringAfterLast('/') ?: "certificate.pfx"
            runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                    if (c.moveToFirst()) {
                        val idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) pfxName = c.getString(idx) ?: pfxName
                    }
                }
            }.getOrNull()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sign PDF (PKCS#12)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Digitally sign a copy offline with a local .pfx / .p12 certificate (zero network upload):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { picker.launch(arrayOf("application/x-pkcs12", "*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (pfxName.isBlank()) "Choose .pfx / .p12 Certificate" else pfxName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Certificate Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = pfxUri != null,
                onClick = { pfxUri?.let { onSign(it, password, reason, location) } }
            ) { Text("Sign & Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun DigitalSignaturesDialog(
    signatures: List<DigitalSignatureInfo>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember(signatures) { mutableStateOf(false) }
    val dateFmt = remember { java.text.SimpleDateFormat("MMM d, yyyy HH:mm", java.util.Locale.getDefault()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (signatures.isEmpty()) "Digital Signatures" else "Digital Signatures (${signatures.size})")
        },
        text = {
            if (signatures.isEmpty()) {
                Text(
                    "No cryptographic digital signatures (/Sig) were found in this document.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    modifier = Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    signatures.forEachIndexed { idx, sig ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                sig.signerName.ifBlank { sig.fieldName },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Field: ${sig.fieldName}", style = MaterialTheme.typography.bodySmall)
                            if (sig.signDateMs != null) {
                                Text(
                                    "Signed: ${dateFmt.format(java.util.Date(sig.signDateMs))}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (sig.reason.isNotBlank()) {
                                Text("Reason: ${sig.reason}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (sig.location.isNotBlank()) {
                                Text("Location: ${sig.location}", style = MaterialTheme.typography.bodySmall)
                            }
                            if (sig.contactInfo.isNotBlank()) {
                                Text("Contact: ${sig.contactInfo}", style = MaterialTheme.typography.bodySmall)
                            }
                            val filterLine = listOf(sig.filter, sig.subFilter).filter { it.isNotBlank() }.joinToString(" / ")
                            if (filterLine.isNotBlank()) {
                                Text(
                                    "Handler: $filterLine",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "ByteRange: ${sig.byteRangeSummary}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (idx < signatures.lastIndex) HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = if (signatures.isNotEmpty()) {
            {
                TextButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (cm != null) {
                            val report = signatures.mapIndexed { idx, sig ->
                                buildString {
                                    appendLine("${idx + 1}. ${sig.signerName.ifBlank { sig.fieldName }} (${sig.fieldName})")
                                    if (sig.signDateMs != null) appendLine("   Signed: ${dateFmt.format(java.util.Date(sig.signDateMs))}")
                                    if (sig.reason.isNotBlank()) appendLine("   Reason: ${sig.reason}")
                                    if (sig.location.isNotBlank()) appendLine("   Location: ${sig.location}")
                                    append("   ByteRange: ${sig.byteRangeSummary}")
                                }
                            }.joinToString("\n")
                            cm.setPrimaryClip(ClipData.newPlainText("Digital Signatures", report))
                            copied = true
                        }
                    }
                ) { Text(if (copied) "Copied" else "Copy") }
            }
        } else null
    )
}

@Composable
fun PageBoxesDialog(
    info: PageBoxesInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember(info) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Page ${info.pageIndex + 1} Boxes") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Rotation: ${info.rotationDeg}° • Dimensions in pt / mm / in",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                HorizontalDivider()
                if (info.boxes.isEmpty()) {
                    Text(
                        "No page box dimensions reported for this page.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                info.boxes.forEach { box ->
                    Column {
                        Text(box.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        Text(
                            box.formatDimensions(),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            String.format(
                                java.util.Locale.US,
                                "Origin: (%.1f, %.1f) pt",
                                box.lowerLeftX, box.lowerLeftY
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = if (info.boxes.isNotEmpty()) {
            {
                TextButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        if (cm != null) {
                            val report = buildString {
                                appendLine("Page ${info.pageIndex + 1} Boxes (Rotation: ${info.rotationDeg}°)")
                                info.boxes.forEach { box ->
                                    val wMm = box.widthPt * 25.4f / 72f
                                    val hMm = box.heightPt * 25.4f / 72f
                                    appendLine(
                                        String.format(
                                            java.util.Locale.US,
                                            "- %s: %.1f × %.1f pt (%.1f × %.1f mm) at (%.1f, %.1f)",
                                            box.name, box.widthPt, box.heightPt, wMm, hMm, box.lowerLeftX, box.lowerLeftY
                                        )
                                    )
                                }
                            }.trimEnd()
                            cm.setPrimaryClip(ClipData.newPlainText("PDF Page Boxes", report))
                            copied = true
                        }
                    }
                ) { Text(if (copied) "Copied" else "Copy") }
            }
        } else null
    )
}

@Composable
fun OverlayPropertiesDialog(
    overlay: SelectableOverlay,
    onApply: (colorArgb: Long?, opacity: Float?, strokeWidthPt: Float?, rotationDeg: Float?, fontSizePt: Float?) -> Unit,
    onBringToFront: () -> Unit,
    onSendToBack: () -> Unit,
    onDismiss: () -> Unit
) {
    var colorArgb by remember(overlay.id) {
        mutableLongStateOf(
            when (overlay) {
                is ShapeAnnotationItem -> overlay.colorArgb
                is StampOverlayItem -> overlay.colorArgb
                is StickyNoteItem -> overlay.colorArgb
                is FloatingTextItem -> overlay.colorArgb
                is MaskBoxItem -> 0xFF000000L
            }
        )
    }
    var opacity by remember(overlay.id) {
        mutableFloatStateOf(
            when (overlay) {
                is ShapeAnnotationItem -> overlay.opacity
                is StampOverlayItem -> overlay.opacity
                else -> 1f
            }
        )
    }
    var strokeWidth by remember(overlay.id) {
        mutableFloatStateOf(if (overlay is ShapeAnnotationItem) overlay.strokeWidthPt else 3f)
    }
    var rotation by remember(overlay.id) {
        val raw = if (overlay is StampOverlayItem) overlay.rotationDeg else 0f
        val normalized = (((raw + 180f) % 360f) + 360f) % 360f - 180f
        mutableFloatStateOf(normalized)
    }
    var fontSizePt by remember(overlay.id) {
        mutableFloatStateOf(
            when (overlay) {
                is FloatingTextItem -> overlay.fontSizePt
                is StampOverlayItem -> overlay.fontSizePt
                else -> 14f
            }
        )
    }

    val supportsColor = overlay is ShapeAnnotationItem ||
        (overlay is StampOverlayItem && overlay.kind == StampKind.TEXT_STAMP) ||
        overlay is StickyNoteItem ||
        overlay is FloatingTextItem
    val supportsOpacity = overlay is ShapeAnnotationItem || overlay is StampOverlayItem
    val supportsStroke = overlay is ShapeAnnotationItem
    val supportsRotation = overlay is StampOverlayItem
    val supportsFontSize = overlay is FloatingTextItem ||
        (overlay is StampOverlayItem && overlay.kind == StampKind.TEXT_STAMP)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Item Properties") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (overlay.locked) {
                    Text(
                        "This item is locked. Unlock it to modify properties.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                }
                if (supportsColor) {
                    Text("Color", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        ColorSwatches.forEach { argb ->
                            Surface(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable(enabled = !overlay.locked) { colorArgb = argb },
                                shape = CircleShape,
                                color = Color(argb),
                                border = if (colorArgb == argb) BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary) else null
                            ) {}
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
                if (supportsFontSize) {
                    Text("Font Size (${fontSizePt.toInt()} pt)", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = fontSizePt.coerceIn(8f, 72f),
                        onValueChange = { if (!overlay.locked) fontSizePt = it },
                        enabled = !overlay.locked,
                        valueRange = 8f..72f
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        listOf(12, 16, 20, 28, 36).forEach { presetPt ->
                            FilterChip(
                                selected = fontSizePt.toInt() == presetPt,
                                enabled = !overlay.locked,
                                onClick = { fontSizePt = presetPt.toFloat() },
                                label = { Text("${presetPt}pt") }
                            )
                        }
                    }
                }
                if (supportsOpacity) {
                    Text("Opacity (${(opacity * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = opacity.coerceIn(0.1f, 1f),
                        onValueChange = { if (!overlay.locked) opacity = it },
                        enabled = !overlay.locked,
                        valueRange = 0.1f..1f
                    )
                }
                if (supportsStroke) {
                    Text("Stroke Width (${strokeWidth.toInt()} pt)", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = strokeWidth.coerceIn(1f, 16f),
                        onValueChange = { if (!overlay.locked) strokeWidth = it },
                        enabled = !overlay.locked,
                        valueRange = 1f..16f
                    )
                }
                if (supportsRotation) {
                    Text("Rotation (${rotation.toInt()}°)", style = MaterialTheme.typography.labelMedium)
                    Slider(
                        value = rotation,
                        onValueChange = { if (!overlay.locked) rotation = it },
                        enabled = !overlay.locked,
                        valueRange = -180f..180f
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        listOf(-90, 0, 90, 180).forEach { presetDeg ->
                            FilterChip(
                                selected = rotation.toInt() == presetDeg,
                                enabled = !overlay.locked,
                                onClick = { rotation = presetDeg.toFloat() },
                                label = { Text("${presetDeg}°") }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Layer Order", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        enabled = !overlay.locked,
                        onClick = { onBringToFront(); onDismiss() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Bring Front") }
                    OutlinedButton(
                        enabled = !overlay.locked,
                        onClick = { onSendToBack(); onDismiss() },
                        modifier = Modifier.weight(1f)
                    ) { Text("Send Back") }
                }
            }
        },
        confirmButton = {
            val origColor = when (overlay) {
                is ShapeAnnotationItem -> overlay.colorArgb
                is StampOverlayItem -> overlay.colorArgb
                is StickyNoteItem -> overlay.colorArgb
                is FloatingTextItem -> overlay.colorArgb
                is MaskBoxItem -> 0xFF000000L
            }
            val origOpacity = when (overlay) {
                is ShapeAnnotationItem -> overlay.opacity
                is StampOverlayItem -> overlay.opacity
                else -> 1f
            }
            val origStroke = if (overlay is ShapeAnnotationItem) overlay.strokeWidthPt else 3f
            val origRot = if (overlay is StampOverlayItem) (((overlay.rotationDeg + 180f) % 360f) + 360f) % 360f - 180f else 0f
            val origFont = when (overlay) {
                is FloatingTextItem -> overlay.fontSizePt
                is StampOverlayItem -> overlay.fontSizePt
                else -> 14f
            }
            val changed = (supportsColor && colorArgb != origColor) ||
                (supportsOpacity && kotlin.math.abs(opacity - origOpacity) >= 0.005f) ||
                (supportsStroke && kotlin.math.abs(strokeWidth - origStroke) >= 0.05f) ||
                (supportsRotation && kotlin.math.abs(rotation - origRot) >= 0.1f) ||
                (supportsFontSize && kotlin.math.abs(fontSizePt - origFont) >= 0.1f)
            Button(
                enabled = !overlay.locked && changed,
                onClick = {
                    onApply(
                        if (supportsColor) colorArgb else null,
                        if (supportsOpacity) opacity else null,
                        if (supportsStroke) strokeWidth else null,
                        if (supportsRotation) rotation else null,
                        if (supportsFontSize) fontSizePt else null
                    )
                }
            ) { Text("Apply") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
