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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.Shadow

@Composable
fun ToolsOverlay(
    visible: Boolean,
    backdrop: Backdrop,
    canUndo: Boolean,
    canRedo: Boolean,
    folded: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onFind: () -> Unit,
    onInspect: () -> Unit,
    onFold: () -> Unit,
    onExport: () -> Unit,
    onDetect: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(200)),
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
            enter = slideInVertically(tween(400, easing = FastOutSlowInEasing)) { it } +
                fadeIn(tween(240)),
            exit = slideOutVertically(tween(280, easing = FastOutSlowInEasing)) { it } +
                fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            ToolsCard(
                backdrop = backdrop,
                canUndo = canUndo,
                canRedo = canRedo,
                folded = folded,
                onUndo = onUndo,
                onRedo = onRedo,
                onFind = onFind,
                onInspect = onInspect,
                onFold = onFold,
                onExport = onExport,
                onDetect = onDetect
            )
        }
    }
}

@Composable
private fun ToolsCard(
    backdrop: Backdrop,
    canUndo: Boolean,
    canRedo: Boolean,
    folded: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onFind: () -> Unit,
    onInspect: () -> Unit,
    onFold: () -> Unit,
    onExport: () -> Unit,
    onDetect: () -> Unit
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
                    drawRect(Palette.Limestone.copy(alpha = 0.91f))
                }
            )
            .clickable(interactionSource = noInteraction, indication = null) {}
            .padding(horizontal = 24.dp, vertical = 22.dp)
    ) {
        androidx.compose.foundation.text.BasicText(
            text = "Tools",
            style = DisplayStyle
        )

        Spacer(Modifier.height(22.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            HistoryButton(
                label = "Undo",
                enabled = canUndo,
                backdrop = backdrop,
                onClick = onUndo,
                modifier = Modifier.weight(1f)
            )
            HistoryButton(
                label = "Redo",
                enabled = canRedo,
                backdrop = backdrop,
                onClick = onRedo,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(14.dp))

        ToolRow(title = "Find & replace", onClick = onFind)
        ToolRow(title = "Check & fix", onClick = onInspect)
        ToolRow(title = if (folded) "Unfold" else "Fold", onClick = onFold)
        ToolRow(title = "Export images", onClick = onExport)
        ToolRow(title = "Detect language", onClick = onDetect)
    }
}

@Composable
private fun HistoryButton(
    label: String,
    enabled: Boolean,
    backdrop: Backdrop,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LiquidGlassButton(
        backdrop = backdrop,
        onClick = { if (enabled) onClick() },
        modifier = modifier
            .height(48.dp)
            .alpha(if (enabled) 1f else 0.32f),
        shape = CapsuleShape,
        fill = Color.White.copy(alpha = 0.05f)
    ) {
        androidx.compose.foundation.text.BasicText(
            text = label,
            style = LabelStyle.copy(
                fontSize = 11.sp,
                letterSpacing = 0.2.sp,
                color = Palette.Ink
            )
        )
    }
}

@Composable
private fun ToolRow(
    title: String,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = null,
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 15.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        androidx.compose.foundation.text.BasicText(
            text = title,
            style = LabelStyle.copy(
                fontSize = 14.sp,
                color = Palette.Ink
            )
        )
    }
}
