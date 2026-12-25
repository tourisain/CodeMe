package com.tourisain.codeme.editor

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.Spannable
import android.text.SpannableString
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.tourisain.codeme.R
import com.tourisain.codeme.ui.Palette
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface ExportOutcome {
    data class Success(val count: Int, val location: String) : ExportOutcome
    data object Nothing : ExportOutcome
    data object TooLong : ExportOutcome
    data class Failure(val message: String) : ExportOutcome
}

object CodeImageExporter {

    private const val PAGE_WIDTH = 1080
    private const val PAGE_HEIGHT = 1350
    private const val MARGIN = 64f
    private const val CODE_LEFT = 122f
    private const val CODE_RIGHT_MARGIN = 64f
    private const val HEADER_HEIGHT = 150f
    private const val FOOTER_TOP = 1276f
    private const val CONTENT_HEIGHT = 1108f
    private const val MAX_LINES = 3000
    private const val MAX_PAGES = 120

    fun export(
        context: Context,
        code: String,
        fileName: String,
        language: CodeLanguage
    ): ExportOutcome {
        if (code.isBlank()) return ExportOutcome.Nothing
        if (code.count { it == '\n' } + 1 > MAX_LINES) return ExportOutcome.TooLong

        val typeface = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
        val displayTypeface = ResourcesCompat.getFont(context, R.font.instrument_serif) ?: Typeface.SERIF
        val codePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 27f
            color = Palette.Ink.toArgb()
            isSubpixelText = true
        }
        val spannable = buildSpannable(code, language)

        val layout = try {
            StaticLayout.Builder.obtain(
                spannable,
                0,
                spannable.length,
                codePaint,
                (PAGE_WIDTH - CODE_LEFT - CODE_RIGHT_MARGIN).toInt()
            )
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(9f, 1f)
                .setIncludePad(false)
                .build()
        } catch (_: Exception) {
            return ExportOutcome.Failure("Could not lay out code")
        }

        if (layout.lineCount == 0) return ExportOutcome.Nothing
        val pages = pageRanges(layout)
        if (pages.size > MAX_PAGES) return ExportOutcome.TooLong

        val numbers = IntArray(layout.lineCount)
        var logical = 0
        for (line in 0 until layout.lineCount) {
            val start = layout.getLineStart(line)
            if (start == 0 || (start - 1 < code.length && code[start - 1] == '\n')) {
                logical++
                numbers[line] = logical
            }
        }

        val pageNumberPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 17f
            color = Color.parseColor("#A8A196")
            textAlign = Paint.Align.RIGHT
        }
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = displayTypeface
            textSize = 42f
            color = Palette.Ink.toArgb()
        }
        val filePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = 17f
            color = Color.parseColor("#787268")
        }
        val eyebrowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 13f
            color = Color.parseColor("#8B8579")
            letterSpacing = 0.16f
        }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 12f
            color = Color.parseColor("#8B8579")
            letterSpacing = 0.18f
        }
        val hairlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F12110E")
            strokeWidth = 1f
        }

        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        val displayName = fileName.ifBlank { "untitled.txt" }
        val clippedName = TextUtils.ellipsize(
            displayName,
            filePaint,
            PAGE_WIDTH - MARGIN * 2 - 220f,
            TextUtils.TruncateAt.MIDDLE
        ).toString()

        var saved = 0
        for ((index, range) in pages.withIndex()) {
            val bitmap = Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            val background = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, PAGE_HEIGHT.toFloat(),
                    intArrayOf(
                        Color.parseColor("#FAF8F2"),
                        Color.parseColor("#F2F0E9"),
                        Color.parseColor("#E9E4D8")
                    ),
                    floatArrayOf(0f, 0.56f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), background)

            canvas.drawText("CodeMe", MARGIN, 82f, headerPaint)
            filePaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(clippedName, PAGE_WIDTH - MARGIN, 70f, filePaint)
            eyebrowPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(language.label.uppercase(), PAGE_WIDTH - MARGIN, 96f, eyebrowPaint)
            canvas.drawLine(MARGIN, 123f, PAGE_WIDTH - MARGIN, 123f, hairlinePaint)

            canvas.save()
            canvas.clipRect(MARGIN, HEADER_HEIGHT, PAGE_WIDTH - MARGIN, HEADER_HEIGHT + CONTENT_HEIGHT)
            val pageTop = layout.getLineTop(range.first)
            for (line in range.first until range.last + 1) {
                val number = numbers[line]
                if (number > 0) {
                    val baseline = HEADER_HEIGHT + (layout.getLineBaseline(line) - pageTop)
                    canvas.drawText(number.toString(), CODE_LEFT - 18f, baseline, pageNumberPaint)
                }
            }
            canvas.translate(CODE_LEFT, HEADER_HEIGHT - pageTop)
            layout.draw(canvas)
            canvas.restore()

            canvas.drawLine(MARGIN, FOOTER_TOP, PAGE_WIDTH - MARGIN, FOOTER_TOP, hairlinePaint)
            footerPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("CODEME", MARGIN, PAGE_HEIGHT - 40f, footerPaint)
            footerPaint.textAlign = Paint.Align.RIGHT
            val pageLabel = "${(index + 1).toString().padStart(2, '0')} / ${pages.size.toString().padStart(2, '0')}"
            canvas.drawText(pageLabel, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 40f, footerPaint)

            val name = "CodeMe-$stamp-${(index + 1).toString().padStart(2, '0')}.png"
            val uri = saveBitmap(context, bitmap, name)
            bitmap.recycle()
            if (uri == null) {
                return ExportOutcome.Failure("Could not save image")
            }
            saved++
        }

        return ExportOutcome.Success(saved, "Pictures/CodeMe")
    }

    private fun pageRanges(layout: StaticLayout): List<IntRange> {
        val ranges = ArrayList<IntRange>()
        var start = 0
        while (start < layout.lineCount) {
            val top = layout.getLineTop(start)
            var end = start
            while (end < layout.lineCount &&
                layout.getLineBottom(end) - top <= CONTENT_HEIGHT
            ) {
                end++
            }
            if (end == start) end++
            ranges += start until end
            start = end
        }
        return ranges
    }

    private fun buildSpannable(code: String, language: CodeLanguage): Spannable {
        val spannable = SpannableString(code)
        val annotated = CodeHighlighter(language).highlight(code)
        for (range in annotated.spanStyles) {
            val style = range.item
            if (style.color != androidx.compose.ui.graphics.Color.Unspecified) {
                spannable.setSpan(
                    ForegroundColorSpan(style.color.toArgb()),
                    range.start,
                    range.end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            if (style.fontStyle == androidx.compose.ui.text.font.FontStyle.Italic) {
                spannable.setSpan(
                    StyleSpan(Typeface.ITALIC),
                    range.start,
                    range.end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            if ((style.fontWeight?.weight ?: 400) >= 600) {
                spannable.setSpan(
                    StyleSpan(Typeface.BOLD),
                    range.start,
                    range.end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        return spannable
    }

    private fun saveBitmap(context: Context, bitmap: Bitmap, name: String): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CodeMe")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return null
                resolver.openOutputStream(uri)?.use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                } ?: return null
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "CodeMe"
                )
                if (!dir.exists() && !dir.mkdirs()) return null
                val file = File(dir, name)
                FileOutputStream(file).use { stream ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                }
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(file.absolutePath),
                    arrayOf("image/png"),
                    null
                )
                Uri.fromFile(file)
            }
        } catch (_: Exception) {
            null
        }
    }
}
