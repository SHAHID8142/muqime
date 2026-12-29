package com.muqime.app.feature.more

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimePillBadge
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle

data class MoreScreenState(
    val cityDisplay: String,
    val hijriDate: String,
    val qiblaSummary: String,
    val settingsSummary: String,
    val versionLabel: String,
)

@Composable
fun MoreScreen(
    state: MoreScreenState,
    listState: LazyListState = rememberLazyListState(),
    onOpenQibla: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSurahLibrary: () -> Unit,
    onOpenDuaLibrary: () -> Unit,
    onOpenWuduCourse: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = MuqimeSpacing.lg,
            vertical = MuqimeSpacing.base,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Open Editorial Brand Header directly on canvas (zero wrapper box/card!)
        item(key = "more_brand_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Image(
                    painter = painterResource(
                        id = if (theme.isDark) R.drawable.ic_brand_logo_dark else R.drawable.ic_brand_logo,
                    ),
                    contentDescription = "MUQIME",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(width = 52.dp, height = 48.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    @OptIn(ExperimentalLayoutApi::class)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isBn) "মুক্বীম (MUQIME)" else "MUQIME",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.onSurface,
                                    fontSize = theme.sp(20f),
                                    fontWeight = FontWeight.Bold,
                                ),
                            ),
                        )
                        MuqimePillBadge(
                            text = state.versionLabel,
                            backgroundColor = palette.surfaceRecessed,
                            contentColor = palette.mutedText,
                            baseSp = 13.5f,
                            cornerRadius = 8.dp,
                            horizontalPadding = 8.dp,
                            verticalPadding = 2.dp,
                            tabular = true,
                        )
                    }
                    Text(
                        text = "${state.cityDisplay} · ${state.hijriDate}",
                        style = banglaStyle(
                            TextStyle(
                                color = palette.mutedText,
                                fontSize = theme.sp(14f),
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Section 1: Islamic Tools (Seamless Canvas Rows + Crisp Hairline Dividers)
        item(key = "more_section_tools") {
            SeamlessSectionHeader(
                title = if (isBn) "ইসলামিক টুলস" else "Islamic Tools",
            )
            SeamlessImageRow(
                iconRes = R.drawable.kaaba_qibla_clay,
                title = strings.tabQibla,
                subtitle = state.qiblaSummary,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenQibla()
                },
            )
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            SeamlessImageRow(
                iconRes = R.drawable.calendar_hijri_clay,
                title = strings.tabCalendar,
                subtitle = if (isBn) {
                    "আরবি (হিজরি), ইংরেজি ও বাংলা তারিখ"
                } else {
                    "Arabic (Hijri), English & Bengali dates"
                },
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenCalendar()
                },
            )
        }

        // Section 2: Study & Recitation Libraries
        item(key = "more_section_library") {
            Spacer(Modifier.height(6.dp))
            SeamlessSectionHeader(
                title = if (isBn) "শেখা ও তিলাওয়াত" else "Study & Recitation",
            )
            SeamlessImageRow(
                iconRes = R.drawable.surah_library_mushaf_clay,
                title = if (isBn) "সূরা লাইব্রেরি ও অডিও" else "Surah Library & Audio",
                subtitle = if (isBn) {
                    "সূরা ফাতিহা, আয়াতুল কুরসি ও ১০টি ছোট সূরা"
                } else {
                    "Al-Fatihah, Ayatul Kursi & 10 short surahs"
                },
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenSurahLibrary()
                },
            )
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            SeamlessImageRow(
                iconRes = R.drawable.learn_3_5_post_salah_clay,
                title = if (isBn) "দোয়া ও তাসবিহ" else "Duas & Adhkar",
                subtitle = if (isBn) {
                    "নামাজ, ওযু, দোয়া-এ-কুনূত ও মসজিদের ২২টি দোয়া"
                } else {
                    "22 authentic Salah, Wudu, Qunoot & Mosque duas"
                },
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenDuaLibrary()
                },
            )
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
            SeamlessImageRow(
                iconRes = R.drawable.wudu_hero_clay,
                title = if (isBn) "ওযু ও পবিত্রতা গাইড" else "Wudu & Purity Guide",
                subtitle = if (isBn) {
                    "নামাজের শর্ত, ধাপে ধাপে ওযু ও ভঙ্গের কারণ"
                } else {
                    "Conditions of Salah, step-by-step Wudu & nullifiers"
                },
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenWuduCourse()
                },
            )
        }

        // Section 3: App & Settings
        item(key = "more_section_settings") {
            Spacer(Modifier.height(6.dp))
            SeamlessSectionHeader(
                title = if (isBn) "অ্যাপ ও সেটিংস" else "App & Preferences",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenSettings()
                    }
                    .padding(vertical = 13.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceRecessed),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = palette.brandPine,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = strings.tabSettings,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(15.5f),
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ),
                    )
                    Text(
                        text = state.settingsSummary,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.mutedText,
                                fontSize = theme.sp(14f),
                            ),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.mutedText,
                )
            }
            HorizontalDivider(thickness = 1.dp, color = palette.hairline)
        }

        // Quiet Offline & Privacy Note on Canvas
        item(key = "more_privacy") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp, start = 2.dp, end = 2.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = palette.brandPine,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                )
                Text(
                    text = strings.privacyBody,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                            lineHeight = theme.sp(21f),
                        ),
                    ),
                )
            }
        }
    }
}

@Composable
private fun SeamlessSectionHeader(title: String) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Text(
        text = title,
        style = banglaStyle(
            TextStyle(
                color = palette.brandPine,
                fontSize = theme.sp(14f),
                fontWeight = FontWeight.Bold,
            ),
        ),
        modifier = Modifier.padding(top = 4.dp, bottom = 6.dp, start = 2.dp),
    )
}

@Composable
private fun SeamlessImageRow(
    @DrawableRes iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(40.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = banglaStyle(
                    TextStyle(
                        color = palette.mutedText,
                        fontSize = theme.sp(14f),
                        lineHeight = theme.sp(20f),
                    ),
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = palette.mutedText,
        )
    }
}
