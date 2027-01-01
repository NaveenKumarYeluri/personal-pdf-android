package com.personal.pdfsuite.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.personal.pdfsuite.model.PageInfo
import com.personal.pdfsuite.model.PageOperation
import com.personal.pdfsuite.model.newItemId

private data class OrganizerCardItem(
    val uid: String = newItemId(),
    val op: PageOperation
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrganizerDialog(
    pageCount: Int,
    pageInfos: List<PageInfo> = emptyList(),
    renderThumbnail: suspend (Int) -> Bitmap?,
    onApply: (List<PageOperation>) -> Unit,
    onExtractSelected: (List<PageOperation>) -> Unit,
    onDismiss: () -> Unit
) {
    val originalOps = remember(pageCount) {
        (0 until pageCount).map { PageOperation(originalIndex = it) }
    }
    var items by remember(pageCount) {
        mutableStateOf(
            originalOps.map { op -> OrganizerCardItem(op = op) }
        )
    }
    var selectedUids by remember { mutableStateOf<Set<String>>(emptySet()) }
    val hasChanges = remember(items, originalOps) { items.map { it.op } != originalOps }

    fun selectedIndices(): List<Int> =
        items.mapIndexedNotNull { index, item -> if (item.uid in selectedUids) index else null }

    fun moveSelected(delta: Int) {
        val sel = selectedIndices()
        if (sel.isEmpty()) return
        val mutable = items.toMutableList()
        if (delta < 0) {
            for (i in sel) {
                if (i > 0 && (i - 1) !in sel) {
                    val tmp = mutable[i - 1]
                    mutable[i - 1] = mutable[i]
                    mutable[i] = tmp
                }
            }
        } else {
            for (i in sel.reversed()) {
                if (i < mutable.lastIndex && (i + 1) !in sel) {
                    val tmp = mutable[i + 1]
                    mutable[i + 1] = mutable[i]
                    mutable[i] = tmp
                }
            }
        }
        items = mutable
    }

    fun rotateSelected(deltaDeg: Int) {
        if (selectedUids.isEmpty()) return
        items = items.map { card ->
            if (card.uid in selectedUids) {
                card.copy(op = card.op.copy(rotationDelta = ((card.op.rotationDelta + deltaDeg) % 360 + 360) % 360))
            } else card
        }
    }

    fun duplicateSelected() {
        val sel = selectedIndices()
        if (sel.isEmpty()) return
        val mutable = items.toMutableList()
        for (idx in sel.reversed()) {
            val orig = mutable[idx]
            mutable.add(
                idx + 1,
                OrganizerCardItem(op = orig.op.copy(isCopy = true))
            )
        }
        items = mutable
    }

    fun insertBlank() {
        val sel = selectedIndices()
        val insertIdx = if (sel.isEmpty()) items.size else sel.last() + 1
        val mutable = items.toMutableList()
        mutable.add(insertIdx, OrganizerCardItem(op = PageOperation(originalIndex = null)))
        items = mutable
    }

    fun deleteSelected() {
        val remaining = items.filterNot { it.uid in selectedUids }
        if (remaining.isEmpty()) return
        items = remaining
        selectedUids = emptySet()
    }

    fun reverseOrder() {
        if (items.size <= 1) return
        items = items.reversed()
    }

    fun selectByParity(odd1Based: Boolean) {
        selectedUids = items.mapIndexedNotNull { idx, item ->
            val isOddPage = (idx + 1) % 2 == 1
            if (isOddPage == odd1Based) item.uid else null
        }.toSet()
    }

    fun selectByOrientation(landscape: Boolean) {
        if (pageInfos.isEmpty()) return
        selectedUids = items.mapNotNull { item ->
            val origIdx = item.op.originalIndex
            val info = if (origIdx != null) pageInfos.getOrNull(origIdx) else null
            val rawW = info?.visualWidthPt ?: 595.28f
            val rawH = info?.visualHeightPt ?: 841.89f
            val delta = ((item.op.rotationDelta % 360) + 360) % 360
            val visW = if (delta == 90 || delta == 270) rawH else rawW
            val visH = if (delta == 90 || delta == 270) rawW else rawH
            val isTargetOrientation = if (landscape) visW > visH + 1f else visH > visW + 1f
            if (isTargetOrientation) item.uid else null
        }.toSet()
    }

    fun invertSelection() {
        selectedUids = items.mapNotNull { item ->
            if (item.uid !in selectedUids) item.uid else null
        }.toSet()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Filled.Close, contentDescription = "Close")
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Organize Pages",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val blankCount = remember(items) { items.count { it.op.originalIndex == null } }
                                val blankPart = if (blankCount > 0) " • $blankCount blank" else ""
                                Text(
                                    text = "${items.size} pages • ${selectedUids.size} selected$blankPart" + if (hasChanges) " • Modified" else " (tap pages to select)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        TextButton(onClick = {
                            selectedUids = if (items.isNotEmpty() && selectedUids.size == items.size) emptySet() else items.map { it.uid }.toSet()
                        }) {
                            Text(
                                if (items.isNotEmpty() && selectedUids.size == items.size) "Deselect" else "Select All",
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Action Chips Strip
                Surface(
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val selectedIdxSet = remember(items, selectedUids) { selectedIndices().toSet() }
                    val canMoveLeft = selectedIdxSet.any { i -> i > 0 && (i - 1) !in selectedIdxSet }
                    val canMoveRight = selectedIdxSet.any { i -> i < items.lastIndex && (i + 1) !in selectedIdxSet }
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AssistChip(
                            onClick = { moveSelected(-1) },
                            enabled = canMoveLeft,
                            label = { Text("Move ◀") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(16.dp)) }
                        )
                        AssistChip(
                            onClick = { moveSelected(1) },
                            enabled = canMoveRight,
                            label = { Text("Move ▶") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(16.dp)) }
                        )
                        if (items.size > 2) {
                            AssistChip(
                                onClick = {
                                    val (sel, rest) = items.partition { it.uid in selectedUids }
                                    items = sel + rest
                                },
                                enabled = canMoveLeft,
                                label = { Text("To Start") }
                            )
                            AssistChip(
                                onClick = {
                                    val (sel, rest) = items.partition { it.uid in selectedUids }
                                    items = rest + sel
                                },
                                enabled = canMoveRight,
                                label = { Text("To End") }
                            )
                        }
                        AssistChip(
                            onClick = { rotateSelected(-90) },
                            enabled = selectedUids.isNotEmpty(),
                            label = { Text("Rotate ↺") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.RotateLeft, null, Modifier.size(16.dp)) }
                        )
                        AssistChip(
                            onClick = { rotateSelected(90) },
                            enabled = selectedUids.isNotEmpty(),
                            label = { Text("Rotate ↻") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.RotateRight, null, Modifier.size(16.dp)) }
                        )
                        AssistChip(
                            onClick = { rotateSelected(180) },
                            enabled = selectedUids.isNotEmpty(),
                            label = { Text("Rotate 180°") }
                        )
                        if (items.any { ((it.op.rotationDelta % 360) + 360) % 360 != 0 }) {
                            AssistChip(
                                onClick = {
                                    selectedUids = items.mapNotNull { card ->
                                        if (((card.op.rotationDelta % 360) + 360) % 360 != 0) card.uid else null
                                    }.toSet()
                                },
                                label = { Text("Select Rotated") }
                            )
                            AssistChip(
                                onClick = {
                                    items = items.map { card ->
                                        if (card.op.rotationDelta != 0) card.copy(op = card.op.copy(rotationDelta = 0)) else card
                                    }
                                },
                                label = { Text("Reset Rotations") }
                            )
                        }
                        val blankCardCount = items.count { it.op.originalIndex == null }
                        if (blankCardCount > 0 && items.size - blankCardCount >= 1) {
                            AssistChip(
                                onClick = {
                                    items = items.filterNot { it.op.originalIndex == null }
                                    selectedUids = selectedUids.filter { uid -> items.any { it.uid == uid } }.toSet()
                                },
                                label = { Text("Remove Blanks ($blankCardCount)") }
                            )
                        }
                        AssistChip(
                            onClick = { duplicateSelected() },
                            enabled = selectedUids.isNotEmpty(),
                            label = { Text("Duplicate") },
                            leadingIcon = { Icon(Icons.Filled.ContentCopy, null, Modifier.size(16.dp)) }
                        )
                        AssistChip(
                            onClick = { insertBlank() },
                            label = { Text("+ Blank A4") },
                            leadingIcon = { Icon(Icons.AutoMirrored.Filled.NoteAdd, null, Modifier.size(16.dp)) }
                        )
                        AssistChip(
                            onClick = { reverseOrder() },
                            enabled = items.size > 1,
                            label = { Text("Reverse") },
                            leadingIcon = { Icon(Icons.Filled.SwapVert, null, Modifier.size(16.dp)) }
                        )
                        AssistChip(
                            onClick = { selectByParity(odd1Based = true) },
                            enabled = items.isNotEmpty(),
                            label = { Text("Select Odd") }
                        )
                        AssistChip(
                            onClick = { selectByParity(odd1Based = false) },
                            enabled = items.size > 1,
                            label = { Text("Select Even") }
                        )
                        AssistChip(
                            onClick = { invertSelection() },
                            enabled = items.isNotEmpty(),
                            label = { Text("Invert") }
                        )
                        if (pageInfos.isNotEmpty()) {
                            AssistChip(
                                onClick = { selectByOrientation(landscape = true) },
                                label = { Text("Landscape") }
                            )
                            AssistChip(
                                onClick = { selectByOrientation(landscape = false) },
                                label = { Text("Portrait") }
                            )
                        }
                        AssistChip(
                            onClick = {
                                val selOps = selectedIndices().map { items[it].op }
                                if (selOps.isNotEmpty()) onExtractSelected(selOps)
                            },
                            enabled = selectedUids.isNotEmpty(),
                            label = { Text(if (selectedUids.isNotEmpty()) "Extract (${selectedUids.size})" else "Extract") },
                            leadingIcon = { Icon(Icons.Filled.FileDownload, null, Modifier.size(16.dp)) }
                        )
                        AssistChip(
                            onClick = { deleteSelected() },
                            enabled = selectedUids.isNotEmpty() && items.size - selectedUids.size >= 1,
                            label = { Text(if (selectedUids.isNotEmpty()) "Delete (${selectedUids.size})" else "Delete") },
                            leadingIcon = {
                                val canDelete = selectedUids.isNotEmpty() && items.size - selectedUids.size >= 1
                                Icon(
                                    Icons.Filled.Delete,
                                    null,
                                    Modifier.size(16.dp),
                                    tint = if (canDelete) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        )
                    }
                }

                // Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(items, key = { _, it -> it.uid }) { idx, card ->
                        val isSelected = card.uid in selectedUids
                        var thumb by remember(card.op.originalIndex) { mutableStateOf<ImageBitmap?>(null) }

                        LaunchedEffect(card.op.originalIndex) {
                            val origIdx = card.op.originalIndex
                            if (origIdx != null) {
                                thumb = renderThumbnail(origIdx)?.asImageBitmap()
                            }
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedUids = if (isSelected) selectedUids - card.uid else selectedUids + card.uid
                                },
                            border = if (isSelected) {
                                BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.72f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val t = thumb
                                    if (t != null) {
                                        Image(
                                            bitmap = t,
                                            contentDescription = card.op.displayLabel(),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .graphicsLayer {
                                                    rotationZ = card.op.rotationDelta.toFloat()
                                                }
                                        )
                                    } else {
                                        Text(
                                            text = if (card.op.originalIndex == null) "Blank A4" else "Page ${card.op.originalIndex + 1}",
                                            color = Color.Gray,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }

                                    val normRot = ((card.op.rotationDelta % 360) + 360) % 360
                                    if (normRot != 0) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(4.dp)
                                        ) {
                                            Text(
                                                text = "${normRot}°",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }

                                    if (isSelected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                                .size(22.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "#${idx + 1} • ${card.op.displayLabel()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Footer
                Surface(tonalElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = {
                                items = originalOps.map { op -> OrganizerCardItem(op = op) }
                                selectedUids = emptySet()
                            },
                            enabled = hasChanges
                        ) { Text("Reset", maxLines = 1, softWrap = false) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = onDismiss) { Text("Cancel", maxLines = 1, softWrap = false) }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { onApply(items.map { it.op }) },
                                enabled = hasChanges
                            ) {
                                Text("Apply", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
}
