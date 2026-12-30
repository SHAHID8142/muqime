package com.muqime.app.feature.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.muqime.app.BuildConfig
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LearnerGender
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeActionButtonRow
import com.muqime.app.core.designsystem.MuqimeButtonContentPadding
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.TextSizeMode
import com.muqime.app.core.designsystem.ThemeMode
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.localizeDigits
import com.muqime.app.core.updater.PlatformUpdateChecker
import com.muqime.app.core.updater.UpdateCheckResult
import com.muqime.app.feature.prayertimes.AsrMadhabId
import com.muqime.app.feature.prayertimes.CalcMethodId
import com.muqime.app.feature.prayertimes.PrayerTimesStore
import com.muqime.app.feature.prayertimes.PrayerTimesUiState
import kotlinx.coroutines.launch

/**
 * Seamless, card-free Settings experience built directly onto the MUQIME canvas
 * (#FAF8F4 Light / #0C1410 Dark) with 4 clear sections separated by 24dp rhythm & hairlines.
 */
@Composable
fun SettingsScreen(
    uiState: PrayerTimesUiState,
    store: PrayerTimesStore,
    modifier: Modifier = Modifier,
    focusOfflineAudio: Boolean = false,
    onBack: (() -> Unit)? = null,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val isBn = strings.lang == AppLanguage.BN
    val motionEnabled = MuqimeMotion.rememberEnabled()

    var hasNotifPermission by remember { mutableStateOf(hasPostNotificationPermission(context)) }
    var showNotifPermissionPrompt by remember { mutableStateOf(false) }
    var pendingEnableNotifAfterOsSettings by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val grantedNow = hasPostNotificationPermission(context)
                hasNotifPermission = grantedNow
                if (grantedNow) {
                    showNotifPermissionPrompt = false
                    if (pendingEnableNotifAfterOsSettings) {
                        pendingEnableNotifAfterOsSettings = false
                        store.setPersistentNotification(true)
                    }
                } else {
                    pendingEnableNotifAfterOsSettings = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            showNotifPermissionPrompt = false
            store.setPersistentNotification(true)
        } else {
            store.setPersistentNotification(false)
            showNotifPermissionPrompt = true
        }
    }

    val effectiveOngoingEnabled = uiState.persistentNotificationEnabled && hasNotifPermission

    fun handleOngoingNotificationToggle(wantEnable: Boolean) {
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (!wantEnable) {
            showNotifPermissionPrompt = false
            pendingEnableNotifAfterOsSettings = false
            store.setPersistentNotification(false)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPostNotificationPermission(context)) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotifPermission = true
            showNotifPermissionPrompt = false
            store.setPersistentNotification(true)
        }
    }

    LaunchedEffect(focusOfflineAudio) {
        if (focusOfflineAudio) {
            listState.animateScrollToItem(1)
        }
    }

    var showResetConfirm by remember { mutableStateOf(false) }
    var showMadhabSheet by remember { mutableStateOf(false) }
    var showMethodSheet by remember { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var updateStatusText by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<UpdateCheckResult.Available?>(null) }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .background(palette.surface),
        contentPadding = PaddingValues(
            horizontal = MuqimeSpacing.lg,
            vertical = MuqimeSpacing.base,
        ),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        // Header
        item(key = "settings_header", contentType = "settings_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .offset(x = (-12).dp)
                            .size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isBn) "ফিরে যান" else "Back",
                            tint = palette.onSurface,
                        )
                    }
                }
                Text(
                    text = strings.settingsTitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(22f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    modifier = if (onBack != null) Modifier.offset(x = (-8).dp) else Modifier,
                )
            }
        }

        // Section 1: অফলাইন ও অডিও
        item(key = "offline_audio_section", contentType = "settings_offline_audio") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionOverline(if (isBn) "অফলাইন ও অডিও" else "Offline & Audio")
                OfflineAudioSettingsSection(
                    wifiOnly = uiState.wifiOnlyAudioDownload,
                    onToggleWifiOnly = { store.setWifiOnlyAudioDownload(it) },
                )
                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            }
        }

        // Section 2: নোটিফিকেশন
        item(key = "notification_section", contentType = "settings_notification") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionOverline(if (isBn) "নোটিফিকেশন" else "Notifications")

                // Ongoing persistent panel toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable(role = Role.Switch) {
                            handleOngoingNotificationToggle(!effectiveOngoingEnabled)
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (isBn) "নোটিফিকেশন প্যানেলে সময় দেখান" else "Show next prayer in notification shade",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Text(
                            text = if (isBn) {
                                "স্ট্যাটাস বারে পরবর্তী নামাজের সময় সবসময় দেখাবে"
                            } else {
                                "Always keep next prayer time visible in status bar"
                            },
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(21f),
                                ),
                            ),
                        )
                    }
                    Switch(
                        checked = effectiveOngoingEnabled,
                        onCheckedChange = { wantEnable ->
                            handleOngoingNotificationToggle(wantEnable)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onPrimary,
                            checkedTrackColor = palette.primary,
                        ),
                    )
                }

                // Inline permission prompt if Android 13+ notification permission was denied/blocked
                AnimatedVisibility(
                    visible = showNotifPermissionPrompt || (!hasNotifPermission && uiState.persistentNotificationEnabled),
                    enter = expandVertically(
                        animationSpec = tween(MuqimeMotion.duration(220, motionEnabled), easing = MuqimeMotion.EmphasizedDecelerate),
                    ) + fadeIn(tween(MuqimeMotion.duration(180, motionEnabled))),
                    exit = shrinkVertically(
                        animationSpec = tween(MuqimeMotion.duration(180, motionEnabled), easing = MuqimeMotion.EmphasizedAccelerate),
                    ) + fadeOut(tween(MuqimeMotion.duration(140, motionEnabled))),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceRecessed)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsOff,
                            contentDescription = null,
                            tint = palette.brandPine,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (isBn) {
                                    "স্ট্যাটাস বারে সময় দেখাতে ফোনের নোটিফিকেশন অনুমতি চালু করুন।"
                                } else {
                                    "Enable notification permission in system settings to show ongoing prayer time."
                                },
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(14f),
                                        lineHeight = theme.sp(21f),
                                    ),
                                ),
                            )
                            Text(
                                text = if (isBn) "অ্যাপ সেটিংস খুলুন" else "Open App Settings",
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.brandPine,
                                        fontSize = theme.sp(14f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Button) {
                                        pendingEnableNotifAfterOsSettings = true
                                        openAppNotificationSettings(context)
                                    }
                                    .padding(vertical = 10.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // Prayer Calculation Method Selector Row
                CanvasPickerRow(
                    title = strings.calcMethodTitle,
                    value = strings.methodTitle(uiState.calcMethod),
                    onClick = { showMethodSheet = true },
                )

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // Asr Madhab Selector Row
                CanvasPickerRow(
                    title = strings.asrMadhabTitle,
                    value = strings.madhabTitle(uiState.asrMadhab),
                    onClick = { showMadhabSheet = true },
                )

                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            }
        }

        // Section 3: পাঠ ও ভাষা
        item(key = "reading_language_section", contentType = "settings_reading_language") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SectionOverline(if (isBn) "পাঠ ও ভাষা" else "Reading & Language")

                // Bangla Pronunciation Toggle in Surah Reader
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable(role = Role.Switch) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val next = !uiState.showSurahTransliteration
                            store.setShowSurahTransliteration(next)
                            syncLearnProgressPronunciation(context, next)
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (isBn) "সূরায় বাংলা উচ্চারণ দেখান" else "Show phonetic transliteration in Surahs",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Text(
                            text = if (isBn) {
                                "আরবির নিচে সহায়ক বাংলা উচ্চারণ দেখাবে"
                            } else {
                                "Shows helpful transliteration below Arabic verses"
                            },
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(21f),
                                ),
                            ),
                        )
                    }
                    Switch(
                        checked = uiState.showSurahTransliteration,
                        onCheckedChange = { next ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            store.setShowSurahTransliteration(next)
                            syncLearnProgressPronunciation(context, next)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onPrimary,
                            checkedTrackColor = palette.primary,
                        ),
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // Comparative Fiqh (Ikhtilaf) Notes Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable(role = Role.Switch) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            store.setShowComparativeIkhtilaf(!uiState.showComparativeIkhtilaf)
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (isBn) "অন্যান্য গ্রহণযোগ্য মত দেখান" else "Show Authentic Scholarly Differences",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Text(
                            text = if (isBn) {
                                "ইখতিলাফ নোট (অন্যান্য গ্রহণযোগ্য মত) পাঠে স্বয়ংক্রিয়ভাবে খুলে দেখাবে"
                            } else {
                                "Automatically expands authentic comparative fiqh notes inside lessons"
                            },
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(21f),
                                ),
                            ),
                        )
                    }
                    Switch(
                        checked = uiState.showComparativeIkhtilaf,
                        onCheckedChange = { next ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            store.setShowComparativeIkhtilaf(next)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.onPrimary,
                            checkedTrackColor = palette.primary,
                        ),
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isBn) "নামাজ ও ওযু শিক্ষা গাইড" else "Salah & Wudu Guide Mode",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    Text(
                        text = if (isBn) {
                            "হানাফি ফিকহ অনুযায়ী পুরুষ বা নারীর জন্য আলাদা ভঙ্গিমা ও মাসআলা দেখাবে"
                        } else {
                            "Adapts Hanafi posture diagrams and practical rulings for Men or Women"
                        },
                        style = banglaStyle(
                            TextStyle(
                                color = palette.secondaryText,
                                fontSize = theme.sp(14f),
                                lineHeight = theme.sp(20f),
                            ),
                        ),
                    )
                    CleanSegmentedPill(
                        options = listOf(
                            LearnerGender.MEN to if (isBn) "পুরুষ" else "Men",
                            LearnerGender.WOMEN to if (isBn) "নারী" else "Women",
                        ),
                        selected = uiState.learnerGender,
                        onSelect = { store.setLearnerGender(it) },
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.languageTitle,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    CleanSegmentedPill(
                        options = AppLanguage.entries.map { it to it.labelNative },
                        selected = uiState.language,
                        onSelect = { store.setLanguage(it) },
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.textSizeTitle,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    CleanSegmentedPill(
                        options = TextSizeMode.entries.map { mode ->
                            val label = when (mode) {
                                TextSizeMode.DEFAULT -> strings.textSizeDefault
                                TextSizeMode.LARGER -> strings.textSizeLarger
                                TextSizeMode.LARGEST -> strings.textSizeLargest
                            }
                            mode to label
                        },
                        selected = uiState.textSize,
                        onSelect = { store.setTextSize(it) },
                    )
                }

                Spacer(Modifier.height(6.dp))
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            }
        }

        // Section 4: অ্যাপিয়ারেন্স ও অ্যাপ তথ্য
        item(key = "appearance_about_section", contentType = "settings_appearance_about") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SectionOverline(if (isBn) "অ্যাপিয়ারেন্স ও অ্যাপ তথ্য" else "Appearance & App Info")

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.themeTitle,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    CleanSegmentedPill(
                        options = ThemeMode.entries.map { mode ->
                            val label = when (mode) {
                                ThemeMode.SYSTEM -> strings.themeSystem
                                ThemeMode.LIGHT -> strings.themeLight
                                ThemeMode.DARK -> strings.themeDark
                            }
                            mode to label
                        },
                        selected = uiState.themeMode,
                        onSelect = { store.setThemeMode(it) },
                    )
                }

                if (PlatformUpdateChecker.isSupported) {
                    HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val versionDisplay = localizeDigits(
                            if (isBn) {
                                "${BuildConfig.VERSION_NAME} (বিল্ড ${BuildConfig.VERSION_CODE})"
                            } else {
                                "${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
                            },
                            isBn = isBn,
                        )
                        Text(
                            text = "${strings.updateCardTitle} · $versionDisplay",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        updateStatusText?.let { statusMsg ->
                            Text(
                                text = statusMsg,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14f),
                                        lineHeight = theme.sp(21f),
                                    ),
                                ),
                            )
                        }
                        val checkUpdateButton: @Composable () -> Unit = {
                            OutlinedButton(
                                enabled = !checkingUpdate && !downloadingUpdate,
                                onClick = {
                                    scope.launch {
                                        checkingUpdate = true
                                        updateStatusText = strings.checkingUpdate
                                        when (val res = PlatformUpdateChecker.checkForUpdate(context)) {
                                            is UpdateCheckResult.Available -> {
                                                availableUpdate = res
                                                val locVer = localizeDigits(res.versionName, isBn)
                                                updateStatusText = "${strings.updateAvailableFmt} $locVer"
                                            }
                                            UpdateCheckResult.UpToDate -> {
                                                availableUpdate = null
                                                updateStatusText = strings.upToDateMsg
                                            }
                                            is UpdateCheckResult.Error -> {
                                                updateStatusText = res.message
                                            }
                                            UpdateCheckResult.UnsupportedInRelease -> Unit
                                        }
                                        checkingUpdate = false
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                                contentPadding = MuqimeButtonContentPadding,
                                shape = RoundedCornerShape(MuqimeRadius.pill),
                                border = BorderStroke(1.dp, palette.hairline),
                            ) {
                                if (checkingUpdate) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.dp,
                                        color = palette.brandPine,
                                        modifier = Modifier.size(18.dp),
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.SystemUpdate,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = strings.checkUpdateBtn,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = banglaStyle(
                                        TextStyle(
                                            fontSize = theme.chromeSp(14f),
                                            fontWeight = FontWeight.Medium,
                                        ),
                                    ),
                                )
                            }
                        }

                        val update = availableUpdate
                        if (update != null) {
                            MuqimeActionButtonRow(
                                secondary = checkUpdateButton,
                                primary = {
                                    Button(
                                        enabled = !downloadingUpdate,
                                        onClick = {
                                            scope.launch {
                                                downloadingUpdate = true
                                                updateStatusText = strings.downloadingBtn
                                                val result = PlatformUpdateChecker.downloadAndInstall(context, update.apkUrl)
                                                if (result.isFailure) {
                                                    updateStatusText = result.exceptionOrNull()?.localizedMessage ?: "Update failed"
                                                }
                                                downloadingUpdate = false
                                            }
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        contentPadding = MuqimeButtonContentPadding,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.primary,
                                            contentColor = palette.onPrimary,
                                        ),
                                        shape = RoundedCornerShape(MuqimeRadius.pill),
                                    ) {
                                        if (downloadingUpdate) {
                                            CircularProgressIndicator(
                                                strokeWidth = 2.dp,
                                                color = palette.onPrimary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        } else {
                                            Icon(
                                                Icons.Rounded.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (downloadingUpdate) strings.downloadingBtn else strings.installBtn,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            style = banglaStyle(
                                                TextStyle(
                                                    color = palette.onPrimary,
                                                    fontSize = theme.chromeSp(14f),
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            ),
                                        )
                                    }
                                },
                                primaryWeight = 1f,
                                secondaryWeight = 1.2f,
                                primaryFirstWhenStacked = true,
                            )
                        } else {
                            checkUpdateButton()
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // Offline Privacy Summary on canvas
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = palette.brandPine,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.privacyTitle,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Text(
                            text = strings.privacyBody,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(21f),
                                ),
                            ),
                        )
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // Reset All Button (48dp target, hairline outlined, crisp 16dp shape)
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    contentPadding = MuqimeButtonContentPadding,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, palette.hairline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.destructiveInk),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.resetAllBtn,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        style = banglaStyle(
                            TextStyle(
                                fontSize = theme.chromeSp(14.5f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showMadhabSheet) {
        OptionPickerSheet(
            title = strings.asrMadhabTitle,
            onDismiss = { showMadhabSheet = false },
        ) {
            AsrMadhabId.entries.forEachIndexed { idx, madhab ->
                if (idx > 0) HorizontalDivider(color = palette.hairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable {
                            store.setAsrMadhab(madhab)
                            showMadhabSheet = false
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = uiState.asrMadhab == madhab,
                        onClick = {
                            store.setAsrMadhab(madhab)
                            showMadhabSheet = false
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.madhabTitle(madhab),
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Text(
                            text = strings.madhabSub(madhab),
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(20f),
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }

    if (showMethodSheet) {
        OptionPickerSheet(
            title = strings.calcMethodTitle,
            onDismiss = { showMethodSheet = false },
        ) {
            CalcMethodId.entries.forEachIndexed { idx, method ->
                if (idx > 0) HorizontalDivider(color = palette.hairline)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable {
                            store.setCalcMethod(method)
                            showMethodSheet = false
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = uiState.calcMethod == method,
                        onClick = {
                            store.setCalcMethod(method)
                            showMethodSheet = false
                        },
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.methodTitle(method),
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                        Text(
                            text = strings.methodSub(method),
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    lineHeight = theme.sp(20f),
                                ),
                            ),
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
            title = {
                Text(
                    text = strings.resetDialogTitle,
                    style = banglaStyle(TextStyle(fontSize = theme.sp(18f), fontWeight = FontWeight.Bold)),
                )
            },
            text = {
                Text(
                    text = strings.resetDialogBody,
                    style = banglaStyle(TextStyle(fontSize = theme.sp(14.5f), lineHeight = theme.sp(22f))),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        store.resetAll()
                        syncLearnProgressPronunciation(context, true)
                        showResetConfirm = false
                    },
                ) {
                    Text(
                        text = strings.resetConfirmBtn,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.destructiveInk,
                                fontSize = theme.chromeSp(14.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(
                        text = strings.cancelBtn,
                        style = banglaStyle(TextStyle(fontSize = theme.chromeSp(14.5f))),
                    )
                }
            },
        )
    }
}

@Composable
private fun SectionOverline(label: String) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    Text(
        text = label,
        style = banglaStyle(
            TextStyle(
                color = palette.brandPine,
                fontSize = theme.sp(14f),
                fontWeight = FontWeight.Bold,
            ),
        ),
    )
}

@Composable
private fun CanvasPickerRow(
    title: String,
    value: String,
    onClick: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = title,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(15.5f),
                        fontWeight = FontWeight.SemiBold,
                    ),
                ),
            )
            Text(
                text = value,
                style = banglaStyle(
                    TextStyle(
                        color = palette.secondaryText,
                        fontSize = theme.sp(14f),
                    ),
                ),
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = palette.mutedText,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionPickerSheet(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(18f),
                        fontWeight = FontWeight.Bold,
                    ),
                ),
                modifier = Modifier.padding(bottom = 6.dp),
            )
            content()
        }
    }
}

@Composable
private fun <T> CleanSegmentedPill(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val motionEnabled = MuqimeMotion.rememberEnabled()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceRecessed)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val selectedThumb = if (theme.isDark) {
                palette.onSurface.copy(alpha = 0.14f)
            } else {
                palette.surfaceCard
            }
            val bg by animateColorAsState(
                targetValue = if (isSelected) selectedThumb else Color.Transparent,
                animationSpec = MuqimeMotion.colorTween(160, motionEnabled),
                label = "pill_bg",
            )
            val inkColor = if (isSelected) palette.onSurface else palette.secondaryText
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable(role = Role.RadioButton) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(value)
                    }
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = banglaStyle(
                        TextStyle(
                            color = inkColor,
                            fontSize = theme.chromeSp(14f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        ),
                    ),
                )
            }
        }
    }
}

private fun hasPostNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        true
    }
}

private fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: Throwable) {
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(fallback)
        } catch (_: Throwable) {
            // Device lacks system Settings activity handler.
        }
    }
}

private fun syncLearnProgressPronunciation(context: Context, show: Boolean) {
    context.getSharedPreferences("muqime_learn_progress", Context.MODE_PRIVATE)
        .edit()
        .putBoolean("show_pronunciation", show)
        .apply()
}
