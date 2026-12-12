package com.cuong.cflip.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cuong.cflip.data.ThemeMode

/**
 * Shared segmented sort control (A-Z / Mới mở / Mới cài).
 */
@Composable
fun SortModePicker(mode: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val trackShape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(CFlipColors.Surface2)
            .border(1.dp, CFlipColors.CardStroke, trackShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for ((m, label) in listOf(0 to "A-Z", 1 to "Mới mở", 2 to "Mới cài")) {
            SegmentedPill(label = label, selected = mode == m, modifier = Modifier.weight(1f)) { onSelect(m) }
        }
    }
}

/**
 * Shared segmented theme picker (Tối / Sáng / Theo hệ thống) with mode icons.
 */
@Composable
fun ThemeModePicker(mode: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val trackShape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(CFlipColors.Surface2)
            .border(1.dp, CFlipColors.CardStroke, trackShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (m in ThemeMode.all) {
            val icon = when (m) {
                ThemeMode.LIGHT -> Icons.Rounded.LightMode
                ThemeMode.SYSTEM -> Icons.Rounded.Contrast
                else -> Icons.Rounded.DarkMode
            }
            val shortLabel = when (m) {
                ThemeMode.SYSTEM -> "Hệ thống"
                else -> ThemeMode.label(m)
            }
            SegmentedPill(
                label = shortLabel,
                icon = icon,
                selected = mode == m,
                modifier = Modifier.weight(1f),
            ) { onSelect(m) }
        }
    }
}

@Composable
internal fun SegmentedPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    val pillBg by animateColorAsState(
        targetValue = if (selected) CFlipColors.Accent else Color.Transparent,
        animationSpec = tween(CFlipMotion.FastMs),
        label = "segBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) CFlipColors.AccentDark else CFlipColors.TextSecondary,
        animationSpec = tween(CFlipMotion.FastMs),
        label = "segFg",
    )
    val pillShape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(pillShape)
            .background(pillBg)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
            }
            Text(
                label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
