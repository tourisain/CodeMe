package com.tourisain.codeme.editor

data class Diagnostic(
    val line: Int,
    val column: Int,
    val message: String,
    val fixable: Boolean = false
)

data class Diagnosis(
    val issues: List<Diagnostic>
) {
    val fixable: Boolean get() = issues.any { it.fixable }
}

/**
 * Lightweight, conservative checks. We report what we can prove and only offer
 * an automatic fix for things that are safe to rewrite.
 */
object CodeDoctor {

    fun inspect(text: String, language: CodeLanguage): Diagnosis {
        if (text.isEmpty()) return Diagnosis(emptyList())
        val issues = ArrayList<Diagnostic>()

        if (language == CodeLanguage.JSON) {
            if (CodeFormatter.format(text, CodeLanguage.JSON) is FormatResult.Invalid) {
                issues += Diagnostic(1, 1, "JSON syntax error", fixable = false)
            }
        }

        if (language.family == CodeLanguage.Family.GENERIC ||
            language.family == CodeLanguage.Family.CSS ||
            language.family == CodeLanguage.Family.JSON
        ) {
            issues += delimiterIssues(text, language)
        }

        if (language.family == CodeLanguage.Family.MARKUP) {
            issues += markupIssues(text, language)
        }
        if (language == CodeLanguage.CSS || language == CodeLanguage.SCSS || language == CodeLanguage.LESS) {
            issues += cssSemicolonIssues(text)
        }

        var lineNumber = 1
        var blankRun = 0
        if (language != CodeLanguage.MARKDOWN) {
            for (line in text.split('\n')) {
                if (line != line.trimEnd() && issues.size < 12) {
                    issues += Diagnostic(lineNumber, line.trimEnd().length + 1, "Trailing whitespace", fixable = true)
                }
                if (line.isNotEmpty() && line.first() == '\t' && issues.size < 12) {
                    issues += Diagnostic(lineNumber, 1, "Tab indentation", fixable = true)
                }
                val leading = line.takeWhile { it == ' ' || it == '\t' }
                if (leading.contains(' ') && leading.contains('\t') && issues.size < 12) {
                    issues += Diagnostic(lineNumber, 1, "Mixed indentation", fixable = true)
                }
                if (line.isBlank()) {
                    blankRun++
                    if (blankRun == 3 && issues.size < 12) {
                        issues += Diagnostic(lineNumber, 1, "Extra blank lines", fixable = true)
                    }
                } else {
                    blankRun = 0
                }
                lineNumber++
            }
        }

        if (!text.endsWith('\n')) {
            issues += Diagnostic(maxOf(1, lineNumber - 1), 1, "Missing final newline", fixable = true)
        }

        return Diagnosis(issues.distinctBy { it.line to it.message }.take(16))
    }

    fun autoFix(text: String, language: CodeLanguage): String {
        val lines = text.split('\n')
        val fixed = lines.joinToString("\n") { line ->
            if (language == CodeLanguage.MARKDOWN) line
            else line.replaceLeadingTabs().trimEnd()
        }.trimEnd('\n') + "\n"
        return when (val result = CodeFormatter.format(fixed, language)) {
            is FormatResult.Formatted -> result.code
            else -> fixed
        }
    }

    private fun String.replaceLeadingTabs(): String {
        var index = 0
        while (index < length && (this[index] == '\t' || this[index] == ' ')) index++
        if (!substring(0, index).contains('\t')) return this
        val prefix = substring(0, index).replace("\t", "    ")
        return prefix + substring(index)
    }

    private fun markupIssues(text: String, language: CodeLanguage): List<Diagnostic> {
        val issues = ArrayList<Diagnostic>()
        val stack = ArrayDeque<Pair<String, Int>>()
        val voidTags = setOf(
            "area", "base", "br", "col", "embed", "hr", "img", "input", "link", "meta",
            "param", "source", "track", "wbr"
        )
        var i = 0
        var line = 1
        while (i < text.length && issues.size < 5) {
            val c = text[i]
            if (c == '\n') {
                line++
                i++
                continue
            }
            if (text.startsWith("<!--", i)) {
                val end = text.indexOf("-->", i + 4).let { if (it < 0) text.length else it + 3 }
                line += text.substring(i, end).count { it == '\n' }
                i = end
                continue
            }
            if (c != '<') {
                i++
                continue
            }
            val end = findTagEnd(text, i)
            val raw = text.substring(i, end)
            val trimmed = raw.trim()
            if (trimmed.startsWith("<!") || trimmed.startsWith("<?")) {
                line += raw.count { it == '\n' }
                i = end
                continue
            }
            val closing = trimmed.startsWith("</")
            val name = tagName(trimmed)
            if (name.isNotEmpty()) {
                if (closing) {
                    val index = stack.indexOfLast { it.first.equals(name, ignoreCase = true) }
                    if (index < 0) {
                        issues += Diagnostic(line, 1, "Unexpected closing </$name>")
                    } else {
                        if (index < stack.lastIndex) {
                            for (skipped in stack.lastIndex downTo index + 1) {
                                issues += Diagnostic(stack[skipped].second, 1, "Unclosed <${stack[skipped].first}>")
                            }
                        }
                        while (stack.size > index) stack.removeLast()
                    }
                } else if (!trimmed.endsWith("/>") && name.lowercase() !in voidTags) {
                    stack.addLast(name to line)
                }
            }
            line += raw.count { it == '\n' }
            i = end
        }
        for ((name, atLine) in stack.takeLast(3)) {
            issues += Diagnostic(atLine, 1, "Unclosed <$name>")
        }
        return issues
    }

    private fun cssSemicolonIssues(text: String): List<Diagnostic> {
        val issues = ArrayList<Diagnostic>()
        var i = 0
        var line = 1
        var inComment = false
        var quote: Char? = null
        var lastSignificant = ' '
        var lastSignificantLine = 1
        while (i < text.length && issues.size < 5) {
            val c = text[i]
            if (c == '\n') {
                line++
                i++
                continue
            }
            if (inComment) {
                if (text.startsWith("*/", i)) {
                    inComment = false
                    i += 2
                } else {
                    i++
                }
                continue
            }
            if (quote != null) {
                when {
                    c == '\\' -> i += 2
                    c == quote -> {
                        quote = null
                        i++
                    }
                    else -> i++
                }
                continue
            }
            when {
                text.startsWith("/*", i) -> {
                    inComment = true
                    i += 2
                }
                c == '"' || c == '\'' -> {
                    quote = c
                    i++
                }
                c == '}' -> {
                    if (lastSignificant != ';' && lastSignificant != '{' && lastSignificant != '}') {
                        issues += Diagnostic(lastSignificantLine, 1, "Missing semicolon before '}'", fixable = true)
                    }
                    lastSignificant = c
                    lastSignificantLine = line
                    i++
                }
                !c.isWhitespace() -> {
                    lastSignificant = c
                    lastSignificantLine = line
                    i++
                }
                else -> i++
            }
        }
        return issues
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

    private fun tagName(tag: String): String {
        var i = 1
        if (i < tag.length && (tag[i] == '/' || tag[i] == '!' || tag[i] == '?')) i++
        while (i < tag.length && tag[i].isWhitespace()) i++
        val start = i
        while (i < tag.length && (tag[i].isLetterOrDigit() || tag[i] == ':' || tag[i] == '-' || tag[i] == '_')) i++
        return tag.substring(start, i)
    }

    private fun delimiterIssues(text: String, language: CodeLanguage): List<Diagnostic> {
        val issues = ArrayList<Diagnostic>()
        val stack = ArrayDeque<Char>()
        val positions = ArrayDeque<Pair<Int, Int>>()
        var line = 1
        var column = 1
        var i = 0
        var inBlockComment = false
        var quote: Char? = null
        var multilineQuote: Char? = null
        val blockStart = language.blockCommentStart
        val blockEnd = language.blockCommentEnd

        while (i < text.length && issues.size < 6) {
            val c = text[i]
            if (c == '\n') {
                line++
                column = 1
                if (quote != null && quote != '`' && multilineQuote == null) quote = null
                i++
                continue
            }

            if (inBlockComment) {
                if (blockEnd != null && text.startsWith(blockEnd, i)) {
                    inBlockComment = false
                    i += blockEnd.length
                    column += blockEnd.length
                } else {
                    i++
                    column++
                }
                continue
            }

            if (multilineQuote != null) {
                val token = "$multilineQuote$multilineQuote$multilineQuote"
                if (text.startsWith(token, i)) {
                    multilineQuote = null
                    i += 3
                    column += 3
                } else {
                    i++
                    column++
                }
                continue
            }

            if (quote != null) {
                when {
                    c == '\\' -> {
                        i += 2
                        column += 2
                    }
                    c == quote -> {
                        quote = null
                        i++
                        column++
                    }
                    else -> {
                        i++
                        column++
                    }
                }
                continue
            }

            if (blockStart != null && blockEnd != null && text.startsWith(blockStart, i)) {
                inBlockComment = true
                i += blockStart.length
                column += blockStart.length
                continue
            }

            var isLineComment = false
            for (token in language.lineComments) {
                if (text.startsWith(token, i)) {
                    isLineComment = true
                    break
                }
            }
            if (isLineComment) {
                val end = text.indexOf('\n', i)
                if (end < 0) break
                column += end - i
                i = end
                continue
            }

            if (c == '"' || c == '\'' || c == '`') {
                val triple = (c == '"' || c == '\'') && i + 2 < text.length &&
                    text[i + 1] == c && text[i + 2] == c
                if (triple) {
                    multilineQuote = c
                    i += 3
                    column += 3
                } else {
                    quote = c
                    i++
                    column++
                }
                continue
            }

            when (c) {
                '(', '[', '{' -> {
                    stack.addLast(c)
                    positions.addLast(line to column)
                }
                ')', ']', '}' -> {
                    val expected = when (c) {
                        ')' -> '('
                        ']' -> '['
                        else -> '{'
                    }
                    if (stack.isEmpty() || stack.last() != expected) {
                        issues += Diagnostic(line, column, "Unexpected '$c'")
                    } else {
                        stack.removeLast()
                        positions.removeLast()
                    }
                }
            }
            i++
            column++
        }

        while (stack.isNotEmpty() && issues.size < 6) {
            val open = stack.removeLast()
            val pos = positions.removeLast()
            issues += Diagnostic(pos.first, pos.second, "Unclosed '$open'")
        }
        return issues
    }
}
