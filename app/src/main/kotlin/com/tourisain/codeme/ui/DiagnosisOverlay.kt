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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.Shadow
import com.tourisain.codeme.editor.Diagnosis

@Composable
fun DiagnosisOverlay(
    visible: Boolean,
    backdrop: Backdrop,
    diagnosis: Diagnosis,
    onAutoFix: () -> Unit,
    onDismiss: () -> Unit
) {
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
                    .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) }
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
            DiagnosisCard(
                backdrop = backdrop,
                diagnosis = diagnosis,
                onAutoFix = onAutoFix
            )
        }
    }
}

@Composable
private fun DiagnosisCard(
    backdrop: Backdrop,
    diagnosis: Diagnosis,
    onAutoFix: () -> Unit
) {
    val shape = RoundedCornerShape(30.dp)
    val noInteraction = remember { MutableInteractionSource() }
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
        androidx.compose.foundation.text.BasicText(
            text = if (diagnosis.issues.isEmpty()) "Clean" else "Check",
            style = DisplayStyle
        )

        if (diagnosis.issues.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            androidx.compose.foundation.text.BasicText(
                text = "${diagnosis.issues.size} issues",
                style = LabelStyle.copy(
                    fontSize = 12.sp,
                    color = Palette.Muted
                )
            )
        }

        Spacer(Modifier.height(18.dp))

        if (diagnosis.issues.isEmpty()) {
            androidx.compose.foundation.text.BasicText(
                text = "No obvious syntax or whitespace issues.",
                style = LabelStyle.copy(
                    fontFamily = DisplayFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    color = Palette.Muted
                )
            )
        } else {
            diagnosis.issues.take(7).forEach { issue ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.text.BasicText(
                        text = issue.line.toString(),
                        style = MonoMetaStyle.copy(
                            fontSize = 10.sp,
                            color = Palette.Muted
                        ),
                        modifier = Modifier.width(34.dp)
                    )
                    androidx.compose.foundation.text.BasicText(
                        text = issue.message,
                        style = LabelStyle.copy(fontSize = 12.5.sp, color = Palette.Ink)
                    )
                }
            }
        }

        if (diagnosis.fixable) {
            Spacer(Modifier.height(20.dp))
            LiquidGlassButton(
                backdrop = backdrop,
                onClick = onAutoFix,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = CapsuleShape,
                fill = Palette.Ink.copy(alpha = 0.90f)
            ) {
                androidx.compose.foundation.text.BasicText(
                    text = "Auto-fix",
                    style = LabelStyle.copy(
                        fontSize = 11.sp,
                        color = Palette.LimestoneBright
                    )
                )
            }
        }
    }
}
