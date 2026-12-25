package com.tourisain.codeme.editor

import kotlin.math.max

sealed interface FormatResult {
    data class Formatted(val code: String) : FormatResult
    data object Invalid : FormatResult
}

object CodeFormatter {

    fun format(source: String, language: CodeLanguage): FormatResult {
        return when (language) {
            CodeLanguage.JSON -> formatJson(source)
            CodeLanguage.HTML, CodeLanguage.XML -> formatMarkup(source)
            CodeLanguage.CSS, CodeLanguage.SCSS, CodeLanguage.LESS -> formatCss(source)
            CodeLanguage.KOTLIN, CodeLanguage.JAVA, CodeLanguage.JAVASCRIPT,
            CodeLanguage.TYPESCRIPT, CodeLanguage.C, CodeLanguage.CPP, CodeLanguage.CSHARP,
            CodeLanguage.GO, CodeLanguage.RUST, CodeLanguage.SWIFT, CodeLanguage.PHP,
            CodeLanguage.OBJC, CodeLanguage.SCALA, CodeLanguage.GROOVY, CodeLanguage.DART,
            CodeLanguage.APEX, CodeLanguage.SOLIDITY, CodeLanguage.VERILOG,
            CodeLanguage.ZIG, CodeLanguage.NIM, CodeLanguage.CRYSTAL,
            CodeLanguage.TERRAFORM, CodeLanguage.GRADLE ->
                FormatResult.Formatted(reindentBraces(source))
            else -> FormatResult.Formatted(tidy(source, language))
        }
    }

    fun tidy(source: String, language: CodeLanguage): String {
        if (source.isEmpty()) return source
        val cleaned = if (language == CodeLanguage.MARKDOWN) {
            source.trimEnd('\n') + "\n"
        } else {
            source.split('\n').joinToString("\n") { it.trimEnd() }.trimEnd('\n') + "\n"
        }
        return cleaned
    }

    private fun formatJson(source: String): FormatResult {
        if (source.isBlank()) return FormatResult.Invalid
        val node = try {
            JsonParser(source).parse()
        } catch (_: Exception) {
            return FormatResult.Invalid
        }
        return FormatResult.Formatted(renderJson(node, 0) + "\n")
    }

    private fun renderJson(node: JsonNode, depth: Int): String {
        val indent = "  ".repeat(depth)
        val childIndent = "  ".repeat(depth + 1)
        return when (node) {
            JsonNull -> "null"
            is JsonBool -> node.value.toString()
            is JsonNumber -> node.raw
            is JsonString -> quoteJson(node.value)
            is JsonArray -> {
                if (node.items.isEmpty()) return "[]"
                node.items.joinToString(
                    separator = ",\n",
                    prefix = "[\n",
                    postfix = "\n$indent]"
                ) { childIndent + renderJson(it, depth + 1) }
            }
            is JsonObject -> {
                if (node.entries.isEmpty()) return "{}"
                node.entries.joinToString(
                    separator = ",\n",
                    prefix = "{\n",
                    postfix = "\n$indent}"
                ) { (key, value) ->
                    childIndent + quoteJson(key) + ": " + renderJson(value, depth + 1)
                }
            }
        }
    }

    private fun quoteJson(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (c in value) {
            when (c) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> {
                    if (c < ' ') {
                        sb.append("\\u").append(c.code.toString(16).padStart(4, '0'))
                    } else {
                        sb.append(c)
                    }
                }
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private fun formatMarkup(source: String): FormatResult {
        if (source.isBlank()) return FormatResult.Formatted(source)
        val root = MarkupParser(source).parse()
        val out = StringBuilder()
        root.children.forEach { renderMarkupBlock(it, 0, out) }
        if (out.isEmpty()) return FormatResult.Formatted(source)
        return FormatResult.Formatted(out.toString().trimEnd() + "\n")
    }

    private fun renderMarkupBlock(node: MarkupNode, depth: Int, out: StringBuilder) {
        val indent = "  ".repeat(depth)
        when (node) {
            is MarkupText -> {
                val trimmed = node.raw.trim()
                if (trimmed.isNotEmpty()) {
                    trimmed.split('\n').forEach { line ->
                        if (line.isNotBlank()) out.append(indent).append(line.trim()).append('\n')
                    }
                }
            }
            is MarkupLeaf -> {
                val raw = node.raw.trim()
                if (raw.isNotEmpty()) out.append(indent).append(raw).append('\n')
            }
            is MarkupElement -> {
                val lower = node.name.lowercase()
                if (node.selfClosing || lower in voidTags) {
                    out.append(indent).append(node.rawOpen.trim()).append('\n')
                    return
                }
                val rawContent = node.rawContent
                if (rawContent != null) {
                    out.append(indent).append(node.rawOpen.trim()).append('\n')
                    val raw = rawContent.trim('\n', '\r')
                    if (raw.isNotBlank()) {
                        if (lower == "pre" || lower == "textarea") {
                            out.append(raw).append('\n')
                        } else {
                            raw.split('\n').forEach { line ->
                                out.append("  ".repeat(depth + 1)).append(line.trimEnd()).append('\n')
                            }
                        }
                    }
                    out.append(indent).append("</").append(node.name).append(">\n")
                    return
                }
                val inline = renderMarkupInline(node)
                if (inline != null) {
                    out.append(indent).append(inline).append('\n')
                    return
                }
                out.append(indent).append(node.rawOpen.trim()).append('\n')
                node.children.forEach { renderMarkupBlock(it, depth + 1, out) }
                out.append(indent).append("</").append(node.name).append(">\n")
            }
        }
    }

    private fun renderMarkupInline(element: MarkupElement): String? {
        if (element.selfClosing || element.name.lowercase() in voidTags) {
            return element.rawOpen.trim()
        }
        if (element.rawContent != null) return null
        if (!canInline(element)) return null
        val sb = StringBuilder()
        sb.append(element.rawOpen.trim())
        for (child in element.children) {
            when (child) {
                is MarkupText -> sb.append(child.raw.replace(Regex("\\s+"), " "))
                is MarkupElement -> {
                    val nested = renderMarkupInline(child) ?: return null
                    sb.append(nested)
                }
                is MarkupLeaf -> return null
            }
        }
        sb.append("</").append(element.name).append(">")
        return sb.toString()
    }

    private fun canInline(element: MarkupElement): Boolean {
        if (inlineLength(element) > 140) return false
        val onlyText = element.children.all { it is MarkupText }
        if (onlyText) return true
        val lower = element.name.lowercase()
        if (lower !in inlineTags) return false
        return element.children.all { child ->
            when (child) {
                is MarkupText -> true
                is MarkupElement -> child.selfClosing || child.name.lowercase() in voidTags || canInline(child)
                is MarkupLeaf -> false
            }
        }
    }

    private fun inlineLength(element: MarkupElement): Int {
        var length = element.rawOpen.length + element.name.length + 3
        for (child in element.children) {
            length += when (child) {
                is MarkupText -> child.raw.length
                is MarkupElement -> inlineLength(child)
                is MarkupLeaf -> 1000
            }
            if (length > 140) return length
        }
        return length
    }

    private fun tagName(tag: String): String {
        var i = 1
        if (i < tag.length && (tag[i] == '/' || tag[i] == '!' || tag[i] == '?')) i++
        while (i < tag.length && tag[i].isWhitespace()) i++
        val start = i
        while (i < tag.length && (tag[i].isLetterOrDigit() || tag[i] == ':' || tag[i] == '-' || tag[i] == '_')) i++
        return tag.substring(start, i)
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

    private fun findClosingTag(text: String, name: String, from: Int): Int {
        var index = text.indexOf("</", from)
        while (index >= 0) {
            val end = findTagEnd(text, index)
            if (tagName(text.substring(index, end)).equals(name, ignoreCase = true)) {
                return index
            }
            index = text.indexOf("</", end)
        }
        return -1
    }

    private fun formatCss(source: String): FormatResult {
        if (source.isBlank()) return FormatResult.Formatted(source)
        val sb = StringBuilder()
        var indent = 0
        var i = 0
        var atLineStart = true
        var pendingSpace = false

        fun indentText() {
            if (atLineStart) {
                sb.append("  ".repeat(indent))
                atLineStart = false
            }
        }

        fun space() {
            if (atLineStart) return
            if (pendingSpace && sb.isNotEmpty() && !sb.last().isWhitespace()) sb.append(' ')
            pendingSpace = false
        }

        fun write(token: String) {
            indentText()
            space()
            sb.append(token)
        }

        fun newline() {
            while (sb.isNotEmpty() && sb.last() == ' ') sb.setLength(sb.length - 1)
            if (sb.isNotEmpty() && sb.last() != '\n') sb.append('\n')
            atLineStart = true
            pendingSpace = false
        }

        while (i < source.length) {
            val c = source[i]
            when {
                c == '/' && i + 1 < source.length && source[i + 1] == '*' -> {
                    val end = source.indexOf("*/", i + 2).let { if (it < 0) source.length else it + 2 }
                    write(source.substring(i, end))
                    newline()
                    i = end
                }
                c == '"' || c == '\'' -> {
                    val end = cssStringEnd(source, i, c)
                    write(source.substring(i, end))
                    i = end
                }
                c.isWhitespace() -> {
                    pendingSpace = true
                    i++
                }
                c == '{' -> {
                    if (!atLineStart && sb.isNotEmpty() && !sb.last().isWhitespace()) sb.append(' ')
                    pendingSpace = false
                    write("{")
                    indent++
                    newline()
                    i++
                }
                c == '}' -> {
                    while (sb.isNotEmpty() && sb.last().isWhitespace()) sb.setLength(sb.length - 1)
                    if (sb.isNotEmpty() && sb.last() != ';' && sb.last() != '{' && sb.last() != '}') {
                        sb.append(';')
                    }
                    newline()
                    indent = (indent - 1).coerceAtLeast(0)
                    write("}")
                    newline()
                    i++
                }
                c == ';' -> {
                    write(";")
                    newline()
                    i++
                }
                c == ':' -> {
                    write(":")
                    if (indent > 0) pendingSpace = true
                    i++
                }
                c == ',' -> {
                    write(",")
                    pendingSpace = true
                    i++
                }
                else -> {
                    write(c.toString())
                    i++
                }
            }
        }

        while (sb.isNotEmpty() && sb.last().isWhitespace()) sb.setLength(sb.length - 1)
        return FormatResult.Formatted(sb.toString() + "\n")
    }

    private fun cssStringEnd(text: String, start: Int, quote: Char): Int {
        var i = start + 1
        while (i < text.length) {
            val c = text[i]
            when {
                c == '\\' -> i += 2
                c == quote -> return i + 1
                else -> i++
            }
        }
        return text.length
    }

    /**
     * Re-indents brace languages without reflowing code, so the meaning of every
     * line is preserved. Lines inside multi-line strings are left byte-for-byte.
     */
    private fun reindentBraces(source: String): String {
        if (source.isBlank()) return source
        val lines = source.split('\n')
        val output = StringBuilder()
        var level = 0
        var blockComment = false
        var multiline: String? = null
        var blankPending = false

        for (rawLine in lines) {
            if (multiline != null) {
                output.append(rawLine).append('\n')
                if (rawLine.contains(multiline)) multiline = null
                continue
            }

            val trimmed = rawLine.trim()
            if (trimmed.isEmpty()) {
                if (!blankPending) output.append('\n')
                blankPending = true
                continue
            }
            blankPending = false

            val leadingCloses = trimmed.takeWhile { it == '}' }.length
            val outputLevel = (level - leadingCloses).coerceAtLeast(0)
            output.append("    ".repeat(outputLevel)).append(trimmed).append('\n')

            var i = 0
            var opens = 0
            var closes = 0
            var quote: Char? = null
            while (i < rawLine.length) {
                val c = rawLine[i]
                if (quote != null) {
                    when {
                        c == '\\' -> i++
                        c == quote -> quote = null
                        else -> Unit
                    }
                    i++
                    continue
                }
                when {
                    blockComment -> {
                        val end = rawLine.indexOf("*/", i)
                        if (end < 0) {
                            i = rawLine.length
                        } else {
                            blockComment = false
                            i = end + 2
                        }
                    }
                    c == '/' && i + 1 < rawLine.length && rawLine[i + 1] == '/' -> i = rawLine.length
                    c == '/' && i + 1 < rawLine.length && rawLine[i + 1] == '*' -> {
                        blockComment = true
                        i += 2
                    }
                    c == '"' && i + 2 < rawLine.length && rawLine[i + 1] == '"' && rawLine[i + 2] == '"' -> {
                        val close = rawLine.indexOf("\"\"\"", i + 3)
                        if (close < 0) {
                            multiline = "\"\"\""
                            i = rawLine.length
                        } else {
                            i = close + 3
                        }
                    }
                    c == '`' && i + 2 < rawLine.length && rawLine[i + 1] == '`' && rawLine[i + 2] == '`' -> {
                        val close = rawLine.indexOf("```", i + 3)
                        if (close < 0) {
                            multiline = "```"
                            i = rawLine.length
                        } else {
                            i = close + 3
                        }
                    }
                    c == '"' || c == '\'' || c == '`' -> {
                        quote = c
                        i++
                    }
                    c == '{' -> {
                        opens++
                        i++
                    }
                    c == '}' -> {
                        closes++
                        i++
                    }
                    else -> i++
                }
            }
            level = (level + opens - closes).coerceAtLeast(0)
        }

        return output.toString().trimEnd('\n') + "\n"
    }

    private val inlineTags = setOf(
        "h1", "h2", "h3", "h4", "h5", "h6", "p", "li", "dt", "dd", "td", "th",
        "a", "span", "b", "i", "em", "strong", "code", "small", "sup", "sub", "u",
        "s", "label", "button", "caption", "figcaption", "title", "option", "summary"
    )

    private val voidTags = setOf(
        "area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta",
        "param", "source", "track", "wbr"
    )

    private val rawTags = setOf("script", "style", "pre", "textarea")

private sealed interface JsonNode
private data object JsonNull : JsonNode
private data class JsonBool(val value: Boolean) : JsonNode
private data class JsonNumber(val raw: String) : JsonNode
private data class JsonString(val value: String) : JsonNode
private data class JsonArray(val items: List<JsonNode>) : JsonNode
private data class JsonObject(val entries: List<Pair<String, JsonNode>>) : JsonNode

private class JsonParser(private val text: String) {
    private var index = 0

    fun parse(): JsonNode {
        skipWhitespace()
        val value = readValue()
        skipWhitespace()
        if (index != text.length) error("Unexpected trailing content")
        return value
    }

    private fun readValue(): JsonNode {
        skipWhitespace()
        if (index >= text.length) error("Unexpected end of input")
        return when (val c = text[index]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> JsonString(readString())
            't' -> {
                expect("true")
                JsonBool(true)
            }
            'f' -> {
                expect("false")
                JsonBool(false)
            }
            'n' -> {
                expect("null")
                JsonNull
            }
            '-', in '0'..'9' -> readNumber()
            else -> error("Unexpected character: $c")
        }
    }

    private fun readObject(): JsonObject {
        index++
        skipWhitespace()
        val entries = ArrayList<Pair<String, JsonNode>>()
        if (peek() == '}') {
            index++
            return JsonObject(entries)
        }
        while (true) {
            skipWhitespace()
            if (peek() != '"') error("Expected object key")
            val key = readString()
            skipWhitespace()
            if (peek() != ':') error("Expected ':'")
            index++
            entries += key to readValue()
            skipWhitespace()
            when (peek()) {
                ',' -> index++
                '}' -> {
                    index++
                    return JsonObject(entries)
                }
                else -> error("Expected ',' or '}'")
            }
        }
    }

    private fun readArray(): JsonArray {
        index++
        skipWhitespace()
        val items = ArrayList<JsonNode>()
        if (peek() == ']') {
            index++
            return JsonArray(items)
        }
        while (true) {
            items += readValue()
            skipWhitespace()
            when (peek()) {
                ',' -> index++
                ']' -> {
                    index++
                    return JsonArray(items)
                }
                else -> error("Expected ',' or ']'")
            }
        }
    }

    private fun readString(): String {
        if (peek() != '"') error("Expected string")
        index++
        val sb = StringBuilder()
        while (index < text.length) {
            when (val c = text[index++]) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (index >= text.length) error("Bad escape")
                    when (val escaped = text[index++]) {
                        '"' -> sb.append('"')
                        '\\' -> sb.append('\\')
                        '/' -> sb.append('/')
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (index + 4 > text.length) error("Bad unicode escape")
                            val code = text.substring(index, index + 4).toInt(16)
                            sb.append(code.toChar())
                            index += 4
                        }
                        else -> error("Bad escape: $escaped")
                    }
                }
                else -> {
                    if (c < ' ') error("Control character in string")
                    sb.append(c)
                }
            }
        }
        error("Unterminated string")
    }

    private fun readNumber(): JsonNumber {
        val start = index
        if (peek() == '-') index++
        if (index >= text.length) error("Bad number")
        if (text[index] == '0') {
            index++
            if (index < text.length && text[index].isDigit()) error("Leading zero")
        } else if (text[index] in '1'..'9') {
            while (index < text.length && text[index].isDigit()) index++
        } else {
            error("Bad number")
        }
        if (index < text.length && text[index] == '.') {
            index++
            if (index >= text.length || !text[index].isDigit()) error("Bad fraction")
            while (index < text.length && text[index].isDigit()) index++
        }
        if (index < text.length && (text[index] == 'e' || text[index] == 'E')) {
            index++
            if (index < text.length && (text[index] == '+' || text[index] == '-')) index++
            if (index >= text.length || !text[index].isDigit()) error("Bad exponent")
            while (index < text.length && text[index].isDigit()) index++
        }
        return JsonNumber(text.substring(start, index))
    }

    private fun expect(literal: String) {
        if (!text.startsWith(literal, index)) error("Expected $literal")
        index += literal.length
    }

    private fun peek(): Char {
        if (index >= text.length) error("Unexpected end of input")
        return text[index]
    }

    private fun skipWhitespace() {
        while (index < text.length && text[index].isWhitespace()) index++
    }
}

private sealed interface MarkupNode
private data class MarkupText(val raw: String) : MarkupNode
private data class MarkupLeaf(val raw: String) : MarkupNode
private data class MarkupElement(
    val name: String,
    val rawOpen: String,
    val children: MutableList<MarkupNode>,
    val selfClosing: Boolean,
    var rawContent: String? = null
) : MarkupNode

private class MarkupParser(private val text: String) {
    private val root = MarkupElement("", "", mutableListOf(), selfClosing = false)
    private val stack = ArrayDeque<MarkupElement>()

    init {
        stack.addLast(root)
    }

    fun parse(): MarkupElement {
        var i = 0
        while (i < text.length) {
            if (text[i] != '<') {
                var next = text.indexOf('<', i)
                if (next < 0) next = text.length
                current().children += MarkupText(text.substring(i, next))
                i = next
                continue
            }
            when {
                text.startsWith("<!--", i) -> {
                    val end = text.indexOf("-->", i + 4).let { if (it < 0) text.length else it + 3 }
                    current().children += MarkupLeaf(text.substring(i, end))
                    i = end
                }
                text.startsWith("<![CDATA[", i) -> {
                    val end = text.indexOf("]]>", i + 9).let { if (it < 0) text.length else it + 3 }
                    current().children += MarkupLeaf(text.substring(i, end))
                    i = end
                }
                text.startsWith("</", i) -> {
                    val end = findTagEnd(text, i)
                    val tag = text.substring(i, end)
                    val name = tagName(tag)
                    close(name)
                    i = end
                }
                text.startsWith("<!", i) || text.startsWith("<?", i) -> {
                    val end = findTagEnd(text, i)
                    current().children += MarkupLeaf(text.substring(i, end))
                    i = end
                }
                else -> {
                    val end = findTagEnd(text, i)
                    val tag = text.substring(i, end)
                    val name = tagName(tag)
                    if (name.isEmpty()) {
                        current().children += MarkupText(tag)
                        i = end
                        continue
                    }
                    val lower = name.lowercase()
                    val selfClosing = tag.trimEnd().endsWith("/>") || lower in voidTags
                    val element = MarkupElement(name, tag, mutableListOf(), selfClosing)
                    current().children += element
                    i = end
                    if (!selfClosing && lower in rawTags) {
                        val closeStart = findClosingTag(text, name, i)
                        if (closeStart >= 0) {
                            element.rawContent = text.substring(i, closeStart)
                            i = findTagEnd(text, closeStart)
                        } else {
                            element.rawContent = text.substring(i)
                            i = text.length
                        }
                    } else if (!selfClosing) {
                        stack.addLast(element)
                    }
                }
            }
        }
        return root
    }

    private fun close(name: String) {
        if (name.isEmpty()) return
        val index = stack.indexOfLast { it.name.equals(name, ignoreCase = true) }
        if (index <= 0) {
            current().children += MarkupText("</$name>")
            return
        }
        while (stack.size > index) stack.removeLast()
    }

    private fun current(): MarkupElement = stack.last()
}
}
