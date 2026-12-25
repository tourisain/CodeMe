package com.tourisain.codeme.editor

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue

/**
 * A small in-memory set of open documents. Each [EditorSession] keeps its own
 * text, undo history and scroll position, so switching files is instant and
 * nothing is lost when another document is opened.
 */
class Workspace(
    initialText: String,
    initialFileName: String
) {
    val sessions = mutableStateListOf(EditorSession(initialText, initialFileName))

    var activeIndex by mutableIntStateOf(0)
        private set

    val active: EditorSession
        get() = sessions[activeIndex.coerceIn(0, sessions.lastIndex)]

    val count: Int get() = sessions.size

    fun indexOf(uri: Uri): Int = sessions.indexOfFirst { it.documentUri == uri }

    fun openDocument(uri: Uri, name: String, text: String): EditorSession {
        val existing = indexOf(uri)
        if (existing >= 0) {
            switchTo(existing)
            return sessions[existing]
        }
        sessions += EditorSession(text, name).also { it.openDocument(uri, name, text) }
        activeIndex = sessions.lastIndex
        sessions[activeIndex].refreshDirty()
        return sessions[activeIndex]
    }

    fun switchTo(index: Int) {
        if (index !in sessions.indices || index == activeIndex) return
        sessions[activeIndex].refreshDirty()
        activeIndex = index
        sessions[activeIndex].refreshDirty()
    }

    fun close(index: Int): Boolean {
        if (sessions.size <= 1 || index !in sessions.indices) return false
        val wasActive = index == activeIndex
        sessions.removeAt(index)
        activeIndex = when {
            wasActive -> index.coerceAtMost(sessions.lastIndex)
            index < activeIndex -> activeIndex - 1
            else -> activeIndex
        }.coerceIn(0, sessions.lastIndex)
        sessions[activeIndex].refreshDirty()
        return true
    }
}
