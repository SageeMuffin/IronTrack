package com.irontrack.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** Durées et courbes communes : toute l'application bouge au même rythme. */
object Motion {
    const val SHORT = 180
    const val MEDIUM = 300
    const val LONG = 450

    /** Courbes « emphasized » de Material 3 : départ vif, arrivée très douce. */
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Decelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val Accelerate = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    fun <T> enter(duration: Int = MEDIUM, delay: Int = 0): FiniteAnimationSpec<T> = tween(duration, delay, Decelerate)
    fun <T> exit(duration: Int = SHORT): FiniteAnimationSpec<T> = tween(duration, 0, Accelerate)
    fun <T> standard(duration: Int = MEDIUM): FiniteAnimationSpec<T> = tween(duration, 0, Emphasized)
}

/** Légère réduction pendant l'appui : l'élément « répond » au doigt. */
fun Modifier.pressScale(interactionSource: InteractionSource, pressedScale: Float = 0.975f): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pressScale",
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}

/**
 * Progression (0 → 1) jouée une seule fois à l'arrivée sur un écran. Les éléments d'une liste s'en servent
 * avec [staggered] pour apparaître en cascade ; ceux qui arrivent plus tard par défilement sont déjà visibles.
 */
@Composable
fun rememberEntrance(durationMillis: Int = 650): () -> Float {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) { anim.animateTo(1f, tween(durationMillis)) }
    return { anim.value }
}

/** Apparition en cascade : fondu et léger glissement vers le haut, décalés selon [index]. */
fun Modifier.staggered(entrance: () -> Float, index: Int): Modifier = graphicsLayer {
    val start = index.coerceIn(0, 7) * 0.08f
    val linear = ((entrance() - start) / 0.44f).coerceIn(0f, 1f)
    val eased = 1f - (1f - linear) * (1f - linear) * (1f - linear)
    alpha = eased
    translationY = (1f - eased) * 18.dp.toPx()
}
