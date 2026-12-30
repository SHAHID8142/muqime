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
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.muqime.app.core.calendar.TriCalendar
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimeTheme
import com.muqime.app.core.designsystem.ThemeMode
import com.muqime.app.feature.calendar.CalendarScreen
import com.muqime.app.feature.calendar.DayPrayerPreview
import com.muqime.app.feature.dua.DuaCategoryScreen
import com.muqime.app.feature.dua.DuaHubScreen
import com.muqime.app.feature.dua.DuaTrainerScreen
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
import com.muqime.app.feature.prayertimes.PrayerHeroCard
import com.muqime.app.feature.prayertimes.PrayerTimesScreen
import com.muqime.app.feature.prayertimes.PrayerTimesStore
import com.muqime.app.feature.prayertimes.formatLocalizedClockOnly
import com.muqime.app.feature.prayertimes.formatLocalizedHijriDate
import com.muqime.app.feature.prayertimes.formatLocalizedSecondaryDates
import com.muqime.app.feature.qibla.QiblaCalculator
import com.muqime.app.feature.qibla.QiblaScreen
import com.muqime.app.feature.settings.SettingsScreen
import kotlinx.coroutines.launch
import java.time.LocalDate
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
    const val SETTINGS_OFFLINE_AUDIO = "settings_offline_audio"
    const val LEARN_CATEGORY_PATTERN = "learn_category/{categoryName}"
    const val LEARN_LESSON_PATTERN = "learn_lesson/{lessonId}/{stepIndex}"
    const val LEARN_QUIZ_PATTERN = "learn_quiz/{unitId}"
    const val DUA_HUB = "dua_hub"
    const val DUA_CATEGORY_PATTERN = "dua_category/{categoryId}"
    const val DUA_TRAINER_PATTERN = "dua_trainer/{duaId}/{stage}"

    fun learnCategory(cat: LearnCategory): String = "learn_category/${cat.name}"
    fun learnLesson(lessonId: String, stepIndex: Int = 0): String = "learn_lesson/$lessonId/$stepIndex"
    fun learnQuiz(unitId: String): String = "learn_quiz/$unitId"
    fun duaCategory(categoryId: String): String = "dua_category/$categoryId"
    fun duaTrainer(duaId: String, stage: Int = 0): String = "dua_trainer/$duaId/$stage"
}

class MainActivity : ComponentActivity() {
    private val requestNotifications = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            (application as? MuqimeApp)?.prayerTimesStore?.refreshOngoingNotificationNow()
        }
    }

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
    val scope = rememberCoroutineScope()

    val rootNavController = rememberNavController()
    val tabsNavController = rememberNavController()
    val rootBackEntry by rootNavController.currentBackStackEntryAsState()
    val tabsBackEntry by tabsNavController.currentBackStackEntryAsState()
    val currentRootRoute = rootBackEntry?.destination?.route ?: MuqimeChildRoutes.TABS
    val currentTabRoute = tabsBackEntry?.destination?.route ?: MuqimeTab.HOME.route

    val tabHistory = remember { mutableStateListOf(MuqimeTab.HOME) }
    var showHomeCityPicker by remember { mutableStateOf(false) }

    val homeListState = remember { LazyListState() }
    val prayerListState = remember { LazyListState() }
    val moreListState = remember { LazyListState() }

    // Hoisted Learn category & per-category LazyListStates so scroll & tab survive Back navigation and tab switches!
    var learnCategory by rememberSaveable { mutableStateOf(LearnCategory.ALL) }
    val learnListStates = remember {
        LearnCategory.entries.associateWith { LazyListState() }
    }
    var learnProgressVersion by remember { mutableIntStateOf(0) }
    var duaProgressVersion by remember { mutableIntStateOf(0) }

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

    fun handleTabClick(tab: MuqimeTab, currentlySelected: Boolean) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (!currentlySelected) {
            navigateToTab(tab, recordHistory = true)
        } else {
            // Android Material 3 standard tab reselection: reset Learn filter to All Courses & scroll to top
            when (tab) {
                MuqimeTab.HOME -> scope.launch { homeListState.animateScrollToItem(0) }
                MuqimeTab.PRAYER -> scope.launch { prayerListState.animateScrollToItem(0) }
                MuqimeTab.LEARN -> {
                    if (learnCategory != LearnCategory.ALL) {
                        learnCategory = LearnCategory.ALL
                    } else {
                        scope.launch {
                            learnListStates[LearnCategory.ALL]?.animateScrollToItem(0)
                        }
                    }
                }
                MuqimeTab.MORE -> scope.launch { moreListState.animateScrollToItem(0) }
            }
        }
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

    val motionEnabled = MuqimeMotion.rememberEnabled()
    fun motionMs(ms: Int) = MuqimeMotion.duration(ms, motionEnabled)

    val rootPopEnter = {
        slideInHorizontally(
            animationSpec = tween(motionMs(250), easing = MuqimeMotion.EmphasizedDecelerate),
        ) { -it / 5 } + fadeIn(tween(motionMs(240), easing = MuqimeMotion.EmphasizedDecelerate))
    }
    val rootPopExit = { swipeEdge: Int ->
        slideOutHorizontally(
            animationSpec = tween(motionMs(210), easing = MuqimeMotion.EmphasizedAccelerate),
        ) { fullWidth ->
            if (swipeEdge == 1) -fullWidth / 4 else fullWidth / 4
        } + fadeOut(tween(motionMs(200), easing = MuqimeMotion.EmphasizedAccelerate))
    }

    // Material 3 Shared Axis X hierarchical & predictive-back transitions (ZERO scaleOut zoom-out)
    NavHost(
        navController = rootNavController,
        startDestination = MuqimeChildRoutes.TABS,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(motionMs(280), easing = MuqimeMotion.EmphasizedDecelerate),
            ) { it / 5 } + fadeIn(tween(motionMs(240), easing = MuqimeMotion.EmphasizedDecelerate))
        },
        exitTransition = {
            slideOutHorizontally(
                animationSpec = tween(motionMs(190), easing = MuqimeMotion.EmphasizedAccelerate),
            ) { -it / 10 } + fadeOut(tween(motionMs(180), easing = MuqimeMotion.EmphasizedAccelerate))
        },
        popEnterTransition = { rootPopEnter() },
        popExitTransition = { rootPopExit(0) },
        predictivePopEnterTransition = { rootPopEnter() },
        predictivePopExitTransition = { swipeEdge -> rootPopExit(swipeEdge) },
    ) {
        composable(MuqimeChildRoutes.TABS) {
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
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
                                    onClick = { handleTabClick(tab, selected) },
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
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = theme.chromeSp(14f),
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
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(innerPadding),
                    enterTransition = { fadeIn(tween(motionMs(160), easing = MuqimeMotion.EmphasizedDecelerate)) },
                    exitTransition = { fadeOut(tween(motionMs(120), easing = MuqimeMotion.EmphasizedAccelerate)) },
                    popEnterTransition = { fadeIn(tween(motionMs(160), easing = MuqimeMotion.EmphasizedDecelerate)) },
                    popExitTransition = { fadeOut(tween(motionMs(120), easing = MuqimeMotion.EmphasizedAccelerate)) },
                    predictivePopEnterTransition = { fadeIn(tween(motionMs(160), easing = MuqimeMotion.EmphasizedDecelerate)) },
                    predictivePopExitTransition = { _ -> fadeOut(tween(motionMs(120), easing = MuqimeMotion.EmphasizedAccelerate)) },
                ) {
                    composable(MuqimeTab.HOME.route) {
                        val homeState = buildHomeDashboardState(
                            uiState = uiState,
                            today = today,
                            strings = strings,
                            hijriDate = hijriDate,
                            secondaryDates = secondaryDates,
                            cityDisplay = cityDisplay,
                            qiblaBearingFloat = qiblaBearing.toFloat(),
                            qiblaDegLabel = qiblaDegLabel,
                            qiblaCardinal = qiblaCardinal,
                            curriculum = curriculum,
                            completedIds = remember(learnProgressVersion) { progressStore.completedLessonIds() },
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            HomeScreen(
                                state = homeState,
                                listState = homeListState,
                                heroContent = {
                                    PrayerHeroCard(
                                        snapshot = uiState.nextSnapshot,
                                        schedule = uiState.schedule,
                                        now = uiState.now,
                                        actionLabel = if (isBn) "সব ওয়াক্ত" else "All times",
                                        onPressNextPrayer = {
                                            navigateToTab(MuqimeTab.PRAYER, recordHistory = true)
                                        },
                                    )
                                },
                                onPickCity = { showHomeCityPicker = true },
                                onOpenSettings = { rootNavController.navigate(MuqimeChildRoutes.SETTINGS) },
                                onOpenQibla = { rootNavController.navigate(MuqimeChildRoutes.QIBLA) },
                                onOpenCalendar = { rootNavController.navigate(MuqimeChildRoutes.CALENDAR) },
                                onOpenLearn = { navigateToTab(MuqimeTab.LEARN, recordHistory = true) },
                                onOpenSurahLibrary = {
                                    rootNavController.navigate(MuqimeChildRoutes.learnCategory(LearnCategory.SURAH))
                                },
                                onOpenDuaLibrary = {
                                    rootNavController.navigate(MuqimeChildRoutes.DUA_HUB)
                                },
                                onOpenNextLesson = { lessonId ->
                                    rootNavController.navigate(MuqimeChildRoutes.learnLesson(lessonId, 0))
                                },
                            )
                        }
                    }

                    composable(MuqimeTab.PRAYER.route) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            PrayerTimesScreen(
                                uiState = uiState,
                                store = store,
                                listState = prayerListState,
                            )
                        }
                    }

                    composable(MuqimeTab.LEARN.route) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            LearnHubScreen(
                                curriculum = curriculum,
                                selectedCategory = learnCategory,
                                onSelectCategory = { learnCategory = it },
                                listStates = learnListStates,
                                progressVersion = learnProgressVersion,
                                learnerGender = uiState.learnerGender,
                                onChangeLearnerGender = { store.setLearnerGender(it) },
                                onOpenLesson = { lessonId, stepIndex ->
                                    rootNavController.navigate(MuqimeChildRoutes.learnLesson(lessonId, stepIndex))
                                },
                                onOpenQuiz = { unitId ->
                                    rootNavController.navigate(MuqimeChildRoutes.learnQuiz(unitId))
                                },
                                onOpenDailyDuaHub = {
                                    rootNavController.navigate(MuqimeChildRoutes.DUA_HUB)
                                },
                            )
                        }
                    }

                    composable(MuqimeTab.MORE.route) {
                        val themeLabel = when (uiState.themeMode) {
                            ThemeMode.SYSTEM -> strings.themeSystem
                            ThemeMode.LIGHT -> strings.themeLight
                            ThemeMode.DARK -> strings.themeDark
                        }
                        val settingsSummary = "${uiState.language.labelNative} · $themeLabel · ${strings.madhabTitle(uiState.asrMadhab)}"
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            MoreScreen(
                                state = MoreScreenState(
                                    cityDisplay = cityDisplay,
                                    hijriDate = hijriDate,
                                    qiblaSummary = "$qiblaSummary · $cityDisplay",
                                    settingsSummary = settingsSummary,
                                    versionLabel = "v${BuildConfig.VERSION_NAME}",
                                ),
                                listState = moreListState,
                                onOpenQibla = { rootNavController.navigate(MuqimeChildRoutes.QIBLA) },
                                onOpenCalendar = { rootNavController.navigate(MuqimeChildRoutes.CALENDAR) },
                                onOpenSurahLibrary = {
                                    rootNavController.navigate(MuqimeChildRoutes.learnCategory(LearnCategory.SURAH))
                                },
                                onOpenDuaLibrary = {
                                    rootNavController.navigate(MuqimeChildRoutes.DUA_HUB)
                                },
                                onOpenWuduCourse = {
                                    rootNavController.navigate(MuqimeChildRoutes.learnCategory(LearnCategory.WUDU))
                                },
                                onOpenSettings = { rootNavController.navigate(MuqimeChildRoutes.SETTINGS) },
                            )
                        }
                    }
                }
            }
        }

        // Pushed Child Screens (Full-screen opaque background + Shared Axis X horizontal glide)
        composable(MuqimeChildRoutes.QIBLA) {
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                QiblaScreen(
                    city = uiState.city,
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
                )
            }
        }

        composable(MuqimeChildRoutes.CALENDAR) {
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                CalendarScreen(
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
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
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                SettingsScreen(
                    uiState = uiState,
                    store = store,
                    focusOfflineAudio = false,
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
                )
            }
        }

        composable(MuqimeChildRoutes.SETTINGS_OFFLINE_AUDIO) {
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                SettingsScreen(
                    uiState = uiState,
                    store = store,
                    focusOfflineAudio = true,
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
                )
            }
        }

        composable(
            route = MuqimeChildRoutes.LEARN_CATEGORY_PATTERN,
            arguments = listOf(navArgument("categoryName") { type = NavType.StringType }),
        ) { entry ->
            val catName = entry.arguments?.getString("categoryName").orEmpty()
            val cat = runCatching { LearnCategory.valueOf(catName) }.getOrDefault(LearnCategory.SURAH)
            val title = if (isBn) cat.labelBn else cat.labelEn
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                LearnHubScreen(
                    curriculum = curriculum,
                    selectedCategory = cat,
                    onSelectCategory = {},
                    listStates = learnListStates,
                    progressVersion = learnProgressVersion,
                    learnerGender = uiState.learnerGender,
                    onChangeLearnerGender = { store.setLearnerGender(it) },
                    standaloneTitle = title,
                    onBack = { rootNavController.popBackStack() },
                    onOpenLesson = { lessonId, stepIndex ->
                        rootNavController.navigate(MuqimeChildRoutes.learnLesson(lessonId, stepIndex))
                    },
                    onOpenQuiz = { unitId ->
                        rootNavController.navigate(MuqimeChildRoutes.learnQuiz(unitId))
                    },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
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
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                LearnLessonPlayerScreen(
                    lessonId = lessonId,
                    initialStep = stepIndex,
                    onBack = { rootNavController.popBackStack() },
                    onProgressChanged = { learnProgressVersion++ },
                    onOpenOfflineAudioSettings = {
                        rootNavController.navigate(MuqimeChildRoutes.SETTINGS_OFFLINE_AUDIO)
                    },
                    showPronunciationOverride = uiState.showSurahTransliteration,
                    onTogglePronunciationOverride = { store.setShowSurahTransliteration(it) },
                    showIkhtilafDefault = uiState.showComparativeIkhtilaf,
                    learnerGender = uiState.learnerGender,
                    onChangeLearnerGender = { store.setLearnerGender(it) },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
                )
            }
        }

        composable(
            route = MuqimeChildRoutes.LEARN_QUIZ_PATTERN,
            arguments = listOf(navArgument("unitId") { type = NavType.StringType }),
        ) { entry ->
            val unitId = entry.arguments?.getString("unitId").orEmpty()
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                LearnQuizScreen(
                    unitId = unitId,
                    onBack = { rootNavController.popBackStack() },
                    onProgressChanged = { learnProgressVersion++ },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
                )
            }
        }

        composable(MuqimeChildRoutes.DUA_HUB) {
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                DuaHubScreen(
                    refreshKey = duaProgressVersion,
                    onBack = { rootNavController.popBackStack() },
                    onOpenCategory = { catId ->
                        rootNavController.navigate(MuqimeChildRoutes.duaCategory(catId))
                    },
                    onOpenTrainer = { duaId, stage ->
                        rootNavController.navigate(MuqimeChildRoutes.duaTrainer(duaId, stage))
                    },
                    onOpenSalahDuas = {
                        rootNavController.navigate(MuqimeChildRoutes.learnCategory(LearnCategory.DUA))
                    },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
                )
            }
        }

        composable(
            route = MuqimeChildRoutes.DUA_CATEGORY_PATTERN,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
        ) { entry ->
            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                DuaCategoryScreen(
                    categoryId = categoryId,
                    refreshKey = duaProgressVersion,
                    onBack = { rootNavController.popBackStack() },
                    onOpenTrainer = { duaId, stage ->
                        rootNavController.navigate(MuqimeChildRoutes.duaTrainer(duaId, stage))
                    },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
                )
            }
        }

        composable(
            route = MuqimeChildRoutes.DUA_TRAINER_PATTERN,
            arguments = listOf(
                navArgument("duaId") { type = NavType.StringType },
                navArgument("stage") { type = NavType.IntType },
            ),
        ) { entry ->
            val duaId = entry.arguments?.getString("duaId").orEmpty()
            val stage = entry.arguments?.getInt("stage") ?: 0
            Scaffold(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
            ) { childPadding ->
                DuaTrainerScreen(
                    initialDuaId = duaId,
                    initialStage = stage,
                    showPronunciationDefault = uiState.showSurahTransliteration,
                    onProgressChanged = { duaProgressVersion++ },
                    onBack = { rootNavController.popBackStack() },
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(childPadding),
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
    today: LocalDate,
    strings: com.muqime.app.core.designsystem.MuqimeStrings,
    hijriDate: String,
    secondaryDates: String,
    cityDisplay: String,
    qiblaBearingFloat: Float,
    qiblaDegLabel: String,
    qiblaCardinal: String,
    curriculum: SalahCurriculum?,
    completedIds: Set<String>,
): HomeDashboardState {
    val isBn = strings.lang == AppLanguage.BN
    val tri = TriCalendar.fromGregorian(today)
    val calHijriDay = TriCalendar.toLocalizedDigits(tri.hijri.day, strings.lang)
    val calHijriMonth = TriCalendar.hijriMonthName(tri.hijri.month, strings.lang)
    val calBanglaShort = "${TriCalendar.toLocalizedDigits(tri.bangla.day, strings.lang)} ${TriCalendar.banglaMonthName(tri.bangla.month, strings.lang)}"
    val gregMonthShort = if (isBn) {
        TriCalendar.gregorianMonthName(today.monthValue, strings.lang)
    } else {
        TriCalendar.gregorianMonthName(today.monthValue, strings.lang).take(3)
    }
    val calGregShort = "${TriCalendar.toLocalizedDigits(today.dayOfMonth, strings.lang)} $gregMonthShort"

    val allLessons = curriculum?.units?.flatMap { it.lessons }.orEmpty()
    val doneCount = allLessons.count { it.id in completedIds }
    val nextLesson = allLessons.firstOrNull { it.id !in completedIds } ?: allLessons.firstOrNull()
    val nextSub = nextLesson?.let { l ->
        if (isBn) {
            "${TriCalendar.toLocalizedDigits(l.steps.size, strings.lang)}টি ধাপ · ${TriCalendar.toLocalizedDigits(l.durationMin, strings.lang)} মিনিট"
        } else {
            "${l.steps.size} steps · ${l.durationMin} min"
        }
    }

    return HomeDashboardState(
        loaded = uiState.loaded,
        hijriDate = hijriDate,
        secondaryDates = secondaryDates,
        cityDisplay = cityDisplay,
        qiblaBearingFloat = qiblaBearingFloat,
        qiblaDegLabel = qiblaDegLabel,
        qiblaCardinal = qiblaCardinal,
        calHijriDay = calHijriDay,
        calHijriMonth = calHijriMonth,
        calBanglaShort = calBanglaShort,
        calGregShort = calGregShort,
        completedLessons = doneCount,
        totalLessons = allLessons.size,
        nextLessonTitle = nextLesson?.let { if (isBn) it.titleBn else it.titleEn },
        nextLessonSubtitle = nextSub,
        nextLessonId = nextLesson?.id,
        nextLessonIconRes = homeLessonIconRes(nextLesson?.id.orEmpty()),
    )
}

@DrawableRes
private fun homeLessonIconRes(lessonId: String): Int = when (lessonId) {
    "1.1" -> R.drawable.learn_1_1_conditions
    "1.2" -> R.drawable.learn_1_2_wudu_steps
    "1.3" -> R.drawable.learn_1_3_wudu_nullifiers
    "2.1" -> R.drawable.learn_2_1_postures
    "2.2" -> R.drawable.learn_2_2_fajr_2rakah
    "2.3" -> R.drawable.learn_2_3_maghrib_3rakah
    "2.4" -> R.drawable.learn_2_4_four_rakah
    "2.5" -> R.drawable.learn_2_5_mistakes
    "3.1" -> R.drawable.learn_3_1_adhkar
    "3.2" -> R.drawable.learn_3_2_fatihah
    "3.3" -> R.drawable.learn_3_3_short_surahs
    "3.4" -> R.drawable.learn_3_4_closing
    "3.5" -> R.drawable.learn_3_5_post_salah_clay
    "3.6" -> R.drawable.learn_3_6_daily_duas_clay
    "4.1" -> R.drawable.sunrise_clay
    "4.2" -> R.drawable.learn_2_2_fajr_2rakah
    "4.3" -> R.drawable.learn_2_4_four_rakah
    "4.4" -> R.drawable.lesson_2_5_scale_sahw
    "5.1" -> R.drawable.isha_night_clay
    "5.2" -> R.drawable.home_sanctuary_lantern_clay
    "5.3" -> R.drawable.calendar_hijri_clay
    "5.4" -> R.drawable.learn_3_5_post_salah_clay
    else -> R.drawable.surah_library_mushaf_clay
}
