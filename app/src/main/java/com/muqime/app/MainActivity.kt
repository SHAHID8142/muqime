package com.muqime.app

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeTheme
import com.muqime.app.feature.calendar.CalendarScreen
import com.muqime.app.feature.calendar.DayPrayerPreview
import com.muqime.app.feature.learn.LearnScreen
import com.muqime.app.feature.prayertimes.PrayerCalculator
import com.muqime.app.feature.prayertimes.PrayerTimesScreen
import com.muqime.app.feature.prayertimes.PrayerTimesStore
import com.muqime.app.feature.prayertimes.formatLocalizedClockOnly
import com.muqime.app.feature.qibla.QiblaScreen
import com.muqime.app.feature.settings.SettingsScreen

private enum class MuqimeTab(
    val route: String,
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    PRAYER("prayer", "নামাজ", Icons.Rounded.AccessTimeFilled, Icons.Outlined.Schedule),
    QIBLA("qibla", "কিবলা", Icons.Rounded.Explore, Icons.Outlined.Explore),
    CALENDAR("calendar", "ক্যালেন্ডার", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    LEARN("learn", "শিখুন", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    SETTINGS("settings", "সেটিংস", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

class MainActivity : ComponentActivity() {
    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* User decision respected silently */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        maybeRequestNotificationPermission()

        setContent {
            val store = (application as MuqimeApp).prayerTimesStore
            val uiState by store.state.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (uiState.themeMode) {
                com.muqime.app.core.designsystem.ThemeMode.SYSTEM -> systemDark
                com.muqime.app.core.designsystem.ThemeMode.LIGHT -> false
                com.muqime.app.core.designsystem.ThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            MuqimeTheme(
                themeMode = uiState.themeMode,
                textSize = uiState.textSize,
                language = uiState.language,
            ) {
                MuqimeRootScaffold(store = store)
            }
        }
    }

    private fun maybeRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
private fun MuqimeRootScaffold(store: PrayerTimesStore) {
    val uiState by store.state.collectAsState()
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: MuqimeTab.PRAYER.route
    val tabHistory = remember { mutableStateListOf(MuqimeTab.PRAYER) }

    fun navigateToTab(tab: MuqimeTab, recordHistory: Boolean) {
        if (recordHistory) {
            tabHistory.remove(tab)
            tabHistory.add(tab)
        }
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Step back one previously visited tab at a time instead of jumping straight to Home.
    BackHandler(enabled = tabHistory.size > 1) {
        tabHistory.removeAt(tabHistory.lastIndex)
        val previous = tabHistory.lastOrNull() ?: MuqimeTab.PRAYER
        navigateToTab(previous, recordHistory = false)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = palette.surface,
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                NavigationBar(
                    containerColor = palette.navSurface,
                    tonalElevation = 0.dp,
                ) {
                    MuqimeTab.entries.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val tabLabel = when (tab) {
                            MuqimeTab.PRAYER -> strings.tabPrayer
                            MuqimeTab.QIBLA -> strings.tabQibla
                            MuqimeTab.CALENDAR -> strings.tabCalendar
                            MuqimeTab.LEARN -> strings.tabLearn
                            MuqimeTab.SETTINGS -> strings.tabSettings
                        }
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    navigateToTab(tab, recordHistory = true)
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tabLabel,
                                )
                            },
                            label = {
                                Text(
                                    text = tabLabel,
                                    maxLines = 1,
                                    fontSize = theme.sp(14f),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.onSurface,
                                selectedTextColor = palette.onSurface,
                                indicatorColor = palette.navIndicator,
                                unselectedIconColor = palette.mutedText,
                                unselectedTextColor = palette.mutedText,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = MuqimeTab.PRAYER.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = {
                fadeIn(tween(180)) + scaleIn(initialScale = 0.985f, animationSpec = tween(180))
            },
            exitTransition = {
                fadeOut(tween(130))
            },
        ) {
            composable(MuqimeTab.PRAYER.route) {
                PrayerTimesScreen(uiState = uiState, store = store)
            }
            composable(MuqimeTab.QIBLA.route) {
                QiblaScreen(city = uiState.city)
            }
            composable(MuqimeTab.CALENDAR.route) {
                CalendarScreen(
                    dayPrayerPreview = { date ->
                        val sched = PrayerCalculator.computeDay(
                            city = uiState.city,
                            date = date,
                            method = uiState.calcMethod,
                            madhab = uiState.asrMadhab,
                        )
                        DayPrayerPreview(
                            fajr = formatLocalizedClockOnly(sched.fajr, uiState.language),
                            sunrise = formatLocalizedClockOnly(sched.sunrise, uiState.language),
                            maghrib = formatLocalizedClockOnly(sched.maghrib, uiState.language),
                        )
                    },
                )
            }
            composable(MuqimeTab.LEARN.route) {
                LearnScreen()
            }
            composable(MuqimeTab.SETTINGS.route) {
                SettingsScreen(uiState = uiState, store = store)
            }
        }
    }
}
