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

private data class ModInfo(val name: String, val version: String, val description: String, val loader: String, val enabled: Boolean = true, val fileName: String = "", val size: String = "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModsScreen(modifier: Modifier = Modifier) {
    val mods = remember { mutableStateListOf(
        ModInfo("Sodium", "0.5.8", "Performance optimization mod", "Fabric", true, "sodium-0.5.8.jar", "1.2 MB"),
        ModInfo("Iris Shaders", "1.6.17", "Shader pack loader for Fabric", "Fabric", true, "iris-1.6.17.jar", "2.1 MB"),
        ModInfo("Fabric API", "0.92.0", "Essential hooks for Fabric mods", "Fabric", true, "fabric-api-0.92.0.jar", "3.5 MB"),
        ModInfo("Lithium", "0.12.1", "Server-side performance mod", "Fabric", true, "lithium-0.12.1.jar", "0.8 MB"),
        ModInfo("Mod Menu", "9.0.0", "In-game mod configuration menu", "Fabric", false, "modmenu-9.0.0.jar", "0.5 MB"),
        ModInfo("OptiFine", "HD U I7", "Optimization and shader support", "Forge", true, "optifine-hd-u-i7.jar", "6.2 MB"),
        ModInfo("JEI", "15.3.0", "Just Enough Items - recipe viewer", "Forge", false, "jei-15.3.0.jar", "1.8 MB")
    ) }
    var selectedMod by remember { mutableStateOf<ModInfo?>(null) }
    var filterLoader by remember { mutableStateOf("All") }

    Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(Modifier.weight(1.5f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Mods", style = MaterialTheme.typography.headlineLarge, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = {}, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = AstraColors.TextSecondary), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                        Icon(Icons.Filled.FolderOpen, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Open Folder", fontSize = 12.sp)
                    }
                    Button(onClick = {}, colors = ButtonDefaults.buttonColors(containerColor = AstraColors.Primary), shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                        Icon(Icons.Filled.Add, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Import", fontSize = 12.sp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Fabric", "Forge").forEach { loader ->
                    val selected = filterLoader == loader
                    FilterChip(selected = selected, onClick = { filterLoader = loader }, label = { Text(loader, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AstraColors.Primary.copy(alpha = 0.3f), selectedLabelColor = AstraColors.Primary, containerColor = AstraColors.Card, labelColor = AstraColors.TextSecondary),
                        border = FilterChipDefaults.filterChipBorder(borderColor = Color.Transparent, selectedBorderColor = AstraColors.Primary.copy(alpha = 0.5f)))
                }
                Spacer(Modifier.weight(1f))
                Text("${mods.count { it.enabled }} active / ${mods.size} total", style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary, modifier = Modifier.align(Alignment.CenterVertically))
            }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(mods.filter { filterLoader == "All" || it.loader == filterLoader }) { mod ->
                    ModCard(mod, selectedMod?.name == mod.name, { enabled -> val i = mods.indexOfFirst { it.name == mod.name }; if (i >= 0) mods[i] = mod.copy(enabled = enabled) }) { selectedMod = mod }
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight()) {
            if (selectedMod != null) { val m = selectedMod!!
                GlassmorphicCard(Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    Column(Modifier.padding(20.dp)) {
                        Text(m.name, style = MaterialTheme.typography.headlineSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)
                        Text("v${m.version}", style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
                        Spacer(Modifier.height(16.dp)); Text(m.description, style = MaterialTheme.typography.bodyMedium, color = AstraColors.TextSecondary)
                        Spacer(Modifier.height(16.dp)); ModDetailRow("Loader", m.loader); ModDetailRow("File", m.fileName); ModDetailRow("Size", m.size)
                        Spacer(Modifier.height(16.dp))
                        OutlinedButton(onClick = {}, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = AstraColors.Error), modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Delete, null, Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text("Remove Mod")
                        }
                    }
                }
            } else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Outlined.Dashboard, null, tint = AstraColors.TextTertiary, modifier = Modifier.size(48.dp)); Spacer(Modifier.height(8.dp)); Text("Select a mod", color = AstraColors.TextTertiary) }
            }
        }
    }
}

@Composable
private fun ModCard(mod: ModInfo, isSelected: Boolean, onToggle: (Boolean) -> Unit, onClick: () -> Unit) {
    val loaderColor = if (mod.loader == "Fabric") AstraColors.Info else AstraColors.Warning
    GlassmorphicCard(Modifier.fillMaxWidth().clickable(onClick = onClick), cornerRadius = 14.dp,
        backgroundColor = if (isSelected) AstraColors.Primary.copy(alpha = 0.12f) else AstraColors.Card,
        borderColor = if (isSelected) AstraColors.Primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(loaderColor.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Dashboard, null, tint = loaderColor, modifier = Modifier.size(22.dp)) }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(mod.name, style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(mod.loader, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = loaderColor, modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(loaderColor.copy(alpha = 0.12f)).padding(horizontal = 5.dp, vertical = 1.dp))
                }
                Text("v${mod.version} • ${mod.size}", style = MaterialTheme.typography.labelSmall, color = AstraColors.TextTertiary)
            }
            Switch(checked = mod.enabled, onCheckedChange = onToggle, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AstraColors.Primary, uncheckedThumbColor = AstraColors.TextTertiary, uncheckedTrackColor = AstraColors.SurfaceVariant))
        }
    }
}

@Composable
private fun ModDetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}
