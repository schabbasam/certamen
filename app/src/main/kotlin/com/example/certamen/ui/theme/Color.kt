
package com.example.certamen.ui.theme

// contains colors for both light and dark mode
// just the color values

import androidx.compose.ui.graphics.Color

// the format is 0xAARRGGBB (AA is alpha/transparency)
// underscores for readability

object LightColors {
    val primary             = Color(0xFF_00506E) // actions, selections etc.
    val onPrimary           = Color(0xFF_FFFFFF) // text on primary
    val primaryContainer    = Color(0xFF_CFEAFD) // selected row or fill
    val onPrimaryContainer  = Color(0xFF_344D5C) // text on that
    val background          = Color(0xFF_F7F9FD)

    val surface             = Color(0xFF_F7F9FD) // whole screen surface
    val surfaceRaised       = Color(0xFF_FFFFFF) // cards, bars and dialogs
    val onSurface           = Color(0xFF_191C1F) // primary text
    val onSurfaceVariant    = Color(0xFF_40484E) // labels and secondary text
    
    val outline = Color(0xFF_BFC8CF)
    val success = Color(0xFF_1F6B3B) // active status and positive change
    val warning = Color(0xFF_8A5A00)
    val danger  = Color(0xFF_BA1A1A) // actual errors

    // heatmap colors (github style widget)
    val heat0   = Color(0xFF_E6E8EC)
    val heat1   = Color(0xFF_B7E3F7)
    val heat2   = Color(0xFF_5BB6DF)
    val heat3   = Color(0xFF_23759B)
    val heat4   = Color(0xFF_00506E)
}
