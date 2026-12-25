package com.tourisain.codeme.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tourisain.codeme.R

/**
 * A deliberately tiny palette: limestone paper, iron ink, and a few warm neutrals
 * that only show up inside syntax colouring.
 */
object Palette {
    val Limestone = Color(0xFFF2F0E9)
    val LimestoneBright = Color(0xFFFAF8F2)
    val LimestoneDeep = Color(0xFFE6E1D5)
    val Ink = Color(0xFF12110E)
    val InkSoft = Color(0xFF3B3933)
    val Muted = Color(0xFF787268)
    val GlassTint = Color(0x33FFFFFF)

    val Comment = Color(0xFF9B958A)
    val String = Color(0xFF7B5A3F)
    val Number = Color(0xFF5D6652)
    val Keyword = Color(0xFF1E1D19)
    val Type = Color(0xFF44525A)
    val Function = Color(0xFF5C5145)
    val Tag = Color(0xFF3F4D56)
    val Attribute = Color(0xFF7A624D)
    val Punctuation = Color(0xFF8F897E)
}

val DisplayFamily = FontFamily(
    Font(R.font.instrument_serif, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic)
)

val CodeFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium, FontStyle.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Bold, FontStyle.Normal)
)

val WordmarkStyle = TextStyle(
    fontFamily = DisplayFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 31.sp,
    lineHeight = 34.sp,
    letterSpacing = (-0.35).sp,
    color = Palette.Ink
)

val DisplayStyle = TextStyle(
    fontFamily = DisplayFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 34.sp,
    lineHeight = 38.sp,
    letterSpacing = (-0.4).sp,
    color = Palette.Ink
)

val LabelStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = FontWeight.Normal,
    fontSize = 12.5.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.2.sp,
    color = Palette.InkSoft
)

val MonoMetaStyle = TextStyle(
    fontFamily = CodeFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 10.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.25.sp,
    color = Palette.Muted
)
