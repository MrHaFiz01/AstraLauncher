package com.astra.launcher.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.astra.launcher.ui.theme.AstraColors

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    backgroundColor: Color = AstraColors.Card,
    borderColor: Color = Color.White.copy(alpha = 0.15f),
    borderWidth: Dp = 1.dp,
    glowColor: Color = AstraColors.GlowPrimary,
    enableGlow: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .then(
                if (enableGlow) {
                    Modifier.background(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor, Color.Transparent),
                        )
                    )
                } else Modifier
            )
            .background(backgroundColor, shape)
            .border(borderWidth, borderColor, shape)
            .padding(0.dp),
        content = content
    )
}

@Composable
fun GlassmorphicSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    GlassmorphicCard(
        modifier = modifier,
        cornerRadius = cornerRadius,
        backgroundColor = AstraColors.Surface.copy(alpha = 0.7f),
        borderColor = Color.White.copy(alpha = 0.1f),
        content = content
    )
}

@Composable
fun AnimatedGlowCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    GlassmorphicCard(
        modifier = modifier,
        cornerRadius = cornerRadius,
        enableGlow = true,
        glowColor = AstraColors.GlowPrimary.copy(alpha = glowAlpha),
        content = content
    )
}
