package com.astra.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.launcher.ui.components.GlassmorphicCard
import com.astra.launcher.ui.theme.AstraColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    var memoryAllocation by remember { mutableFloatStateOf(2048f) }
    var javaArgs by remember { mutableStateOf("-XX:+UseG1GC -XX:+ParallelRefProcEnabled") }
    var fpsOverlay by remember { mutableStateOf(false) }
    var debugMode by remember { mutableStateOf(false) }
    var fastLaunch by remember { mutableStateOf(true) }
    var autoRepair by remember { mutableStateOf(true) }
    var gestureShortcuts by remember { mutableStateOf(true) }
    var controllerSupport by remember { mutableStateOf(false) }

    Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Settings", style = MaterialTheme.typography.headlineLarge, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
            }
            // Memory
            item {
                SettingsSection("Memory & Performance", Icons.Filled.Memory) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Memory Allocation", style = MaterialTheme.typography.bodyMedium, color = AstraColors.TextSecondary)
                            Text("${memoryAllocation.toInt()} MB", style = MaterialTheme.typography.bodyMedium, color = AstraColors.Primary, fontWeight = FontWeight.SemiBold)
                        }
                        Slider(value = memoryAllocation, onValueChange = { memoryAllocation = it }, valueRange = 512f..8192f, steps = 14,
                            colors = SliderDefaults.colors(thumbColor = AstraColors.Primary, activeTrackColor = AstraColors.Primary, inactiveTrackColor = AstraColors.SurfaceVariant))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("512 MB", fontSize = 10.sp, color = AstraColors.TextTertiary)
                            Text("8192 MB", fontSize = 10.sp, color = AstraColors.TextTertiary)
                        }
                    }
                }
            }
            // Java args
            item {
                SettingsSection("Java Arguments", Icons.Filled.Code) {
                    Column(Modifier.padding(16.dp)) {
                        OutlinedTextField(value = javaArgs, onValueChange = { javaArgs = it }, modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AstraColors.Primary, unfocusedBorderColor = AstraColors.SurfaceVariant, cursorColor = AstraColors.Primary, focusedTextColor = AstraColors.TextPrimary, unfocusedTextColor = AstraColors.TextSecondary),
                            textStyle = MaterialTheme.typography.bodySmall, maxLines = 3)
                    }
                }
            }
            // Toggles
            item {
                SettingsSection("Features", Icons.Filled.AutoAwesome) {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        ToggleRow("FPS/RAM Overlay", "Show performance metrics in-game", fpsOverlay) { fpsOverlay = it }
                        ToggleRow("Fast Launch Mode", "Skip animations for faster startup", fastLaunch) { fastLaunch = it }
                        ToggleRow("Auto Dependency Repair", "Automatically fix missing libraries", autoRepair) { autoRepair = it }
                        ToggleRow("Gesture Shortcuts", "Swipe gestures for quick actions", gestureShortcuts) { gestureShortcuts = it }
                        ToggleRow("Controller Support", "Enable gamepad input", controllerSupport) { controllerSupport = it }
                        ToggleRow("Debug Mode", "Enable verbose logging", debugMode) { debugMode = it }
                    }
                }
            }
            // Account
            item {
                SettingsSection("Account", Icons.Filled.AccountCircle) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {}, modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = AstraColors.Primary), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Filled.Login, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Sign in with Microsoft")
                        }
                        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AstraColors.TextSecondary)) {
                            Icon(Icons.Filled.PersonOutline, null, Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Offline Mode")
                        }
                    }
                }
            }
            // Theme
            item {
                SettingsSection("Appearance", Icons.Filled.Palette) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Background Mode", style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Particles", "Gradient", "Static", "Video").forEach { mode ->
                                FilterChip(selected = mode == "Particles", onClick = {}, label = { Text(mode, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AstraColors.Primary.copy(alpha = 0.3f), selectedLabelColor = AstraColors.Primary, containerColor = AstraColors.Card, labelColor = AstraColors.TextSecondary),
                                    border = FilterChipDefaults.filterChipBorder(borderColor = Color.Transparent, selectedBorderColor = AstraColors.Primary.copy(alpha = 0.5f)))
                            }
                        }
                    }
                }
            }
            // About
            item {
                SettingsSection("About", Icons.Filled.Info) {
                    Column(Modifier.padding(16.dp)) {
                        AboutRow("App", "AstraLauncher v1.0.0")
                        AboutRow("Engine", "Astra Core 1.0")
                        AboutRow("Build", "arm64-v8a")
                        AboutRow("Min SDK", "26 (Android 8.0)")
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    GlassmorphicCard(Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
        Column {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(icon, null, tint = AstraColors.Primary, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
            }
            Divider(color = AstraColors.SurfaceVariant, thickness = 0.5.dp)
            content()
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = AstraColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = AstraColors.TextTertiary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AstraColors.Primary, uncheckedThumbColor = AstraColors.TextTertiary, uncheckedTrackColor = AstraColors.SurfaceVariant))
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
