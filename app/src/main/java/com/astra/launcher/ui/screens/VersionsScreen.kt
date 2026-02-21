package com.astra.launcher.ui.screens

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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

data class McVersion(
    val id: String, val type: String, val installed: Boolean = false,
    val hasForge: Boolean = false, val hasFabric: Boolean = false,
    val hasNeoForge: Boolean = false, val javaVersion: Int = 17, val releaseDate: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersionsScreen(modifier: Modifier = Modifier) {
    val versions = remember {
        listOf(
            McVersion("1.21.4", "release", true, true, true, true, 21, "2024-12"),
            McVersion("1.20.4", "release", true, true, true, false, 17, "2023-12"),
            McVersion("1.20.1", "release", true, true, true, false, 17, "2023-06"),
            McVersion("1.19.4", "release", false, true, true, false, 17, "2023-03"),
            McVersion("1.16.5", "release", true, true, true, false, 8, "2021-01"),
            McVersion("1.12.2", "release", false, true, false, false, 8, "2017-09"),
            McVersion("1.8.9", "release", false, true, false, false, 8, "2015-12"),
            McVersion("24w46a", "snapshot", false, false, false, false, 21, "2024-11"),
        )
    }

    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedVersion by remember { mutableStateOf<McVersion?>(null) }
    val filters = listOf("All", "Installed", "Release", "Snapshot")

    val filteredVersions = versions.filter { v ->
        val matchesFilter = when (selectedFilter) {
            "Installed" -> v.installed; "Release" -> v.type == "release"
            "Snapshot" -> v.type == "snapshot"; else -> true
        }
        val matchesSearch = searchQuery.isEmpty() || v.id.contains(searchQuery, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(modifier = Modifier.weight(1.5f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Versions", style = MaterialTheme.typography.headlineLarge, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)

            GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, null, tint = AstraColors.TextTertiary, modifier = Modifier.size(20.dp))
                    TextField(
                        value = searchQuery, onValueChange = { searchQuery = it },
                        placeholder = { Text("Search versions...", color = AstraColors.TextTertiary) },
                        colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent, cursorColor = AstraColors.Primary),
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEach { filter ->
                    val selected = selectedFilter == filter
                    FilterChip(selected = selected, onClick = { selectedFilter = filter }, label = { Text(filter, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AstraColors.Primary.copy(alpha = 0.3f), selectedLabelColor = AstraColors.Primary, containerColor = AstraColors.Card, labelColor = AstraColors.TextSecondary),
                        border = FilterChipDefaults.filterChipBorder(borderColor = Color.Transparent, selectedBorderColor = AstraColors.Primary.copy(alpha = 0.5f)))
                }
            }

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredVersions) { version ->
                    VersionItem(version, selectedVersion?.id == version.id) { selectedVersion = version }
                }
            }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (selectedVersion != null) VersionDetailPanel(selectedVersion!!)
            else Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Inventory2, null, tint = AstraColors.TextTertiary, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(8.dp))
                    Text("Select a version", color = AstraColors.TextTertiary)
                }
            }
        }
    }
}

@Composable
private fun VersionItem(version: McVersion, isSelected: Boolean, onClick: () -> Unit) {
    GlassmorphicCard(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick), cornerRadius = 14.dp,
        backgroundColor = if (isSelected) AstraColors.Primary.copy(alpha = 0.15f) else AstraColors.Card,
        borderColor = if (isSelected) AstraColors.Primary.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(if (version.type == "release") AstraColors.Primary.copy(alpha = 0.2f) else AstraColors.Warning.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(if (version.type == "release") Icons.Filled.Verified else Icons.Filled.Science, null, tint = if (version.type == "release") AstraColors.Primary else AstraColors.Warning, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(version.id, style = MaterialTheme.typography.titleMedium, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text("${version.type.replaceFirstChar { it.uppercase() }} • Java ${version.javaVersion}", style = MaterialTheme.typography.labelSmall, color = AstraColors.TextTertiary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (version.hasForge) LoaderBadge("F", AstraColors.Warning)
                if (version.hasFabric) LoaderBadge("Fb", AstraColors.Info)
                if (version.hasNeoForge) LoaderBadge("NF", AstraColors.Secondary)
                if (version.installed) Icon(Icons.Filled.CheckCircle, "Installed", tint = AstraColors.Success, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun LoaderBadge(label: String, color: Color) {
    Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = color,
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(color.copy(alpha = 0.15f)).padding(horizontal = 5.dp, vertical = 2.dp))
}

@Composable
private fun VersionDetailPanel(version: McVersion) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Minecraft ${version.id}", style = MaterialTheme.typography.headlineMedium, color = AstraColors.TextPrimary, fontWeight = FontWeight.Bold)
                Text("${version.type.replaceFirstChar { it.uppercase() }} • ${version.releaseDate}", style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
                Spacer(Modifier.height(16.dp))
                if (version.installed) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.CheckCircle, null, tint = AstraColors.Success, modifier = Modifier.size(16.dp))
                    Text("Installed", color = AstraColors.Success, fontSize = 13.sp)
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = {}, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = if (version.installed) AstraColors.Error.copy(alpha = 0.8f) else AstraColors.Primary),
                    shape = RoundedCornerShape(12.dp)) {
                    Icon(if (version.installed) Icons.Filled.Delete else Icons.Filled.Download, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (version.installed) "Uninstall" else "Install")
                }
            }
        }
        GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Mod Loaders", style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                LoaderOption("Forge", version.hasForge, AstraColors.Warning)
                LoaderOption("Fabric", version.hasFabric, AstraColors.Info)
                LoaderOption("NeoForge", version.hasNeoForge, AstraColors.Secondary)
            }
        }
        GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Java Runtime", style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Java ${version.javaVersion}", color = AstraColors.TextSecondary)
                    Icon(Icons.Filled.CheckCircle, null, tint = AstraColors.Success, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun LoaderOption(name: String, available: Boolean, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
            Text(name, color = AstraColors.TextSecondary)
        }
        if (available) TextButton(onClick = {}, contentPadding = PaddingValues(horizontal = 12.dp)) { Text("Install", color = color, fontSize = 12.sp) }
        else Text("N/A", color = AstraColors.TextTertiary, style = MaterialTheme.typography.bodySmall)
    }
}
