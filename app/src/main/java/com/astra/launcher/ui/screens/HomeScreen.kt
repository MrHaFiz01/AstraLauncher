package com.astra.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.launcher.ui.components.GlassmorphicCard
import com.astra.launcher.ui.components.PlayButton
import com.astra.launcher.ui.theme.AstraColors

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var selectedVersion by remember { mutableStateOf("1.20.4") }
    var isLaunching by remember { mutableStateOf(false) }

    Row(modifier = modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        // Left panel
        Column(
            modifier = Modifier.weight(1.5f).fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape)
                                .background(Brush.linearGradient(listOf(AstraColors.Primary, AstraColors.Secondary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, null, tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text("Steve", style = MaterialTheme.typography.titleMedium, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Offline Mode", style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = {}) { Icon(Icons.Outlined.Notifications, "Notifications", tint = AstraColors.TextSecondary) }
                        IconButton(onClick = {}) { Icon(Icons.Outlined.AccountCircle, "Account", tint = AstraColors.TextSecondary) }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                GlassmorphicCard(modifier = Modifier.clickable {}, cornerRadius = 24.dp) {
                    Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Inventory2, null, tint = AstraColors.Secondary, modifier = Modifier.size(18.dp))
                        Text("Minecraft $selectedVersion", color = AstraColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Icon(Icons.Filled.KeyboardArrowDown, null, tint = AstraColors.TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                PlayButton(onClick = { isLaunching = true }, isLoading = isLaunching, label = if (isLaunching) "LAUNCHING..." else "LAUNCH")
            }

            Spacer(modifier = Modifier.weight(1f))

            GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    QuickAction(Icons.Outlined.Speed, "Optimize") {}
                    QuickAction(Icons.Outlined.Build, "Java 17") {}
                    QuickAction(Icons.Outlined.Memory, "2048 MB") {}
                    QuickAction(Icons.Outlined.Gamepad, "Controls") {}
                }
            }
        }

        // Right panel
        Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GlassmorphicCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AstraColors.Success))
                        Text("Ready to Play", style = MaterialTheme.typography.titleSmall, color = AstraColors.Success)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    StatusRow("Version", selectedVersion)
                    StatusRow("Renderer", "OpenGL")
                    StatusRow("Java", "17.0.9")
                    StatusRow("Mods", "3 active")
                }
            }

            GlassmorphicCard(modifier = Modifier.fillMaxWidth().weight(1f), cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Recent Activity", style = MaterialTheme.typography.titleSmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))
                    ActivityItem("Played 1.20.4", "2 hours ago", AstraColors.Primary)
                    ActivityItem("Installed Fabric", "Yesterday", AstraColors.Secondary)
                    ActivityItem("Added 3 mods", "3 days ago", AstraColors.Accent)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Versions", "12", AstraColors.Primary, Modifier.weight(1f))
                StatCard("Mods", "7", AstraColors.Secondary, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, tint = AstraColors.Primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, color = AstraColors.TextSecondary)
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextTertiary)
        Text(value, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextPrimary, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ActivityItem(title: String, time: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = AstraColors.TextPrimary)
            Text(time, style = MaterialTheme.typography.labelSmall, color = AstraColors.TextTertiary)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassmorphicCard(modifier = modifier, cornerRadius = 12.dp) {
        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = AstraColors.TextTertiary)
        }
    }
}
