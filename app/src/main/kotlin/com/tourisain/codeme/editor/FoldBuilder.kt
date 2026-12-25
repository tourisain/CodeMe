package com.tourisain.codeme.editor

data class FoldPreview(
    val displayText: String,
    val hiddenLineCount: Int,
    val foldedAtLine: Int
)

/**
 * Builds a read-only folded representation of the block at the cursor. Folding
 * never mutates the document; the editable text underneath remains untouched.
 */
object FoldBuilder {
    fun foldAt(text: String, language: CodeLanguage, cursorOffset: Int): FoldPreview? {
        if (text.isBlank()) return null
        val lines = text.split('\n')
        if (lines.size < 3) return null
        val cursorLine = lineOfOffset(text, cursorOffset)
        val block = braceBlock(lines, cursorLine)
            ?: indentBlock(lines, language, cursorLine)
            ?: return null
        return buildPreview(lines, listOf(block))
    }

    fun foldAll(text: String, language: CodeLanguage): FoldPreview? {
        if (text.isBlank()) return null
        val lines = text.split('\n')
        if (lines.size < 3) return null
        val blocks = when {
            language == CodeLanguage.PYTHON || language == CodeLanguage.YAML ->
                indentBlocks(lines)
            else -> braceBlocks(lines)
        }
        if (blocks.isEmpty()) return null
        return buildPreview(lines, blocks)
    }

    private fun buildPreview(lines: List<String>, blocks: List<Pair<Int, Int>>): FoldPreview? {
        val ordered = blocks
            .filter { it.second > it.first }
            .sortedWith(compareBy<Pair<Int, Int>> { it.first }.thenByDescending { it.second })
        if (ordered.isEmpty()) return null
        val chosen = ArrayList<Pair<Int, Int>>()
        var lastEnd = -1
        for (block in ordered) {
            if (block.first > lastEnd) {
                chosen += block
                lastEnd = block.second
            }
        }
        if (chosen.isEmpty()) return null
        val builder = StringBuilder()
        var hiddenTotal = 0
        var index = 0
        var firstLine = 0
        while (index < lines.size) {
            val block = chosen.firstOrNull { it.first == index }
            builder.append(numberPrefix(index + 1)).append(lines[index]).append('\n')
            if (block != null) {
                val hidden = block.second - block.first
                hiddenTotal += hidden
                if (firstLine == 0) firstLine = index + 1
                builder.append("     // ⋯ ")
                    .append(hidden)
                    .append(if (hidden == 1) " line" else " lines")
                    .append('\n')
                index = block.second + 1
            } else {
                index++
            }
        }
        return FoldPreview(
            displayText = builder.toString().trimEnd('\n'),
            hiddenLineCount = hiddenTotal,
            foldedAtLine = firstLine
        )
    }

    private fun braceBlocks(lines: List<String>): List<Pair<Int, Int>> {
        val stack = ArrayDeque<Int>()
        val blocks = ArrayList<Pair<Int, Int>>()
        var inBlockComment = false
        var quote: Char? = null
        for ((lineIndex, line) in lines.withIndex()) {
            var i = 0
            while (i < line.length) {
                val c = line[i]
                if (quote != null) {
                    if (c == '\\') i++
                    else if (c == quote) quote = null
                    i++
                    continue
                }
                when {
                    inBlockComment -> {
                        val end = line.indexOf("*/", i)
                        if (end < 0) {
                            i = line.length
                        } else {
                            inBlockComment = false
                            i = end + 2
                        }
                    }
                    c == '/' && i + 1 < line.length && line[i + 1] == '/' -> i = line.length
                    c == '/' && i + 1 < line.length && line[i + 1] == '*' -> {
                        inBlockComment = true
                        i += 2
                    }
                    c == '"' || c == '\'' || c == '`' -> {
                        quote = c
                        i++
                    }
                    c == '{' -> {
                        stack.addLast(lineIndex)
                        i++
                    }
                    c == '}' -> {
                        if (stack.isNotEmpty()) {
                            val start = stack.removeLast()
                            if (lineIndex > start) blocks += start to lineIndex
                        }
                        i++
                    }
                    else -> i++
                }
            }
        }
        return blocks
    }

    private fun indentBlocks(lines: List<String>): List<Pair<Int, Int>> {
        val blocks = ArrayList<Pair<Int, Int>>()
        for (header in lines.indices) {
            val line = lines[header]
            if (!line.trimEnd().endsWith(":")) continue
            val baseIndent = line.takeWhile { it == ' ' || it == '\t' }.length
            if (baseIndent != 0) continue
            var end = header
            for (index in header + 1 until lines.size) {
                val current = lines[index]
                if (current.isBlank()) continue
                val indent = current.takeWhile { it == ' ' || it == '\t' }.length
                if (indent <= baseIndent) break
                end = index
            }
            if (end > header) blocks += header to end
        }
        return blocks
    }

    private fun numberPrefix(number: Int): String {
        val value = number.toString()
        return " ".repeat((4 - value.length).coerceAtLeast(0)) + value + "  "
    }

    private fun lineOfOffset(text: String, offset: Int): Int {
        val safe = offset.coerceIn(0, text.length)
        var line = 0
        for (index in 0 until safe) if (text[index] == '\n') line++
        return line
    }

    private fun braceBlock(lines: List<String>, cursorLine: Int): Pair<Int, Int>? {
        val stack = ArrayDeque<Int>()
        val blocks = ArrayList<Pair<Int, Int>>()
        var inBlockComment = false
        var quote: Char? = null
        for ((lineIndex, line) in lines.withIndex()) {
            var i = 0
            while (i < line.length) {
                val c = line[i]
                if (quote != null) {
                    if (c == '\\') i++
                    else if (c == quote) quote = null
                    i++
                    continue
                }
                when {
                    inBlockComment -> {
                        val end = line.indexOf("*/", i)
                        if (end < 0) {
                            i = line.length
                        } else {
                            inBlockComment = false
                            i = end + 2
                        }
                    }
                    c == '/' && i + 1 < line.length && line[i + 1] == '/' -> i = line.length
                    c == '/' && i + 1 < line.length && line[i + 1] == '*' -> {
                        inBlockComment = true
                        i += 2
                    }
                    c == '"' || c == '\'' || c == '`' -> {
                        quote = c
                        i++
                    }
                    c == '{' -> {
                        stack.addLast(lineIndex)
                        i++
                    }
                    c == '}' -> {
                        if (stack.isNotEmpty()) {
                            val start = stack.removeLast()
                            if (lineIndex > start) blocks += start to lineIndex
                        }
                        i++
                    }
                    else -> i++
                }
            }
        }
        return blocks.filter { cursorLine in it.first..it.second }
            .minByOrNull { it.second - it.first }
    }

    private fun indentBlock(lines: List<String>, language: CodeLanguage, cursorLine: Int): Pair<Int, Int>? {
        if (language != CodeLanguage.PYTHON && language != CodeLanguage.YAML) return null
        var header = -1
        for (index in cursorLine downTo 0) {
            if (lines[index].trimEnd().endsWith(":")) {
                header = index
                break
            }
        }
        if (header < 0) return null
        val baseIndent = lines[header].takeWhile { it == ' ' || it == '\t' }.length
        var end = header
        for (index in header + 1 until lines.size) {
            val current = lines[index]
            if (current.isBlank()) continue
            val indent = current.takeWhile { it == ' ' || it == '\t' }.length
            if (indent <= baseIndent) break
            end = index
        }
        return if (end > header && cursorLine in header..end) header to end else null
    }
}
