package com.cuong.cflip.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuong.cflip.media.MediaControllerRepository
import com.cuong.cflip.media.MediaState
import kotlinx.coroutines.delay

private fun fmt(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0).toInt()
    return "%d:%02d".format(s / 60, s % 60)
}

/** Cover Media tab — Obsidian & Info-Blue / Mint vinyl player. */
@Composable
fun MediaScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember { MediaControllerRepository(context) }
    val media by MediaState.current.collectAsState()
    var dragging by remember { mutableStateOf(false) }
    var dragPos by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) { repo.refresh(); delay(1000) }
    }
    val reduced = rememberReducedMotion()
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    Column(
        modifier = modifier.fillMaxSize().padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Âm nhạc",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = CFlipColors.TextPrimary,
            )
            media?.let { m ->
                StatusBadgePill(
                    text = if (m.isPlaying) "Đang phát" else "Tạm dừng",
                    color = if (m.isPlaying) CFlipColors.Info else CFlipColors.TextSecondary,
                    dot = m.isPlaying,
                )
            }
        }
        val m = media
        if (m == null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                EmptyState(
                    Icons.Rounded.MusicNote,
                    "Chưa có bài nào đang phát",
                    "Mở YouTube Music hoặc Spotify rồi quay lại đây",
                )
            }
        } else {
            Spacer(Modifier.height(14.dp))
            EnterItem(index = 0, entered = entered, reduced = reduced) {
                // Luminous dual-tone ring (Info Blue + Electric Mint) when playing
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(
                            if (m.isPlaying) Brush.sweepGradient(
                                listOf(
                                    CFlipColors.Info,
                                    CFlipColors.Accent,
                                    CFlipColors.Cyan,
                                    CFlipColors.Purple,
                                    CFlipColors.Info,
                                )
                            ) else Brush.linearGradient(
                                listOf(CFlipColors.Surface2, CFlipColors.Surface)
                            )
                        )
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(CFlipColors.Surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(CFlipColors.Bg)
                            .border(
                                1.5.dp,
                                if (m.isPlaying) CFlipColors.Info.copy(alpha = 0.6f) else CFlipColors.CardStroke,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = if (m.isPlaying) CFlipColors.Info else CFlipColors.TextSecondary,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            AnimatedContent(
                targetState = m.title to m.artist,
                transitionSpec = {
                    (fadeIn(tween(CFlipMotion.FastMs)) + scaleIn(tween(CFlipMotion.FastMs), initialScale = 0.95f)) togetherWith
                        (fadeOut(tween(CFlipMotion.FastMs)) + scaleOut(tween(CFlipMotion.FastMs), targetScale = 0.95f))
                },
                label = "mediaTitle",
            ) { (title, artist) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.padding(horizontal = 8.dp),
                ) {
                    Text(
                        title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = CFlipColors.TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    if (artist.isNotEmpty()) {
                        Text(
                            artist,
                            fontSize = 13.sp,
                            color = CFlipColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            if (m.durationMs > 0) {
                Spacer(Modifier.height(10.dp))
                Slider(
                    value = (if (dragging) dragPos else m.positionMs.toFloat()).coerceIn(0f, m.durationMs.toFloat()),
                    onValueChange = { dragging = true; dragPos = it },
                    onValueChangeFinished = { dragging = false; repo.seekTo(dragPos.toLong()) },
                    valueRange = 0f..m.durationMs.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = CFlipColors.Info,
                        activeTrackColor = CFlipColors.Info,
                        inactiveTrackColor = CFlipColors.Surface2,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        fmt(if (dragging) dragPos.toLong() else m.positionMs),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = CFlipColors.TextSecondary,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        fmt(m.durationMs),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = CFlipColors.TextFaint,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                RoundControl(Icons.Rounded.SkipPrevious, 52.dp, false) { repo.previous() }
                RoundControl(
                    if (m.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    72.dp,
                    true,
                ) { repo.playPause() }
                RoundControl(Icons.Rounded.SkipNext, 52.dp, false) { repo.next() }
            }
        }
    }
}

@Composable
private fun RoundControl(
    icon: ImageVector,
    size: Dp,
    primary: Boolean,
    onClick: () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    val bgMod = if (primary) {
        Modifier.background(CFlipColors.AccentBrush)
    } else {
        Modifier.background(CFlipColors.Surface2).border(1.dp, CFlipColors.CardStroke, CircleShape)
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .then(bgMod)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = icon,
            transitionSpec = {
                (fadeIn(tween(CFlipMotion.FastMs)) + scaleIn(tween(CFlipMotion.FastMs), initialScale = 0.7f)) togetherWith
                    (fadeOut(tween(CFlipMotion.FastMs)) + scaleOut(tween(CFlipMotion.FastMs), targetScale = 0.7f))
            },
            label = "mediaControlIcon",
        ) { targetIcon ->
            Icon(
                targetIcon,
                contentDescription = null,
                tint = if (primary) CFlipColors.AccentDark else CFlipColors.TextPrimary,
                modifier = Modifier.size(size * 0.48f),
            )
        }
    }
}
