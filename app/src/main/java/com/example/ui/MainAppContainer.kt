package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.EaseInOutQuad
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.SettingsInputAntenna
import androidx.compose.material.icons.filled.Power
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DreamGearsLogo
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.ConnectionScreen
import com.example.ui.screens.ControlScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ParametersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.TechDarkBg
import com.example.ui.theme.TechDarkSurface
import com.example.ui.theme.TechLightBg
import com.example.ui.theme.TechLightSurface

data class TabItem(
    val title: String,
    val icon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: BmsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val systemInDark = isSystemInDarkTheme()
    val forcedDarkTheme by viewModel.forcedDarkTheme.collectAsState()
    val isDark = forcedDarkTheme ?: systemInDark
    val showSplash by viewModel.showSplash.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()

    val screenBg = if (isDark) TechDarkBg else TechLightBg
    val headerBg = if (isDark) TechDarkSurface else TechLightSurface
    val textColor = if (isDark) Color.White else Color(0xFF111827)
    val borderColor = if (isDark) Color(0xFF1D2636) else Color(0xFFE5E7EB)

    if (showSplash) {
        SplashScreen(viewModel = viewModel)
    } else {
        val tabs = listOf(
            TabItem("Home", Icons.Default.Dashboard, "tab_home"),
            TabItem("Bluetooth/WiFi", Icons.Default.SettingsInputAntenna, "tab_connection"),
            TabItem("Control", Icons.Default.Power, "tab_control"),
            TabItem("Parameters", Icons.Default.Tune, "tab_parameters"),
            TabItem("Alerts", Icons.Default.NotificationImportant, "tab_alerts"),
            TabItem("Settings", Icons.Default.Settings, "tab_settings")
        )

        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .background(screenBg),
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            DreamGearsLogo(
                                size = 46.dp,
                                showText = false,
                                lightBackground = !isDark
                            )
                            Text(
                                text = "DREAM ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ElectricBlue,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                            Text(
                                text = "GEARS BMS",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Light,
                                color = textColor,
                                letterSpacing = 1.sp
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { viewModel.toggleTheme(systemInDark) },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("global_theme_toggle_btn")
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Global Theme Mode",
                                tint = if (isDark) NeonBlue else ElectricBlue,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = headerBg,
                        titleContentColor = textColor
                    ),
                    modifier = Modifier.border(0.dp, borderColor) // thin border below app bar
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = headerBg,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .border(1.dp, borderColor, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                    tonalElevation = 8.dp
                ) {
                    tabs.forEach { tab ->
                        val selected = currentTab == tab.title
                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.setTab(tab.title) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (tab.title == "Bluetooth/WiFi") "BT/WiFi" else tab.title,
                                    fontSize = 9.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonBlue,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = ElectricBlue,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = ElectricBlue.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(screenBg)
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        val fromIndex = tabs.indexOfFirst { it.title == initialState }
                        val toIndex = tabs.indexOfFirst { it.title == targetState }
                        val direction = if (toIndex > fromIndex) {
                            AnimatedContentTransitionScope.SlideDirection.Left
                        } else {
                            AnimatedContentTransitionScope.SlideDirection.Right
                        }
                        slideIntoContainer(
                            towards = direction,
                            animationSpec = tween(durationMillis = 350, easing = EaseInOutQuad)
                        ) togetherWith slideOutOfContainer(
                            towards = direction,
                            animationSpec = tween(durationMillis = 350, easing = EaseInOutQuad)
                        )
                    },
                    label = "tabTransition"
                ) { tab ->
                    when (tab) {
                        "Home" -> HomeScreen(
                            viewModel = viewModel,
                            onNavigateToPairing = { viewModel.setTab("Bluetooth/WiFi") }
                        )
                        "Bluetooth/WiFi" -> ConnectionScreen(viewModel = viewModel)
                        "Control" -> ControlScreen(
                            viewModel = viewModel,
                            onNavigateToPairing = { viewModel.setTab("Bluetooth/WiFi") }
                        )
                        "Parameters" -> ParametersScreen(viewModel = viewModel)
                        "Alerts" -> AlertsScreen(
                            viewModel = viewModel,
                            onNavigateToPairing = { viewModel.setTab("Bluetooth/WiFi") }
                        )
                        "Settings" -> SettingsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
