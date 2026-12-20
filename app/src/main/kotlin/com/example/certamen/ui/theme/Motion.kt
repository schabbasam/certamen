
package com.example.certamen.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

// tween creates a type of animation that runs for a fixed time on a float value
val contentSwitch: FiniteAnimationSpec<Float> = tween(
    durationMillis = 200,
    easing = FastOutSlowInEasing,
)


