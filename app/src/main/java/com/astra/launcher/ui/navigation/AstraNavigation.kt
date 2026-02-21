package com.astra.launcher.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.astra.launcher.ui.screens.*
import com.astra.launcher.ui.theme.AstraColors
import com.astra.launcher.background.BackgroundEngine

enum class AstraScreen(
    val title: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    Home("Home", Icons.Outlined.Home, Icons.Filled.Home),
    Versions("Versions", Icons.Outlined.Inventory2, Icons.Filled.Inventory2),
    Renderer("Renderer", Icons.Outlined.Tune, Icons.Filled.Tune),
    Plugins("Plugins", Icons.Outlined.Extension, Icons.Filled.Extension),
    Mods("Mods", Icons.Outlined.Dashboard, Icons.Filled.Dashboard),
    Settings("Settings", Icons.Outlined.Settings, Icons.Filled.Settings),
    Logs("Logs", Icons.Outlined.Terminal, Icons.Filled.Terminal)
}

@Composable
fun AstraNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AstraScreen.Home.name

    Box(modifier = modifier.fillMaxSize()) {
        BackgroundEngine(modifier = Modifier.fillMaxSize())

        Row(modifier = Modifier.fillMaxSize()) {
            AstraSideNav(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    navController.navigate(screen.name) {
                        popUpTo(AstraScreen.Home.name) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = AstraScreen.Home.name,
                    enterTransition = {
                        fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 }
                    },
                    exitTransition = {
                        fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { -it / 4 }
                    },
                    popEnterTransition = {
                        fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 4 }
                    },
                    popExitTransition = {
                        fadeOut(tween(300)) + slideOutHorizontally(tween(300)) { it / 4 }
                    }
                ) {
                    composable(AstraScreen.Home.name) { HomeScreen() }
                    composable(AstraScreen.Versions.name) { VersionsScreen() }
                    composable(AstraScreen.Renderer.name) { RendererScreen() }
                    composable(AstraScreen.Plugins.name) { PluginsScreen() }
                    composable(AstraScreen.Mods.name) { ModsScreen() }
                    composable(AstraScreen.Settings.name) { SettingsScreen() }
                    composable(AstraScreen.Logs.name) { LogsScreen() }
                }
            }
        }
    }
}

@Composable
fun AstraSideNav(
    currentRoute: String,
    onNavigate: (AstraScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(80.dp)
            .background(AstraColors.Background.copy(alpha = 0.85f))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "⬡", fontSize = 28.sp, color = AstraColors.Primary,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            AstraScreen.entries.forEach { screen ->
                NavItem(screen = screen, selected = currentRoute == screen.name, onClick = { onNavigate(screen) })
            }
        }
        Text(text = "v1.0", fontSize = 10.sp, color = AstraColors.TextTertiary)
    }
}

@Composable
private fun NavItem(screen: AstraScreen, selected: Boolean, onClick: () -> Unit) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) AstraColors.Primary.copy(alpha = 0.2f) else Color.Transparent,
        animationSpec = tween(200), label = "navBg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) AstraColors.Primary else AstraColors.TextTertiary,
        animationSpec = tween(200), label = "navIcon"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = if (selected) screen.selectedIcon else screen.icon,
            contentDescription = screen.title, tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = screen.title, fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = iconColor, maxLines = 1
        )
    }
}
