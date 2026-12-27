package com.muqime.app.feature.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.muqime.app.BuildConfig
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.TextSizeMode
import com.muqime.app.core.designsystem.ThemeMode
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.updater.PlatformUpdateChecker
import com.muqime.app.core.updater.UpdateCheckResult
import com.muqime.app.feature.prayertimes.AsrMadhabId
import com.muqime.app.feature.prayertimes.CalcMethodId
import com.muqime.app.feature.prayertimes.PrayerTimesStore
import com.muqime.app.feature.prayertimes.PrayerTimesUiState
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    uiState: PrayerTimesUiState,
    store: PrayerTimesStore,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showResetConfirm by remember { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var downloadingUpdate by remember { mutableStateOf(false) }
    var updateStatusText by remember { mutableStateOf<String?>(null) }
    var availableUpdate by remember { mutableStateOf<UpdateCheckResult.Available?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(MuqimeSpacing.base),
        verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.base),
    ) {
        item {
            Text(
                text = strings.settingsTitle,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(22f),
                        fontWeight = FontWeight.Bold,
                    )
                ),
            )
        }

        // Unified Clean Preferences Card (Language · Appearance · Text Size)
        item {
            SettingsCard(title = strings.languageTitle) {
                CleanSegmentedPill(
                    options = AppLanguage.entries.map { it to it.labelNative },
                    selected = uiState.language,
                    onSelect = { store.setLanguage(it) },
                )

                Text(
                    text = strings.themeTitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.secondaryText,
                            fontSize = theme.sp(14.5f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    ),
                    modifier = Modifier.padding(top = 4.dp),
                )
                CleanSegmentedPill(
                    options = listOf(
                        ThemeMode.SYSTEM to strings.themeSystem,
                        ThemeMode.LIGHT to strings.themeLight,
                        ThemeMode.DARK to strings.themeDark,
                    ),
                    selected = uiState.themeMode,
                    onSelect = { store.setThemeMode(it) },
                )

                Text(
                    text = strings.textSizeTitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.secondaryText,
                            fontSize = theme.sp(14.5f),
                            fontWeight = FontWeight.SemiBold,
                        )
                    ),
                    modifier = Modifier.padding(top = 4.dp),
                )
                CleanSegmentedPill(
                    options = TextSizeMode.entries.map { sizeMode ->
                        sizeMode to when (sizeMode) {
                            TextSizeMode.DEFAULT -> strings.textSizeDefault
                            TextSizeMode.LARGER -> strings.textSizeLarger
                            TextSizeMode.LARGEST -> strings.textSizeLargest
                        }
                    },
                    selected = uiState.textSize,
                    onSelect = { store.setTextSize(it) },
                )
            }
        }

        // Asr Madhab
        item {
            SettingsCard(title = strings.asrMadhabTitle) {
                AsrMadhabId.entries.forEachIndexed { idx, madhab ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { store.setAsrMadhab(madhab) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = uiState.asrMadhab == madhab,
                            onClick = { store.setAsrMadhab(madhab) },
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
                                    )
                                ),
                            )
                            Text(
                                text = strings.madhabSub(madhab),
                                style = banglaStyle(
                                    TextStyle(color = palette.secondaryText, fontSize = theme.sp(14f))
                                ),
                            )
                        }
                    }
                    if (idx < AsrMadhabId.entries.lastIndex) {
                        HorizontalDivider(color = palette.hairline)
                    }
                }
            }
        }

        // Calculation Method
        item {
            SettingsCard(title = strings.calcMethodTitle) {
                CalcMethodId.entries.forEachIndexed { idx, method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { store.setCalcMethod(method) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = uiState.calcMethod == method,
                            onClick = { store.setCalcMethod(method) },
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
                                    )
                                ),
                            )
                            Text(
                                text = strings.methodSub(method),
                                style = banglaStyle(
                                    TextStyle(color = palette.secondaryText, fontSize = theme.sp(14f))
                                ),
                            )
                        }
                    }
                    if (idx < CalcMethodId.entries.lastIndex) {
                        HorizontalDivider(color = palette.hairline)
                    }
                }
            }
        }

        // Friend-Audit Staging APK Updater (hidden in Play Store release!)
        if (PlatformUpdateChecker.isSupported) {
            item {
                SettingsCard(title = strings.updateCardTitle) {
                    Text(
                        text = "${strings.currentVersionPrefix} ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                        style = banglaStyle(
                            TextStyle(color = palette.secondaryText, fontSize = theme.sp(14f))
                        ),
                    )
                    updateStatusText?.let { status ->
                        Text(
                            text = status,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Medium,
                                )
                            ),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            enabled = !checkingUpdate && !downloadingUpdate,
                            onClick = {
                                scope.launch {
                                    checkingUpdate = true
                                    updateStatusText = strings.checkingUpdate
                                    when (val res = PlatformUpdateChecker.checkForUpdate(context)) {
                                        is UpdateCheckResult.Available -> {
                                            availableUpdate = res
                                            updateStatusText = "${strings.updateAvailableFmt} ${res.versionName}"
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
                            shape = RoundedCornerShape(MuqimeRadius.pill),
                        ) {
                            if (checkingUpdate) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = palette.brandPine,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(strings.checkUpdateBtn, fontSize = theme.sp(14f))
                        }

                        availableUpdate?.let { update ->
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
                                    Icon(Icons.Rounded.Download, contentDescription = null)
                                }
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (downloadingUpdate) strings.downloadingBtn else strings.installBtn,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Privacy Card
        item {
            SettingsCard(title = strings.privacyTitle) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = palette.brandPine,
                    )
                    Text(
                        text = strings.privacyBody,
                        style = banglaStyle(
                            TextStyle(color = palette.secondaryText, fontSize = theme.sp(14f))
                        ),
                    )
                }
            }
        }

        // Reset All
        item {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(MuqimeRadius.pill),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.destructiveInk),
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.resetAllBtn, fontSize = theme.sp(14.5f), fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null) },
            title = { Text(strings.resetDialogTitle, fontSize = theme.sp(18f), fontWeight = FontWeight.Bold) },
            text = { Text(strings.resetDialogBody, fontSize = theme.sp(14.5f)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        store.resetAll()
                        showResetConfirm = false
                    },
                ) {
                    Text(strings.resetConfirmBtn, color = palette.destructiveInk, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancelBtn)
                }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette

    Surface(
        shape = RoundedCornerShape(MuqimeRadius.card),
        color = palette.surfaceCard,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (theme.isDark) palette.topHighlight else palette.hairline,
        ),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(MuqimeSpacing.base),
            verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.md),
        ) {
            Text(
                text = title,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(16.5f),
                        fontWeight = FontWeight.Bold,
                    )
                ),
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

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.surfaceRecessed)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) palette.surfaceCard else Color.Transparent,
                animationSpec = tween(180),
                label = "seg_bg",
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable {
                        if (!isSelected) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(value)
                        }
                    },
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    style = banglaStyle(
                        TextStyle(
                            color = if (isSelected) palette.onSurface else palette.mutedText,
                            fontSize = theme.sp(14f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    ),
                )
            }
        }
    }
}
