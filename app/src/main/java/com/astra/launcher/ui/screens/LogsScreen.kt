package com.astra.launcher.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.launcher.ui.components.GlassmorphicCard
import com.astra.launcher.ui.theme.AstraColors
import kotlinx.coroutines.delay

private data class LogEntry(val timestamp: String, val level: String, val message: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(modifier: Modifier = Modifier) {
    val logs = remember { mutableStateListOf(
        LogEntry("12:00:01", "INFO", "[AstraLauncher] Initializing runtime manager..."),
        LogEntry("12:00:01", "INFO", "[RuntimeManager] Checking Java 17 runtime..."),
        LogEntry("12:00:02", "INFO", "[RuntimeManager] Java 17.0.9 found at /data/astra/runtime/java17"),
        LogEntry("12:00:02", "INFO", "[RendererManager] OpenGL ES 3.2 initialized"),
        LogEntry("12:00:03", "INFO", "[PluginManager] Loading 4 plugins..."),
        LogEntry("12:00:03", "WARN", "[PluginManager] Plugin 'dynamic_skybox.jar' is disabled"),
        LogEntry("12:00:03", "INFO", "[PluginManager] 3 plugins loaded successfully"),
        LogEntry("12:00:04", "INFO", "[GameEngine] Minecraft 1.20.4 ready"),
        LogEntry("12:00:04", "DEBUG", "[NativeLoader] Loading libgl4es.so..."),
        LogEntry("12:00:04", "INFO", "[NativeLoader] Native libraries loaded"),
        LogEntry("12:00:05", "INFO", "[DownloadManager] All assets up to date"),
        LogEntry("12:00:05", "INFO", "[AstraLauncher] Ready to launch ✓"),
    ) }
    var filterLevel by remember { mutableStateOf("All") }
    var autoScroll by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()
    val levels = listOf("All", "INFO", "WARN", "ERROR", "DEBUG")

    LaunchedEffect(autoScroll, logs.size) {
        if (autoScroll && logs.isNotEmpty()) listState.animateScrollToItem(logs.lastIndex)
    }

    Column(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Logs", style = MaterialTheme.typography.headlineLarge, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { logs.clear() }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = AstraColors.TextSecondary), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Icon(Icons.Filled.DeleteSweep, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Clear", fontSize = 12.sp)
                }
                OutlinedButton(onClick = {}, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = AstraColors.TextSecondary), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                    Icon(Icons.Filled.FileDownload, null, Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Export", fontSize = 12.sp)
                }
                IconButton(onClick = { autoScroll = !autoScroll }) {
                    Icon(if (autoScroll) Icons.Filled.VerticalAlignBottom else Icons.Outlined.VerticalAlignBottom, "Auto-scroll",
                        tint = if (autoScroll) AstraColors.Primary else AstraColors.TextTertiary)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            levels.forEach { level ->
                val selected = filterLevel == level
                FilterChip(selected = selected, onClick = { filterLevel = level }, label = { Text(level, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AstraColors.Primary.copy(alpha = 0.3f), selectedLabelColor = AstraColors.Primary, containerColor = AstraColors.Card, labelColor = AstraColors.TextSecondary),
                    border = FilterChipDefaults.filterChipBorder(borderColor = Color.Transparent, selectedBorderColor = AstraColors.Primary.copy(alpha = 0.5f)))
            }
            Spacer(Modifier.weight(1f))
            Text("${logs.size} entries", style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary, modifier = Modifier.align(Alignment.CenterVertically))
        }

        GlassmorphicCard(Modifier.fillMaxWidth().weight(1f), cornerRadius = 14.dp, backgroundColor = AstraColors.Background.copy(alpha = 0.8f)) {
            val filtered = logs.filter { filterLevel == "All" || it.level == filterLevel }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items(filtered) { log -> LogLine(log) }
            }
        }

        // Crash viewer hint
        GlassmorphicCard(Modifier.fillMaxWidth(), cornerRadius = 12.dp) {
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.BugReport, null, tint = AstraColors.Warning, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f)) {
                    Text("Crash Viewer", style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary)
                    Text("No recent crashes detected", style = MaterialTheme.typography.labelSmall, color = AstraColors.TextTertiary)
                }
                TextButton(onClick = {}) { Text("View All", color = AstraColors.Primary, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
private fun LogLine(log: LogEntry) {
    val levelColor = when (log.level) {
        "ERROR" -> AstraColors.Error; "WARN" -> AstraColors.Warning
        "DEBUG" -> AstraColors.TextTertiary; else -> AstraColors.TextSecondary
    }
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(log.timestamp, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AstraColors.TextTertiary)
        Text(log.level.padEnd(5), fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = levelColor, fontWeight = FontWeight.Bold)
        Text(log.message, fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = AstraColors.TextSecondary, maxLines = 1)
    }
}
