package com.tourisain.codeme.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.tourisain.codeme.editor.CodeHighlighter
import com.tourisain.codeme.editor.CodeOutputTransformation
import com.tourisain.codeme.editor.EditorSession
import com.tourisain.codeme.editor.FoldPreview
import kotlin.math.max

val TopBarHeight = 66.dp
val EdgePadding = 20.dp

@Composable
fun LimestoneAmbience(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(Palette.Limestone)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Palette.LimestoneBright.copy(alpha = 0.95f), Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.02f),
                radius = max(size.width, size.height) * 0.92f
            )
        )
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Palette.LimestoneDeep.copy(alpha = 0.72f), Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.94f),
                radius = max(size.width, size.height) * 0.72f
            )
        )
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent, Color(0x0D12110E)),
                start = Offset(0f, 0f),
                end = Offset(0f, size.height)
            )
        )
    }
}

@Composable
fun EditorChrome(
    session: EditorSession,
    scrollState: ScrollState,
    searchMatches: List<IntRange>,
    currentMatch: IntRange?,
    foldPreview: FoldPreview?,
    onUnfold: () -> Unit,
    onFileList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fontSize = 15.sp
    val lineHeight = 25.8.sp
    val highlighter = remember(session.language) { CodeHighlighter(session.language) }
    val transformation = remember(highlighter, searchMatches, currentMatch) {
        CodeOutputTransformation(highlighter, searchMatches, currentMatch)
    }
    val selectionColors = remember {
        TextSelectionColors(
            handleColor = Palette.Ink,
            backgroundColor = Palette.Ink.copy(alpha = 0.12f)
        )
    }
    var textLayout by remember(session) { mutableStateOf<TextLayoutResult?>(null) }
    val textMeasurer = rememberTextMeasurer()
    val cursor = session.cursorLineColumn()

    Column(modifier = modifier.padding(horizontal = EdgePadding)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TopBarHeight)
        ) {
            androidx.compose.foundation.text.BasicText(
                text = "CodeMe",
                style = WordmarkStyle,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(top = 1.dp)
            )
        }

        Spacer(Modifier.height(17.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = null,
                        indication = null
                    ) {
                        haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
                        onFileList()
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlyphIcon(
                    glyph = Glyph.Files,
                    color = Palette.Muted.copy(alpha = 0.7f),
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(8.dp))
                androidx.compose.foundation.text.BasicText(
                    text = session.fileName,
                    style = MonoMetaStyle.copy(fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (session.dirty) {
                    Spacer(Modifier.width(7.dp))
                    Box(
                        Modifier
                            .size(4.dp)
                            .background(Palette.Ink.copy(alpha = 0.55f), androidx.compose.foundation.shape.CircleShape)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            androidx.compose.foundation.text.BasicText(
                text = "${cursor.first}:${cursor.second}",
                style = MonoMetaStyle.copy(
                    fontSize = 10.5.sp,
                    letterSpacing = 0.sp,
                    color = Palette.Muted.copy(alpha = 0.75f)
                )
            )
        }

        Spacer(Modifier.height(11.dp))

        if (foldPreview != null) {
            FoldedCodeView(
                preview = foldPreview,
                language = session.language,
                fontSize = fontSize,
                lineHeight = lineHeight,
                onUnfold = onUnfold,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 1.dp)
            ) {
                Canvas(
                    Modifier
                        .width(34.dp)
                        .fillMaxHeight()
                ) {
                    val layout = textLayout ?: return@Canvas
                    val text = session.state.text
                    val scroll = scrollState.value
                    if (layout.lineCount == 0) return@Canvas
                    val firstLine = layout.getLineForVerticalPosition(scroll.coerceAtLeast(0).toFloat())
                    val lastLine = layout.getLineForVerticalPosition((scroll + size.height).toFloat())
                    val currentLine = cursor.first
                    val numberStyle = TextStyle(
                        fontFamily = CodeFamily,
                        fontSize = 10.sp,
                        letterSpacing = 0.sp
                    )
                    for (line in firstLine..lastLine) {
                        val lineStart = layout.getLineStart(line)
                        val logicalStart = lineStart == 0 ||
                            (lineStart - 1 < text.length && text[lineStart - 1] == '\n')
                        if (!logicalStart) continue
                        val number = session.lineStarts.binarySearch(lineStart)
                            .let { if (it >= 0) it else -it - 2 } + 1
                        if (number <= 0) continue
                        val y = layout.getLineTop(line) - scroll
                        val lineHeightPx = layout.getLineBottom(line) - layout.getLineTop(line)
                        if (y + lineHeightPx < 0f || y > size.height) continue
                        val color = if (number == currentLine) Palette.Ink.copy(alpha = 0.9f)
                        else Palette.Muted.copy(alpha = 0.52f)
                        val measured = textMeasurer.measure(
                            text = AnnotatedString(number.toString()),
                            style = numberStyle.copy(color = color)
                        )
                        drawText(
                            textLayoutResult = measured,
                            topLeft = Offset(
                                x = size.width - measured.size.width - 5.dp.toPx(),
                                y = y + ((lineHeightPx - measured.size.height) / 2f).coerceAtLeast(0f)
                            )
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .onSizeChanged { session.viewportHeight = it.height }
                ) {
                    CompositionLocalProvider(LocalTextSelectionColors provides selectionColors) {
                        BasicTextField(
                            state = session.state,
                            modifier = Modifier.fillMaxSize(),
                            textStyle = TextStyle(
                                fontFamily = CodeFamily,
                                fontSize = fontSize,
                                lineHeight = lineHeight,
                                letterSpacing = 0.1.sp,
                                color = Palette.Ink
                            ),
                            cursorBrush = SolidColor(Palette.Ink),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.None,
                                autoCorrectEnabled = false,
                                keyboardType = KeyboardType.Ascii
                            ),
                            lineLimits = TextFieldLineLimits.MultiLine(),
                            outputTransformation = transformation,
                            scrollState = scrollState,
                            onTextLayout = { layoutProvider ->
                                val result = layoutProvider()
                                textLayout = result
                                session.textLayout = result
                            }
                        )
                    }
                    if (session.state.text.isEmpty()) {
                        androidx.compose.foundation.text.BasicText(
                            text = "A quiet place\nfor code.",
                            style = TextStyle(
                                fontFamily = DisplayFamily,
                                fontStyle = FontStyle.Italic,
                                fontWeight = FontWeight.Normal,
                                fontSize = 25.sp,
                                lineHeight = 31.sp,
                                letterSpacing = 0.sp,
                                color = Palette.Muted.copy(alpha = 0.48f)
                            )
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(112.dp))
    }
}

@Composable
private fun FoldedCodeView(
    preview: FoldPreview,
    language: com.tourisain.codeme.editor.CodeLanguage,
    fontSize: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
    onUnfold: () -> Unit,
    modifier: Modifier = Modifier
) {
    val highlighter = remember(language) { CodeHighlighter(language) }
    val annotated = remember(preview.displayText, highlighter) {
        highlighter.highlight(preview.displayText)
    }
    val vScroll = rememberScrollState()
    val hScroll = rememberScrollState()
    val noInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clickable(
                interactionSource = noInteraction,
                indication = null,
                onClick = onUnfold
            )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .verticalScroll(vScroll)
        ) {
            Box(Modifier.horizontalScroll(hScroll)) {
                androidx.compose.foundation.text.BasicText(
                    text = annotated,
                    style = TextStyle(
                        fontFamily = CodeFamily,
                        fontSize = fontSize,
                        lineHeight = lineHeight,
                        letterSpacing = 0.1.sp,
                        color = Palette.Ink
                    ),
                    softWrap = false
                )
            }
        }

        Spacer(Modifier.height(0.dp))
    }
}

@Composable
fun ActionDock(
    backdrop: Backdrop,
    onOpen: () -> Unit,
    onFormat: () -> Unit,
    onSave: () -> Unit,
    onTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DockButton(backdrop, Glyph.Open, "Open document", onOpen)
        DockButton(backdrop, Glyph.Format, "Format code", onFormat)
        DockButton(backdrop, Glyph.Save, "Save document", onSave)
        DockButton(backdrop, Glyph.Tools, "Editor tools", onTools)
    }
}

@Composable
private fun DockButton(
    backdrop: Backdrop,
    glyph: Glyph,
    label: String,
    onClick: () -> Unit
) {
    LiquidGlassButton(
        backdrop = backdrop,
        onClick = onClick,
        modifier = Modifier
            .size(54.dp)
            .semantics { contentDescription = label },
        fill = Color.White.copy(alpha = 0.07f)
    ) {
        GlyphIcon(
            glyph = glyph,
            color = Palette.Ink,
            modifier = Modifier.size(GlyphSize)
        )
    }
}

@Composable
fun StatusLine(
    message: String?,
    modifier: Modifier = Modifier
) {
    var lastMessage by remember { mutableStateOf("") }
    LaunchedEffect(message) {
        if (message != null) lastMessage = message
    }
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(320)),
        modifier = modifier
    ) {
        androidx.compose.foundation.text.BasicText(
            text = lastMessage,
            style = LabelStyle.copy(
                fontSize = 11.sp,
                letterSpacing = 0.3.sp,
                color = Palette.Muted
            )
        )
    }
}

@Composable
fun SettingsButton(
    backdrop: Backdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassButton(
        backdrop = backdrop,
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .semantics { contentDescription = "Settings" },
        fill = Color.White.copy(alpha = 0.08f)
    ) {
        GlyphIcon(
            glyph = Glyph.Settings,
            color = Palette.Ink,
            modifier = Modifier.size(20.dp)
        )
    }
}
