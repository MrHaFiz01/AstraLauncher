package com.astra.launcher.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.launcher.ui.components.GlassmorphicCard
import com.astra.launcher.ui.theme.AstraColors

private data class PluginInfo(val name: String, val description: String, val version: String, val author: String, val type: String, val enabled: Boolean = true, val fileName: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PluginsScreen(modifier: Modifier = Modifier) {
    val plugins = remember { mutableStateListOf(
        PluginInfo("Vulkan Renderer", "Experimental Vulkan rendering backend", "0.3.0", "AstraTeam", "renderer", true, "vulkan_renderer.so"),
        PluginInfo("Shader Manager", "Load and manage custom shaders", "1.2.1", "Community", "utility", true, "shader_mgr.jar"),
        PluginInfo("Dynamic Skybox", "Animated background skybox engine", "1.0.0", "AstraTeam", "background", false, "dynamic_skybox.jar"),
        PluginInfo("Performance Monitor", "Advanced FPS/RAM/CPU monitoring", "2.0.0", "Community", "utility", true, "perf_monitor.jar"),
        PluginInfo("Touch Optimizer", "Enhanced touch input handling", "1.1.0", "Community", "utility", false, "touch_opt.jar")
    ) }
    var selectedPlugin by remember { mutableStateOf<PluginInfo?>(null) }
    var filterType by remember { mutableStateOf("All") }
    val types = listOf("All", "Renderer", "Background", "Utility")

    Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(modifier = Modifier.weight(1.5f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Plugins", style = MaterialTheme.typography.headlineLarge, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)
                Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = AstraColors.Primary), shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Import", fontSize = 13.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                types.forEach { type ->
                    val selected = filterType == type
                    FilterChip(selected = selected, onClick = { filterType = type }, label = { Text(type, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AstraColors.Primary.copy(alpha = 0.3f), selectedLabelColor = AstraColors.Primary, containerColor = AstraColors.Card, labelColor = AstraColors.TextSecondary),
                        border = FilterChipDefaults.filterChipBorder(borderColor = Color.Transparent, selectedBorderColor = AstraColors.Primary.copy(alpha = 0.5f)))
                }
            }
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(plugins.filter { filterType == "All" || it.type.equals(filterType, ignoreCase = true) }) { plugin ->
                    PluginCard(plugin, selectedPlugin?.name == plugin.name, { enabled -> val idx = plugins.indexOfFirst { it.name == plugin.name }; if (idx >= 0) plugins[idx] = plugin.copy(enabled = enabled) }) { selectedPlugin = plugin }
                }
            }
        }
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            if (selectedPlugin != null) {
                val p = selectedPlugin!!
                GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(AstraColors.Primary.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Extension, null, tint = AstraColors.Primary, modifier = Modifier.size(28.dp))
                            }
                            Column { Text(p.name, style = MaterialTheme.typography.headlineSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold); Text("v${p.version} • by ${p.author}", style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary) }
                        }
                        Spacer(Modifier.height(16.dp)); Text(p.description, style = MaterialTheme.typography.bodyMedium, color = AstraColors.TextSecondary)
                        Spacer(Modifier.height(16.dp)); PluginDetailRow("Type", p.type.replaceFirstChar { it.uppercase() }); PluginDetailRow("File", p.fileName); PluginDetailRow("Status", if (p.enabled) "Enabled" else "Disabled")
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = AstraColors.Primary), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Reload", fontSize = 12.sp)
                            }
                            OutlinedButton(onClick = {}, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = AstraColors.Error), modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Delete, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Remove", fontSize = 12.sp)
                            }
                        }
                    }
                }
            } else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Outlined.Extension, null, tint = AstraColors.TextTertiary, modifier = Modifier.size(48.dp)); Spacer(Modifier.height(8.dp)); Text("Select a plugin", color = AstraColors.TextTertiary) }
            }
        }
    }
}

@Composable
private fun PluginCard(plugin: PluginInfo, isSelected: Boolean, onToggle: (Boolean) -> Unit, onClick: () -> Unit) {
    val typeColor = when (plugin.type) { "renderer" -> AstraColors.Warning; "background" -> AstraColors.Accent; else -> AstraColors.Info }
    val typeIcon = when (plugin.type) { "renderer" -> Icons.Filled.ViewInAr; "background" -> Icons.Filled.Wallpaper; else -> Icons.Filled.Build }
    GlassmorphicCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), cornerRadius = 14.dp,
        backgroundColor = if (isSelected) AstraColors.Primary.copy(alpha = 0.12f) else AstraColors.Card,
        borderColor = if (isSelected) AstraColors.Primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(typeColor.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) { Icon(typeIcon, null, tint = typeColor, modifier = Modifier.size(22.dp)) }
            Column(Modifier.weight(1f)) { Text(plugin.name, style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold); Text("v${plugin.version} • ${plugin.author}", style = MaterialTheme.typography.labelSmall, color = AstraColors.TextTertiary) }
            Switch(checked = plugin.enabled, onCheckedChange = onToggle, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AstraColors.Primary, uncheckedThumbColor = AstraColors.TextTertiary, uncheckedTrackColor = AstraColors.SurfaceVariant))
        }
    }
}

@Composable
private fun PluginDetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
