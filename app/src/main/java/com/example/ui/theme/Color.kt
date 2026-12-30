package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Official PiuApunts Brand Palette
val PiuWarmBackground = Color(0xFFF7F7F2)
val PiuSurfaceLight = Color(0xFFFFFFFF)
val PiuSurfaceVariantLight = Color(0xFFEEEEE6)
val PiuNavy = Color(0xFF26364A)
val PiuNavyLight = Color(0xFF3A4F6B)
val PiuYellow = Color(0xFFF5C84C)
val PiuYellowSoft = Color(0xFFFFF3C7)
val PiuYellowDark = Color(0xFF8C6600)
val PiuTurquoise = Color(0xFF55B8A7)
val PiuTurquoiseSoft = Color(0xFFDDF3EE)
val PiuTurquoiseDark = Color(0xFF1F6B5E)
val PiuSkySoft = Color(0xFFE4EEF8)
val PiuCoral = Color(0xFFE57368)
val PiuCoralSoft = Color(0xFFFCE7E5)
val PiuMutedTextLight = Color(0xFF5E6B7B)
val PiuOutlineLight = Color(0xFFD7D7CE)

// Dark Mode Palette
val PiuDarkBackground = Color(0xFF111822)
val PiuDarkSurface = Color(0xFF1B2635)
val PiuDarkSurfaceVariant = Color(0xFF243245)
val PiuDarkTextPrimary = Color(0xFFF2F3ED)
val PiuDarkTextSecondary = Color(0xFFB8C4D4)
val PiuDarkOutline = Color(0xFF3E526B)
val PiuDarkYellowSoft = Color(0xFF3E3314)
val PiuDarkTurquoiseSoft = Color(0xFF173632)
val PiuDarkSkySoft = Color(0xFF1B2F47)
val PiuDarkCoralSoft = Color(0xFF422120)

// High-Contrast Foreground Tokens for Soft Containers
val PiuOnYellowSoftLight = Color(0xFF3B2D00)
val PiuOnYellowSoftDark = Color(0xFFFFE082)
val PiuOnTurquoiseSoftLight = Color(0xFF124D42)
val PiuOnTurquoiseSoftDark = Color(0xFFA7F0E3)
val PiuOnSkySoftLight = Color(0xFF1A3554)
val PiuOnSkySoftDark = Color(0xFFB5D6FA)
val PiuOnCoralSoftLight = Color(0xFF7A1E17)
val PiuOnCoralSoftDark = Color(0xFFFFBDB6)

// High-Contrast Action Teal (WCAG AA >= 4.5:1 with foreground in both modes)
val PiuActionTealLight = Color(0xFF1F7A6A)
val PiuActionTealDark = Color(0xFF63CFC0)
val PiuOnActionTealDark = Color(0xFF0C2622)

// Premium Plan Gold Accents (for Gall plan badge)
val PiuGoldLight = Color(0xFFC98E00)
val PiuGoldDark = Color(0xFFF5C84C)
val PiuGoldSoftLight = Color(0xFFFFF0C2)
val PiuGoldSoftDark = Color(0xFF3A2E0E)
val PiuOnGoldSoftLight = Color(0xFF4F3500)
val PiuOnGoldSoftDark = Color(0xFFFFE58F)

// Status Colors
val PiuSuccess = Color(0xFF2E8B78)
val PiuWarning = Color(0xFFD9930F)
val PiuError = Color(0xFFC9443A)
val PiuInfo = Color(0xFF3B6FA8)

// Subject Distinct Accent Colors
val SubjectMath = Color(0xFF4A7DB8)
val SubjectCatalan = Color(0xFFE57368)
val SubjectSpanish = Color(0xFFE5A424)
val SubjectEnglish = Color(0xFF7B6BB8)
val SubjectSocial = Color(0xFFCC7A4E)
val SubjectBiology = Color(0xFF55B8A7)
val SubjectTech = Color(0xFF4C8E9B)
val SubjectPhysics = Color(0xFF5B6CC9)

enum class AccentOption(val id: String, val label: String, val lightPrimary: Color, val darkAccent: Color) {
    PIU_YELLOW("yellow", "Groc Piu", PiuYellow, PiuYellow),
    TURQUOISE("turquoise", "Turquesa", PiuActionTealLight, Color(0xFF6DD4C3)),
    NAVY("navy", "Blau marí", PiuNavy, Color(0xFF8AB4E8)),
    CORAL("coral", "Corall suau", Color(0xFFC94E43), Color(0xFFF2968D))
}

enum class MascotFrameOption(val id: String, val label: String, val color: Color) {
    CREAM("cream", "Crema càlid", Color(0xFFFFF6D6)),
    SKY("sky", "Blau cel", Color(0xFFE3F0FB)),
    MINT("mint", "Menta fresca", Color(0xFFDFF5EF)),
    PEACH("peach", "Préssec", Color(0xFFFFEAE2)),
    LAVENDER("lavender", "Lavanda", Color(0xFFECE7FA))
}
