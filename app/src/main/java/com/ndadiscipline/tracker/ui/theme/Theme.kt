package com.ndadiscipline.tracker.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.ndadiscipline.tracker.domain.model.AppThemeMode

private val TacticalDarkColorScheme = darkColorScheme(
    primary = OlivePrimary,
    onPrimary = Color(0xFF10130E),
    primaryContainer = ArmySecondary,
    onPrimaryContainer = TextPrimaryWhite,
    secondary = MutedMilitaryAccent,
    onSecondary = Color(0xFF121610),
    secondaryContainer = DarkGreenGreyElevated,
    onSecondaryContainer = TextPrimaryWhite,
    tertiary = StatusCompletedGreen,
    onTertiary = TextPrimaryWhite,
    background = CharcoalBackground,
    onBackground = TextPrimaryWhite,
    surface = CharcoalSurface,
    onSurface = TextPrimaryWhite,
    surfaceVariant = DarkGreenGreyCard,
    onSurfaceVariant = TextSecondaryLightGrey,
    outline = TacticalBorder,
    outlineVariant = Color(0xFF242C23),
    error = StatusMissedRed,
    onError = TextPrimaryWhite,
    errorContainer = StatusMissedSurface,
    onErrorContainer = Color(0xFFF6C2C2)
)

private val HighContrastCharcoalColorScheme = darkColorScheme(
    primary = MutedMilitaryAccent,
    onPrimary = Color(0xFF0A0C09),
    primaryContainer = OlivePrimaryDark,
    onPrimaryContainer = Color.White,
    secondary = OlivePrimary,
    onSecondary = Color(0xFF0A0C09),
    secondaryContainer = Color(0xFF1F261D),
    onSecondaryContainer = Color.White,
    tertiary = StatusCompletedGreen,
    onTertiary = Color.White,
    background = DeepBlackBackground,
    onBackground = Color.White,
    surface = DeepCharcoalCard,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF191F18),
    onSurfaceVariant = Color(0xFFD0D6CC),
    outline = DeepCharcoalBorder,
    outlineVariant = Color(0xFF283026),
    error = Color(0xFFE06262),
    onError = Color.White,
    errorContainer = StatusMissedSurface,
    onErrorContainer = Color(0xFFFFD1D1)
)

private val FieldLightColorScheme = lightColorScheme(
    primary = ArmySecondary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE4CE),
    onPrimaryContainer = Color(0xFF1C2412),
    secondary = OlivePrimaryDark,
    onSecondary = Color.White,
    secondaryContainer = FieldStoneSurface,
    onSecondaryContainer = FieldTextPrimary,
    tertiary = Color(0xFF2F6E36),
    onTertiary = Color.White,
    background = FieldStoneBackground,
    onBackground = FieldTextPrimary,
    surface = FieldStoneCard,
    onSurface = FieldTextPrimary,
    surfaceVariant = FieldStoneSurface,
    onSurfaceVariant = FieldTextSecondary,
    outline = FieldStoneBorder,
    outlineVariant = Color(0xFFDBE0D2),
    error = Color(0xFFB33838),
    onError = Color.White,
    errorContainer = Color(0xFFFCE4E4),
    onErrorContainer = Color(0xFF5D1818)
)

@Composable
fun NdaDisciplineTheme(
    themeMode: AppThemeMode = AppThemeMode.TACTICAL_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.TACTICAL_DARK -> TacticalDarkColorScheme
        AppThemeMode.HIGH_CONTRAST_CHARCOAL -> HighContrastCharcoalColorScheme
        AppThemeMode.FIELD_OLIVE_LIGHT -> FieldLightColorScheme
    }
    val isLight = themeMode == AppThemeMode.FIELD_OLIVE_LIGHT

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.background.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = colorScheme.surface.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = isLight
                isAppearanceLightNavigationBars = isLight
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NdaTypography,
        content = content
    )
}
