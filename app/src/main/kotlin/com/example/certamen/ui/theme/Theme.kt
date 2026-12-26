package com.example.certamen.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
    darkColorScheme(
        primary = DarkColors.primary,
        onPrimary = DarkColors.onPrimary,
        primaryContainer = DarkColors.primaryContainer,
        onPrimaryContainer = DarkColors.onPrimaryContainer,
        background = DarkColors.background,
        onBackground = DarkColors.onSurface,
        surface = DarkColors.surface,
        onSurface = DarkColors.onSurface,
        surfaceVariant = DarkColors.surfaceVariant,
        onSurfaceVariant = DarkColors.onSurfaceVariant,
        outline = DarkColors.outline,
        error = DarkColors.danger,
        onError = DarkColors.onError,
        
        // these values overwritten to to the navigation thing
        surfaceContainerLow = DarkColors.surfaceRaised,
        surfaceContainer = DarkColors.surfaceRaised,
        surfaceContainerHigh = DarkColors.surfaceRaised,
        surfaceContainerHighest = DarkColors.surfaceVariant,
        secondaryContainer = DarkColors.primaryContainer,
        onSecondaryContainer = DarkColors.onPrimaryContainer,
        outlineVariant = DarkColors.outline,
    )

private val LightColorScheme =
    lightColorScheme(
        primary = LightColors.primary,
        onPrimary = LightColors.onPrimary,
        primaryContainer = LightColors.primaryContainer,
        onPrimaryContainer = LightColors.onPrimaryContainer,
        background = LightColors.background,
        onBackground = LightColors.onSurface,
        surface = LightColors.surface,
        onSurface = LightColors.onSurface,
        surfaceVariant = LightColors.surfaceVariant,
        onSurfaceVariant = LightColors.onSurfaceVariant,
        outline = LightColors.outline,
        error = LightColors.danger,
        onError = LightColors.onError,
        
        // these values overwritten to to the navigation thing
        surfaceContainerLow = LightColors.surfaceRaised,
        surfaceContainer = LightColors.surfaceRaised,
        surfaceContainerHigh = LightColors.surfaceRaised,
        surfaceContainerHighest = LightColors.surfaceVariant,
        secondaryContainer = LightColors.primaryContainer,
        onSecondaryContainer = LightColors.onPrimaryContainer,
        outlineVariant = LightColors.outline,
    )

@Composable
fun CertamenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    // nesting the both providers like this allowes the content
    // to see both LocalCertamenColors and MaterialTheme
    CompositionLocalProvider(
        LocalCertamenColors provides if (darkTheme) DarkCertamenColors else LightCertamenColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CertamenTypography,
            shapes = CertamenShapes,
            content = content,
        )
    }
}

// this is a bundle of colors that aren't already in the material 3 ColorScheme
// the immutable tag tells the compiler that the properties won't change after construction
@Immutable
data class CertamenColors(
    val success: Color,
    val warning: Color,
    val heat: List<Color>,
)

private val LightCertamenColors =
    CertamenColors(
        LightColors.success,
        LightColors.warning,
        listOf(
            LightColors.heat0,
            LightColors.heat1,
            LightColors.heat2,
            LightColors.heat3,
            LightColors.heat4,
        ),
    )

private val DarkCertamenColors =
    CertamenColors(
        DarkColors.success,
        DarkColors.warning,
        listOf(
            DarkColors.heat0,
            DarkColors.heat1,
            DarkColors.heat2,
            DarkColors.heat3,
            DarkColors.heat4,
        ),
    )

// this is also how material 3 does their ColorScheme
// static is for performance, because it only changes if the whole theme flips
// default is the light variant
private val LocalCertamenColors = staticCompositionLocalOf { LightCertamenColors }

// this is the idiomatic way to do it
// now we can access the colors with CertamenTheme.colors
object CertamenTheme {
    val colors: CertamenColors
        @Composable @ReadOnlyComposable get() = LocalCertamenColors.current
}
