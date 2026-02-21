package com.astra.launcher.ui.components

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.launcher.ui.theme.AstraColors
import kotlinx.coroutines.delay

@Composable
fun PerformanceOverlay(
    modifier: Modifier = Modifier,
    visible: Boolean = true
) {
    if (!visible) return

    val context = LocalContext.current
    var memInfo by remember { mutableStateOf(MemoryInfo()) }
    var fps by remember { mutableIntStateOf(0) }
    var frameCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(mi)
            val usedMem = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024)
            val totalMem = Runtime.getRuntime().maxMemory() / (1024 * 1024)
            memInfo = MemoryInfo(usedMem, totalMem, mi.availMem / (1024 * 1024))
            fps = frameCount
            frameCount = 0
            delay(1000)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16)
            frameCount++
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(AstraColors.Scrim)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            OverlayText("FPS: $fps")
            OverlayText("RAM: ${memInfo.usedMb}/${memInfo.totalMb} MB")
            OverlayText("SYS: ${memInfo.availableSystemMb} MB free")
        }
    }
}

@Composable
private fun OverlayText(text: String) {
    Text(
        text = text,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = FontFamily.Monospace,
        color = AstraColors.Secondary
    )
}

private data class MemoryInfo(
    val usedMb: Long = 0,
    val totalMb: Long = 0,
    val availableSystemMb: Long = 0
)
