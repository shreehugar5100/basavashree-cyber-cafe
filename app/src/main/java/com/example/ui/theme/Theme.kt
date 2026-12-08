package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.model.AppLanguage
import com.example.model.AppThemeMode

@Immutable
data class BrandExtendedColors(
    val heroStart: Color,
    val heroEnd: Color,
    val heroAccent: Color,
    val heroOnSurface: Color,
    val heroOnSurfaceMuted: Color,
    val accentCardBg: Color,
    val accentCardBorder: Color,
    val whatsappBg: Color,
    val whatsappContent: Color,
    val whatsappSoftBg: Color,
    val amberAccent: Color,
    val amberSoftBg: Color,
    val amberOnSoft: Color,
    val urgentBg: Color,
    val urgentContent: Color,
    val successBg: Color,
    val successContent: Color,
    val cardBorder: Color,
    val subtleSurface: Color
)

private val ProLightExtendedColors = BrandExtendedColors(
    heroStart = ExecutiveNavy,
    heroEnd = ExecutiveNavyMid,
    heroAccent = SkyHighlight,
    heroOnSurface = PureWhite,
    heroOnSurfaceMuted = SlateMutedOnDark,
    accentCardBg = ExecutiveNavy,
    accentCardBorder = ExecutiveNavyMid,
    whatsappBg = EmeraldGreen,
    whatsappContent = PureWhite,
    whatsappSoftBg = EmeraldSoftLight,
    amberAccent = AmberUrgent,
    amberSoftBg = AmberSoftLight,
    amberOnSoft = AmberTextLight,
    urgentBg = AmberSoftLight,
    urgentContent = AmberTextLight,
    successBg = EmeraldSoftLight,
    successContent = EmeraldTextLight,
    cardBorder = ProLightBorder,
    subtleSurface = ProLightSurfaceSubtle
)

private val ProDarkExtendedColors = BrandExtendedColors(
    heroStart = ProDarkBg,
    heroEnd = ExecutiveNavyMid,
    heroAccent = SkyHighlight,
    heroOnSurface = ProDarkHeading,
    heroOnSurfaceMuted = SlateMutedOnDark,
    accentCardBg = ElectricBlueSoft,
    accentCardBorder = ExecutiveNavyMid,
    whatsappBg = EmeraldGreen,
    whatsappContent = PureWhite,
    whatsappSoftBg = EmeraldSoftDark,
    amberAccent = AmberDarkAccent,
    amberSoftBg = AmberSoftDark,
    amberOnSoft = AmberTextDark,
    urgentBg = AmberSoftDark,
    urgentContent = AmberTextDark,
    successBg = EmeraldSoftDark,
    successContent = EmeraldTextDark,
    cardBorder = ProDarkBorder,
    subtleSurface = ProDarkSurfaceSubtle
)

val LocalBrandColors = staticCompositionLocalOf { ProLightExtendedColors }

private val ProLightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = PureWhite,
    primaryContainer = RoyalBlueSoft,
    onPrimaryContainer = RoyalBlueContainerText,
    secondary = ExecutiveNavyMid,
    onSecondary = PureWhite,
    secondaryContainer = ProLightSurfaceSubtle,
    onSecondaryContainer = ExecutiveNavy,
    tertiary = EmeraldGreen,
    onTertiary = PureWhite,
    background = ProLightBg,
    onBackground = ExecutiveNavy,
    surface = ProLightSurface,
    onSurface = ExecutiveNavy,
    surfaceVariant = ProLightSurfaceSubtle,
    onSurfaceVariant = SlateTextSecondary,
    outline = ProLightBorder,
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = PureWhite
)

private val ProDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = ElectricBlueSoft,
    onPrimaryContainer = ElectricBlueContainerText,
    secondary = SkyHighlight,
    onSecondary = ProDarkBg,
    secondaryContainer = ProDarkSurfaceSubtle,
    onSecondaryContainer = ProDarkHeading,
    tertiary = EmeraldTextDark,
    onTertiary = ProDarkBg,
    background = ProDarkBg,
    onBackground = ProDarkHeading,
    surface = ProDarkSurface,
    onSurface = ProDarkHeading,
    surfaceVariant = ProDarkSurfaceSubtle,
    onSurfaceVariant = ProDarkBody,
    outline = ProDarkBorder,
    outlineVariant = Color(0xFF475569),
    error = Color(0xFFF87171),
    onError = ProDarkBg
)

@Composable
private fun animateThemeColor(target: Color): Color {
    val animated by animateColorAsState(
        targetValue = target,
        animationSpec = tween(durationMillis = 320),
        label = "themeColor"
    )
    return animated
}

@Composable
private fun animatedColorScheme(target: ColorScheme): ColorScheme = target.copy(
    primary = animateThemeColor(target.primary),
    onPrimary = animateThemeColor(target.onPrimary),
    primaryContainer = animateThemeColor(target.primaryContainer),
    onPrimaryContainer = animateThemeColor(target.onPrimaryContainer),
    secondary = animateThemeColor(target.secondary),
    secondaryContainer = animateThemeColor(target.secondaryContainer),
    onSecondaryContainer = animateThemeColor(target.onSecondaryContainer),
    background = animateThemeColor(target.background),
    onBackground = animateThemeColor(target.onBackground),
    surface = animateThemeColor(target.surface),
    onSurface = animateThemeColor(target.onSurface),
    surfaceVariant = animateThemeColor(target.surfaceVariant),
    onSurfaceVariant = animateThemeColor(target.onSurfaceVariant),
    outline = animateThemeColor(target.outline)
)

@Composable
fun BasavashreeTheme(
    language: AppLanguage = AppLanguage.EN,
    themeMode: AppThemeMode = AppThemeMode.PRO_LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == AppThemeMode.PRO_DARK
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
        }
    }

    val targetScheme = when (themeMode) {
        AppThemeMode.PRO_LIGHT -> ProLightColorScheme
        AppThemeMode.PRO_DARK -> ProDarkColorScheme
    }
    val targetExtended = when (themeMode) {
        AppThemeMode.PRO_LIGHT -> ProLightExtendedColors
        AppThemeMode.PRO_DARK -> ProDarkExtendedColors
    }

    val animatedExtended = targetExtended.copy(
        heroStart = animateThemeColor(targetExtended.heroStart),
        heroEnd = animateThemeColor(targetExtended.heroEnd),
        heroAccent = animateThemeColor(targetExtended.heroAccent),
        accentCardBg = animateThemeColor(targetExtended.accentCardBg),
        accentCardBorder = animateThemeColor(targetExtended.accentCardBorder),
        whatsappSoftBg = animateThemeColor(targetExtended.whatsappSoftBg),
        amberAccent = animateThemeColor(targetExtended.amberAccent),
        amberSoftBg = animateThemeColor(targetExtended.amberSoftBg),
        amberOnSoft = animateThemeColor(targetExtended.amberOnSoft),
        urgentBg = animateThemeColor(targetExtended.urgentBg),
        urgentContent = animateThemeColor(targetExtended.urgentContent),
        successBg = animateThemeColor(targetExtended.successBg),
        successContent = animateThemeColor(targetExtended.successContent),
        cardBorder = animateThemeColor(targetExtended.cardBorder),
        subtleSurface = animateThemeColor(targetExtended.subtleSurface)
    )

    val typography = basavashreeTypography(language)

    CompositionLocalProvider(LocalBrandColors provides animatedExtended) {
        MaterialTheme(
            colorScheme = animatedColorScheme(targetScheme),
            typography = typography,
            content = content
        )
    }
}
