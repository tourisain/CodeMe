package com.tourisain.codeme.editor

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.tourisain.codeme.ui.Palette

/**
 * A fast, allocation-conscious lexer. It colours code without changing a single
 * character, so cursor offsets and the text field remain in sync.
 *
 * The generic scanner is driven by the metadata in [CodeLanguage]; markup, JSON,
 * CSS and Markdown keep their specialised scanners.
 */
class CodeHighlighter(private val language: CodeLanguage) : VisualTransformation {

    private var cachedInput: String? = null
    private var cachedOutput: AnnotatedString? = null

    fun highlight(text: String): AnnotatedString {
        if (text == cachedInput) return cachedOutput ?: AnnotatedString(text)
        cachedInput = text
        cachedOutput = try {
            if (text.length > 200_000 || language == CodeLanguage.PLAIN) {
                AnnotatedString(text)
            } else when (language.family) {
                CodeLanguage.Family.GENERIC -> highlightGeneric(text)
                CodeLanguage.Family.JSON -> highlightJson(text)
                CodeLanguage.Family.MARKUP -> highlightMarkup(text)
                CodeLanguage.Family.CSS -> highlightCss(text)
                CodeLanguage.Family.MARKDOWN -> highlightMarkdown(text)
            }
        } catch (_: Exception) {
            AnnotatedString(text)
        }
        return cachedOutput ?: AnnotatedString(text)
    }

    override fun filter(text: AnnotatedString): TransformedText {
        return TransformedText(highlight(text.text), OffsetMapping.Identity)
    }

    private fun highlightGeneric(text: String): AnnotatedString {
        val out = AnnotatedString.Builder(text)
        val length = text.length
        var i = 0
        var lineStart = 0
        val blockStart = language.blockCommentStart
        val blockEnd = language.blockCommentEnd

        while (i < length) {
            val c = text[i]

            if (blockStart != null && blockEnd != null && text.startsWith(blockStart, i)) {
                val end = text.indexOf(blockEnd, i + blockStart.length)
                    .let { if (it < 0) length else it + blockEnd.length }
                out.tint(i, end, Palette.Comment, italic = true)
                i = end
                continue
            }

            var comment: String? = null
            for (token in language.lineComments) {
                if (!text.startsWith(token, i)) continue
                if (language.lineCommentAtLineStart &&
                    text.substring(lineStart, i).isNotBlank()
                ) continue
                if (token.length > 1 && token.all { it.isLetter() } &&
                    i + token.length < length && text[i + token.length].isLetterOrDigit()
                ) continue
                if (token == "REM" || token == "rem") {
                    val after = i + 3
                    if (after < length && !text[after].isWhitespace()) continue
                }
                comment = token
                break
            }
            if (comment != null) {
                var end = text.indexOf('\n', i)
                if (end < 0) end = length
                out.tint(i, end, Palette.Comment, italic = true)
                i = end
                continue
            }

            when {
                c == '"' || c == '\'' || c == '`' -> {
                    val end = scanString(text, i, c)
                    out.tint(i, end, Palette.String)
                    i = end
                    continue
                }
                c == '@' && i + 1 < length && (text[i + 1].isLetter() || text[i + 1] == '_') -> {
                    var end = i + 2
                    while (end < length && isIdentifierPart(text[end])) end++
                    out.tint(i, end, Palette.Function, weight = FontWeight.Medium)
                    i = end
                    continue
                }
                c == '\\' && i + 1 < length && text[i + 1].isLetter() -> {
                    var end = i + 2
                    while (end < length && (text[end].isLetter() || text[end] == '@')) end++
                    out.tint(i, end, Palette.Function)
                    i = end
                    continue
                }
                c == '$' && i + 1 < length && isIdentifierStart(text[i + 1]) -> {
                    var end = i + 2
                    while (end < length && isIdentifierPart(text[end])) end++
                    out.tint(i, end, Palette.Number)
                    i = end
                    continue
                }
                c.isDigit() || (c == '-' && i + 1 < length && text[i + 1].isDigit()) ||
                    (c == '.' && i + 1 < length && text[i + 1].isDigit()) -> {
                    val end = scanNumber(text, i)
                    out.tint(i, end, Palette.Number)
                    i = end
                    continue
                }
                isIdentifierStart(c) -> {
                    var end = i + 1
                    while (end < length && isIdentifierPart(text[end])) end++
                    val word = text.substring(i, end)
                    when {
                        language.isKeyword(word) ->
                            out.tint(i, end, Palette.Keyword, weight = FontWeight.Medium)
                        word in constants || word.lowercase() in constants ->
                            out.tint(i, end, Palette.Number)
                        !language.caseInsensitive && word.firstOrNull()?.isUpperCase() == true ->
                            out.tint(i, end, Palette.Type)
                        isCall(text, end) ->
                            out.tint(i, end, Palette.Function)
                    }
                    i = end
                    continue
                }
                c == '{' || c == '}' || c == '(' || c == ')' || c == '[' || c == ']' ||
                    c == ':' || c == ';' || c == ',' -> {
                    out.tint(i, i + 1, Palette.Punctuation)
                }
            }

            if (c == '\n') lineStart = i + 1
            i++
        }
        return out.toAnnotatedString()
    }

    private fun highlightJson(text: String): AnnotatedString {
        val out = AnnotatedString.Builder(text)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '"' -> {
                    val end = scanString(text, i, '"')
                    var lookahead = end
                    while (lookahead < text.length && text[lookahead].isWhitespace()) lookahead++
                    val isKey = lookahead < text.length && text[lookahead] == ':'
                    if (isKey) {
                        out.tint(i, end, Palette.InkSoft, weight = FontWeight.Medium)
                    } else {
                        out.tint(i, end, Palette.String)
                    }
                    i = end
                }
                c.isDigit() || (c == '-' && i + 1 < text.length && text[i + 1].isDigit()) -> {
                    val end = scanNumber(text, i)
                    out.tint(i, end, Palette.Number)
                    i = end
                }
                c == 't' || c == 'f' || c == 'n' -> {
                    val literal = when {
                        text.startsWith("true", i) -> "true"
                        text.startsWith("false", i) -> "false"
                        text.startsWith("null", i) -> "null"
                        else -> null
                    }
                    if (literal != null) {
                        out.tint(i, i + literal.length, Palette.Number)
                        i += literal.length
                    } else {
                        i++
                    }
                }
                c == '{' || c == '}' || c == '[' || c == ']' || c == ':' || c == ',' -> {
                    out.tint(i, i + 1, Palette.Punctuation)
                    i++
                }
                else -> i++
            }
        }
        return out.toAnnotatedString()
    }

    private fun highlightMarkup(text: String): AnnotatedString {
        val out = AnnotatedString.Builder(text)
        var i = 0
        while (i < text.length) {
            if (text.startsWith("<!--", i)) {
                val end = text.indexOf("-->", i + 4).let { if (it < 0) text.length else it + 3 }
                out.tint(i, end, Palette.Comment, italic = true)
                i = end
                continue
            }
            if (text[i] == '<') {
                val end = findTagEnd(text, i)
                out.tint(i, end, Palette.Punctuation)
                styleTag(text, out, i, end)
                i = end
                continue
            }
            if (text[i] == '&') {
                val end = text.indexOf(';', i + 1)
                if (end in (i + 1)..(i + 12)) {
                    out.tint(i, end + 1, Palette.Number)
                    i = end + 1
                    continue
                }
            }
            i++
        }
        return out.toAnnotatedString()
    }

    private fun styleTag(
        text: String,
        out: AnnotatedString.Builder,
        start: Int,
        end: Int
    ) {
        var i = start + 1
        if (i >= end) return
        if (text[i] == '/' || text[i] == '!' || text[i] == '?') i++
        while (i < end && text[i].isWhitespace()) i++
        val nameStart = i
        while (i < end && (text[i].isLetterOrDigit() || text[i] == ':' || text[i] == '-' || text[i] == '_')) i++
        if (i > nameStart) {
            out.tint(nameStart, i, Palette.Tag, weight = FontWeight.Medium)
        }
        while (i < end - 1) {
            val c = text[i]
            when {
                c == '"' || c == '\'' -> {
                    val stringEnd = scanString(text, i, c).coerceAtMost(end)
                    out.tint(i, stringEnd, Palette.String)
                    i = stringEnd
                }
                isIdentifierStart(c) -> {
                    val attrStart = i
                    i++
                    while (i < end && (text[i].isLetterOrDigit() || text[i] == '-' || text[i] == '_' || text[i] == ':')) i++
                    out.tint(attrStart, i, Palette.Attribute)
                }
                else -> i++
            }
        }
    }

    private fun highlightCss(text: String): AnnotatedString {
        val out = AnnotatedString.Builder(text)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '/' && i + 1 < text.length && text[i + 1] == '*' -> {
                    val end = text.indexOf("*/", i + 2).let { if (it < 0) text.length else it + 2 }
                    out.tint(i, end, Palette.Comment, italic = true)
                    i = end
                }
                c == '"' || c == '\'' -> {
                    val end = scanString(text, i, c)
                    out.tint(i, end, Palette.String)
                    i = end
                }
                c == '#' && i + 1 < text.length && isHex(text[i + 1]) -> {
                    var end = i + 1
                    while (end < text.length && isHex(text[end])) end++
                    out.tint(i, end, Palette.Number)
                    i = end
                }
                c.isDigit() || (c == '.' && i + 1 < text.length && text[i + 1].isDigit()) -> {
                    val end = scanNumber(text, i)
                    out.tint(i, end, Palette.Number)
                    i = end
                }
                isIdentifierStart(c) || c == '-' -> {
                    var end = i + 1
                    while (end < text.length && (isIdentifierPart(text[end]) || text[end] == '-')) end++
                    var lookahead = end
                    while (lookahead < text.length && text[lookahead].isWhitespace()) lookahead++
                    if (lookahead < text.length && text[lookahead] == ':') {
                        out.tint(i, end, Palette.Attribute)
                    }
                    i = end
                }
                c == '{' || c == '}' || c == ':' || c == ';' || c == ',' -> {
                    out.tint(i, i + 1, Palette.Punctuation)
                    i++
                }
                else -> i++
            }
        }
        return out.toAnnotatedString()
    }

    private fun highlightMarkdown(text: String): AnnotatedString {
        val out = AnnotatedString.Builder(text)
        var offset = 0
        var inFence = false
        for (line in text.split('\n')) {
            val lineEnd = offset + line.length
            val trimmed = line.trimStart()
            when {
                trimmed.startsWith("```") -> {
                    out.tint(offset, lineEnd, Palette.Comment, italic = true)
                    inFence = !inFence
                }
                inFence -> out.tint(offset, lineEnd, Palette.Comment, italic = true)
                trimmed.startsWith("#") ->
                    out.tint(offset + (line.length - trimmed.length), lineEnd, Palette.InkSoft, weight = FontWeight.Bold)
                else -> {
                    var i = offset
                    while (i < lineEnd) {
                        if (text[i] == '`') {
                            val close = text.indexOf('`', i + 1)
                            if (close in (i + 1) until lineEnd) {
                                out.tint(i, close + 1, Palette.String)
                                i = close + 1
                                continue
                            }
                        }
                        i++
                    }
                }
            }
            offset = lineEnd + 1
        }
        return out.toAnnotatedString()
    }

    private fun scanString(text: String, start: Int, quote: Char): Int {
        val triple = (quote == '"' || quote == '\'') &&
            start + 2 < text.length &&
            text[start + 1] == quote &&
            text[start + 2] == quote
        if (triple) {
            val token = "$quote$quote$quote"
            val end = text.indexOf(token, start + 3)
            return if (end < 0) text.length else end + 3
        }
        var i = start + 1
        while (i < text.length) {
            val c = text[i]
            when {
                c == '\\' -> i += 2
                c == quote -> return i + 1
                c == '\n' && quote != '`' -> return i
                else -> i++
            }
        }
        return text.length
    }

    private fun scanNumber(text: String, start: Int): Int {
        var i = start
        if (i < text.length && (text[i] == '-' || text[i] == '+')) i++
        if (i + 1 < text.length && text[i] == '0' && (text[i + 1] == 'x' || text[i + 1] == 'X')) {
            i += 2
            while (i < text.length && isHex(text[i])) i++
            return i
        }
        if (i + 1 < text.length && text[i] == '0' && (text[i + 1] == 'b' || text[i + 1] == 'B')) {
            i += 2
            while (i < text.length && (text[i] == '0' || text[i] == '1' || text[i] == '_')) i++
            return i
        }
        while (i < text.length && (text[i].isDigit() || text[i] == '_')) i++
        if (i < text.length && text[i] == '.') {
            i++
            while (i < text.length && (text[i].isDigit() || text[i] == '_')) i++
        }
        if (i < text.length && (text[i] == 'e' || text[i] == 'E')) {
            i++
            if (i < text.length && (text[i] == '+' || text[i] == '-')) i++
            while (i < text.length && text[i].isDigit()) i++
        }
        while (i < text.length && text[i] in "fFdDlLuU") i++
        return i
    }

    private fun findTagEnd(text: String, start: Int): Int {
        var i = start + 1
        var quote: Char? = null
        while (i < text.length) {
            val c = text[i]
            when {
                quote != null && c == quote -> quote = null
                quote == null && (c == '"' || c == '\'') -> quote = c
                quote == null && c == '>' -> return i + 1
                else -> Unit
            }
            i++
        }
        return text.length
    }

    private fun isCall(text: String, afterWord: Int): Boolean {
        var i = afterWord
        while (i < text.length && text[i].isWhitespace() && text[i] != '\n') i++
        return i < text.length && text[i] == '('
    }

    private fun isIdentifierStart(c: Char): Boolean = c == '_' || c.isLetter()

    private fun isIdentifierPart(c: Char): Boolean = c == '_' || c.isLetterOrDigit()

    private fun isHex(c: Char): Boolean = c.isDigit() || c in 'a'..'f' || c in 'A'..'F'

    private fun AnnotatedString.Builder.tint(
        start: Int,
        end: Int,
        color: Color,
        weight: FontWeight? = null,
        italic: Boolean = false
    ) {
        if (start < 0 || end <= start || start >= length) return
        addStyle(
            SpanStyle(
                color = color,
                fontWeight = weight,
                fontStyle = if (italic) FontStyle.Italic else null
            ),
            start,
            end.coerceAtMost(length)
        )
    }

    private companion object {
        val constants = setOf(
            "true", "false", "null", "nil", "None", "undefined", "NaN", "Inf",
            "TRUE", "FALSE", "NULL"
        )
    }
}
