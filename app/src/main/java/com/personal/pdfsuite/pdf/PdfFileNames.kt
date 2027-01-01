package com.personal.pdfsuite.pdf

import java.util.Locale

object PdfFileNames {
    private val ILLEGAL_CHARS = Regex("""[\\/:*?"<>|\u0000-\u001F\u007F]""")
    private val MULTI_UNDERSCORE = Regex("""_+""")

    fun sanitize(raw: String, fallback: String = "document.pdf"): String {
        val cleaned = raw
            .trim { it.isWhitespace() || it == '.' }
            .replace("..", "_")
            .replace(ILLEGAL_CHARS, "_")
            .replace(MULTI_UNDERSCORE, "_")
            .trim { it.isWhitespace() || it == '.' }
        return if (cleaned.isEmpty()) fallback else cleaned
    }

    fun stripPdfExtension(raw: String, fallback: String = "document"): String {
        val base = raw.trim().replace(Regex("""\.pdf$""", RegexOption.IGNORE_CASE), "")
        return sanitize(base, fallback)
    }

    fun withSuffix(baseName: String, suffix: String, extension: String = "pdf"): String {
        val stem = stripPdfExtension(baseName)
        val cleanSuffix = sanitize(suffix, fallback = "").trim('_')
        val cleanExt = extension.trim().trimStart('.').ifEmpty { "pdf" }
        val combined = if (cleanSuffix.isEmpty()) stem else "${stem}_$cleanSuffix"
        return "$combined.$cleanExt"
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        if (bytes < 1024L) return "<1 KB"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return "${kb.toInt()} KB"
        val mb = kb / 1024.0
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
        return String.format(Locale.US, "%.2f GB", mb / 1024.0)
    }
}
