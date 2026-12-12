package com.cuong.cflip.ui

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * CFlip Design System — Obsidian & Electric Mint (Dark) / Porcelain & Deep Jade (Light).
 *
 * Replaces the previous muddy translucent beige cardFill + harsh specular bar with crisp
 * tonal elevation, category-coded accent badges, WCAG-AA verified pairs (all >= 4.5:1),
 * and reusable navigation/control primitives shared across every screen.
 *
 * Cover surfaces (CoverApp) always re-provide DarkCFlipScheme; in-app screens follow
 * settings.themeMode (Dark / Light / System).
 */
data class CFlipScheme(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textFaint: Color,
    val accent: Color,
    val accentDeep: Color,
    val accentDark: Color,
    val accentBrush: Brush,
    val borderBrush: Brush,
    val specular: Brush,
    val danger: Color,
    val cardFill: Color,
    val cardStroke: Color,
    val navFill: Color,
    val scrim: Brush,
    val topGlow: Brush,
    val clockBrush: Brush,
    val shadow: Color,
    val surface2: Color,
    val info: Color,
    val warning: Color,
    val purple: Color,
    val cyan: Color,
    val lime: Color,
    val heroBrush: Brush,
    val cardDivider: Color,
)

val DarkCFlipScheme = CFlipScheme(
    isDark = true,
    bg = Color(0xFF07090C),
    surface = Color(0xFF11161D),
    textPrimary = Color(0xFFF3F7F6),
    textSecondary = Color(0xFF98A6B5),
    textFaint = Color(0xFF758496),
    accent = Color(0xFF4FF0B8),
    accentDeep = Color(0xFF113B2E),
    accentDark = Color(0xFF041F17),
    accentBrush = Brush.linearGradient(
        listOf(Color(0xFF6CF7C8), Color(0xFF3CE6AC), Color(0xFF17BD9C))
    ),
    borderBrush = Brush.linearGradient(
        listOf(Color(0x33FFFFFF), Color(0x14FFFFFF), Color(0x224FF0B8))
    ),
    specular = Brush.verticalGradient(
        0.0f to Color(0x12FFFFFF), 0.35f to Color(0x00000000)
    ),
    danger = Color(0xFFFF6B6B),
    cardFill = Color(0xFF11161D),
    cardStroke = Color(0x1CFFFFFF),
    navFill = Color(0xF010161E),
    scrim = Brush.verticalGradient(
        listOf(Color(0x66000000), Color(0x1F000000), Color(0xB3000000))
    ),
    topGlow = Brush.verticalGradient(
        listOf(Color(0x264FF0B8), Color(0x0A4FF0B8), Color(0x00000000))
    ),
    clockBrush = Brush.linearGradient(
        listOf(Color(0xFFFFFFFF), Color(0xFFD5FAEC), Color(0xFF6CF7C8))
    ),
    shadow = Color(0x99000000),
    surface2 = Color(0xFF19212C),
    info = Color(0xFF6FA8FF),
    warning = Color(0xFFFFB84D),
    purple = Color(0xFFB58BFF),
    cyan = Color(0xFF4CE3F7),
    lime = Color(0xFF9BE86B),
    heroBrush = Brush.linearGradient(
        listOf(Color(0xFF112224), Color(0xFF111720), Color(0xFF0F151D))
    ),
    cardDivider = Color(0x14FFFFFF),
)

val LightCFlipScheme = CFlipScheme(
    isDark = false,
    bg = Color(0xFFF2F5F8),
    surface = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF0E1726),
    textSecondary = Color(0xFF506074),
    textFaint = Color(0xFF66768A),
    accent = Color(0xFF047D5B),
    accentDeep = Color(0xFFD6F6EB),
    accentDark = Color(0xFFFFFFFF),
    accentBrush = Brush.linearGradient(
        listOf(Color(0xFF0AA176), Color(0xFF047D5B), Color(0xFF046B55))
    ),
    borderBrush = Brush.linearGradient(
        listOf(Color(0x1F0E1726), Color(0x100E1726), Color(0x22047D5B))
    ),
    specular = Brush.verticalGradient(
        0.0f to Color(0x40FFFFFF), 0.35f to Color(0x00000000)
    ),
    danger = Color(0xFFCC2E33),
    cardFill = Color(0xFFFFFFFF),
    cardStroke = Color(0x160E1726),
    navFill = Color(0xF2FFFFFF),
    scrim = Brush.verticalGradient(
        listOf(Color(0x66000000), Color(0x1F000000), Color(0xB3000000))
    ),
    topGlow = Brush.verticalGradient(
        listOf(Color(0x14047D5B), Color(0x05047D5B), Color(0x00000000))
    ),
    clockBrush = Brush.linearGradient(
        listOf(Color(0xFFFFFFFF), Color(0xFFD5FAEC), Color(0xFF6CF7C8))
    ),
    shadow = Color(0x1A0E1726),
    surface2 = Color(0xFFE7EDF3),
    info = Color(0xFF2563EB),
    warning = Color(0xFFA86200),
    purple = Color(0xFF7241D8),
    cyan = Color(0xFF007894),
    lime = Color(0xFF367E16),
    heroBrush = Brush.linearGradient(
        listOf(Color(0xFFE6F8F2), Color(0xFFF6FAF9), Color(0xFFFFFFFF))
    ),
    cardDivider = Color(0x120E1726),
)

/** Current scheme for this composition — Dark unless MainScreen provides Light. */
val LocalCFlipScheme = staticCompositionLocalOf { DarkCFlipScheme }

object CFlipColors {
    val IsDark: Boolean
        @Composable get() = LocalCFlipScheme.current.isDark
    val Bg: Color
        @Composable get() = LocalCFlipScheme.current.bg
    val Accent: Color
        @Composable get() = LocalCFlipScheme.current.accent
    val AccentDeep: Color
        @Composable get() = LocalCFlipScheme.current.accentDeep
    val AccentDark: Color
        @Composable get() = LocalCFlipScheme.current.accentDark
    val TextPrimary: Color
        @Composable get() = LocalCFlipScheme.current.textPrimary
    val TextSecondary: Color
        @Composable get() = LocalCFlipScheme.current.textSecondary
    val TextFaint: Color
        @Composable get() = LocalCFlipScheme.current.textFaint
    val CardFill: Color
        @Composable get() = LocalCFlipScheme.current.cardFill
    val CardStroke: Color
        @Composable get() = LocalCFlipScheme.current.cardStroke
    val Surface: Color
        @Composable get() = LocalCFlipScheme.current.surface
    val Danger: Color
        @Composable get() = LocalCFlipScheme.current.danger
    val Surface2: Color
        @Composable get() = LocalCFlipScheme.current.surface2
    val Info: Color
        @Composable get() = LocalCFlipScheme.current.info
    val Warning: Color
        @Composable get() = LocalCFlipScheme.current.warning
    val Purple: Color
        @Composable get() = LocalCFlipScheme.current.purple
    val Cyan: Color
        @Composable get() = LocalCFlipScheme.current.cyan
    val Lime: Color
        @Composable get() = LocalCFlipScheme.current.lime
    val NavFill: Color
        @Composable get() = LocalCFlipScheme.current.navFill
    val CardDivider: Color
        @Composable get() = LocalCFlipScheme.current.cardDivider

    val AccentBrush: Brush
        @Composable get() = LocalCFlipScheme.current.accentBrush
    val HeroBrush: Brush
        @Composable get() = LocalCFlipScheme.current.heroBrush
    val BorderBrush: Brush
        @Composable get() = LocalCFlipScheme.current.borderBrush
    val Specular: Brush
        @Composable get() = LocalCFlipScheme.current.specular
    val Scrim: Brush
        @Composable get() = LocalCFlipScheme.current.scrim
    val TopGlow: Brush
        @Composable get() = LocalCFlipScheme.current.topGlow
    val ClockBrush: Brush
        @Composable get() = LocalCFlipScheme.current.clockBrush
}

/**
 * Elevated surface card — crisp tonal fill, hairline gradient border, subtle top sheen,
 * and spring pressScale when interactive. Signature preserved for existing callers.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    compact: Boolean = false,
    cornerRadius: Dp = 22.dp,
    content: @Composable () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(cornerRadius)
    val shadowColor = LocalCFlipScheme.current.shadow
    val elev = if (CFlipColors.IsDark) 6.dp else 4.dp
    var m = modifier
        .shadow(elev, shape, ambientColor = shadowColor, spotColor = shadowColor)
        .clip(shape)
        .background(CFlipColors.CardFill)
        .border(1.dp, CFlipColors.BorderBrush, shape)
    if (onClick != null) {
        m = m.pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onClick() }
    }
    Box(modifier = m) {
        Box(Modifier.matchParentSize().background(CFlipColors.Specular))
        Box(Modifier.padding(if (compact) 12.dp else 16.dp)) { content() }
    }
}

/**
 * Sleek custom-drawn Z Flip folded-phone emblem inside an emerald-cyan gradient squircle.
 * Represents the Flex Window folder silhouette without depending on raster assets.
 */
@Composable
fun CFlipBrandMark(size: Dp = 42.dp, modifier: Modifier = Modifier) {
    val iconColor = CFlipColors.AccentDark
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.30f))
            .background(CFlipColors.AccentBrush),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size * 0.62f)) {
            val w = this.size.width
            val h = this.size.height
            val stroke = (w * 0.11f).coerceAtLeast(1.8.dp.toPx())
            val pad = stroke / 2f
            // Outer compact folded chassis
            drawRoundRect(
                color = iconColor,
                topLeft = Offset(pad, pad),
                size = Size(w - stroke, h - stroke),
                cornerRadius = CornerRadius(w * 0.24f, w * 0.24f),
                style = Stroke(width = stroke),
            )
            // Dual-camera lens dots at bottom-left (Z Flip Flex Window signature)
            val lensR = w * 0.085f
            val lensY = h * 0.72f
            drawCircle(color = iconColor, radius = lensR, center = Offset(w * 0.33f, lensY))
            drawCircle(color = iconColor, radius = lensR, center = Offset(w * 0.56f, lensY))
            // Crisp Flex Window bar at top
            drawLine(
                color = iconColor,
                start = Offset(w * 0.28f, h * 0.34f),
                end = Offset(w * 0.72f, h * 0.34f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Shared sub-screen top bar: 48dp circular back button, bold title + optional subtitle,
 * and optional trailing pill/action. Replaces bare "← Quay lại" TextButtons across all screens.
 */
@Composable
fun CFlipTopBar(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(CFlipColors.Surface)
                .border(1.dp, CFlipColors.CardStroke, CircleShape)
                .pressScale(pressSource)
                .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                    hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                    onBack()
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Quay lại",
                tint = CFlipColors.TextPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = CFlipColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = CFlipColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

/** Category-coded squircle icon badge used on Bento tiles, rows, and headers. */
@Composable
fun FeatureIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    iconSize: Dp = 21.dp,
) {
    val fillAlpha = if (CFlipColors.IsDark) 0.16f else 0.12f
    val borderAlpha = if (CFlipColors.IsDark) 0.32f else 0.22f
    val shape = RoundedCornerShape(size * 0.32f)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(tint.copy(alpha = fillAlpha))
            .border(1.dp, tint.copy(alpha = borderAlpha), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/** Semantic pill badge ("Đã cấp", "Cần cấp", "Đang chạy", count chip). */
@Composable
fun StatusBadgePill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    dot: Boolean = false,
) {
    val bgAlpha = if (CFlipColors.IsDark) 0.16f else 0.11f
    val borderAlpha = if (CFlipColors.IsDark) 0.34f else 0.24f
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = bgAlpha))
            .border(1.dp, color.copy(alpha = borderAlpha), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (dot) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
        )
    }
}

/** Primary pill CTA button (emerald gradient or solid semantic color, 48dp+ touch target). */
@Composable
fun CFlipPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color = CFlipColors.AccentDark,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    val shape = RoundedCornerShape(16.dp)
    val bgMod = if (containerColor != null) {
        Modifier.background(containerColor)
    } else {
        Modifier.background(CFlipColors.AccentBrush)
    }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(bgMod)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Secondary outlined surface button (48dp+ touch target). */
@Composable
fun CFlipSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color = CFlipColors.TextPrimary,
) {
    val pressSource = remember { MutableInteractionSource() }
    val hapticView = LocalView.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(CFlipColors.Surface2)
            .border(1.dp, CFlipColors.CardStroke, shape)
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) {
                hapticView.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Unified Material3 Switch styled for both Obsidian Dark and Porcelain Light schemes. */
@Composable
fun CFlipSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = CFlipColors.AccentDark,
            checkedTrackColor = CFlipColors.Accent,
            uncheckedThumbColor = CFlipColors.TextSecondary,
            uncheckedTrackColor = CFlipColors.Surface2,
            uncheckedBorderColor = CFlipColors.CardStroke,
        ),
    )
}

/** Section label with subtle emerald lead dot. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(start = 4.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(CFlipColors.Accent)
        )
        Text(
            title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = CFlipColors.TextSecondary,
            letterSpacing = 0.8.sp,
        )
    }
}

/** Small rounded pill: icon + label, used for status facts (battery, counts). */
@Composable
fun StatusPill(icon: ImageVector?, text: String, tint: Color = CFlipColors.Accent) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(CFlipColors.Surface)
            .border(1.dp, CFlipColors.CardStroke, CircleShape)
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = CFlipColors.TextPrimary)
    }
}

/** Centred empty state: soft tinted squircle icon + title + hint. */
@Composable
fun EmptyState(icon: ImageVector, title: String, hint: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FeatureIconBadge(icon = icon, tint = CFlipColors.Accent, size = 60.dp, iconSize = 28.dp)
        Text(
            title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = CFlipColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            hint,
            fontSize = 13.sp,
            color = CFlipColors.TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

/** Shared long-press menu dialog styled to match the Obsidian/Porcelain system. */
@Composable
fun MenuDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = CFlipColors.TextPrimary,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) { content() }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text("Đóng", color = CFlipColors.TextSecondary, fontWeight = FontWeight.SemiBold) }
        },
        containerColor = CFlipColors.Surface,
        shape = RoundedCornerShape(24.dp),
    )
}

/** One menu action row: full-width, 48dp min, ripple + press scale. */
@Composable
fun MenuActionRow(
    label: String,
    color: Color = CFlipColors.TextPrimary,
    onClick: () -> Unit,
) {
    val pressSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CFlipColors.Surface2.copy(alpha = 0.55f))
            .pressScale(pressSource)
            .clickable(interactionSource = pressSource, indication = LocalIndication.current) { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

/** Current battery percent (0-100, -1 if unknown), refreshed every 30 s. */
@Composable
fun rememberBatteryPercent(): Int {
    val context = LocalContext.current
    var pct by remember { mutableStateOf(readBatteryPercent(context)) }
    LaunchedEffect(Unit) {
        while (true) { delay(30_000); pct = readBatteryPercent(context) }
    }
    return pct
}

fun readBatteryPercent(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return -1
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    return if (level >= 0 && scale > 0) level * 100 / scale else -1
}

/** True while the battery is charging or full. */
fun readBatteryCharging(context: Context): Boolean {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return false
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
}
