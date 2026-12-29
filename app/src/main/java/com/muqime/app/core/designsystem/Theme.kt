package com.muqime.app.core.designsystem

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

data class MuqimeThemeState(
    val palette: MuqimePalette,
    val isDark: Boolean,
    val textSize: TextSizeMode,
    val osFontScale: Float = 1f,
) {
    fun sp(baseSp: Float): TextUnit = scaledSp(baseSp, textSize)

    fun chromeSp(baseSp: Float, minFloorSp: Float = MIN_FONT_SP): TextUnit =
        scaledChromeSp(baseSp, textSize, osFontScale, minFloorSp)
}

val LocalMuqimeTheme = staticCompositionLocalOf {
    MuqimeThemeState(
        palette = LightMuqimePalette,
        isDark = false,
        textSize = TextSizeMode.DEFAULT,
    )
}

@Composable
fun MuqimeTheme(
    themeMode: ThemeMode,
    textSize: TextSizeMode,
    language: AppLanguage = AppLanguage.BN,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = if (isDark) DarkMuqimePalette else LightMuqimePalette

    // Keep system status bar & navigation bar icons crisp in both Light & Dark modes
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    // Wire ALL Material 3 roles (including secondaryContainer & surfaceContainer)
    // so Material's default purple never leaks into SegmentedButton, TimePicker, or Chips.
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onPrimary,
            primaryContainer = palette.navIndicator,
            onPrimaryContainer = palette.primary,
            secondary = palette.secondaryText,
            onSecondary = palette.surface,
            secondaryContainer = palette.navIndicator,
            onSecondaryContainer = palette.onSurface,
            tertiary = Color(0xFFF3B895),
            onTertiary = Color(0xFF2E2119),
            background = palette.surface,
            onBackground = palette.onSurface,
            surface = palette.surfaceCard,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceRecessed,
            onSurfaceVariant = palette.secondaryText,
            surfaceContainerLowest = palette.surface,
            surfaceContainerLow = palette.navSurface,
            surfaceContainer = palette.surfaceCard,
            surfaceContainerHigh = palette.surfaceRecessed,
            surfaceContainerHighest = Color(0xFF233329),
            outline = palette.mutedText,
            outlineVariant = palette.hairline,
            error = palette.destructiveInk,
        )
    } else {
        lightColorScheme(
            primary = palette.brandPine,
            onPrimary = palette.onBrandPine,
            primaryContainer = palette.navIndicator,
            onPrimaryContainer = palette.onSurface,
            secondary = palette.secondaryText,
            onSecondary = Color.White,
            secondaryContainer = palette.navIndicator,
            onSecondaryContainer = palette.onSurface,
            tertiary = palette.onBadgePeach,
            onTertiary = Color.White,
            background = palette.surface,
            onBackground = palette.onSurface,
            surface = palette.surfaceCard,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceRecessed,
            onSurfaceVariant = palette.secondaryText,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = palette.surface,
            surfaceContainer = palette.navSurface,
            surfaceContainerHigh = palette.surfaceRecessed,
            surfaceContainerHighest = palette.track,
            outline = palette.mutedText,
            outlineVariant = palette.hairline,
            error = palette.destructiveInk,
        )
    }

    val osFontScale = LocalDensity.current.fontScale
    val themeState = MuqimeThemeState(
        palette = palette,
        isDark = isDark,
        textSize = textSize,
        osFontScale = osFontScale,
    )

    val strings = if (language == AppLanguage.EN) EnStrings else BnStrings
    val baseTypo = Typography()
    fun TextStyle.withMuqimeBangla(): TextStyle = copy(
        fontFamily = MuqimeSerifBengaliFont,
        letterSpacing = 0.sp,
        platformStyle = BanglaPlatformStyle,
    )
    val muqimeTypography = Typography(
        displayLarge = baseTypo.displayLarge.withMuqimeBangla(),
        displayMedium = baseTypo.displayMedium.withMuqimeBangla(),
        displaySmall = baseTypo.displaySmall.withMuqimeBangla(),
        headlineLarge = baseTypo.headlineLarge.withMuqimeBangla(),
        headlineMedium = baseTypo.headlineMedium.withMuqimeBangla(),
        headlineSmall = baseTypo.headlineSmall.withMuqimeBangla(),
        titleLarge = baseTypo.titleLarge.withMuqimeBangla(),
        titleMedium = baseTypo.titleMedium.withMuqimeBangla(),
        titleSmall = baseTypo.titleSmall.withMuqimeBangla(),
        bodyLarge = baseTypo.bodyLarge.withMuqimeBangla(),
        bodyMedium = baseTypo.bodyMedium.withMuqimeBangla(),
        bodySmall = baseTypo.bodySmall.withMuqimeBangla(),
        labelLarge = baseTypo.labelLarge.withMuqimeBangla(),
        labelMedium = baseTypo.labelMedium.withMuqimeBangla(),
        labelSmall = baseTypo.labelSmall.withMuqimeBangla(),
    )

    CompositionLocalProvider(
        LocalMuqimeTheme provides themeState,
        LocalMuqimeStrings provides strings,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = muqimeTypography,
            content = content,
        )
    }
}
