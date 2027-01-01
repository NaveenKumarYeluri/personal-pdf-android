package com.personal.pdfsuite.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.personal.pdfsuite.model.NormPoint
import com.personal.pdfsuite.model.SavedSignatureEntry
import com.personal.pdfsuite.pdf.SignatureProcessor
import com.personal.pdfsuite.pdf.TypedSignatureStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val SignatureInkColors = listOf(
    0xFF0F172AL to "Ink Black",
    0xFF1D4ED8L to "Royal Blue",
    0xFF1E3A8AL to "Navy Blue",
    0xFFDC2626L to "Crimson"
)

@Suppress("DEPRECATION")
@Composable
fun SignatureStudioDialog(
    savedSignatures: List<SavedSignatureEntry>,
    onSaveAndPlaceSignature: (Bitmap, String) -> Unit,
    onSelectSavedSignature: (SavedSignatureEntry) -> Unit,
    onDeleteSavedSignature: (SavedSignatureEntry) -> Unit,
    onDeleteAllSavedSignatures: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Draw", "Type", "Upload", "Saved (${savedSignatures.size})")

    // Draw state
    var drawStrokes by remember { mutableStateOf<List<List<NormPoint>>>(emptyList()) }
    var redoStrokes by remember { mutableStateOf<List<List<NormPoint>>>(emptyList()) }
    var currentStroke by remember { mutableStateOf<List<NormPoint>>(emptyList()) }
    var inkColor by remember { mutableLongStateOf(0xFF0F172AL) }
    var strokeThickness by remember { mutableFloatStateOf(7f) }

    // Type state
    var typedName by remember { mutableStateOf("") }
    var typedStyle by remember { mutableStateOf(TypedSignatureStyle.SCRIPT) }
    var typedPreview by remember { mutableStateOf<Bitmap?>(null) }

    // Upload state
    var rawUploadBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var processedUploadBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isProcessingUpload by remember { mutableStateOf(false) }
    var removePaperBg by remember { mutableStateOf(true) }
    var inkThreshold by remember { mutableFloatStateOf(215f) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    decodeSampledBitmap(context, uri, maxDimPx = 1600)
                }
                if (decoded != null) {
                    uploadError = null
                    rawUploadBitmap = decoded
                } else {
                    uploadError = "Unable to decode the selected image. Choose a PNG or JPEG file."
                }
            }
        }
    }

    LaunchedEffect(typedName, inkColor, typedStyle) {
        val cleanName = typedName.trim()
        if (cleanName.isNotEmpty()) {
            typedPreview = withContext(Dispatchers.Default) {
                SignatureProcessor.renderTypedSignature(
                    name = cleanName,
                    colorArgb = inkColor.toInt(),
                    style = typedStyle
                )
            }
        } else {
            typedPreview = null
        }
    }

    LaunchedEffect(rawUploadBitmap, removePaperBg, inkThreshold) {
        val src = rawUploadBitmap
        if (src == null) {
            processedUploadBitmap = null
            isProcessingUpload = false
            return@LaunchedEffect
        }
        isProcessingUpload = true
        processedUploadBitmap = withContext(Dispatchers.Default) {
            SignatureProcessor.extractSignatureInk(
                source = src,
                removeBackground = removePaperBg,
                threshold = inkThreshold.toInt()
            )
        }
        isProcessingUpload = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Signature Studio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }

                PrimaryTabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = {
                                selectedTab = idx
                                if (idx != 2) uploadError = null
                            },
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (selectedTab) {
                    0 -> {
                        val strokeCount = drawStrokes.size + if (currentStroke.isNotEmpty()) 1 else 0
                        Text(
                            text = if (strokeCount > 0) "Sign inside the pad below • $strokeCount stroke${if (strokeCount == 1) "" else "s"}"
                            else "Sign inside the pad below with your finger or stylus",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.5.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                .pointerInput(Unit) {
                                    detectDragGestures(
                                        onDragStart = { off ->
                                            if (size.width <= 0 || size.height <= 0) return@detectDragGestures
                                            currentStroke = listOf(
                                                NormPoint(
                                                    (off.x / size.width).coerceIn(0f, 1f),
                                                    (off.y / size.height).coerceIn(0f, 1f)
                                                )
                                            )
                                        },
                                        onDrag = { change, _ ->
                                            if (size.width <= 0 || size.height <= 0) return@detectDragGestures
                                            change.consume()
                                            currentStroke = currentStroke + NormPoint(
                                                (change.position.x / size.width).coerceIn(0f, 1f),
                                                (change.position.y / size.height).coerceIn(0f, 1f)
                                            )
                                        },
                                        onDragEnd = {
                                            if (currentStroke.isNotEmpty()) {
                                                drawStrokes = drawStrokes + listOf(currentStroke)
                                                redoStrokes = emptyList()
                                            }
                                            currentStroke = emptyList()
                                        },
                                        onDragCancel = { currentStroke = emptyList() }
                                    )
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val baselineY = size.height * 0.76f
                                drawLine(
                                    color = Color(0xFFCBD5E1),
                                    start = Offset(24f, baselineY),
                                    end = Offset(size.width - 24f, baselineY),
                                    strokeWidth = 2f
                                )
                                val allStrokes = if (currentStroke.isNotEmpty()) {
                                    drawStrokes + listOf(currentStroke)
                                } else {
                                    drawStrokes
                                }
                                for (stroke in allStrokes) {
                                    if (stroke.isEmpty()) continue
                                    if (stroke.size == 1) {
                                        val p = stroke.first()
                                        drawCircle(
                                            color = Color(inkColor),
                                            radius = strokeThickness * 0.5f,
                                            center = Offset(p.x * size.width, p.y * size.height)
                                        )
                                    } else {
                                        val path = Path().apply {
                                            val f = stroke.first()
                                            moveTo(f.x * size.width, f.y * size.height)
                                            for (i in 1 until stroke.size) {
                                                val p = stroke[i - 1]
                                                val c = stroke[i]
                                                quadraticTo(
                                                    p.x * size.width,
                                                    p.y * size.height,
                                                    ((p.x + c.x) * 0.5f) * size.width,
                                                    ((p.y + c.y) * 0.5f) * size.height
                                                )
                                            }
                                            lineTo(stroke.last().x * size.width, stroke.last().y * size.height)
                                        }
                                        drawPath(
                                            path = path,
                                            color = Color(inkColor),
                                            style = Stroke(
                                                width = strokeThickness,
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    }
                                }
                            }
                            if (drawStrokes.isEmpty() && currentStroke.isEmpty()) {
                                Text(
                                    text = "Sign here with finger or stylus",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF94A3B8),
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        SignatureInkColorRow(selected = inkColor, onSelect = { inkColor = it })
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Stroke Thickness (${strokeThickness.toInt()} px)",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Slider(
                            value = strokeThickness,
                            onValueChange = { strokeThickness = it },
                            valueRange = 3f..16f
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            listOf("Fine" to 4f, "Medium" to 7f, "Bold" to 11f).forEach { (label, valPx) ->
                                FilterChip(
                                    selected = kotlin.math.abs(strokeThickness - valPx) < 0.8f,
                                    onClick = { strokeThickness = valPx },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                enabled = drawStrokes.isNotEmpty(),
                                onClick = {
                                    redoStrokes = redoStrokes + listOf(drawStrokes.last())
                                    drawStrokes = drawStrokes.dropLast(1)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Undo")
                            }
                            OutlinedButton(
                                enabled = redoStrokes.isNotEmpty(),
                                onClick = {
                                    drawStrokes = drawStrokes + listOf(redoStrokes.last())
                                    redoStrokes = redoStrokes.dropLast(1)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Redo")
                            }
                            OutlinedButton(
                                enabled = drawStrokes.isNotEmpty() || currentStroke.isNotEmpty() || redoStrokes.isNotEmpty(),
                                onClick = {
                                    drawStrokes = emptyList()
                                    redoStrokes = emptyList()
                                    currentStroke = emptyList()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Clear")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            enabled = drawStrokes.isNotEmpty(),
                            onClick = {
                                val bmp = SignatureProcessor.renderDrawnSignature(
                                    strokes = drawStrokes,
                                    strokeWidthPx = strokeThickness * 1.4f,
                                    colorArgb = inkColor.toInt()
                                )
                                onSaveAndPlaceSignature(bmp, "Drawn")
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Save & Place")
                        }
                    }

                    1 -> {
                        OutlinedTextField(
                            value = typedName,
                            onValueChange = { typedName = it },
                            label = { Text("Type your signature name") },
                            singleLine = true,
                            trailingIcon = if (typedName.isNotEmpty()) {
                                {
                                    IconButton(onClick = { typedName = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear name")
                                    }
                                }
                            } else null,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            TypedSignatureStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = typedStyle == style,
                                    onClick = { typedStyle = style },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        SignatureInkColorRow(selected = inkColor, onSelect = { inkColor = it })
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val prev = typedPreview
                            if (prev != null) {
                                Image(
                                    bitmap = prev.asImageBitmap(),
                                    contentDescription = "Typed signature preview",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.padding(12.dp)
                                )
                            } else {
                                Text("Preview appears here", color = Color.Gray)
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                enabled = typedName.isNotBlank() && typedPreview != null,
                                onClick = {
                                    typedPreview?.let { bmp ->
                                        onSaveAndPlaceSignature(bmp, typedName.trim().ifEmpty { "Typed" })
                                    }
                                }
                            ) {
                                Text("Save & Place")
                            }
                        }
                    }

                    2 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { imagePicker.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (rawUploadBitmap == null) "Choose Photo / Scan" else "Replace Image",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (rawUploadBitmap != null) {
                                OutlinedButton(
                                    onClick = {
                                        rawUploadBitmap = null
                                        processedUploadBitmap = null
                                        uploadError = null
                                    }
                                ) { Text("Clear") }
                            }
                        }
                        uploadError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Remove Paper Background", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = removePaperBg, onCheckedChange = { removePaperBg = it })
                        }
                        if (removePaperBg) {
                            Text(
                                text = "Ink Sensitivity (${inkThreshold.toInt()})",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Slider(
                                value = inkThreshold,
                                onValueChange = { inkThreshold = it },
                                valueRange = 135f..248f
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                listOf("Light" to 175f, "Balanced" to 215f, "Strong" to 238f).forEach { (label, value) ->
                                    FilterChip(
                                        selected = kotlin.math.abs(inkThreshold - value) < 4f,
                                        onClick = { inkThreshold = value },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF1F5F9))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            val bmp = processedUploadBitmap
                            if (isProcessingUpload) {
                                CircularProgressIndicator(modifier = Modifier.size(28.dp))
                            } else if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Extracted signature",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.padding(10.dp)
                                )
                            } else {
                                Text(
                                    text = "Upload a signature photo to preview transparent ink extraction",
                                    color = Color.Gray,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                enabled = processedUploadBitmap != null && !isProcessingUpload,
                                onClick = {
                                    processedUploadBitmap?.let { bmp ->
                                        onSaveAndPlaceSignature(bmp, "Uploaded")
                                    }
                                }
                            ) {
                                Text("Save & Place")
                            }
                        }
                    }

                    else -> {
                        if (savedSignatures.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No saved signatures yet. Draw, type, or upload one!",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            var confirmDeleteAll by remember { mutableStateOf(false) }
                            if (confirmDeleteAll) {
                                AlertDialog(
                                    onDismissRequest = { confirmDeleteAll = false },
                                    title = { Text("Delete All Signatures?") },
                                    text = { Text("Remove all ${savedSignatures.size} saved signatures from this device?") },
                                    confirmButton = {
                                        Button(onClick = {
                                            confirmDeleteAll = false
                                            onDeleteAllSavedSignatures()
                                        }) { Text("Delete All") }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { confirmDeleteAll = false }) { Text("Cancel") }
                                    }
                                )
                            }
                            if (savedSignatures.size > 1) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { confirmDeleteAll = true }) {
                                        Text("Delete All", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(savedSignatures, key = { it.id }) { entry ->
                                    var bmp by remember(entry.filePath) { mutableStateOf<ImageBitmap?>(null) }
                                    LaunchedEffect(entry.filePath) {
                                        bmp = withContext(Dispatchers.IO) {
                                            SignatureProcessor.loadBitmap(entry.filePath)?.asImageBitmap()
                                        }
                                    }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectSavedSignature(entry) },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(120.dp)
                                                    .height(48.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val previewBmp = bmp
                                                if (previewBmp != null) {
                                                    Image(
                                                        bitmap = previewBmp,
                                                        contentDescription = entry.label,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.padding(4.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    entry.label,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val sizeText = remember(entry.filePath) {
                                                    val len = java.io.File(entry.filePath).length()
                                                    com.personal.pdfsuite.pdf.PdfFileNames.formatFileSize(len)
                                                }
                                                Text(
                                                    "Tap to place • $sizeText",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(onClick = { onDeleteSavedSignature(entry) }) {
                                                Icon(
                                                    Icons.Filled.Delete,
                                                    contentDescription = "Delete signature",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(if (selectedTab == 3) "Close" else "Cancel") }
                }
            }
        }
    }
}

@Composable
private fun SignatureInkColorRow(selected: Long, onSelect: (Long) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Ink:", style = MaterialTheme.typography.labelLarge)
        SignatureInkColors.forEach { (argb, label) ->
            Surface(
                modifier = Modifier
                    .size(30.dp)
                    .semantics { contentDescription = "$label ink" }
                    .clickable { onSelect(argb) },
                shape = CircleShape,
                color = Color(argb),
                border = if (selected == argb) {
                    BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
                } else {
                    BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
                }
            ) {}
        }
    }
}

private fun decodeSampledBitmap(context: Context, uri: Uri, maxDimPx: Int): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, bounds)
        }
        val maxSrc = maxOf(bounds.outWidth, bounds.outHeight)
        if (maxSrc <= 0) return@runCatching null
        var sample = 1
        while (maxSrc / (sample * 2) >= maxDimPx) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input, null, opts)
        }
    }.getOrNull()
}
