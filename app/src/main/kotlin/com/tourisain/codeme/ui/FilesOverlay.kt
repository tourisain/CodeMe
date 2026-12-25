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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.Shadow
import com.tourisain.codeme.editor.EditorSession

@Composable
fun FilesOverlay(
    visible: Boolean,
    backdrop: Backdrop,
    sessions: List<EditorSession>,
    activeIndex: Int,
    onSelect: (Int) -> Unit,
    onClose: (Int) -> Unit,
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
            FilesCard(
                backdrop = backdrop,
                sessions = sessions,
                activeIndex = activeIndex,
                onSelect = onSelect,
                onClose = onClose
            )
        }
    }
}

@Composable
private fun FilesCard(
    backdrop: Backdrop,
    sessions: List<EditorSession>,
    activeIndex: Int,
    onSelect: (Int) -> Unit,
    onClose: (Int) -> Unit
) {
    val shape = RoundedCornerShape(30.dp)
    val noInteraction = remember { MutableInteractionSource() }
    val listScroll = rememberScrollState()
    val haptics = LocalHapticFeedback.current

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
            text = "Files",
            style = DisplayStyle
        )

        Spacer(Modifier.height(18.dp))

        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(listScroll)
        ) {
            sessions.forEachIndexed { index, session ->
                val active = index == activeIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(session) {
                            detectTapGestures(
                                onTap = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelect(index)
                                },
                                onLongPress = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onClose(index)
                                }
                            )
                        }
                        .padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(if (active) 5.dp else 3.dp)
                            .background(
                                if (active) Palette.Ink else Palette.Muted.copy(alpha = 0.3f),
                                RoundedCornerShape(50)
                            )
                    )
                    Spacer(Modifier.width(14.dp))
                    androidx.compose.foundation.text.BasicText(
                        text = session.fileName,
                        style = MonoMetaStyle.copy(
                            fontSize = 12.sp,
                            color = if (active) Palette.Ink else Palette.Muted.copy(alpha = 0.75f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (session.dirty) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(5.dp)
                                .background(Palette.Ink.copy(alpha = 0.6f), RoundedCornerShape(50))
                        )
                    }
                }
            }
        }
    }
}
