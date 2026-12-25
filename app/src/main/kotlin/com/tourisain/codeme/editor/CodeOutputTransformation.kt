package com.tourisain.codeme.editor

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle

/**
 * Applies syntax colours and search hits to the text field without replacing
 * any text. Because this is an output-only transformation, cursor offsets and
 * IME composition remain untouched.
 */
class CodeOutputTransformation(
    private val highlighter: CodeHighlighter,
    private val matches: List<IntRange>,
    private val currentMatch: IntRange?
) : OutputTransformation {

    override fun TextFieldBuffer.transformOutput() {
        val buffer = this
        if (buffer.length <= 200_000) {
            val annotated = highlighter.highlight(buffer.asCharSequence().toString())
            for (span in annotated.spanStyles) {
                if (span.start < span.end && span.start < buffer.length) {
                    buffer.addStyle(span.item, span.start, span.end.coerceAtMost(buffer.length))
                }
            }
        }
        for (range in matches) {
            addBackground(buffer, range, MatchBackground)
        }
        currentMatch?.let { addBackground(buffer, it, CurrentMatchBackground) }
    }

    private fun addBackground(buffer: TextFieldBuffer, range: IntRange, color: Color) {
        val start = range.first.coerceIn(0, buffer.length)
        val end = (range.last + 1).coerceIn(start, buffer.length)
        if (end > start) {
            buffer.addStyle(SpanStyle(background = color), start, end)
        }
    }

    private companion object {
        val MatchBackground = Color(0x2E9C8B63)
        val CurrentMatchBackground = Color(0x66D3BE8A)
    }
}
