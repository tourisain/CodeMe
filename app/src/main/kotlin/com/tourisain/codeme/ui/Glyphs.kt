package com.tourisain.codeme.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

enum class Glyph {
    Open,
    Format,
    Save,
    Tools,
    Files,
    Settings
}

@Composable
fun GlyphIcon(
    glyph: Glyph,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val unit = size.minDimension / 24f
        fun p(x: Float, y: Float) = Offset(x * unit, y * unit)
        val stroke = Stroke(
            width = 1.55f * unit,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (glyph) {
            Glyph.Open -> {
                val path = Path().apply {
                    moveTo(3.2f * unit, 7.2f * unit)
                    lineTo(9.1f * unit, 7.2f * unit)
                    lineTo(11.1f * unit, 9.5f * unit)
                    lineTo(20.8f * unit, 9.5f * unit)
                    lineTo(20.8f * unit, 18.2f * unit)
                    lineTo(3.2f * unit, 18.2f * unit)
                    close()
                }
                drawPath(path, color, style = stroke)
                drawLine(
                    color = color,
                    start = p(3.4f, 13.1f),
                    end = p(20.6f, 13.1f),
                    strokeWidth = 1.1f * unit,
                    cap = StrokeCap.Round
                )
            }

            Glyph.Format -> {
                fun sparklePath(cx: Float, cy: Float, radius: Float): Path {
                    return Path().apply {
                        moveTo(cx * unit, (cy - radius) * unit)
                        quadraticTo(cx * unit, cy * unit, (cx + radius) * unit, cy * unit)
                        quadraticTo(cx * unit, cy * unit, cx * unit, (cy + radius) * unit)
                        quadraticTo(cx * unit, cy * unit, (cx - radius) * unit, cy * unit)
                        quadraticTo(cx * unit, cy * unit, cx * unit, (cy - radius) * unit)
                        close()
                    }
                }
                drawLine(
                    color = color,
                    start = p(3.8f, 20.2f),
                    end = p(9.3f, 14.7f),
                    strokeWidth = 1.45f * unit,
                    cap = StrokeCap.Round
                )
                drawPath(
                    path = sparklePath(15.0f, 8.5f, 6.1f),
                    color = color,
                    style = Stroke(
                        width = 1.45f * unit,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = sparklePath(20.3f, 17.1f, 2.35f),
                    color = color,
                    style = Stroke(
                        width = 1.25f * unit,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            Glyph.Save -> {
                drawLine(
                    color = color,
                    start = p(12f, 4.2f),
                    end = p(12f, 15.2f),
                    strokeWidth = 1.55f * unit,
                    cap = StrokeCap.Round
                )
                val arrow = Path().apply {
                    moveTo(7.6f * unit, 10.9f * unit)
                    lineTo(12f * unit, 15.3f * unit)
                    lineTo(16.4f * unit, 10.9f * unit)
                }
                drawPath(arrow, color, style = stroke)
                drawLine(
                    color = color,
                    start = p(4.9f, 19.4f),
                    end = p(19.1f, 19.4f),
                    strokeWidth = 1.55f * unit,
                    cap = StrokeCap.Round
                )
            }

            Glyph.Tools -> {
                val dot = 1.55f * unit
                drawCircle(color, radius = dot, center = p(6.2f, 12f))
                drawCircle(color, radius = dot, center = p(12f, 12f))
                drawCircle(color, radius = dot, center = p(17.8f, 12f))
            }

            Glyph.Files -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(8.5f * unit, 3.5f * unit),
                    size = Size(10.5f * unit, 12.5f * unit),
                    cornerRadius = CornerRadius(2.2f * unit),
                    style = stroke
                )
                drawRoundRect(
                    color = color,
                    topLeft = Offset(4.5f * unit, 8f * unit),
                    size = Size(10.5f * unit, 12.5f * unit),
                    cornerRadius = CornerRadius(2.2f * unit),
                    style = stroke
                )
            }

            Glyph.Settings -> {
                drawLine(
                    color = color,
                    start = p(3.4f, 9f),
                    end = p(20.6f, 9f),
                    strokeWidth = 1.4f * unit,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = p(3.4f, 15.2f),
                    end = p(20.6f, 15.2f),
                    strokeWidth = 1.4f * unit,
                    cap = StrokeCap.Round
                )
                drawCircle(color, radius = 2.0f * unit, center = p(9.2f, 9f), style = Fill)
                drawCircle(Palette.LimestoneBright, radius = 0.8f * unit, center = p(9.2f, 9f), style = Fill)
                drawCircle(color, radius = 2.0f * unit, center = p(15.4f, 15.2f), style = Fill)
                drawCircle(Palette.LimestoneBright, radius = 0.8f * unit, center = p(15.4f, 15.2f), style = Fill)
            }
        }
    }
}

val GlyphSize = 21.dp
