package com.muqime.app.feature.prayertimes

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun PrayerTimesScreen(
    uiState: PrayerTimesUiState,
    store: PrayerTimesStore,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val zoneId = ZoneId.systemDefault()
    val today = uiState.now.atZone(zoneId).toLocalDate()
    val schedule = uiState.schedule
    val nextSnapshot = uiState.nextSnapshot

    var editingKey by remember { mutableStateOf<PrayerKey?>(null) }
    var showCityPicker by remember { mutableStateOf(false) }

    val dailyKeys = listOf(
        PrayerKey.FAJR to R.drawable.fajr_dawn_clay,
        PrayerKey.DHUHR to R.drawable.dhuhr_sun_clay,
        PrayerKey.ASR to R.drawable.asr_afternoon_clay,
        PrayerKey.MAGHRIB to R.drawable.maghrib_sunset_clay,
        PrayerKey.ISHA to R.drawable.isha_night_clay,
    )

    val rows = dailyKeys.map { (key, iconRes) ->
        val cfg = uiState.configs[key] ?: PrayerAlarmConfig()
        val resolved = PrayerCalculator.resolveConfiguredInstant(
            key = key,
            baseInstant = schedule.baseInstantFor(key),
            config = cfg,
            date = today,
            zoneId = zoneId,
        )
        PrayerRowDisplay(
            key = key,
            nameBn = strings.prayerName(key),
            iconRes = iconRes,
            formattedTime = formatLocalizedTime(resolved, strings.lang, zoneId),
            isNext = nextSnapshot.nextKey == key,
            config = cfg,
        )
    }

    val jummahCfg = uiState.configs[PrayerKey.JUMMAH] ?: PrayerAlarmConfig()
    val jummahInstant = PrayerCalculator.resolveConfiguredInstant(
        key = PrayerKey.JUMMAH,
        baseInstant = schedule.dhuhr,
        config = jummahCfg,
        date = today,
        zoneId = zoneId,
    )

    if (!uiState.loaded) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(MuqimeSpacing.base),
            verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.base),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.card))
                    .background(palette.surfaceRecessed),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(MuqimeRadius.card))
                    .background(palette.surfaceCard),
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = MuqimeSpacing.lg,
            vertical = MuqimeSpacing.base,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "prayer_header", contentType = "prayer_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatLocalizedHijriDate(today, strings.lang),
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(21f),
                                fontWeight = FontWeight.Bold,
                            )
                        ),
                    )
                    Text(
                        text = formatLocalizedSecondaryDates(uiState.now.atZone(zoneId), strings.lang),
                        style = banglaStyle(
                            TextStyle(color = palette.mutedText, fontSize = theme.sp(14f))
                        ),
                    )
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(MuqimeRadius.pill))
                        .background(palette.surfaceRecessed)
                        .clickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showCityPicker = true
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = palette.brandPine,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    val cityDisplay = if (strings.lang == AppLanguage.BN) {
                        uiState.city.nameBn
                    } else {
                        uiState.city.id.replace("_", " ").replaceFirstChar { it.uppercase() }
                    }
                    Text(
                        text = cityDisplay,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        ),
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (strings.lang == AppLanguage.BN) "জেলা বদলান" else "Change district",
                        tint = palette.mutedText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        item(key = "prayer_hero", contentType = "prayer_hero") {
            PrayerHeroCard(
                snapshot = nextSnapshot,
                schedule = schedule,
                now = uiState.now,
                onPressNextPrayer = { editingKey = it },
            )
        }

        item(key = "prayer_rows", contentType = "prayer_rows") {
            PrayerRowList(
                rows = rows,
                sunriseFormatted = formatLocalizedTime(schedule.sunrise, strings.lang, zoneId),
                onTogglePrayer = { key, enabled ->
                    val cur = uiState.configs[key] ?: PrayerAlarmConfig()
                    store.savePrayerConfig(key, cur.copy(enabled = enabled))
                },
                onPressRow = { editingKey = it },
            )
        }

        item(key = "prayer_jummah", contentType = "prayer_jummah") {
            JummahCard(
                formattedTime = formatLocalizedTime(jummahInstant, strings.lang, zoneId),
                config = jummahCfg,
                now = uiState.now,
                onToggle = { enabled ->
                    store.savePrayerConfig(PrayerKey.JUMMAH, jummahCfg.copy(enabled = enabled))
                },
                onPress = { editingKey = PrayerKey.JUMMAH },
            )
        }

        item(key = "prayer_footer", contentType = "prayer_footer") {
            Text(
                text = "${strings.methodTitle(uiState.calcMethod)} · ${strings.madhabTitle(uiState.asrMadhab)} · ${strings.footerTapHint}",
                textAlign = TextAlign.Center,
                style = banglaStyle(
                    TextStyle(
                        color = palette.mutedText,
                        fontSize = theme.sp(14f),
                        lineHeight = theme.sp(21f),
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
        }
    }

    editingKey?.let { key ->
        val cfg = uiState.configs[key] ?: PrayerAlarmConfig()
        PrayerEditSheet(
            prayerKey = key,
            baseInstant = schedule.baseInstantFor(key),
            initialConfig = cfg,
            onDismiss = { editingKey = null },
            onSave = { nextCfg ->
                store.savePrayerConfig(key, nextCfg)
                editingKey = null
            },
            onReset = {
                store.resetPrayerConfig(key)
                editingKey = null
            },
        )
    }

    if (showCityPicker) {
        CityPickerSheet(
            currentCity = uiState.city,
            onSelectCity = { store.setCity(it) },
            onDismiss = { showCityPicker = false },
        )
    }
}
