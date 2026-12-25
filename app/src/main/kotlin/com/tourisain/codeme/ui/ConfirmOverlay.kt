package com.tourisain.codeme.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.Shadow
import androidx.compose.ui.unit.DpOffset

@Composable
fun UnsavedChangesOverlay(
    visible: Boolean,
    backdrop: Backdrop,
    onDiscard: () -> Unit,
    onKeepEditing: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(180))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x2412110E))
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onKeepEditing() })
                },
            contentAlignment = Alignment.Center
        ) {
            val shape = RoundedCornerShape(28.dp)
            val noInteraction = remember { MutableInteractionSource() }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur(8.dp.toPx())
                            lens(16.dp.toPx(), 26.dp.toPx())
                        },
                        shadow = {
                            Shadow(
                                radius = 28.dp,
                                offset = DpOffset(0.dp, 10.dp),
                                color = Color(0x2A12110E)
                            )
                        },
                        onDrawSurface = {
                            drawRect(Palette.Limestone.copy(alpha = 0.90f))
                            drawRect(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                        }
                    )
                    .clickable(
                        interactionSource = noInteraction,
                        indication = null
                    ) {}
                    .padding(horizontal = 22.dp, vertical = 24.dp)
            ) {
                androidx.compose.foundation.text.BasicText(
                    text = "Discard changes?",
                    style = DisplayStyle.copy(
                        fontSize = 30.sp,
                        lineHeight = 34.sp
                    )
                )
                Spacer(Modifier.height(9.dp))
                androidx.compose.foundation.text.BasicText(
                    text = "Your changes have not been saved.",
                    style = LabelStyle.copy(
                        fontSize = 13.sp,
                        color = Palette.Muted
                    )
                )
                Spacer(Modifier.height(23.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassButton(
                        backdrop = backdrop,
                        onClick = onKeepEditing,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .semantics { contentDescription = "Keep editing" },
                        shape = CapsuleShape,
                        fill = Color.White.copy(alpha = 0.06f)
                    ) {
                        androidx.compose.foundation.text.BasicText(
                            text = "Keep editing",
                            style = LabelStyle.copy(
                                fontSize = 11.sp,
                                color = Palette.Ink
                            )
                        )
                    }
                    LiquidGlassButton(
                        backdrop = backdrop,
                        onClick = onDiscard,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .semantics { contentDescription = "Discard changes" },
                        shape = CapsuleShape,
                        fill = Palette.Ink.copy(alpha = 0.90f)
                    ) {
                        androidx.compose.foundation.text.BasicText(
                            text = "Discard",
                            style = LabelStyle.copy(
                                fontSize = 11.sp,
                                color = Palette.LimestoneBright
                            )
                        )
                    }
                }
            }
        }
    }
}
