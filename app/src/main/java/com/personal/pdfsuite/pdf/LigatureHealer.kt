package com.personal.pdfsuite.pdf

import java.text.Normalizer

/**
 * Repairs common PDF typography ligatures and damaged ToUnicode CMap replacement glyphs.
 */
object LigatureHealer {
    private const val BAD_CHARS = """[\ufffd\u0000\u001f\u007f\?]"""

    private val directLigatures = listOf(
        "\uFB00" to "ff",
        "\uFB01" to "fi",
        "\uFB02" to "fl",
        "\uFB03" to "ffi",
        "\uFB04" to "ffl",
        "\uFB05" to "ft",
        "\uFB06" to "st",
        "\u019f" to "ti",
        "\u014c" to "ft",
        "\u014d" to "ft",
        "\u01ab" to "tti"
    )

    private val replacements: List<Pair<Regex, String>> = listOf(
        Regex("""\bImplementa\s*${BAD_CHARS}{1,2}on\b""") to "Implementation",
        Regex("""\bimplemen\s*ta\s*${BAD_CHARS}{1,2}on\b""") to "implementation",
        Regex("""\bPar${BAD_CHARS}{1,2}on\b""") to "Partition",
        Regex("""\bpar${BAD_CHARS}{1,2}on\b""") to "partition",
        Regex("""\bPar${BAD_CHARS}{1,2}ons\b""") to "Partitions",
        Regex("""\bpar${BAD_CHARS}{1,2}ons\b""") to "partitions",
        Regex("""\bpar${BAD_CHARS}{1,2}oned\b""", RegexOption.IGNORE_CASE) to "partitioned",
        Regex("""\bpar${BAD_CHARS}{1,2}oning\b""", RegexOption.IGNORE_CASE) to "partitioning",
        Regex("""\bmul${BAD_CHARS}{1,2}ple\b""", RegexOption.IGNORE_CASE) to "multiple",
        Regex("""\bmul${BAD_CHARS}{1,2}ply\b""", RegexOption.IGNORE_CASE) to "multiply",
        Regex("""\bmul${BAD_CHARS}{1,2}(?=[a-zA-Z])""", RegexOption.IGNORE_CASE) to "multi",
        Regex("""\bspe${BAD_CHARS}{1,2}c\b""", RegexOption.IGNORE_CASE) to "specific",
        Regex("""\bspe${BAD_CHARS}{1,2}cs\b""", RegexOption.IGNORE_CASE) to "specifics",
        Regex("""\bspe${BAD_CHARS}{1,2}cally\b""", RegexOption.IGNORE_CASE) to "specifically",
        Regex("""\bsuf${BAD_CHARS}{1,2}cent\b""", RegexOption.IGNORE_CASE) to "sufficient",
        Regex("""\bef${BAD_CHARS}{1,2}cent\b""", RegexOption.IGNORE_CASE) to "efficient",
        Regex("""\bdif${BAD_CHARS}{1,2}erent\b""", RegexOption.IGNORE_CASE) to "different",
        Regex("""\bdif${BAD_CHARS}{1,2}cult\b""", RegexOption.IGNORE_CASE) to "difficult",
        Regex("""\bdif${BAD_CHARS}{1,2}culty\b""", RegexOption.IGNORE_CASE) to "difficulty",
        Regex("""\bdif${BAD_CHARS}{1,2}culties\b""", RegexOption.IGNORE_CASE) to "difficulties",
        Regex("""\bpar${BAD_CHARS}{1,2}cular\b""", RegexOption.IGNORE_CASE) to "particular",
        Regex("""\biden${BAD_CHARS}{1,2}fied\b""", RegexOption.IGNORE_CASE) to "identified",
        Regex("""\biden${BAD_CHARS}{1,2}fier\b""", RegexOption.IGNORE_CASE) to "identifier",
        Regex("""\biden${BAD_CHARS}{1,2}fiers\b""", RegexOption.IGNORE_CASE) to "identifiers",
        Regex("""\biden${BAD_CHARS}{1,2}fy\b""", RegexOption.IGNORE_CASE) to "identify",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}(fi|fl)""") to "$1ti$2",
        Regex("""\bAlloca${BAD_CHARS}{1,2}on\b""") to "Allocation",
        Regex("""\balloca${BAD_CHARS}{1,2}on\b""") to "allocation",
        Regex("""([a-zA-Z]*a)${BAD_CHARS}{1,2}(er(?:ward|wards)?\b)""", RegexOption.IGNORE_CASE) to "$1ft$2",
        Regex("""([a-zA-Z]*o)${BAD_CHARS}{1,2}(en\b)""", RegexOption.IGNORE_CASE) to "$1ft$2",
        Regex("""\bso${BAD_CHARS}{1,2}er\b""", RegexOption.IGNORE_CASE) to "softer",
        Regex("""\bfa${BAD_CHARS}{1,2}er\b""", RegexOption.IGNORE_CASE) to "faster",
        Regex("""\ble${BAD_CHARS}{1,2}\b""", RegexOption.IGNORE_CASE) to "left",
        Regex("""\bso${BAD_CHARS}{1,2}\b""", RegexOption.IGNORE_CASE) to "soft",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}on\b""") to "$1tion",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}ons\b""") to "$1tions",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}onal\b""") to "$1tional",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}oned\b""") to "$1tioned",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}oning\b""") to "$1tioning",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}ve\b""") to "$1tive",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}ves\b""") to "$1tives",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}vely\b""") to "$1tively",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}vity\b""") to "$1tivity",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}ng\b""") to "$1ting",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}al\b""") to "$1tial",
        Regex("""([a-zA-Z])${BAD_CHARS}{1,2}ally\b""") to "$1tially",
        Regex("""([a-zA-Z])\s*${BAD_CHARS}{1,2}([aeiou])""") to "$1ti$2",
        Regex("""([a-zA-Z])[\ufffd\u0000\u001f\u007f]([a-zA-Z])""") to "$1t$2"
    )

    private val spacedTiOnRegex = Regex("""\b([A-Za-z]+[ae])\s+\u019f{1,2}on\b""")
    private val puaStripRegex = Regex("""[\ufffd\u0000\u001f\u007f\uE000-\uF8FF]""")
    private val triggerRegex = Regex("""[\ufffd\u0000\u001f\u007f\?\u00a0\u014c\u014d\u019f\u01ab\uFB00-\uFB06\uE000-\uF8FF]""")
    private val nonQuestionBadRegex = Regex("""[\ufffd\u0000\u001f\u007f]""")
    private val anyBadRegex = Regex("""[\ufffd\u0000\u001f\u007f\?]""")

    fun heal(text: String, repairQuestionMarks: Boolean = true): String {
        if (text.isEmpty() || !triggerRegex.containsMatchIn(text)) {
            return text
        }
        var cleaned = spacedTiOnRegex.replace(text, "$1tion")
        for ((bad, repl) in directLigatures) {
            if (cleaned.contains(bad)) {
                cleaned = cleaned.replace(bad, repl)
            }
        }
        val shouldRunHeuristics = if (repairQuestionMarks) {
            anyBadRegex.containsMatchIn(cleaned)
        } else {
            nonQuestionBadRegex.containsMatchIn(cleaned)
        }
        if (shouldRunHeuristics) {
            val rules = if (repairQuestionMarks) replacements else replacementsNoQuestion
            for ((regex, repl) in rules) {
                cleaned = regex.replace(cleaned, repl)
            }
        }
        cleaned = cleaned.replace('\u00a0', ' ')
        cleaned = puaStripRegex.replace(cleaned, "")
        return Normalizer.normalize(cleaned, Normalizer.Form.NFC)
    }

    private val replacementsNoQuestion: List<Pair<Regex, String>> by lazy {
        replacements.map { (regex, repl) ->
            Regex(regex.pattern.replace(BAD_CHARS, """[\ufffd\u0000\u001f\u007f]"""), regex.options) to repl
        }
    }

    /**
     * Sanitize text for PDFBox standard Type 1 fonts (WinAnsiEncoding) to avoid encoding exceptions.
     */
    fun toWinAnsiSafe(text: String): String {
        val healed = heal(text, repairQuestionMarks = false)
        val sb = StringBuilder(healed.length)
        for (ch in healed) {
            when (ch) {
                '\u2018', '\u2019' -> sb.append('\'')
                '\u201C', '\u201D' -> sb.append('"')
                '\u2010', '\u2011', '\u2012', '\u2013', '\u2014', '\u2212' -> sb.append('-')
                '\u2026' -> sb.append("...")
                '\u2022' -> sb.append('*')
                '\u00A0' -> sb.append(' ')
                in '\u0020'..'\u007E' -> sb.append(ch)
                '\u00AD' -> Unit // drop soft hyphen
                in '\u00A1'..'\u00FF' -> sb.append(ch)
                '\n', '\r', '\t' -> sb.append(ch)
                else -> sb.append(' ')
            }
        }
        return sb.toString()
    }

    /**
     * Single-line WinAnsi-safe sanitizer for PDFBox showText() / getStringWidth() labels.
     */
    fun toWinAnsiSingleLine(text: String): String =
        toWinAnsiSafe(text)
            .replace(Regex("""[\r\n\t]+"""), " ")
            .replace(Regex(""" {2,}"""), " ")
            .trim()
}
