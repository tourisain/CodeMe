package com.tourisain.codeme.editor

import android.net.Uri
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextLayoutResult

/**
 * Owns the text field, document identity and the small amount of derived state
 * that the editor chrome needs. Text is kept in a [TextFieldState] so Compose's
 * native undo/redo, selection and scrolling stay efficient.
 */
class EditorSession(
    initialText: String,
    initialFileName: String
) {
    val state = TextFieldState(initialText)
    val scrollState = ScrollState(0)

    var fileName by mutableStateOf(initialFileName)
        private set
    var documentUri by mutableStateOf<Uri?>(null)
        private set
    var dirty by mutableStateOf(false)
        private set
    var language by mutableStateOf(CodeLanguage.detect(initialFileName, initialText))
        private set
    var lineStarts by mutableStateOf(computeLineStarts(initialText))
        private set
    var textRevision by mutableIntStateOf(0)
        private set
    var textLayout by mutableStateOf<TextLayoutResult?>(null)
    var viewportHeight by mutableIntStateOf(0)

    private var savedText: String = initialText

    fun currentText(): String = state.text.toString()

    fun openDocument(uri: Uri, name: String, text: String) {
        savedText = text
        dirty = false
        documentUri = uri
        fileName = name
        language = CodeLanguage.detect(name, text)
        state.setTextAndPlaceCursorAtEnd(text)
        state.undoState.clearHistory()
        lineStarts = computeLineStarts(text)
        textRevision++
    }

    fun markSaved(savedSnapshot: String? = null) {
        savedText = savedSnapshot ?: currentText()
        dirty = currentText() != savedText
    }

    fun attachDocument(uri: Uri, name: String) {
        documentUri = uri
        fileName = name
        language = CodeLanguage.detect(name, currentText())
    }

    fun rename(name: String) {
        fileName = name
        language = CodeLanguage.detect(name, currentText())
    }

    fun applyProgrammaticEdit(newText: String, resetUndo: Boolean = false) {
        state.setTextAndPlaceCursorAtEnd(newText)
        if (resetUndo) state.undoState.clearHistory()
        lineStarts = computeLineStarts(newText)
        textRevision++
        dirty = newText != savedText
    }

    fun refreshDirty() {
        dirty = currentText() != savedText
        lineStarts = computeLineStarts(state.text)
        textRevision++
    }

    fun onTextSettled(text: String) {
        dirty = text != savedText
        lineStarts = computeLineStarts(text)
        textRevision++
        if (language == CodeLanguage.PLAIN && text.isNotBlank()) {
            val detected = CodeLanguage.detect(fileName, text, forceContent = true)
            if (detected != CodeLanguage.PLAIN) language = detected
        }
    }

    fun detectLanguageNow(): CodeLanguage {
        val detected = CodeLanguage.detect(fileName, currentText(), forceContent = true)
        if (detected != CodeLanguage.PLAIN) language = detected
        return detected
    }

    fun useLanguage(value: CodeLanguage) {
        language = value
    }

    fun undo() {
        state.undoState.undo()
    }

    fun redo() {
        state.undoState.redo()
    }

    fun canUndo(): Boolean = state.undoState.canUndo

    fun canRedo(): Boolean = state.undoState.canRedo

    fun selectRange(start: Int, end: Int) {
        val length = state.text.length
        val safeStart = start.coerceIn(0, length)
        val safeEnd = end.coerceIn(safeStart, length)
        state.edit {
            selection = TextRange(safeStart, safeEnd)
        }
    }

    fun replaceRange(start: Int, end: Int, replacement: String) {
        val length = state.text.length
        val safeStart = start.coerceIn(0, length)
        val safeEnd = end.coerceIn(safeStart, length)
        state.edit {
            replace(safeStart, safeEnd, replacement)
            selection = TextRange(safeStart, (safeStart + replacement.length).coerceAtMost(length))
        }
        lineStarts = computeLineStarts(state.text.toString())
        textRevision++
    }

    fun cursorOffset(): Int {
        return state.selection.start.coerceIn(0, state.text.length)
    }

    fun cursorLineColumn(): Pair<Int, Int> {
        val offset = cursorOffset()
        val starts = lineStarts
        if (starts.isEmpty()) return 1 to 1
        val index = starts.binarySearch(offset).let { if (it >= 0) it else -it - 2 }
            .coerceIn(0, starts.lastIndex)
        return (index + 1) to (offset - starts[index] + 1)
    }

    companion object {
        fun computeLineStarts(text: CharSequence): List<Int> {
            val starts = ArrayList<Int>(64)
            starts.add(0)
            for (index in text.indices) {
                if (text[index] == '\n') starts.add(index + 1)
            }
            return starts
        }
    }
}
