package com.personal.pdfsuite.pdf

import com.personal.pdfsuite.model.OutlineNode
import com.personal.pdfsuite.model.PageOperation

object PdfOutlineHelper {

    fun normalizeLevels(nodes: List<OutlineNode>): List<OutlineNode> {
        if (nodes.isEmpty()) return emptyList()
        var prevLevel = 0
        return nodes.map { node ->
            val raw = node.level.coerceIn(1, 6)
            val safeLevel = if (prevLevel == 0) 1 else raw.coerceIn(1, prevLevel + 1)
            prevLevel = safeLevel
            node.copy(level = safeLevel)
        }
    }

    fun remapForPageRange(nodes: List<OutlineNode>, start0: Int, end0: Int): List<OutlineNode> {
        val filtered = nodes.filter { it.pageIndex in start0..end0 }
            .map { it.copy(pageIndex = it.pageIndex - start0) }
        return normalizeLevels(filtered)
    }

    fun remapForOperations(nodes: List<OutlineNode>, operations: List<PageOperation>): List<OutlineNode> {
        val oldToNew = HashMap<Int, Int>()
        operations.forEachIndexed { newIdx, op ->
            val orig = op.originalIndex
            if (orig != null && !oldToNew.containsKey(orig)) {
                oldToNew[orig] = newIdx
            }
        }
        if (oldToNew.isEmpty()) return emptyList()
        val remapped = nodes.mapNotNull { node ->
            val targetIdx = oldToNew[node.pageIndex] ?: return@mapNotNull null
            node.copy(pageIndex = targetIdx)
        }
        return normalizeLevels(remapped)
    }
}
