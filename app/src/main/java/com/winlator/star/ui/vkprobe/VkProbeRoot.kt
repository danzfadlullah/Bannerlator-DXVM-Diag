package com.winlator.star.ui.vkprobe

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private data class VkTab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    VkTab("Overview", Icons.Filled.Home),
    VkTab("AIO", Icons.Filled.PlayArrow),
    VkTab("Logs", Icons.Filled.Article),
    VkTab("Config", Icons.Filled.Settings),
)

@Composable
fun VkProbeRoot(startRoute: String? = null, pendingRoute: String? = null) {
    VkProbeTheme {
        var selected by remember { mutableStateOf(0) }
        Scaffold(
            containerColor = VkProbeColors.Background,
            bottomBar = {
                NavigationBar(
                    containerColor = VkProbeColors.Panel.copy(alpha = 0.96f),
                    contentColor = VkProbeColors.Muted,
                ) {
                    TABS.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selected == index,
                            onClick = { selected = index },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = {
                                Text(tab.label, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = VkProbeColors.Red,
                                selectedTextColor = VkProbeColors.Red,
                                unselectedIconColor = VkProbeColors.Muted,
                                unselectedTextColor = VkProbeColors.Muted,
                                indicatorColor = VkProbeColors.Panel2,
                            ),
                        )
                    }
                }
            },
        ) { innerPadding ->
            androidx.compose.foundation.layout.Box(Modifier.padding(innerPadding)) {
                when (selected) {
                    0 -> OverviewScreen()
                    1 -> AioScreen()
                    2 -> LogsScreen()
                    3 -> ConfigScreen()
                }
            }
        }
    }
}
