package com.tourisain.codeme.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.Shadow
import kotlinx.coroutines.delay

@Composable
fun FindReplaceOverlay(
    visible: Boolean,
    backdrop: Backdrop,
    query: String,
    replacement: String,
    matchCount: Int,
    currentIndex: Int,
    onQueryChange: (String) -> Unit,
    onReplacementChange: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onReplace: () -> Unit,
    onReplaceAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(visible) {
        if (visible) {
            delay(260)
            try {
                focusRequester.requestFocus()
            } catch (_: Exception) {
                // Focus can be unavailable during a configuration change.
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0x1A12110E))
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onDismiss() })
                    }
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it } +
                fadeIn(tween(220)),
            exit = slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it } +
                fadeOut(tween(160)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            FindCard(
                backdrop = backdrop,
                query = query,
                replacement = replacement,
                matchCount = matchCount,
                currentIndex = currentIndex,
                focusRequester = focusRequester,
                onQueryChange = onQueryChange,
                onReplacementChange = onReplacementChange,
                onPrevious = onPrevious,
                onNext = onNext,
                onReplace = onReplace,
                onReplaceAll = onReplaceAll
            )
        }
    }
}

@Composable
private fun FindCard(
    backdrop: Backdrop,
    query: String,
    replacement: String,
    matchCount: Int,
    currentIndex: Int,
    focusRequester: FocusRequester,
    onQueryChange: (String) -> Unit,
    onReplacementChange: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onReplace: () -> Unit,
    onReplaceAll: () -> Unit
) {
    val shape = RoundedCornerShape(30.dp)
    val noInteraction = remember { MutableInteractionSource() }
    val hasMatches = matchCount > 0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(9.dp.toPx())
                    lens(18.dp.toPx(), 30.dp.toPx())
                },
                highlight = null,
                shadow = {
                    Shadow(
                        radius = 30.dp,
                        offset = DpOffset(0.dp, 12.dp),
                        color = Color(0x2412110E)
                    )
                },
                onDrawSurface = {
                    drawRect(Palette.Limestone.copy(alpha = 0.92f))
                }
            )
            .clickable(interactionSource = noInteraction, indication = null) {}
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.text.BasicText(
                text = "Find",
                style = DisplayStyle,
                modifier = Modifier.weight(1f)
            )
            if (hasMatches) {
                androidx.compose.foundation.text.BasicText(
                    text = "${currentIndex + 1} / $matchCount",
                    style = MonoMetaStyle.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.sp,
                        color = Palette.Muted
                    )
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Field(
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Find in code",
                modifier = Modifier.weight(1f),
                focusRequester = focusRequester
            )
            Spacer(Modifier.width(8.dp))
            NavButton("‹", hasMatches, backdrop, onPrevious)
            Spacer(Modifier.width(6.dp))
            NavButton("›", hasMatches, backdrop, onNext)
        }

        Spacer(Modifier.height(12.dp))

        Field(
            value = replacement,
            onValueChange = onReplacementChange,
            placeholder = "Replace with",
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            LiquidGlassButton(
                backdrop = backdrop,
                onClick = { if (hasMatches) onReplace() },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = CapsuleShape,
                fill = Color.White.copy(alpha = 0.05f)
            ) {
                androidx.compose.foundation.text.BasicText(
                    text = "Replace",
                    style = LabelStyle.copy(
                        fontSize = 11.sp,
                        color = Palette.Ink
                    )
                )
            }
            LiquidGlassButton(
                backdrop = backdrop,
                onClick = { if (hasMatches) onReplaceAll() },
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp),
                shape = CapsuleShape,
                fill = Palette.Ink.copy(alpha = 0.90f)
            ) {
                androidx.compose.foundation.text.BasicText(
                    text = "Replace all",
                    style = LabelStyle.copy(
                        fontSize = 11.sp,
                        color = Palette.LimestoneBright
                    )
                )
            }
        }
    }
}

@Composable
private fun NavButton(
    label: String,
    enabled: Boolean,
    backdrop: Backdrop,
    onClick: () -> Unit
) {
    LiquidGlassButton(
        backdrop = backdrop,
        onClick = { if (enabled) onClick() },
        modifier = Modifier.size(42.dp),
        fill = Color.White.copy(alpha = 0.05f)
    ) {
        androidx.compose.foundation.text.BasicText(
            text = label,
            style = DisplayStyle.copy(
                fontSize = 22.sp,
                lineHeight = 24.sp,
                color = if (enabled) Palette.Ink else Palette.Muted.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .background(Palette.Ink.copy(alpha = 0.045f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (value.isEmpty()) {
            androidx.compose.foundation.text.BasicText(
                text = placeholder,
                style = LabelStyle.copy(
                    fontSize = 13.sp,
                    color = Palette.Muted.copy(alpha = 0.55f)
                )
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontFamily = CodeFamily,
                fontSize = 13.sp,
                color = Palette.Ink
            ),
            cursorBrush = SolidColor(Palette.Ink),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.None,
                autoCorrectEnabled = false
            ),
            decorationBox = { inner -> Box { inner() } }
        )
    }
}
