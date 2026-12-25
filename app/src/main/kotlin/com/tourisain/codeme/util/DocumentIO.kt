package com.tourisain.codeme.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.InputStream

data class LoadedDocument(
    val displayName: String,
    val text: String
)

class DocumentTooLargeException : Exception()

object DocumentIO {

    private const val MAX_BYTES = 1_500_000

    fun displayName(context: Context, uri: Uri): String {
        val fromProvider = try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        } catch (_: Exception) {
            null
        }
        return fromProvider?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            ?: "untitled.txt"
    }

    fun read(context: Context, uri: Uri): LoadedDocument {
        val bytes = context.contentResolver.openInputStream(uri)?.use { readBounded(it) }
            ?: throw FileNotFoundException("Unable to open document")
        return LoadedDocument(
            displayName = displayName(context, uri),
            text = decode(bytes)
        )
    }

    fun write(context: Context, uri: Uri, text: String): Boolean {
        val bytes = text.toByteArray(Charsets.UTF_8)
        return try {
            val stream = try {
                context.contentResolver.openOutputStream(uri, "wt")
            } catch (_: Exception) {
                context.contentResolver.openOutputStream(uri, "w")
            } ?: return false
            stream.use { it.write(bytes); it.flush() }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun readBounded(input: InputStream): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > MAX_BYTES) throw DocumentTooLargeException()
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun decode(bytes: ByteArray): String {
        if (bytes.size >= 3 && bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()) {
            return String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16LE)
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return String(bytes, 2, bytes.size - 2, Charsets.UTF_16BE)
        }
        return String(bytes, Charsets.UTF_8)
    }
}
