package com.muqime.app.feature.more

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.SculptedCard
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.tactileClickable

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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = MuqimeSpacing.base,
            vertical = MuqimeSpacing.base,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "more_title") {
            Text(
                text = strings.tabMore,
                style = banglaStyle(
                    TextStyle(
                        color = palette.onSurface,
                        fontSize = theme.sp(22f),
                        fontWeight = FontWeight.Bold,
                    ),
                ),
            )
        }

        // Brand Summary Banner
        item(key = "more_brand_card") {
            SculptedCard(cornerRadius = MuqimeRadius.card, contentPadding = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.home_sanctuary_lantern_clay),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(52.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (isBn) "মুক্বীম (MUQIME)" else "MUQIME",
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(17f),
                                        fontWeight = FontWeight.Bold,
                                    ),
                                ),
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(palette.surfaceRecessed)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = state.versionLabel,
                                    color = palette.mutedText,
                                    fontSize = theme.sp(11.5f),
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                        Text(
                            text = "${state.cityDisplay} · ${state.hijriDate}",
                            style = banglaStyle(
                                TextStyle(
                                    color = palette.mutedText,
                                    fontSize = theme.sp(13f),
                                ),
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Section 1: Islamic Tools
        item(key = "more_tools") {
            SectionGroupCard(
                title = if (isBn) "ইসলামিক টুলস" else "Islamic Tools",
            ) {
                MoreImageRow(
                    iconRes = R.drawable.kaaba_qibla_clay,
                    title = strings.tabQibla,
                    subtitle = state.qiblaSummary,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenQibla()
                    },
                )
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                MoreImageRow(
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
        }

        // Section 2: Study & Recitation Library
        item(key = "more_library") {
            SectionGroupCard(
                title = if (isBn) "শেখা ও তিলাওয়াত" else "Study & Recitation",
            ) {
                MoreImageRow(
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
                MoreImageRow(
                    iconRes = R.drawable.learn_3_5_post_salah_clay,
                    title = if (isBn) "দোয়া ও তাসবিহ" else "Duas & Adhkar",
                    subtitle = if (isBn) {
                        "নামাজ, ওযু, আযান ও মসজিদের ১৯টি দোয়া"
                    } else {
                        "19 authentic Salah, Wudu, Adhan & Mosque duas"
                    },
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenDuaLibrary()
                    },
                )
                HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                MoreImageRow(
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
        }

        // Section 3: App Settings & Offline Guarantee
        item(key = "more_preferences") {
            SectionGroupCard(
                title = if (isBn) "অ্যাপ ও সেটিংস" else "App & Preferences",
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .tactileClickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenSettings()
                        }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceRecessed),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = palette.brandPine,
                            modifier = Modifier.size(22.dp),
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
                                    fontSize = theme.sp(12.5f),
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
            }
        }

        item(key = "more_privacy") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.surfaceCard,
                border = BorderStroke(1.dp, palette.hairline),
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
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
                                fontSize = theme.sp(12.5f),
                                lineHeight = theme.sp(19f),
                            ),
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionGroupCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    SculptedCard(cornerRadius = MuqimeRadius.card, contentPadding = 16.dp) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = banglaStyle(
                    TextStyle(
                        color = palette.brandPine,
                        fontSize = theme.sp(13f),
                        fontWeight = FontWeight.Bold,
                    ),
                ),
            )
            content()
        }
    }
}

@Composable
private fun MoreImageRow(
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
            .clip(RoundedCornerShape(14.dp))
            .tactileClickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(42.dp),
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
                        fontSize = theme.sp(12.5f),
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
}
