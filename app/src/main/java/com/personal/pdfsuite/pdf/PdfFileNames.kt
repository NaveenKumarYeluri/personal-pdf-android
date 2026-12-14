package com.personal.pdfsuite.pdf

object PdfFileNames {
    private val ILLEGAL_CHARS = Regex("""[\\/:*?"<>|\u0000-\u001F]""")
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
        val base = raw.replace(Regex("""\.pdf$""", RegexOption.IGNORE_CASE), "")
        return sanitize(base, fallback)
    }
}
