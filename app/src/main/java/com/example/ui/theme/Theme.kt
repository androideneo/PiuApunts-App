package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val id: String, val label: String) {
    LIGHT("light", "Mode clar"),
    DARK("dark", "Mode fosc"),
    SYSTEM("system", "Seguir el sistema")
}

data class PiuExtraColors(
    val yellowAccent: Color,
    val yellowSoft: Color,
    val onYellowSoft: Color,
    val turquoiseSoft: Color,
    val onTurquoiseSoft: Color,
    val skySoft: Color,
    val onSkySoft: Color,
    val coralSoft: Color,
    val onCoralSoft: Color,
    val actionTeal: Color,
    val onActionTeal: Color,
    val iconAccent: Color,
    val goldAccent: Color,
    val goldSoft: Color,
    val onGoldSoft: Color,
    val cardBorder: Color,
    val isDark: Boolean,
    val reducedAnimations: Boolean,
    val mascotFrameColor: Color,
    val selectedMascotId: String = "pollibro",
    val mascotBlendColorArgb: Long = 0xFFFFFFFFL
)

val LocalPiuExtras = staticCompositionLocalOf {
    PiuExtraColors(
        yellowAccent = PiuYellow,
        yellowSoft = PiuYellowSoft,
        onYellowSoft = PiuOnYellowSoftLight,
        turquoiseSoft = PiuTurquoiseSoft,
        onTurquoiseSoft = PiuOnTurquoiseSoftLight,
        skySoft = PiuSkySoft,
        onSkySoft = PiuOnSkySoftLight,
        coralSoft = PiuCoralSoft,
        onCoralSoft = PiuOnCoralSoftLight,
        actionTeal = PiuActionTealLight,
        onActionTeal = Color.White,
        iconAccent = PiuActionTealLight,
        goldAccent = PiuGoldLight,
        goldSoft = PiuGoldSoftLight,
        onGoldSoft = PiuOnGoldSoftLight,
        cardBorder = PiuOutlineLight,
        isDark = false,
        reducedAnimations = false,
        mascotFrameColor = MascotFrameOption.CREAM.color
    )
}

val PiuShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PiuApuntsTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    accentOption: AccentOption = AccentOption.PIU_YELLOW,
    textScale: Float = 1f,
    highContrast: Boolean = false,
    reducedAnimations: Boolean = false,
    mascotFrame: MascotFrameOption = MascotFrameOption.CREAM,
    selectedMascotId: String = "pollibro",
    mascotBlendColorArgb: Long = 0xFFFFFFFFL,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentOption.darkAccent,
            onPrimary = Color(0xFF141E2B),
            primaryContainer = PiuDarkYellowSoft,
            onPrimaryContainer = PiuOnYellowSoftDark,
            secondary = PiuActionTealDark,
            onSecondary = PiuOnActionTealDark,
            secondaryContainer = PiuDarkTurquoiseSoft,
            onSecondaryContainer = PiuOnTurquoiseSoftDark,
            tertiary = Color(0xFF8AB4E8),
            onTertiary = Color(0xFF10233B),
            tertiaryContainer = PiuDarkSkySoft,
            onTertiaryContainer = PiuOnSkySoftDark,
            background = if (highContrast) Color(0xFF090E14) else PiuDarkBackground,
            onBackground = if (highContrast) Color.White else PiuDarkTextPrimary,
            surface = if (highContrast) Color(0xFF121B26) else PiuDarkSurface,
            onSurface = if (highContrast) Color.White else PiuDarkTextPrimary,
            surfaceVariant = if (highContrast) Color(0xFF223044) else PiuDarkSurfaceVariant,
            onSurfaceVariant = if (highContrast) Color(0xFFDEE6F0) else PiuDarkTextSecondary,
            outline = if (highContrast) Color(0xFF7B93B2) else PiuDarkOutline,
            outlineVariant = if (highContrast) Color(0xFF536985) else PiuDarkOutline.copy(alpha = 0.72f),
            surfaceContainerLowest = Color(0xFF0E151E),
            surfaceContainerLow = Color(0xFF16202D),
            surfaceContainer = Color(0xFF1B2635),
            surfaceContainerHigh = Color(0xFF212E40),
            surfaceContainerHighest = Color(0xFF2A394F),
            error = Color(0xFFF28B82),
            onError = Color(0xFF3E0A07),
            errorContainer = PiuDarkCoralSoft,
            onErrorContainer = PiuOnCoralSoftDark
        )
    } else {
        lightColorScheme(
            primary = if (accentOption == AccentOption.PIU_YELLOW) PiuNavy else accentOption.lightPrimary,
            onPrimary = Color.White,
            primaryContainer = PiuYellowSoft,
            onPrimaryContainer = PiuOnYellowSoftLight,
            secondary = PiuActionTealLight,
            onSecondary = Color.White,
            secondaryContainer = PiuTurquoiseSoft,
            onSecondaryContainer = PiuOnTurquoiseSoftLight,
            tertiary = PiuInfo,
            onTertiary = Color.White,
            tertiaryContainer = PiuSkySoft,
            onTertiaryContainer = PiuOnSkySoftLight,
            background = if (highContrast) Color.White else PiuWarmBackground,
            onBackground = if (highContrast) Color(0xFF0D1520) else PiuNavy,
            surface = PiuSurfaceLight,
            onSurface = if (highContrast) Color(0xFF0D1520) else PiuNavy,
            surfaceVariant = if (highContrast) Color(0xFFE6E6DD) else PiuSurfaceVariantLight,
            onSurfaceVariant = if (highContrast) Color(0xFF24303F) else PiuMutedTextLight,
            outline = if (highContrast) Color(0xFF47576B) else PiuOutlineLight,
            outlineVariant = if (highContrast) Color(0xFF6B7B8E) else PiuOutlineLight.copy(alpha = 0.8f),
            error = PiuError,
            onError = Color.White,
            errorContainer = PiuCoralSoft,
            onErrorContainer = PiuOnCoralSoftLight
        )
    }

    val extras = PiuExtraColors(
        yellowAccent = if (accentOption == AccentOption.PIU_YELLOW) PiuYellow else if (darkTheme) accentOption.darkAccent else accentOption.lightPrimary,
        yellowSoft = if (darkTheme) PiuDarkYellowSoft else PiuYellowSoft,
        onYellowSoft = if (darkTheme) PiuOnYellowSoftDark else PiuOnYellowSoftLight,
        turquoiseSoft = if (darkTheme) PiuDarkTurquoiseSoft else PiuTurquoiseSoft,
        onTurquoiseSoft = if (darkTheme) PiuOnTurquoiseSoftDark else PiuOnTurquoiseSoftLight,
        skySoft = if (darkTheme) PiuDarkSkySoft else PiuSkySoft,
        onSkySoft = if (darkTheme) PiuOnSkySoftDark else PiuOnSkySoftLight,
        coralSoft = if (darkTheme) PiuDarkCoralSoft else PiuCoralSoft,
        onCoralSoft = if (darkTheme) PiuOnCoralSoftDark else PiuOnCoralSoftLight,
        actionTeal = if (darkTheme) PiuActionTealDark else PiuActionTealLight,
        onActionTeal = if (darkTheme) PiuOnActionTealDark else Color.White,
        iconAccent = if (darkTheme) Color(0xFF6FD8C8) else PiuActionTealLight,
        goldAccent = if (darkTheme) PiuGoldDark else PiuGoldLight,
        goldSoft = if (darkTheme) PiuGoldSoftDark else PiuGoldSoftLight,
        onGoldSoft = if (darkTheme) PiuOnGoldSoftDark else PiuOnGoldSoftLight,
        cardBorder = if (darkTheme) {
            if (highContrast) Color(0xFF7B93B2) else PiuDarkOutline
        } else {
            if (highContrast) Color(0xFF47576B) else PiuOutlineLight
        },
        isDark = darkTheme,
        reducedAnimations = reducedAnimations,
        mascotFrameColor = if (darkTheme) mascotFrame.color.copy(alpha = 0.28f) else mascotFrame.color,
        selectedMascotId = selectedMascotId,
        mascotBlendColorArgb = mascotBlendColorArgb
    )

    CompositionLocalProvider(LocalPiuExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildPiuTypography(textScale),
            shapes = PiuShapes,
            content = content
        )
    }
}
