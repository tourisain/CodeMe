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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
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
import com.tourisain.codeme.BuildConfig

@Composable
fun SettingsOverlay(
    visible: Boolean,
    backdrop: Backdrop,
    onDismiss: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(220)),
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
            enter = slideInVertically(
                animationSpec = tween(440, easing = FastOutSlowInEasing),
                initialOffsetY = { it }
            ) + fadeIn(tween(260)),
            exit = slideOutVertically(
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                targetOffsetY = { it }
            ) + fadeOut(tween(200)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            SettingsCard(backdrop = backdrop)
        }
    }
}

@Composable
private fun SettingsCard(backdrop: Backdrop) {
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
                    drawRect(Palette.Limestone.copy(alpha = 0.91f))
                }
            )
            .clickable(
                interactionSource = noInteraction,
                indication = null
            ) {}
            .padding(horizontal = 26.dp, vertical = 24.dp)
    ) {
        androidx.compose.foundation.text.BasicText(
            text = "Settings",
            style = DisplayStyle
        )

        Spacer(Modifier.height(28.dp))

        androidx.compose.foundation.text.BasicText(
            text = "CodeMe",
            style = DisplayStyle.copy(
                fontSize = 23.sp,
                lineHeight = 27.sp,
                letterSpacing = (-0.2).sp
            )
        )
        Spacer(Modifier.height(4.dp))
        androidx.compose.foundation.text.BasicText(
            text = BuildConfig.VERSION_NAME,
            style = MonoMetaStyle.copy(
                fontSize = 12.sp,
                color = Palette.Muted
            )
        )

        Spacer(Modifier.height(15.dp))

        androidx.compose.foundation.text.BasicText(
            text = "A quiet atelier for code.",
            style = DisplayStyle.copy(
                fontStyle = FontStyle.Italic,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                letterSpacing = 0.sp,
                color = Palette.Muted
            )
        )

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.foundation.text.BasicText(
                text = "tourisain@163.com",
                style = MonoMetaStyle.copy(
                    fontSize = 12.sp,
                    letterSpacing = 0.1.sp,
                    color = Palette.InkSoft
                )
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}
