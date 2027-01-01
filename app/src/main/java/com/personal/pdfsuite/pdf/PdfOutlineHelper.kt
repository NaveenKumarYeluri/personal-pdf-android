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

    fun buildRotatePageOps(pageCount: Int, targetPageIndex: Int, deltaDeg: Int): List<PageOperation> =
        (0 until pageCount).map { idx ->
            PageOperation(
                originalIndex = idx,
                rotationDelta = if (idx == targetPageIndex) deltaDeg else 0
            )
        }

    fun buildInsertBlankAfterOps(pageCount: Int, afterPageIndex: Int): List<PageOperation> {
        val out = mutableListOf<PageOperation>()
        val clampedAfter = afterPageIndex.coerceIn(-1, pageCount - 1)
        if (clampedAfter < 0) {
            out += PageOperation(originalIndex = null)
        }
        for (idx in 0 until pageCount) {
            out += PageOperation(originalIndex = idx)
            if (idx == clampedAfter) {
                out += PageOperation(originalIndex = null)
            }
        }
        return out
    }

    fun buildDuplicatePageOps(pageCount: Int, targetPageIndex: Int): List<PageOperation> {
        val out = mutableListOf<PageOperation>()
        val clamped = targetPageIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
        for (idx in 0 until pageCount) {
            out += PageOperation(originalIndex = idx)
            if (idx == clamped) {
                out += PageOperation(originalIndex = idx, isCopy = true)
            }
        }
        return out
    }

    fun buildDeletePageOps(pageCount: Int, targetPageIndex: Int): List<PageOperation> {
        require(pageCount > 1) { "Cannot delete the only remaining page." }
        return (0 until pageCount)
            .filter { it != targetPageIndex }
            .map { PageOperation(originalIndex = it) }
    }

    /** Returns the ID of the closest preceding outline or bookmark node at or before [currentPageIndex]. */
    fun findActiveNodeId(nodes: List<OutlineNode>, currentPageIndex: Int): String? {
        var best: OutlineNode? = null
        for (node in nodes) {
            if (node.pageIndex <= currentPageIndex && (best == null || node.pageIndex >= best.pageIndex)) {
                best = node
            }
        }
        return best?.id
    }

    /** Filters outline and bookmark nodes by case-insensitive title match or 1-based page number. */
    fun filterNodes(nodes: List<OutlineNode>, query: String): List<OutlineNode> {
        val q = query.trim()
        if (q.isEmpty()) return nodes
        val pageQuery = q.removePrefix("p.").removePrefix("p").trim().toIntOrNull()
        return nodes.filter { node ->
            node.title.contains(q, ignoreCase = true) ||
                (pageQuery != null && (node.pageIndex + 1) == pageQuery)
        }
    }

    /** Formats outline and bookmark nodes as an indented Markdown table of contents. */
    fun formatTocMarkdown(nodes: List<OutlineNode>): String =
        nodes.joinToString("\n") { node ->
            val indent = "  ".repeat((node.level - 1).coerceIn(0, 5))
            val safeTitle = node.title
                .replace(Regex("""[\r\n]+"""), " ")
                .replace("[", "\\[")
                .replace("]", "\\]")
                .trim()
            "$indent- [$safeTitle](#page-${node.pageIndex + 1}) *(p. ${node.pageIndex + 1})*"
        }
}
