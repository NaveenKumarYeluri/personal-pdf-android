package com.personal.pdfsuite.pdf

import com.personal.pdfsuite.model.NormRect
import com.personal.pdfsuite.model.OutlineNode
import com.personal.pdfsuite.model.SearchMatch
import com.personal.pdfsuite.model.TextWordBox
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import com.tom_roush.pdfbox.text.PDFTextStripper
import com.tom_roush.pdfbox.text.TextPosition
import java.io.StringWriter
import java.util.Collections
import java.util.IdentityHashMap

data class ExtractedPageText(
    val pageIndex: Int,
    val plainText: String,
    val words: List<TextWordBox>
)

object PdfTextSearch {

    fun searchPages(
        pages: List<ExtractedPageText>,
        query: String,
        caseSensitive: Boolean = false,
        wholeWord: Boolean = false
    ): List<SearchMatch> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val pattern = compileSearchRegex(trimmed, caseSensitive, wholeWord)
        val matches = mutableListOf<SearchMatch>()

        for (page in pages) {
            if (page.words.isEmpty()) {
                if (page.plainText.isNotEmpty()) {
                    for (m in pattern.findAll(page.plainText)) {
                        val snippet = extractSnippet(page.plainText, m.range.first, m.range.last + 1)
                        matches += SearchMatch(page.pageIndex, snippet, emptyList())
                    }
                }
                continue
            }

            val joined = StringBuilder()
            val wordSpans = ArrayList<IntRange>(page.words.size)
            for ((idx, word) in page.words.withIndex()) {
                if (idx > 0) joined.append(' ')
                val start = joined.length
                joined.append(word.text)
                val end = joined.length - 1
                wordSpans += (start..end)
            }
            val fullText = joined.toString()

            for (m in pattern.findAll(fullText)) {
                val mStart = m.range.first
                val mEnd = m.range.last
                val hitRects = mutableListOf<NormRect>()
                for ((i, span) in wordSpans.withIndex()) {
                    if (span.last < mStart || span.first > mEnd) continue
                    val word = page.words[i]
                    val wordLen = word.text.length.coerceAtLeast(1)
                    val overlapStart = (mStart - span.first).coerceIn(0, (wordLen - 1).coerceAtLeast(0))
                    val overlapEnd = ((mEnd + 1) - span.first).coerceIn(overlapStart + 1, wordLen)
                    val fStart = overlapStart.toFloat() / wordLen.toFloat()
                    val fEnd = overlapEnd.toFloat() / wordLen.toFloat()
                    val wRect = word.rect
                    val subRect = NormRect(
                        left = wRect.left + wRect.width * fStart,
                        top = wRect.top,
                        right = wRect.left + wRect.width * fEnd,
                        bottom = wRect.bottom
                    ).normalized()
                    hitRects += subRect
                }
                val merged = mergeLineRects(hitRects)
                val snippet = extractSnippet(fullText, mStart, mEnd + 1)
                matches += SearchMatch(
                    pageIndex = page.pageIndex,
                    snippet = snippet,
                    rects = merged
                )
            }
        }
        return matches
    }

    fun searchRegexPages(
        pages: List<ExtractedPageText>,
        pattern: Regex
    ): List<SearchMatch> {
        val matches = mutableListOf<SearchMatch>()
        for (page in pages) {
            if (page.words.isEmpty()) {
                if (page.plainText.isNotEmpty()) {
                    for (m in pattern.findAll(page.plainText)) {
                        if (m.range.last < m.range.first) continue
                        val snippet = extractSnippet(page.plainText, m.range.first, m.range.last + 1)
                        matches += SearchMatch(page.pageIndex, snippet, emptyList())
                    }
                }
                continue
            }
            val joined = StringBuilder()
            val wordSpans = ArrayList<IntRange>(page.words.size)
            for ((idx, word) in page.words.withIndex()) {
                if (idx > 0) joined.append(' ')
                val start = joined.length
                joined.append(word.text)
                val end = joined.length - 1
                wordSpans += (start..end)
            }
            val fullText = joined.toString()
            for (m in pattern.findAll(fullText)) {
                val mStart = m.range.first
                val mEnd = m.range.last
                if (mEnd < mStart) continue
                val hitRects = mutableListOf<NormRect>()
                for ((i, span) in wordSpans.withIndex()) {
                    if (span.last < mStart || span.first > mEnd) continue
                    val word = page.words[i]
                    val wordLen = word.text.length.coerceAtLeast(1)
                    val overlapStart = (mStart - span.first).coerceIn(0, (wordLen - 1).coerceAtLeast(0))
                    val overlapEnd = ((mEnd + 1) - span.first).coerceIn(overlapStart + 1, wordLen)
                    val fStart = overlapStart.toFloat() / wordLen.toFloat()
                    val fEnd = overlapEnd.toFloat() / wordLen.toFloat()
                    val wRect = word.rect
                    hitRects += NormRect(
                        left = wRect.left + wRect.width * fStart,
                        top = wRect.top,
                        right = wRect.left + wRect.width * fEnd,
                        bottom = wRect.bottom
                    ).normalized()
                }
                if (hitRects.isNotEmpty()) {
                    val snippet = extractSnippet(fullText, mStart, mEnd + 1)
                    matches += SearchMatch(page.pageIndex, snippet, mergeLineRects(hitRects))
                }
            }
        }
        return matches
    }

    fun compileSearchRegex(query: String, caseSensitive: Boolean, wholeWord: Boolean): Regex {
        val escaped = Regex.escape(query)
        val pattern = if (wholeWord && query.isNotEmpty()) {
            val startBoundary = if (query.first().isWordChar()) """\b""" else """(?<!\w)"""
            val endBoundary = if (query.last().isWordChar()) """\b""" else """(?!\w)"""
            "$startBoundary$escaped$endBoundary"
        } else {
            escaped
        }
        val options = if (caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
        return Regex(pattern, options)
    }

    private fun Char.isWordChar(): Boolean = isLetterOrDigit() || this == '_'

    fun countMatchesByPage(matches: List<SearchMatch>): Map<Int, Int> {
        val counts = HashMap<Int, Int>()
        for (m in matches) {
            counts[m.pageIndex] = (counts[m.pageIndex] ?: 0) + 1
        }
        return counts.toSortedMap()
    }

    fun hasMatchOnPage(matches: List<SearchMatch>, pageIndex: Int): Boolean =
        matches.any { it.pageIndex == pageIndex }

    fun mergeLineRects(rects: List<NormRect>): List<NormRect> {
        if (rects.size <= 1) return rects.map { it.normalized() }
        val sorted = rects.map { it.normalized() }.sortedWith(compareBy<NormRect> { it.top }.thenBy { it.left })
        val out = mutableListOf<NormRect>()
        var current = sorted.first()
        for (i in 1 until sorted.size) {
            val next = sorted[i]
            val sameLine = kotlin.math.abs(current.top - next.top) <= 0.015f &&
                kotlin.math.abs(current.bottom - next.bottom) <= 0.015f &&
                (next.left - current.right) <= 0.025f
            if (sameLine) {
                current = NormRect(
                    left = minOf(current.left, next.left),
                    top = minOf(current.top, next.top),
                    right = maxOf(current.right, next.right),
                    bottom = maxOf(current.bottom, next.bottom)
                )
            } else {
                out += current
                current = next
            }
        }
        out += current
        return out
    }

    private fun extractSnippet(text: String, start: Int, end: Int): String {
        val s = (start - 26).coerceAtLeast(0)
        val e = (end + 34).coerceAtMost(text.length)
        val prefix = if (s > 0) "..." else ""
        val suffix = if (e < text.length) "..." else ""
        val collapsed = text.substring(s, e).replace(Regex("""[\s\u00A0]+"""), " ").trim()
        return prefix + collapsed + suffix
    }
}

object PdfTextExtractor {

    fun extractAllPages(doc: PDDocument): List<ExtractedPageText> {
        val pageCount = doc.numberOfPages
        if (pageCount <= 0) return emptyList()
        val collector = PageWordCollectorStripper()
        val out = ArrayList<ExtractedPageText>(pageCount)
        for (idx in 0 until pageCount) {
            collector.resetForPage(idx)
            collector.startPage = idx + 1
            collector.endPage = idx + 1
            val sw = StringWriter()
            val extracted = runCatching {
                collector.writeText(doc, sw)
                LigatureHealer.heal(sw.toString()).trim() to collector.collectedWords.toList()
            }.getOrElse {
                "" to emptyList()
            }
            out += ExtractedPageText(
                pageIndex = idx,
                plainText = extracted.first,
                words = extracted.second
            )
        }
        return out
    }

    fun extractFullCleanText(doc: PDDocument): String {
        val pages = extractAllPages(doc)
        return pages.joinToString("\n\n") { page ->
            "--- Page ${page.pageIndex + 1} ---\n${page.plainText}"
        }
    }

    fun extractOutline(doc: PDDocument): List<OutlineNode> {
        val outline = doc.documentCatalog?.documentOutline ?: return emptyList()
        val result = mutableListOf<OutlineNode>()
        val visited = Collections.newSetFromMap(IdentityHashMap<PDOutlineItem, Boolean>())
        val pageIndexLookup = IdentityHashMap<PDPage, Int>()
        doc.pages.forEachIndexed { idx, p -> pageIndexLookup[p] = idx }

        fun visit(item: PDOutlineItem?, level: Int) {
            var curr = item
            while (curr != null) {
                if (!visited.add(curr)) break
                val title = LigatureHealer.heal(curr.title ?: "")
                    .replace(Regex("""[\r\n]+"""), " ")
                    .trim()
                    .ifEmpty { "Untitled Section" }
                val destPage = runCatching { curr.findDestinationPage(doc) }.getOrNull()
                val pageIdx = if (destPage != null) (pageIndexLookup[destPage] ?: 0) else 0
                result += OutlineNode(
                    title = title,
                    pageIndex = pageIdx.coerceIn(0, (doc.numberOfPages - 1).coerceAtLeast(0)),
                    level = level.coerceIn(1, 6),
                    isCustomBookmark = false
                )
                if (level < 6) {
                    visit(curr.firstChild, level + 1)
                }
                curr = curr.nextSibling
            }
        }

        visit(outline.firstChild, 1)
        return result
    }

    private class PageWordCollectorStripper : PDFTextStripper() {
        init {
            sortByPosition = true
        }

        private var visWidthPt: Float = 595.28f
        private var visHeightPt: Float = 841.89f
        val collectedWords = mutableListOf<TextWordBox>()

        fun resetForPage(pageIndex: Int) {
            collectedWords.clear()
        }

        override fun startPage(page: PDPage) {
            super.startPage(page)
            val box = page.cropBox ?: page.mediaBox
            val rot = ((page.rotation % 360) + 360) % 360
            val w = (box?.width ?: 595.28f).coerceAtLeast(1f)
            val h = (box?.height ?: 841.89f).coerceAtLeast(1f)
            if (rot == 90 || rot == 270) {
                visWidthPt = h
                visHeightPt = w
            } else {
                visWidthPt = w
                visHeightPt = h
            }
        }

        override fun writeString(text: String?, textPositions: MutableList<TextPosition>?) {
            if (!textPositions.isNullOrEmpty()) {
                val wordChars = StringBuilder()
                var minX = Float.MAX_VALUE
                var minY = Float.MAX_VALUE
                var maxX = -Float.MAX_VALUE
                var maxY = -Float.MAX_VALUE

                fun flushWord() {
                    if (wordChars.isNotEmpty()) {
                        val healed = LigatureHealer.heal(wordChars.toString()).trim()
                        if (healed.isNotEmpty() && maxX >= minX && maxY >= minY) {
                            collectedWords += TextWordBox(
                                text = healed,
                                rect = NormRect(
                                    left = (minX / visWidthPt).coerceIn(0f, 1f),
                                    top = (minY / visHeightPt).coerceIn(0f, 1f),
                                    right = (maxX / visWidthPt).coerceIn(0f, 1f),
                                    bottom = (maxY / visHeightPt).coerceIn(0f, 1f)
                                ).normalized()
                            )
                        }
                    }
                    wordChars.clear()
                    minX = Float.MAX_VALUE
                    minY = Float.MAX_VALUE
                    maxX = -Float.MAX_VALUE
                    maxY = -Float.MAX_VALUE
                }

                for (pos in textPositions) {
                    val ch = pos.unicode ?: ""
                    if (ch.isEmpty()) continue
                    if (ch.all { it.isWhitespace() || it == '\u00A0' }) {
                        flushWord()
                        continue
                    }
                    val x0 = pos.xDirAdj
                    val w = pos.widthDirAdj.coerceAtLeast(0.5f)
                    val h = pos.heightDir.coerceAtLeast(4f)
                    val yBase = pos.yDirAdj
                    val y0 = yBase - h * 0.95f
                    val y1 = yBase + h * 0.22f
                    if (x0 < minX) minX = x0
                    if (y0 < minY) minY = y0
                    if (x0 + w > maxX) maxX = x0 + w
                    if (y1 > maxY) maxY = y1
                    wordChars.append(ch)
                }
                flushWord()
            }
            super.writeString(text, textPositions)
        }
    }
}
