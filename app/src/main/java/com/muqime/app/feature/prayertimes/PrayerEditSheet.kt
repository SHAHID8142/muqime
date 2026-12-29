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
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle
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
                val title = runCatching {
                    RingtoneManager.getRingtone(context, uri)?.getTitle(context)
                }.getOrNull() ?: "ফোনের অ্যালার্ম টোন"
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
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val displayName = resolveDisplayName(context, uri) ?: "কাস্টম অডিও"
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceCard,
        contentColor = palette.onSurface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            // Scrollable Form Body
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = MuqimeSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.base),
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
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = strings.closeDesc)
                    }
                }

                // Elevated Time Stage Card
                Surface(
                    shape = RoundedCornerShape(MuqimeRadius.deck),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(MuqimeSpacing.base),
                        verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.md),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = selectedTimeLabel,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(28f),
                                        fontWeight = FontWeight.Bold,
                                    )
                                ),
                            )
                            Surface(
                                color = palette.badgeSage,
                                shape = RoundedCornerShape(MuqimeRadius.pill),
                            ) {
                                Text(
                                    text = if (draft.timeMode == TimeMode.MANUAL) strings.manualBadge else strings.autoBadge,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.onBadgeSage,
                                            fontSize = theme.sp(14f),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        // Segmented Mode Toggle
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = draft.timeMode == TimeMode.AUTO,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    draft = draft.copy(timeMode = TimeMode.AUTO)
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            ) {
                                Text(strings.autoTab, fontSize = theme.sp(14f), fontWeight = FontWeight.SemiBold)
                            }
                            SegmentedButton(
                                selected = draft.timeMode == TimeMode.MANUAL,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val zdt = resolvedInstant.atZone(zoneId)
                                    draft = draft.copy(
                                        timeMode = TimeMode.MANUAL,
                                        manualHour24 = zdt.hour,
                                        manualMinute = zdt.minute,
                                    )
                                },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            ) {
                                Text(strings.manualTab, fontSize = theme.sp(14f), fontWeight = FontWeight.SemiBold)
                            }
                        }

                        AnimatedContent(
                            targetState = draft.timeMode,
                            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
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
                                        style = banglaStyle(
                                            TextStyle(color = palette.secondaryText, fontSize = theme.sp(14f))
                                        ),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        val steps = if (strings.lang == AppLanguage.BN) {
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
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    WheelTimePicker(
                                        hour24 = draft.manualHour24,
                                        minute = draft.manualMinute,
                                        onTimeChange = { nextH24, nextMin ->
                                            draft = draft.copy(
                                                manualHour24 = nextH24,
                                                manualMinute = nextMin,
                                            )
                                        },
                                    )
                                    TextButton(
                                        onClick = { showClockDialog = true },
                                        modifier = Modifier.align(Alignment.CenterHorizontally),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccessTime,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = strings.openClockDialog,
                                            fontSize = theme.sp(14f),
                                            fontWeight = FontWeight.Medium,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Minimal 4-Column Reminder Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.remindBeforeTitle,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            0 to strings.atExactTime,
                            5 to strings.minEarly5,
                            10 to strings.minEarly10,
                            15 to strings.minEarly15,
                        ).forEach { (mins, label) ->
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

                // 3. Ringtone Grid (Native Phone Alarm + 3 Built-in Chimes + Vibrate/Silent + Preview)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    fontSize = theme.sp(15f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            ),
                        )
                        if (draft.ringtoneMode != RingtoneMode.VIBRATE_ONLY && draft.ringtoneMode != RingtoneMode.SILENT) {
                            Surface(
                                onClick = {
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
                                },
                                shape = RoundedCornerShape(MuqimeRadius.pill),
                                color = if (isPreviewPlaying) palette.badgePeach else palette.badgeSage,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isPreviewPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = if (isPreviewPlaying) palette.onBadgePeach else palette.onBadgeSage,
                                        modifier = Modifier.size(16.dp),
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
                    // Native Android Alarm Ringtone Picker (reads system Alarm app ringtones!)
                    Surface(
                        onClick = {
                            RingtoneHelper.stopPreview()
                            isPreviewPlaying = false
                            val existingUri = draft.customRingtoneUri?.let { runCatching { Uri.parse(it) }.getOrNull() }
                                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "ফোনের অ্যালার্ম রিংটোন বাছুন")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                            }
                            systemRingtoneLauncher.launch(intent)
                        },
                        shape = RoundedCornerShape(MuqimeRadius.row),
                        color = if (draft.ringtoneMode == RingtoneMode.CUSTOM_URI) palette.navIndicator else palette.surface,
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = draft.customRingtoneName?.let { "${strings.selectedAlarmPrefix} $it" }
                                ?: strings.pickSystemAlarm,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        )
                    }
                    Surface(
                        onClick = {
                            RingtoneHelper.stopPreview()
                            isPreviewPlaying = false
                            audioLauncher.launch(arrayOf("audio/*"))
                        },
                        shape = RoundedCornerShape(MuqimeRadius.row),
                        color = palette.surface,
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.pickAudioFile,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.secondaryText,
                                    fontSize = theme.sp(14f),
                                    fontWeight = FontWeight.Medium,
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                        )
                    }
                }

                // 4. Minimal Vibration Toggle
                Surface(
                    shape = RoundedCornerShape(MuqimeRadius.row),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                draft = draft.copy(vibrate = !draft.vibrate)
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.vibrationLabel,
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(15f),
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
                }

                OutlinedTextField(
                    value = draft.label,
                    onValueChange = { draft = draft.copy(label = it) },
                    label = { Text(strings.noteLabel, fontSize = theme.sp(14f)) },
                    singleLine = true,
                    shape = RoundedCornerShape(MuqimeRadius.row),
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Pinned Sticky Footer Actions
            HorizontalDivider(color = palette.hairline)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MuqimeSpacing.lg, vertical = MuqimeSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onReset()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(MuqimeRadius.pill),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.resetBtn, fontSize = theme.sp(14f), fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSave(draft)
                    },
                    modifier = Modifier
                        .weight(2f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary,
                    ),
                    shape = RoundedCornerShape(MuqimeRadius.pill),
                ) {
                    Text(
                        text = strings.saveBtn,
                        fontSize = theme.sp(15f),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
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
                    fontSize = theme.sp(17f),
                    fontWeight = FontWeight.Bold,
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
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette

    val bg by animateColorAsState(
        targetValue = if (selected) palette.navIndicator else palette.surfaceCard,
        animationSpec = tween(180),
        label = "pill_bg",
    )
    val border = if (selected) {
        BorderStroke(1.2.dp, palette.brandPine.copy(alpha = 0.55f))
    } else {
        BorderStroke(1.dp, palette.hairline)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(MuqimeRadius.row),
        color = bg,
        border = border,
        modifier = modifier.height(42.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp),
        ) {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(14f),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                ),
            )
        }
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
