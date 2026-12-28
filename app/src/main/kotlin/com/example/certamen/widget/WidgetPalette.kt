package com.example.certamen.widget

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.certamen.data.WidgetStyle

// the color values will be saved as hex values (in Longs)
data class WidgetPalette(
    val card: Long,
    val text: Long,
    val muted: Long,
    val heat: List<Long>,
    val cardCorner: Dp,
    val cellCorner: Dp,
)

private val ExpressivePalette =
    WidgetPalette(
        card = 0xFF101416,
        text = 0xFFE0E2E6,
        muted = 0xFFBFC8CF,
        heat =
            listOf(
                0xFF272A2D, // level 0
                0xFF123B52, // level 1
                0xFF15506D, // level 2
                0xFF17678A, // level 3
                0xFF1C80A8, // level 4
                0xFF289BC7, // level 5
                0xFF46B4DB, // level 6
                0xFF70C9E8, // level 7
                0xFFA0DDF3, // level 8
                0xFFD8F3FD, // level 9
            ),
        cardCorner = 24.dp,
        cellCorner = 3.dp,
    )

private val NothingPalette =
    WidgetPalette(
        card = 0xFF000000,
        text = 0xFFFFFFFF,
        muted = 0xFF9A9A9A,
        heat =
            listOf(
                0xFF1C1C1C, // level 0
                0xFF303030, // level 1
                0xFF444444, // level 2
                0xFF595959, // level 3
                0xFF707070, // level 4
                0xFF888888, // level 5
                0xFFA0A0A0, // level 6
                0xFFB8B8B8, // level 7
                0xFFD2D2D2, // level 8
                0xFFFFFFFF, // level 9
            ),
        cardCorner = 28.dp,
        cellCorner = 6.dp,
    )

fun paletteFor(style: WidgetStyle): WidgetPalette =
    when (style) {
        WidgetStyle.Expressive -> ExpressivePalette
        WidgetStyle.Nothing -> NothingPalette
    }
