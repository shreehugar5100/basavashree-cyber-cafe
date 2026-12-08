package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Smooth staggered entrance animation (fade + gentle upward spring) for cards, hero text, and sections.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    modifier: Modifier = Modifier,
    stepDelayMillis: Long = 50L,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((index.coerceIn(0, 8) * stepDelayMillis))
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 260)) +
            slideInVertically(
                initialOffsetY = { it / 8 },
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        modifier = modifier
    ) {
        content()
    }
}

/**
 * Ambient diagonal golden-orange shimmer sweep drawn behind Hero / featured surfaces.
 * Uses drawBehind so it runs strictly in the GPU draw phase at 60fps.
 */
fun Modifier.ambientShimmerOverlay(
    shimmerColor: Color,
    durationMillis: Int = 3400
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "ambientShimmer")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerProgress"
    )

    drawBehind {
        val startX = size.width * progress
        val bandWidth = size.width * 0.45f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    shimmerColor.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                start = Offset(startX - bandWidth, 0f),
                end = Offset(startX + bandWidth, size.height)
            )
        )
    }
}

/**
 * Glowing animated border shimmer around featured cards (Daily Thought & Resume Builder spotlight).
 * Drawn directly in the GPU DrawScope with a rotating sweep gradient for smooth 60fps performance.
 */
fun Modifier.animatedGlowingBorder(
    primaryColor: Color,
    accentColor: Color,
    cornerRadius: Dp = 24.dp,
    borderWidth: Dp = 2.dp,
    durationMillis: Int = 4200
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "glowBorder")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glowBorderAngle"
    )

    drawWithContent {
        drawContent()
        val strokePx = borderWidth.toPx()
        val radiusPx = cornerRadius.toPx()
        val rad = Math.toRadians(angle.toDouble())
        val cx = size.width / 2f
        val cy = size.height / 2f
        val dx = (kotlin.math.cos(rad) * size.width * 0.65).toFloat()
        val dy = (kotlin.math.sin(rad) * size.height * 0.65).toFloat()
        val shimmerBrush = Brush.linearGradient(
            colors = listOf(
                primaryColor.copy(alpha = 0.28f),
                accentColor.copy(alpha = 0.96f),
                primaryColor.copy(alpha = 0.88f),
                primaryColor.copy(alpha = 0.22f)
            ),
            start = Offset(cx - dx, cy - dy),
            end = Offset(cx + dx, cy + dy)
        )
        drawRoundRect(
            brush = shimmerBrush,
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = strokePx)
        )
    }
}

/**
 * Gentle infinite breathing pulse value (0f..1f) for live status beacons & glowing emblems.
 */
@Composable
fun rememberPulseProgress(durationMillis: Int = 1800): Float {
    val transition = rememberInfiniteTransition(label = "pulseTransition")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseValue"
    )
    return value
}

/**
 * Gentle floating bob + ambient radial pulse glow for the custom Basavashree Cyber Cafe logo.
 * Uses graphicsLayer & drawBehind to avoid relayouts.
 */
fun Modifier.floatingLogoGlow(
    glowColor: Color,
    floatAmplitudePx: Float = 4f
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "logoFloat")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoPhase"
    )

    this
        .drawBehind {
            val radius = size.minDimension * (0.62f + 0.12f * phase)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glowColor.copy(alpha = 0.34f * (0.65f + 0.35f * phase)),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
        .graphicsLayer {
            translationY = (phase - 0.5f) * -floatAmplitudePx
            val s = 1f + 0.025f * phase
            scaleX = s
            scaleY = s
        }
}

/**
 * Subtle 3D lift/scale hover + active tap spring bounce effect for interactive cards.
 * Uses graphicsLayer for zero-jank GPU transforms.
 */
fun Modifier.interactiveLiftCard(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.972f,
    hoveredScale: Float = 1.018f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> pressedScale
            hovered -> hoveredScale
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardLiftScale"
    )

    val liftPx by animateFloatAsState(
        targetValue = when {
            pressed -> 2f
            hovered -> -6f
            else -> 0f
        },
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "cardLiftY"
    )

    val tiltX by animateFloatAsState(
        targetValue = if (hovered && !pressed) 1.4f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "cardTiltX"
    )

    graphicsLayer {
        scaleX = scale
        scaleY = scale
        translationY = liftPx
        rotationX = tiltX
        cameraDistance = 12f * density
    }
}

/**
 * Tactile spring scale press + subtle hover feedback for buttons.
 */
fun Modifier.pressBounceScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val scale by animateFloatAsState(
        targetValue = when {
            pressed -> pressedScale
            hovered -> 1.02f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "pressBounce"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Gentle pulsing micro-scale for NEW, LIVE, and urgent deadline badges.
 */
fun Modifier.pulseBadgeScale(
    enabled: Boolean = true,
    maxScale: Float = 1.045f
): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "badgePulse")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badgeScaleValue"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
