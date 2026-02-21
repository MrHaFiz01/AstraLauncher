package com.astra.launcher.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.launcher.ui.theme.AstraColors

@Composable
fun AstraSplashScreen(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(800),
        label = "alpha"
    )

    LaunchedEffect(Unit) { visible = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        AstraColors.PrimaryVariant.copy(alpha = 0.3f),
                        AstraColors.Background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha)
                .scale(pulseScale)
        ) {
            Text(
                text = "⬡",
                fontSize = 80.sp,
                color = AstraColors.Primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ASTRA",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = AstraColors.TextPrimary,
                letterSpacing = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "LAUNCHER",
                fontSize = 16.sp,
                fontWeight = FontWeight.Light,
                color = AstraColors.TextSecondary,
                letterSpacing = 8.sp
            )
        }
    }
}
