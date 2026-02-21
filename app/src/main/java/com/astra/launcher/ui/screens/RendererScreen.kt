package com.astra.launcher.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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

private data class RendererOption(val name: String, val description: String, val icon: ImageVector, val status: String, val color: Color)
private data class PerformancePreset(val name: String, val description: String, val icon: ImageVector, val color: Color)

@Composable
fun RendererScreen(modifier: Modifier = Modifier) {
    var selectedRenderer by remember { mutableStateOf("OpenGL") }
    var selectedPreset by remember { mutableStateOf("Balanced") }
    val renderers = remember { listOf(
        RendererOption("OpenGL", "Default OpenGL ES 3.2 renderer", Icons.Filled.ViewInAr, "Active", AstraColors.Success),
        RendererOption("Vulkan", "Experimental Vulkan backend", Icons.Filled.Bolt, "Preview", AstraColors.Warning),
        RendererOption("ANGLE", "Google ANGLE translation layer", Icons.Filled.SwapHoriz, "Stable", AstraColors.Info),
        RendererOption("Zink", "OpenGL over Vulkan via Zink", Icons.Filled.Layers, "Beta", AstraColors.Accent)
    ) }
    val presets = remember { listOf(
        PerformancePreset("Battery Saver", "Low power, 30fps cap", Icons.Filled.BatterySaver, AstraColors.Success),
        PerformancePreset("Balanced", "Optimal quality/performance", Icons.Filled.Balance, AstraColors.Primary),
        PerformancePreset("Performance", "Max FPS, reduced quality", Icons.Filled.Speed, AstraColors.Warning),
        PerformancePreset("Ultra", "Maximum everything", Icons.Filled.Whatshot, AstraColors.Error)
    ) }

    Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Renderer", style = MaterialTheme.typography.headlineLarge, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)
            Text("Select rendering backend", style = MaterialTheme.typography.bodyMedium, color = AstraColors.TextTertiary)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(renderers) { renderer ->
                    RendererCard(renderer, selectedRenderer == renderer.name) { selectedRenderer = renderer.name }
                }
            }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Performance Presets", style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    presets.forEach { preset ->
                        val selected = selectedPreset == preset.name
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(if (selected) preset.color.copy(alpha = 0.15f) else Color.Transparent)
                            .clickable { selectedPreset = preset.name }.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(preset.icon, null, tint = if (selected) preset.color else AstraColors.TextTertiary, modifier = Modifier.size(20.dp))
                            Column(Modifier.weight(1f)) {
                                Text(preset.name, style = MaterialTheme.typography.bodyMedium, color = if (selected) AstraColors.TextPrimary else AstraColors.TextSecondary, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                Text(preset.description, style = MaterialTheme.typography.labelSmall, color = AstraColors.TextTertiary)
                            }
                            if (selected) Icon(Icons.Filled.CheckCircle, null, tint = preset.color, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Render Settings", style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    var fpsLimit by remember { mutableFloatStateOf(60f) }
                    SettingSlider("FPS Limit", fpsLimit, 30f..240f, "${fpsLimit.toInt()}") { fpsLimit = it }
                    var renderScale by remember { mutableFloatStateOf(1f) }
                    SettingSlider("Render Scale", renderScale, 0.5f..2f, "%.1fx".format(renderScale)) { renderScale = it }
                    var msaa by remember { mutableStateOf(false) }
                    SettingToggle("Anti-Aliasing (MSAA)", msaa) { msaa = it }
                    var vsync by remember { mutableStateOf(true) }
                    SettingToggle("VSync", vsync) { vsync = it }
                }
            }
        }
    }
}

@Composable
private fun RendererCard(renderer: RendererOption, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(if (isSelected) AstraColors.Primary.copy(alpha = 0.12f) else AstraColors.Card, tween(200), label = "bg")
    GlassmorphicCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), cornerRadius = 16.dp, backgroundColor = bgColor,
        borderColor = if (isSelected) AstraColors.Primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(renderer.color.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Icon(renderer.icon, null, tint = renderer.color, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(renderer.name, style = MaterialTheme.typography.titleMedium, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                Text(renderer.description, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
            }
            Text(renderer.status, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = renderer.color,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(renderer.color.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 3.dp))
        }
    }
}

@Composable
private fun SettingSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, display: String, onValueChange: (Float) -> Unit) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextSecondary)
            Text(display, style = MaterialTheme.typography.bodySmall, color = AstraColors.Primary, fontWeight = FontWeight.SemiBold)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range,
            colors = SliderDefaults.colors(thumbColor = AstraColors.Primary, activeTrackColor = AstraColors.Primary, inactiveTrackColor = AstraColors.SurfaceVariant))
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextSecondary)
        Switch(checked = checked, onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AstraColors.Primary, uncheckedThumbColor = AstraColors.TextTertiary, uncheckedTrackColor = AstraColors.SurfaceVariant))
    }
}
