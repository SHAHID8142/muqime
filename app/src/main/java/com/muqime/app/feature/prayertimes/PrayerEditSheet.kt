package com.muqime.app.feature.prayertimes

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeActionButtonRow
import com.muqime.app.core.designsystem.MuqimeButtonContentPadding
import com.muqime.app.core.designsystem.MuqimeMotion
import com.muqime.app.core.designsystem.MuqimePillBadge
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@DrawableRes
private fun iconForPrayer(key: PrayerKey): Int = when (key) {
    PrayerKey.FAJR -> R.drawable.fajr_dawn_clay
    PrayerKey.DHUHR -> R.drawable.dhuhr_sun_clay
    PrayerKey.ASR -> R.drawable.asr_afternoon_clay
    PrayerKey.MAGHRIB -> R.drawable.maghrib_sunset_clay
    PrayerKey.ISHA -> R.drawable.isha_night_clay
    PrayerKey.JUMMAH -> R.drawable.jummah_minbar_clay
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerEditSheet(
    prayerKey: PrayerKey,
    baseInstant: Instant,
    initialConfig: PrayerAlarmConfig,
    onDismiss: () -> Unit,
    onSave: (PrayerAlarmConfig) -> Unit,
    onReset: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val context = LocalContext.current
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val isBn = strings.lang == AppLanguage.BN
    val zoneId = ZoneId.systemDefault()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var draft by remember(prayerKey, initialConfig) { mutableStateOf(initialConfig) }
    var showClockDialog by remember { mutableStateOf(false) }
    var isPreviewPlaying by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { RingtoneHelper.stopPreview() }
    }

    val systemRingtoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            @Suppress("DEPRECATION")
            val uri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                val fallback = if (isBn) "ফোনের অ্যালার্ম টোন" else "Phone Alarm Tone"
                val title = runCatching {
                    RingtoneManager.getRingtone(context, uri)?.getTitle(context)
                }.getOrNull() ?: fallback
                draft = draft.copy(
                    ringtoneMode = RingtoneMode.CUSTOM_URI,
                    customRingtoneUri = uri.toString(),
                    customRingtoneName = title,
                )
            }
        }
    }

    val audioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                // Non-persistable URI provider; playback still resolves while granted.
            }
            val fallback = if (isBn) "কাস্টম অডিও" else "Custom Audio"
            val displayName = resolveDisplayName(context, uri) ?: fallback
            draft = draft.copy(
                ringtoneMode = RingtoneMode.CUSTOM_URI,
                customRingtoneUri = uri.toString(),
                customRingtoneName = displayName,
            )
        }
    }

    val resolvedInstant = PrayerCalculator.resolveConfiguredInstant(
        key = prayerKey,
        baseInstant = baseInstant,
        config = draft,
        date = LocalDate.now(zoneId),
        zoneId = zoneId,
    )
    val selectedTimeLabel = formatLocalizedTime(resolvedInstant, strings.lang, zoneId)
    val titleText = if (prayerKey == PrayerKey.JUMMAH) strings.jummahTitle else strings.prayerName(prayerKey)
    val sheetBg = palette.surface

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        contentColor = palette.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
        ) {
            // Scrollable Seamless Open-Canvas Sheet Form (zero nested cards or border clutter)
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MuqimeSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Header with Prayer Clay Icon + Title + Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = iconForPrayer(prayerKey)),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$titleText — ${strings.alarmAndTimeSuffix}",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(18.5f),
                                    fontWeight = FontWeight.Bold,
                                )
                            ),
                        )
                        Text(
                            text = if (draft.timeMode == TimeMode.MANUAL) strings.manualModeSubtitle else strings.autoModeSubtitle,
                            style = banglaStyle(
                                TextStyle(color = palette.mutedText, fontSize = theme.sp(14f))
                            ),
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                    }
                }

                // 1. Open Time Stage directly on sheet surface (zero enclosing box!)
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = selectedTimeLabel,
                            style = banglaTabularStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(30f),
                                    fontWeight = FontWeight.Bold,
                                )
                            ),
                        )
                        MuqimePillBadge(
                            text = if (draft.timeMode == TimeMode.MANUAL) strings.manualBadge else strings.autoBadge,
                            backgroundColor = palette.badgeSage,
                            contentColor = palette.onBadgeSage,
                            horizontalPadding = 12.dp,
                            verticalPadding = 4.dp,
                        )
                    }

                    // Borderless Tonal Mode Switcher (matches Settings & Calendar pill language)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceRecessed)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        val modeOptions = listOf(
                            TimeMode.AUTO to strings.autoTab,
                            TimeMode.MANUAL to strings.manualTab,
                        )
                        modeOptions.forEach { (mode, label) ->
                            val isSelected = draft.timeMode == mode
                            val pillBg by animateColorAsState(
                                targetValue = if (isSelected) {
                                    if (theme.isDark) palette.onSurface.copy(alpha = 0.14f) else palette.surfaceCard
                                } else {
                                    Color.Transparent
                                },
                                animationSpec = MuqimeMotion.colorTween(160, motionEnabled),
                                label = "mode_pill_${mode.name}",
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(pillBg)
                                    .clickable(role = Role.RadioButton) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (mode == TimeMode.AUTO) {
                                            draft = draft.copy(timeMode = TimeMode.AUTO)
                                        } else {
                                            val zdt = resolvedInstant.atZone(zoneId)
                                            draft = draft.copy(
                                                timeMode = TimeMode.MANUAL,
                                                manualHour24 = zdt.hour,
                                                manualMinute = zdt.minute,
                                            )
                                        }
                                    }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = if (isSelected) palette.onSurface else palette.secondaryText,
                                            fontSize = theme.chromeSp(14f),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        )
                                    ),
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = draft.timeMode,
                        transitionSpec = {
                            fadeIn(MuqimeMotion.decelTween(180, motionEnabled)) togetherWith
                                fadeOut(MuqimeMotion.accelTween(130, motionEnabled))
                        },
                        label = "time_mode_content",
                    ) { mode ->
                        if (mode == TimeMode.AUTO) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = if (draft.offsetMinutes == 0) {
                                        strings.mosqueOffsetNone
                                    } else {
                                        "${strings.mosqueOffsetPrefix} ${formatLocalizedOffsetBadge(draft.offsetMinutes, strings.lang)}"
                                    },
                                    style = banglaTabularStyle(
                                        TextStyle(color = palette.secondaryText, fontSize = theme.sp(14f))
                                    ),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    val steps = if (isBn) {
                                        listOf(-5 to "−৫ মি", -1 to "−১ মি", 1 to "+১ মি", 5 to "+৫ মি")
                                    } else {
                                        listOf(-5 to "−5m", -1 to "−1m", 1 to "+1m", 5 to "+5m")
                                    }
                                    steps.forEach { (delta, lbl) ->
                                        TonalActionPill(
                                            label = lbl,
                                            selected = false,
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                draft = draft.copy(
                                                    offsetMinutes = (draft.offsetMinutes + delta).coerceIn(-30, 30)
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                WheelTimePicker(
                                    hour24 = draft.manualHour24,
                                    minute = draft.manualMinute,
                                    fadeEdgeColor = sheetBg,
                                    onTimeChange = { nextH24, nextMin ->
                                        draft = draft.copy(
                                            manualHour24 = nextH24,
                                            manualMinute = nextMin,
                                        )
                                    },
                                )
                                TextButton(
                                    onClick = { showClockDialog = true },
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .heightIn(min = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccessTime,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = strings.openClockDialog,
                                        style = banglaStyle(
                                            TextStyle(
                                                fontSize = theme.sp(14f),
                                                fontWeight = FontWeight.Medium,
                                            )
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // 2. Clean 2x2 Reminder Selector (zero ellipsis on compact 360dp / large fonts!)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.remindBeforeTitle,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15.5f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        ),
                    )
                    val reminderRows = listOf(
                        listOf(0 to strings.atExactTime, 5 to strings.minEarly5),
                        listOf(10 to strings.minEarly10, 15 to strings.minEarly15),
                    )
                    reminderRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { (mins, label) ->
                                TonalActionPill(
                                    label = label,
                                    selected = draft.reminderBeforeMinutes == mins,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        draft = draft.copy(reminderBeforeMinutes = mins)
                                    },
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // 3. Ringtone Selection + Open Native Picker Rows
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.ringtoneTitle,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            ),
                        )
                        if (draft.ringtoneMode != RingtoneMode.VIBRATE_ONLY && draft.ringtoneMode != RingtoneMode.SILENT) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(MuqimeRadius.pill))
                                    .background(if (isPreviewPlaying) palette.badgePeach else palette.badgeSage)
                                    .clickable(role = Role.Button) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (isPreviewPlaying) {
                                            RingtoneHelper.stopPreview()
                                            isPreviewPlaying = false
                                        } else {
                                            isPreviewPlaying = RingtoneHelper.startPreview(
                                                context = context,
                                                mode = draft.ringtoneMode,
                                                customUri = draft.customRingtoneUri,
                                                onFinished = { isPreviewPlaying = false },
                                            )
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isPreviewPlaying) palette.onBadgePeach else palette.onBadgeSage,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (isPreviewPlaying) strings.previewStop else strings.previewPlay,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = if (isPreviewPlaying) palette.onBadgePeach else palette.onBadgeSage,
                                            fontSize = theme.sp(14f),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    ),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(RingtoneMode.DEFAULT_ALARM, RingtoneMode.GENTLE_CHIME).forEach { mode ->
                            TonalActionPill(
                                label = strings.ringtoneLabel(mode),
                                selected = draft.ringtoneMode == mode,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    RingtoneHelper.stopPreview()
                                    isPreviewPlaying = false
                                    draft = draft.copy(ringtoneMode = mode)
                                },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(RingtoneMode.FAJR_DAWN, RingtoneMode.MASJID_BELL).forEach { mode ->
                            TonalActionPill(
                                label = strings.ringtoneLabel(mode),
                                selected = draft.ringtoneMode == mode,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    RingtoneHelper.stopPreview()
                                    isPreviewPlaying = false
                                    draft = draft.copy(ringtoneMode = mode)
                                },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(RingtoneMode.VIBRATE_ONLY, RingtoneMode.SILENT).forEach { mode ->
                            TonalActionPill(
                                label = strings.ringtoneLabel(mode),
                                selected = draft.ringtoneMode == mode,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    RingtoneHelper.stopPreview()
                                    isPreviewPlaying = false
                                    draft = draft.copy(ringtoneMode = mode)
                                },
                            )
                        }
                    }

                    // Native Open Rows for System Alarm Ringtone & Local Audio File (zero heavy boxes!)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                    ) {
                        val isCustomSelected = draft.ringtoneMode == RingtoneMode.CUSTOM_URI
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isCustomSelected) palette.badgeSage.copy(alpha = 0.65f) else Color.Transparent,
                                )
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    RingtoneHelper.stopPreview()
                                    isPreviewPlaying = false
                                    val existingUri = draft.customRingtoneUri?.let { runCatching { Uri.parse(it) }.getOrNull() }
                                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                                    val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, strings.pickSystemAlarm)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                    }
                                    systemRingtoneLauncher.launch(intent)
                                }
                                .padding(horizontal = if (isCustomSelected) 10.dp else 2.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                tint = if (isCustomSelected) palette.brandPine else palette.secondaryText,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = draft.customRingtoneName?.let { "${strings.selectedAlarmPrefix} $it" }
                                    ?: strings.pickSystemAlarm,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(14.5f),
                                        fontWeight = if (isCustomSelected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = palette.mutedText,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    RingtoneHelper.stopPreview()
                                    isPreviewPlaying = false
                                    audioLauncher.launch(arrayOf("audio/*"))
                                }
                                .padding(horizontal = 2.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AudioFile,
                                contentDescription = null,
                                tint = palette.secondaryText,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = strings.pickAudioFile,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14.5f),
                                        fontWeight = FontWeight.Medium,
                                    )
                                ),
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = palette.mutedText,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.hairline)

                // 4. Open Vibration Toggle Row + Note Input directly on sheet surface
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Switch) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                draft = draft.copy(vibrate = !draft.vibrate)
                            }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.vibrationLabel,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15.5f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            ),
                        )
                        Switch(
                            checked = draft.vibrate,
                            onCheckedChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                draft = draft.copy(vibrate = it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = palette.onPrimary,
                                checkedTrackColor = palette.primary,
                            ),
                        )
                    }

                    OutlinedTextField(
                        value = draft.label,
                        onValueChange = { draft = draft.copy(label = it) },
                        label = { Text(strings.noteLabel, fontSize = theme.sp(14f)) },
                        singleLine = true,
                        shape = RoundedCornerShape(MuqimeRadius.row),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // Pinned Sticky Footer Actions (responsive auto-stacking, never crushes 'রিসেট')
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            MuqimeActionButtonRow(
                modifier = Modifier.padding(horizontal = MuqimeSpacing.lg, vertical = MuqimeSpacing.md),
                secondaryWeight = 1f,
                primaryWeight = 1.6f,
                primaryFirstWhenStacked = true,
                secondary = {
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onReset()
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = MuqimeButtonContentPadding,
                        shape = RoundedCornerShape(MuqimeRadius.pill),
                        border = BorderStroke(1.dp, palette.hairline),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.resetBtn,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = banglaStyle(
                                TextStyle(
                                    fontSize = theme.chromeSp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ),
                        )
                    }
                },
                primary = {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSave(draft)
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = MuqimeButtonContentPadding,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary,
                        ),
                        shape = RoundedCornerShape(MuqimeRadius.pill),
                    ) {
                        Text(
                            text = strings.saveBtn,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            style = banglaStyle(
                                TextStyle(
                                    fontSize = theme.chromeSp(15f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                    }
                },
            )
        }
    }

    if (showClockDialog) {
        val timeState = rememberTimePickerState(
            initialHour = draft.manualHour24,
            initialMinute = draft.manualMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showClockDialog = false },
            title = {
                Text(
                    text = "$titleText — ${strings.clockDialogTitleSuffix}",
                    style = banglaStyle(TextStyle(fontSize = theme.sp(17f), fontWeight = FontWeight.Bold)),
                )
            },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        draft = draft.copy(
                            timeMode = TimeMode.MANUAL,
                            manualHour24 = timeState.hour,
                            manualMinute = timeState.minute,
                        )
                        showClockDialog = false
                    },
                ) {
                    Text(strings.okBtn, fontSize = theme.sp(15f), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClockDialog = false }) {
                    Text(strings.cancelBtn, fontSize = theme.sp(15f))
                }
            },
        )
    }
}

@Composable
private fun TonalActionPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val motionEnabled = MuqimeMotion.rememberEnabled()

    val bg by animateColorAsState(
        targetValue = if (selected) palette.navIndicator else palette.surfaceRecessed,
        animationSpec = MuqimeMotion.colorTween(160, motionEnabled),
        label = "pill_bg",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = banglaTabularStyle(
                TextStyle(
                    color = if (selected) {
                        if (theme.isDark) palette.primary else palette.brandPine
                    } else {
                        palette.onSurface
                    },
                    fontSize = theme.chromeSp(14f),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                )
            ),
        )
    }
}

private fun resolveDisplayName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }.getOrNull()
}
