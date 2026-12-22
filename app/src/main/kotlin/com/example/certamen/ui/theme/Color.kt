package com.example.certamen.ui.theme

// contains colors for both light and dark mode
// just the color values

import androidx.compose.ui.graphics.Color

// the format is 0xAARRGGBB (AA is alpha/transparency)
// underscores for readability

object LightColors {
    val primary = Color(0xFF_00506E) // actions, selections etc.
    val onPrimary = Color(0xFF_FFFFFF) // text on primary
    val primaryContainer = Color(0xFF_CFEAFD) // selected row or fill
    val onPrimaryContainer = Color(0xFF_344D5C) // text on that
    val background = Color(0xFF_F7F9FD)

    val surface = Color(0xFF_F7F9FD) // whole screen surface
    val surfaceRaised = Color(0xFF_FFFFFF) // cards, bars and dialogs
    val surfaceVariant = Color(0xFF_E6E8EC)
    val onSurface = Color(0xFF_191C1F) // primary text
    val onSurfaceVariant = Color(0xFF_40484E) // labels and secondary text

    val outline = Color(0xFF_BFC8CF)
    val success = Color(0xFF_1F6B3B) // active status and positive change
    val warning = Color(0xFF_8A5A00)
    val danger = Color(0xFF_BA1A1A) // actual errors
    val onError = Color(0xFF_FFFFFF)

    // heatmap colors (github style widget)
    val heat0 = Color(0xFF_E6E8EC)
    val heat1 = Color(0xFF_B7E3F7)
    val heat2 = Color(0xFF_5BB6DF)
    val heat3 = Color(0xFF_23759B)
    val heat4 = Color(0xFF_00506E)
}

object DarkColors {
    val primary = Color(0xFF_87CFF9) // actions, selections etc.
    val onPrimary = Color(0xFF_00344A) // text on primary
    val primaryContainer = Color(0xFF_005C7D) // selected row or fill
    val onPrimaryContainer = Color(0xFF_F4F9FF) // text on that
    val background = Color(0xFF_101416)

    val surface = Color(0xFF_101416) // whole screen surface
    val surfaceRaised = Color(0xFF_1D2023) // cards, bars and dialogs
    val surfaceVariant = Color(0xFF_272A2D)
    val onSurface = Color(0xFF_E0E2E6) // primary text
    val onSurfaceVariant = Color(0xFF_BFC8CF) // labels and secondary text

    val outline = Color(0xFF_40484E)
    val success = Color(0xFF_7ADB9B) // active status and positive change
    val warning = Color(0xFF_FFCF70)
    val danger = Color(0xFF_FFB4AB) // actual errors
    val onError = Color(0xFF_690005)

    // heatmap colors (github style widget)
    val heat0 = Color(0xFF_272A2D)
    val heat1 = Color(0xFF_0B4A63)
    val heat2 = Color(0xFF_1B6C8E)
    val heat3 = Color(0xFF_57A9D1)
    val heat4 = Color(0xFF_B7E3F7)
}

// colors for avatars (initials)
// all variants are good backgrounds for white text
val AvatarColors: List<Color> =
    listOf(
        Color(0xFF_00506E),
        Color(0xFF_1F6B3B),
        Color(0xFF_8A5A00),
        Color(0xFF_6A3D9A),
        Color(0xFF_A23B5A),
        Color(0xFF_2E5A88),
    )
