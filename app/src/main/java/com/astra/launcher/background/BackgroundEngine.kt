package com.astra.launcher.background

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.astra.launcher.ui.theme.AstraColors
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random

enum class BackgroundMode {
    GRADIENT, PARTICLES, STATIC_IMAGE, VIDEO, LIVE_WALLPAPER
}

@Composable
fun BackgroundEngine(
    modifier: Modifier = Modifier,
    mode: BackgroundMode = BackgroundMode.PARTICLES
) {
    when (mode) {
        BackgroundMode.GRADIENT -> AnimatedGradientBackground(modifier)
        BackgroundMode.PARTICLES -> ParticleBackground(modifier)
        BackgroundMode.STATIC_IMAGE -> StaticBackground(modifier)
        BackgroundMode.VIDEO -> StaticBackground(modifier)
        BackgroundMode.LIVE_WALLPAPER -> AnimatedGradientBackground(modifier)
    }
}

@Composable
fun AnimatedGradientBackground(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "gradientOffset"
    )

    val color1 = lerp(AstraColors.Background, AstraColors.PrimaryVariant.copy(alpha = 0.3f), offset)
    val color2 = lerp(AstraColors.BackgroundVariant, AstraColors.SecondaryVariant.copy(alpha = 0.2f), 1f - offset)

    Box(
        modifier = modifier.fillMaxSize().background(
            Brush.linearGradient(
                colors = listOf(color1, AstraColors.Background, color2),
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        )
    )
}

@Composable
fun ParticleBackground(modifier: Modifier = Modifier) {
    val particles = remember { List(60) { Particle.random() } }
    var tick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) { delay(16); tick++ }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedGradientBackground(Modifier.fillMaxSize())
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            particles.forEach { p ->
                val time = tick * 0.01f
                val x = ((p.x + sin(time * p.speedX + p.phase) * 0.1f) * w) % w
                val y = ((p.y + cos(time * p.speedY + p.phase) * 0.1f) * h) % h
                val alpha = (sin(time * p.pulseSpeed + p.phase) * 0.3f + 0.5f).coerceIn(0.1f, 0.8f)
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = p.size,
                    center = Offset(x.coerceIn(0f, w), y.coerceIn(0f, h))
                )
            }
            for (i in particles.indices) {
                for (j in (i + 1) until particles.size) {
                    val time = tick * 0.01f
                    val x1 = ((particles[i].x + sin(time * particles[i].speedX + particles[i].phase) * 0.1f) * w) % w
                    val y1 = ((particles[i].y + cos(time * particles[i].speedY + particles[i].phase) * 0.1f) * h) % h
                    val x2 = ((particles[j].x + sin(time * particles[j].speedX + particles[j].phase) * 0.1f) * w) % w
                    val y2 = ((particles[j].y + cos(time * particles[j].speedY + particles[j].phase) * 0.1f) * h) % h
                    val dist = sqrt((x2 - x1).pow(2) + (y2 - y1).pow(2))
                    if (dist < 200f) {
                        drawLine(
                            color = AstraColors.Primary.copy(alpha = ((1f - dist / 200f) * 0.15f).coerceIn(0f, 0.15f)),
                            start = Offset(x1.coerceIn(0f, w), y1.coerceIn(0f, h)),
                            end = Offset(x2.coerceIn(0f, w), y2.coerceIn(0f, h)),
                            strokeWidth = 1f
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StaticBackground(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().background(AstraColors.Background))
}

private data class Particle(
    val x: Float, val y: Float, val size: Float,
    val speedX: Float, val speedY: Float, val phase: Float,
    val pulseSpeed: Float, val color: Color
) {
    companion object {
        private val colors = listOf(AstraColors.Primary, AstraColors.Secondary, AstraColors.Accent, Color.White)
        fun random() = Particle(
            x = Random.nextFloat(), y = Random.nextFloat(),
            size = Random.nextFloat() * 3f + 1f,
            speedX = Random.nextFloat() * 0.5f + 0.1f,
            speedY = Random.nextFloat() * 0.5f + 0.1f,
            phase = Random.nextFloat() * PI.toFloat() * 2f,
            pulseSpeed = Random.nextFloat() * 0.5f + 0.3f,
            color = colors.random()
        )
    }
}

private fun lerp(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t
)
