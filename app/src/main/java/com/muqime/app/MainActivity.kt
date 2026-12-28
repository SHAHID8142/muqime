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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeTheme
import com.muqime.app.core.designsystem.ThemeMode
import com.muqime.app.feature.calendar.CalendarScreen
import com.muqime.app.feature.calendar.DayPrayerPreview
import com.muqime.app.feature.home.HomeDashboardState
import com.muqime.app.feature.home.HomeScreen
import com.muqime.app.feature.learn.LearnCategory
import com.muqime.app.feature.learn.LearnHubScreen
import com.muqime.app.feature.learn.LearnLessonPlayerScreen
import com.muqime.app.feature.learn.LearnProgressStore
import com.muqime.app.feature.learn.LearnQuizScreen
import com.muqime.app.feature.learn.SalahContentRepository
import com.muqime.app.feature.learn.SalahCurriculum
import com.muqime.app.feature.more.MoreScreen
import com.muqime.app.feature.more.MoreScreenState
import com.muqime.app.feature.prayertimes.CityPickerSheet
import com.muqime.app.feature.prayertimes.PrayerCalculator
import com.muqime.app.feature.prayertimes.PrayerKey
import com.muqime.app.feature.prayertimes.PrayerTimesScreen
import com.muqime.app.feature.prayertimes.PrayerTimesStore
import com.muqime.app.feature.prayertimes.formatLocalizedClockOnly
import com.muqime.app.feature.prayertimes.formatLocalizedCountdown
import com.muqime.app.feature.prayertimes.formatLocalizedHijriDate
import com.muqime.app.feature.prayertimes.formatLocalizedSecondaryDates
import com.muqime.app.feature.prayertimes.formatLocalizedTime
import com.muqime.app.feature.qibla.QiblaCalculator
import com.muqime.app.feature.qibla.QiblaScreen
import com.muqime.app.feature.settings.SettingsScreen
import java.time.ZoneId
import kotlin.math.roundToInt

private enum class MuqimeTab(
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", Icons.Rounded.Home, Icons.Outlined.Home),
    PRAYER("prayer", Icons.Rounded.AccessTimeFilled, Icons.Outlined.Schedule),
    LEARN("learn", Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    MORE("more", Icons.Rounded.GridView, Icons.Outlined.GridView),
}

private object MuqimeChildRoutes {
    const val TABS = "tabs"
    const val QIBLA = "qibla"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"
    const val LEARN_LESSON_PATTERN = "learn_lesson/{lessonId}/{stepIndex}"
    const val LEARN_QUIZ_PATTERN = "learn_quiz/{unitId}"

    fun learnLesson(lessonId: String, stepIndex: Int = 0): String = "learn_lesson/$lessonId/$stepIndex"
    fun learnQuiz(unitId: String): String = "learn_quiz/$unitId"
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
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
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
    val context = LocalContext.current
    val uiState by store.state.collectAsState()
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val rootNavController = rememberNavController()
    val tabsNavController = rememberNavController()
    val rootBackEntry by rootNavController.currentBackStackEntryAsState()
    val tabsBackEntry by tabsNavController.currentBackStackEntryAsState()
    val currentRootRoute = rootBackEntry?.destination?.route ?: MuqimeChildRoutes.TABS
    val currentTabRoute = tabsBackEntry?.destination?.route ?: MuqimeTab.HOME.route

    val tabHistory = remember { mutableStateListOf(MuqimeTab.HOME) }
    var showHomeCityPicker by remember { mutableStateOf(false) }

    // Hoisted Learn category & per-category LazyListStates so scroll & tab survive Back navigation and tab switches!
    var learnCategory by rememberSaveable { mutableStateOf(LearnCategory.ALL) }
    val learnListStates = remember {
        LearnCategory.entries.associateWith { LazyListState() }
    }
    var learnProgressVersion by remember { mutableIntStateOf(0) }

    val progressStore = remember(context) { LearnProgressStore(context) }
    val curriculum = remember(context) {
        runCatching { SalahContentRepository.loadFromAssets(context) }.getOrNull()
    }

    fun navigateToTab(tab: MuqimeTab, recordHistory: Boolean) {
        if (recordHistory) {
            tabHistory.remove(tab)
            tabHistory.add(tab)
        }
        tabsNavController.navigate(tab.route) {
            popUpTo(tabsNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openLearnCategory(cat: LearnCategory) {
        learnCategory = cat
        navigateToTab(MuqimeTab.LEARN, recordHistory = true)
    }

    // Only intercept Back on top-level non-Home tabs; pushed child routes pop cleanly on rootNavController!
    BackHandler(enabled = currentRootRoute == MuqimeChildRoutes.TABS && tabHistory.size > 1) {
        tabHistory.removeAt(tabHistory.lastIndex)
        val previous = tabHistory.lastOrNull() ?: MuqimeTab.HOME
        navigateToTab(previous, recordHistory = false)
    }

    val zoneId = ZoneId.systemDefault()
    val today = uiState.now.atZone(zoneId).toLocalDate()
    val isBn = strings.lang == AppLanguage.BN
    val cityDisplay = if (isBn) {
        uiState.city.nameBn
    } else {
        uiState.city.id.replace("_", " ").replaceFirstChar { it.uppercase() }
    }
    val qiblaBearing = remember(uiState.city.latitude, uiState.city.longitude) {
        QiblaCalculator.bearingDegrees(uiState.city.latitude, uiState.city.longitude)
    }
    val qiblaDegLabel = QiblaCalculator.toLocalizedInteger(qiblaBearing.roundToInt(), strings.lang)
    val qiblaCardinal = QiblaCalculator.cardinalLabel(qiblaBearing, strings.lang)
    val qiblaSummary = "$qiblaDegLabel° $qiblaCardinal"

    val hijriDate = formatLocalizedHijriDate(today, strings.lang)
    val secondaryDates = formatLocalizedSecondaryDates(uiState.now.atZone(zoneId), strings.lang)

    // Root NavHost keeps "tabs" bottomBar height 100% frozen when child screens push/pop -> zero scroll drift!
    NavHost(
        navController = rootNavController,
        startDestination = MuqimeChildRoutes.TABS,
        modifier = Modifier.fillMaxSize(),
        enterTransition = {
            slideInHorizontally(tween(220)) { it / 5 } + fadeIn(tween(180))
        },
        exitTransition = {
            fadeOut(tween(160))
        },
        popEnterTransition = {
            fadeIn(tween(180))
        },
        popExitTransition = {
            slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(150))
        },
    ) {
        composable(MuqimeChildRoutes.TABS) {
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
                                val selected = currentTabRoute == tab.route
                                val tabLabel = when (tab) {
                                    MuqimeTab.HOME -> strings.tabHome
                                    MuqimeTab.PRAYER -> strings.tabPrayer
                                    MuqimeTab.LEARN -> strings.tabLearn
                                    MuqimeTab.MORE -> strings.tabMore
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
                    navController = tabsNavController,
                    startDestination = MuqimeTab.HOME.route,
                    modifier = Modifier.padding(innerPadding),
                    enterTransition = {
                        fadeIn(tween(180)) + scaleIn(initialScale = 0.985f, animationSpec = tween(180))
                    },
                    exitTransition = {
                        fadeOut(tween(130))
                    },
                ) {
                    composable(MuqimeTab.HOME.route) {
                        val homeState = buildHomeDashboardState(
                            uiState = uiState,
                            strings = strings,
                            hijriDate = hijriDate,
                            secondaryDates = secondaryDates,
                            cityDisplay = cityDisplay,
                            qiblaSummary = qiblaSummary,
                            zoneId = zoneId,
                            curriculum = curriculum,
                            completedIds = remember(learnProgressVersion) { progressStore.completedLessonIds() },
                        )
                        HomeScreen(
                            state = homeState,
                            onPickCity = { showHomeCityPicker = true },
                            onOpenSettings = { rootNavController.navigate(MuqimeChildRoutes.SETTINGS) },
                            onOpenPrayers = { navigateToTab(MuqimeTab.PRAYER, recordHistory = true) },
                            onOpenQibla = { rootNavController.navigate(MuqimeChildRoutes.QIBLA) },
                            onOpenCalendar = { rootNavController.navigate(MuqimeChildRoutes.CALENDAR) },
                            onOpenLearn = { navigateToTab(MuqimeTab.LEARN, recordHistory = true) },
                            onOpenSurahLibrary = { openLearnCategory(LearnCategory.SURAH) },
                            onOpenDuaLibrary = { openLearnCategory(LearnCategory.DUA) },
                            onOpenNextLesson = { lessonId ->
                                rootNavController.navigate(MuqimeChildRoutes.learnLesson(lessonId, 0))
                            },
                        )
                    }

                    composable(MuqimeTab.PRAYER.route) {
                        PrayerTimesScreen(uiState = uiState, store = store)
                    }

                    composable(MuqimeTab.LEARN.route) {
                        LearnHubScreen(
                            curriculum = curriculum,
                            selectedCategory = learnCategory,
                            onSelectCategory = { learnCategory = it },
                            listStates = learnListStates,
                            progressVersion = learnProgressVersion,
                            onOpenLesson = { lessonId, stepIndex ->
                                rootNavController.navigate(MuqimeChildRoutes.learnLesson(lessonId, stepIndex))
                            },
                            onOpenQuiz = { unitId ->
                                rootNavController.navigate(MuqimeChildRoutes.learnQuiz(unitId))
                            },
                        )
                    }

                    composable(MuqimeTab.MORE.route) {
                        val themeLabel = when (uiState.themeMode) {
                            ThemeMode.SYSTEM -> strings.themeSystem
                            ThemeMode.LIGHT -> strings.themeLight
                            ThemeMode.DARK -> strings.themeDark
                        }
                        val settingsSummary = "${uiState.language.labelNative} · $themeLabel · ${strings.madhabTitle(uiState.asrMadhab)}"
                        MoreScreen(
                            state = MoreScreenState(
                                cityDisplay = cityDisplay,
                                hijriDate = hijriDate,
                                qiblaSummary = "$qiblaSummary · $cityDisplay",
                                settingsSummary = settingsSummary,
                                versionLabel = "v${BuildConfig.VERSION_NAME}",
                            ),
                            onOpenQibla = { rootNavController.navigate(MuqimeChildRoutes.QIBLA) },
                            onOpenCalendar = { rootNavController.navigate(MuqimeChildRoutes.CALENDAR) },
                            onOpenSurahLibrary = { openLearnCategory(LearnCategory.SURAH) },
                            onOpenDuaLibrary = { openLearnCategory(LearnCategory.DUA) },
                            onOpenWuduCourse = { openLearnCategory(LearnCategory.WUDU) },
                            onOpenSettings = { rootNavController.navigate(MuqimeChildRoutes.SETTINGS) },
                        )
                    }
                }
            }
        }

        // Pushed Child Screens (Full-screen SafeDrawing Scaffold + Shared-Axis Slide)
        composable(MuqimeChildRoutes.QIBLA) {
            Scaffold(
                containerColor = palette.surface,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                QiblaScreen(
                    city = uiState.city,
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.padding(childPadding),
                )
            }
        }

        composable(MuqimeChildRoutes.CALENDAR) {
            Scaffold(
                containerColor = palette.surface,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                CalendarScreen(
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.padding(childPadding),
                    dayPrayerPreview = { date ->
                        val sched = PrayerCalculator.computeDay(
                            city = uiState.city,
                            date = date,
                            method = uiState.calcMethod,
                            madhab = uiState.asrMadhab,
                        )
                        DayPrayerPreview(
                            fajr = formatLocalizedClockOnly(sched.fajr, strings.lang, zoneId),
                            sunrise = formatLocalizedClockOnly(sched.sunrise, strings.lang, zoneId),
                            maghrib = formatLocalizedClockOnly(sched.maghrib, strings.lang, zoneId),
                        )
                    },
                )
            }
        }

        composable(MuqimeChildRoutes.SETTINGS) {
            Scaffold(
                containerColor = palette.surface,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                SettingsScreen(
                    uiState = uiState,
                    store = store,
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.padding(childPadding),
                )
            }
        }

        composable(
            route = MuqimeChildRoutes.LEARN_LESSON_PATTERN,
            arguments = listOf(
                navArgument("lessonId") { type = NavType.StringType },
                navArgument("stepIndex") { type = NavType.IntType; defaultValue = 0 },
            ),
        ) { entry ->
            val lessonId = entry.arguments?.getString("lessonId").orEmpty()
            val stepIndex = entry.arguments?.getInt("stepIndex") ?: 0
            Scaffold(
                containerColor = palette.surface,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                LearnLessonPlayerScreen(
                    lessonId = lessonId,
                    initialStep = stepIndex,
                    onBack = { rootNavController.popBackStack() },
                    onProgressChanged = { learnProgressVersion++ },
                    modifier = Modifier.padding(childPadding),
                )
            }
        }

        composable(
            route = MuqimeChildRoutes.LEARN_QUIZ_PATTERN,
            arguments = listOf(navArgument("unitId") { type = NavType.StringType }),
        ) { entry ->
            val unitId = entry.arguments?.getString("unitId").orEmpty()
            Scaffold(
                containerColor = palette.surface,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                LearnQuizScreen(
                    unitId = unitId,
                    onBack = { rootNavController.popBackStack() },
                    onProgressChanged = { learnProgressVersion++ },
                    modifier = Modifier.padding(childPadding),
                )
            }
        }
    }

    if (showHomeCityPicker) {
        CityPickerSheet(
            currentCity = uiState.city,
            onSelectCity = {
                store.setCity(it)
                showHomeCityPicker = false
            },
            onDismiss = { showHomeCityPicker = false },
        )
    }
}

private fun buildHomeDashboardState(
    uiState: com.muqime.app.feature.prayertimes.PrayerTimesUiState,
    strings: com.muqime.app.core.designsystem.MuqimeStrings,
    hijriDate: String,
    secondaryDates: String,
    cityDisplay: String,
    qiblaSummary: String,
    zoneId: ZoneId,
    curriculum: SalahCurriculum?,
    completedIds: Set<String>,
): HomeDashboardState {
    val isBn = strings.lang == AppLanguage.BN
    val snap = uiState.nextSnapshot
    val sched = uiState.schedule

    val currentName = strings.prayerName(snap.currentKey)
    val endsAt = formatLocalizedClockOnly(snap.currentEndsAt, strings.lang, zoneId)
    val currentWaqtLine = "${strings.nowPrefix} $currentName · ${strings.endsPrefix} $endsAt"
    val waqtProgress = snap.progress.coerceIn(0.03f, 1f)

    val nextIcon = when (snap.nextKey) {
        PrayerKey.FAJR -> R.drawable.fajr_dawn_clay
        PrayerKey.DHUHR, PrayerKey.JUMMAH -> R.drawable.dhuhr_sun_clay
        PrayerKey.ASR -> R.drawable.asr_afternoon_clay
        PrayerKey.MAGHRIB -> R.drawable.maghrib_sunset_clay
        PrayerKey.ISHA -> R.drawable.isha_night_clay
    }

    val allLessons = curriculum?.units?.flatMap { it.lessons }.orEmpty()
    val doneCount = allLessons.count { it.id in completedIds }
    val nextLesson = allLessons.firstOrNull { it.id !in completedIds } ?: allLessons.firstOrNull()

    return HomeDashboardState(
        loaded = uiState.loaded,
        hijriDate = hijriDate,
        secondaryDates = secondaryDates,
        cityDisplay = cityDisplay,
        currentWaqtLine = currentWaqtLine,
        nextPrayerName = strings.prayerName(snap.nextKey),
        nextPrayerTime = formatLocalizedTime(snap.nextStartsAt, strings.lang, zoneId),
        countdownLabel = formatLocalizedCountdown(snap.nextStartsAt, uiState.now, strings.lang),
        waqtProgress = waqtProgress,
        nextPrayerIconRes = nextIcon,
        sunriseTime = formatLocalizedClockOnly(sched.sunrise, strings.lang, zoneId),
        dhuhrTime = formatLocalizedClockOnly(sched.dhuhr, strings.lang, zoneId),
        maghribTime = formatLocalizedClockOnly(sched.maghrib, strings.lang, zoneId),
        qiblaSummary = qiblaSummary,
        calendarSummary = if (isBn) "হিজরি · ইংরেজি · বাংলা" else "Hijri · Eng · Bangla",
        completedLessons = doneCount,
        totalLessons = allLessons.size,
        nextLessonTitle = nextLesson?.let { if (isBn) it.titleBn else it.titleEn },
        nextLessonId = nextLesson?.id,
    )
}
