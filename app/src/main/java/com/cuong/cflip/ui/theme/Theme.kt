package com.cuong.cflip.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.cuong.cflip.ui.CFlipColors
import com.cuong.cflip.ui.LocalCFlipScheme

private val CFlipTypography = Typography(
    headlineLarge = TextStyle(fontSize = 48.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp),
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 21.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 17.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun CFlipTheme(content: @Composable () -> Unit) {
    val scheme = LocalCFlipScheme.current
    val colorScheme = if (scheme.isDark) {
        darkColorScheme(
            primary = CFlipColors.Accent,
            onPrimary = CFlipColors.AccentDark,
            primaryContainer = CFlipColors.AccentDeep,
            onPrimaryContainer = CFlipColors.Accent,
            secondary = CFlipColors.Cyan,
            tertiary = CFlipColors.Info,
            background = CFlipColors.Bg,
            onBackground = CFlipColors.TextPrimary,
            surface = CFlipColors.Surface,
            onSurface = CFlipColors.TextPrimary,
            surfaceVariant = CFlipColors.Surface2,
            onSurfaceVariant = CFlipColors.TextSecondary,
            outline = CFlipColors.CardStroke,
            error = CFlipColors.Danger,
        )
    } else {
        lightColorScheme(
            primary = CFlipColors.Accent,
            onPrimary = CFlipColors.AccentDark,
            primaryContainer = CFlipColors.AccentDeep,
            onPrimaryContainer = CFlipColors.Accent,
            secondary = CFlipColors.Cyan,
            tertiary = CFlipColors.Info,
            background = CFlipColors.Bg,
            onBackground = CFlipColors.TextPrimary,
            surface = CFlipColors.Surface,
            onSurface = CFlipColors.TextPrimary,
            surfaceVariant = CFlipColors.Surface2,
            onSurfaceVariant = CFlipColors.TextSecondary,
            outline = CFlipColors.CardStroke,
            error = CFlipColors.Danger,
        )
    }
    MaterialTheme(colorScheme = colorScheme, typography = CFlipTypography, content = content)
}
