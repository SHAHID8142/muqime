package com.muqime.app.feature.dua

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimePillBadge
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle
import com.muqime.app.core.designsystem.tactileClickable

private enum class DuaHubFilter(val labelBn: String, val labelEn: String) {
    ALL("সব ক্যাটাগরি", "All Topics"),
    DUE("আজকের রিভিশন", "Due Review"),
    PRACTICING("অনুশীলনে", "Practicing"),
    MEMORIZED("মুখস্থ", "Memorized"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DuaHubScreen(
    refreshKey: Int,
    onBack: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenTrainer: (String, Int) -> Unit,
    onOpenSalahDuas: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette
    val haptics = LocalHapticFeedback.current
    val isBn = strings.lang == AppLanguage.BN

    val treasury = remember { runCatching { DailyDuaRepository.loadFromAssets(context) }.getOrNull() }
    val store = remember { DuaTrainerStore(context) }

    val allDuas = treasury?.duas.orEmpty()
    val categories = treasury?.categories.orEmpty()
    val allIds = remember(allDuas) { allDuas.map { it.id } }

    val records = remember(refreshKey, allIds) { store.allRecords(allIds) }
    val dueIds = remember(refreshKey, allIds) { store.dueForReviewIds(allIds) }
    val memorizedCount = remember(records) { records.values.count { it.mastery == DuaMasteryLevel.MEMORIZED } }
    val practicingCount = remember(records) { records.values.count { it.mastery == DuaMasteryLevel.PRACTICING } }
    val nextUnlearned = remember(allDuas, records) {
        allDuas.firstOrNull { records[it.id]?.mastery == DuaMasteryLevel.NEW } ?: allDuas.firstOrNull()
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var activeFilter by rememberSaveable { mutableStateOf(DuaHubFilter.ALL) }

    val indoPakFont = remember { FontFamily(Font(R.font.indopak_quran)) }

    val filteredDuas = remember(searchQuery, activeFilter, allDuas, records, dueIds) {
        val q = searchQuery.trim().lowercase()
        val base = when (activeFilter) {
            DuaHubFilter.ALL -> allDuas
            DuaHubFilter.DUE -> allDuas.filter { it.id in dueIds }
            DuaHubFilter.PRACTICING -> allDuas.filter { records[it.id]?.mastery == DuaMasteryLevel.PRACTICING }
            DuaHubFilter.MEMORIZED -> allDuas.filter { records[it.id]?.mastery == DuaMasteryLevel.MEMORIZED }
        }
        if (q.isEmpty()) base
        else base.filter { d ->
            d.titleBn.lowercase().contains(q) ||
                d.titleEn.lowercase().contains(q) ||
                d.occasionBn.lowercase().contains(q) ||
                d.occasionEn.lowercase().contains(q) ||
                d.translationBn.lowercase().contains(q) ||
                d.transliterationBn.lowercase().contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.surface)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        // Clean Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = if (isBn) "ফিরে যান" else "Back",
                    tint = palette.onSurface,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isBn) "দোয়া ও জিকিরের ভান্ডার" else "Daily Dua & Dhikr Treasury",
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(19f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (isBn) {
                        "হিসনুল মুসলিম ও সহীহ হাদীস ভিত্তিক মুখস্থ ট্রেনার"
                    } else {
                        "Authentic Hisn al-Muslim & Spaced-Review Trainer"
                    },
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

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Sculpted Deep Forest Pine Mastery & Spaced-Review Hero
            item(key = "dua_hero_mastery") {
                val progress = if (allDuas.isEmpty()) 0f else memorizedCount.toFloat() / allDuas.size.toFloat()
                val ctaDuaId = dueIds.firstOrNull() ?: nextUnlearned?.id
                val ctaStartStage = if (dueIds.isNotEmpty()) 1 else 0

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF123524),
                    border = BorderStroke(1.dp, Color(0x33A8EA3B)),
                    shadowElevation = 0.dp,
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF123524), Color(0xFF0A2016)),
                                ),
                            )
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0x38A8EA3B), Color.Transparent),
                                    center = Offset(size.width * 0.86f, size.height * 0.16f),
                                    radius = size.maxDimension * 0.65f,
                                ),
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = if (isBn) "দৈনন্দিন সুন্নত দোয়া ট্রেনিং" else "Daily Sunnah Dua Training",
                                        style = banglaStyle(
                                            TextStyle(
                                                color = Color(0xFFA8EA3B),
                                                fontSize = theme.sp(14f),
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                        ),
                                    )
                                    Text(
                                        text = if (isBn) {
                                            "${toBnDigitsDua(memorizedCount)} / ${toBnDigitsDua(allDuas.size)}টি দোয়া মুখস্থ"
                                        } else {
                                            "$memorizedCount / ${allDuas.size} Duas Memorized"
                                        },
                                        style = banglaTabularStyle(
                                            TextStyle(
                                                color = Color.White,
                                                fontSize = theme.sp(21f),
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        ),
                                    )
                                    Text(
                                        text = if (isBn) {
                                            if (dueIds.isNotEmpty()) {
                                                "আজকের রিভিশনের জন্য ${toBnDigitsDua(dueIds.size)}টি দোয়া প্রস্তুত আছে"
                                            } else if (practicingCount > 0) {
                                                "${toBnDigitsDua(practicingCount)}টি দোয়া অনুশীলনে আছে"
                                            } else {
                                                "প্রতিদিন মাত্র ২ মিনিটে ১টি সহীহ দোয়া মুখস্থ করুন"
                                            }
                                        } else {
                                            if (dueIds.isNotEmpty()) {
                                                "${dueIds.size} dua(s) ready for today's spaced review"
                                            } else {
                                                "Memorize 1 authentic dua a day in 2 minutes"
                                            }
                                        },
                                        style = banglaStyle(
                                            TextStyle(
                                                color = Color(0xFFD5E6DA),
                                                fontSize = theme.sp(14f),
                                                lineHeight = theme.sp(21f),
                                            ),
                                        ),
                                    )
                                }
                                Image(
                                    painter = painterResource(id = R.drawable.learn_3_6_daily_duas_clay),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(64.dp),
                                )
                            }

                            LinearProgressIndicator(
                                progress = { progress.coerceIn(0.03f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = Color(0xFFA8EA3B),
                                trackColor = Color(0x33FFFFFF),
                                drawStopIndicator = {},
                            )

                            if (ctaDuaId != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(MuqimeRadius.pill))
                                        .background(Color(0xFFA8EA3B))
                                        .tactileClickable(role = Role.Button) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenTrainer(ctaDuaId, ctaStartStage)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color(0xFF0E291B),
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Text(
                                            text = if (dueIds.isNotEmpty()) {
                                                if (isBn) "আজকের রিভিশন শুরু করুন (${toBnDigitsDua(dueIds.size)}টি)" else "Start Today's Review (${dueIds.size})"
                                            } else {
                                                if (isBn) "নতুন দোয়া মুখস্থ শুরু করুন" else "Start Learning Next Dua"
                                            },
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            style = banglaStyle(
                                                TextStyle(
                                                    color = Color(0xFF0E291B),
                                                    fontSize = theme.chromeSp(15f),
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Calm Instant Search Input + Status Filter Strip
            item(key = "dua_search_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surfaceRecessed)
                            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.mutedText,
                            modifier = Modifier.size(20.dp),
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = if (isBn) "দোয়া বা মুহূর্ত খুঁজুন... (যেমন: ঘুম, খাওয়া, সফর)" else "Search dua or moment (sleep, eat, travel)...",
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.mutedText,
                                            fontSize = theme.sp(14.5f),
                                        ),
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(15f),
                                    ),
                                ),
                                cursorBrush = SolidColor(palette.brandPine),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isBn) "মুছুন" else "Clear",
                                tint = palette.mutedText,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { searchQuery = "" },
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(DuaHubFilter.entries, key = { it.name }) { filter ->
                            val selected = activeFilter == filter
                            val countSuffix = when (filter) {
                                DuaHubFilter.DUE -> if (dueIds.isNotEmpty()) " (${if (isBn) toBnDigitsDua(dueIds.size) else dueIds.size})" else ""
                                DuaHubFilter.PRACTICING -> if (practicingCount > 0) " (${if (isBn) toBnDigitsDua(practicingCount) else practicingCount})" else ""
                                DuaHubFilter.MEMORIZED -> if (memorizedCount > 0) " (${if (isBn) toBnDigitsDua(memorizedCount) else memorizedCount})" else ""
                                DuaHubFilter.ALL -> ""
                            }
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 38.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(if (selected) palette.brandPine else palette.surfaceRecessed)
                                    .clickable(role = Role.Tab) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activeFilter = filter
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = (if (isBn) filter.labelBn else filter.labelEn) + countSuffix,
                                    maxLines = 1,
                                    softWrap = false,
                                    style = banglaTabularStyle(
                                        TextStyle(
                                            color = if (selected) palette.onBrandPine else palette.secondaryText,
                                            fontSize = theme.chromeSp(14f),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        ),
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // 3. Either Direct Search/Filter Results OR the 6 Life-Moment Categories
            if (searchQuery.isNotBlank() || activeFilter != DuaHubFilter.ALL) {
                if (filteredDuas.isEmpty()) {
                    item(key = "dua_filter_empty") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = if (isBn) "এই তালিকায় এখনো কোনো দোয়া নেই" else "No duas match this filter yet",
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.onSurface,
                                        fontSize = theme.sp(16f),
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                ),
                            )
                            Text(
                                text = if (isBn) {
                                    "যেকোনো ক্যাটাগরি থেকে দোয়া অনুশীলন শুরু করলেই এখানে আপনার প্রগ্রেস দেখা যাবে।"
                                } else {
                                    "Start practicing any dua from the categories to build your review queue."
                                },
                                textAlign = TextAlign.Center,
                                style = banglaStyle(
                                    TextStyle(
                                        color = palette.secondaryText,
                                        fontSize = theme.sp(14.5f),
                                    ),
                                ),
                            )
                        }
                    }
                } else {
                    itemsIndexed(filteredDuas, key = { _, d -> "flt_${d.id}" }) { idx, dua ->
                        DuaCompactListRow(
                            dua = dua,
                            record = records[dua.id] ?: DuaReviewRecord(),
                            isBn = isBn,
                            indoPakFont = indoPakFont,
                            showTopDivider = idx > 0,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val startStage = if (activeFilter == DuaHubFilter.DUE) 1 else 0
                                onOpenTrainer(dua.id, startStage)
                            },
                        )
                    }
                }
            } else {
                item(key = "dua_cat_heading") {
                    Text(
                        text = if (isBn) {
                            "দোয়া ও জিকিরের ${toBnDigitsDua(categories.size)}টি অধ্যায় (${toBnDigitsDua(allDuas.size)}টি সহীহ দোয়া)"
                        } else {
                            "${categories.size} Daily Life Chapters (${allDuas.size} Authentic Duas)"
                        },
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onSurface,
                                fontSize = theme.sp(16.5f),
                                fontWeight = FontWeight.Bold,
                            ),
                        ),
                    )
                }

                itemsIndexed(categories, key = { _, cat -> "cat_${cat.id}" }) { idx, cat ->
                    val catDuas = remember(allDuas, cat.id) { allDuas.filter { it.categoryId == cat.id } }
                    val catMem = catDuas.count { records[it.id]?.mastery == DuaMasteryLevel.MEMORIZED }
                    val (tintBg, tintInk) = categoryMineralTone(cat.accentTone, theme.isDark)

                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (idx > 0) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = palette.hairline,
                                modifier = Modifier.padding(bottom = 12.dp),
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenCategory(cat.id)
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(tintBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = categoryIcon(cat.iconKey),
                                    contentDescription = null,
                                    tint = tintInk,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    itemVerticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isBn) cat.titleBn else cat.titleEn,
                                        style = banglaStyle(
                                            TextStyle(
                                                color = palette.onSurface,
                                                fontSize = theme.sp(16.5f),
                                                fontWeight = FontWeight.Bold,
                                            ),
                                        ),
                                    )
                                    MuqimePillBadge(
                                        text = if (isBn) {
                                            "${toBnDigitsDua(catMem)}/${toBnDigitsDua(catDuas.size)}"
                                        } else {
                                            "$catMem/${catDuas.size}"
                                        },
                                        backgroundColor = tintBg,
                                        contentColor = tintInk,
                                        cornerRadius = 8.dp,
                                        horizontalPadding = 8.dp,
                                        verticalPadding = 2.dp,
                                    )
                                }
                                Text(
                                    text = if (isBn) cat.subtitleBn else cat.subtitleEn,
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.secondaryText,
                                            fontSize = theme.sp(14f),
                                            lineHeight = theme.sp(21f),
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
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }

                // Cross-link to Unit 3 Salah & Wudu Duas
                item(key = "dua_salah_link") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HorizontalDivider(thickness = 1.dp, color = palette.hairline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.surfaceRecessed.copy(alpha = 0.65f))
                                .clickable(role = Role.Button) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenSalahDuas()
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = palette.brandPine,
                                modifier = Modifier.size(24.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) "নামাজ, ওযু, আযান ও মসজিদের ২২টি দোয়া" else "22 Salah, Wudu, Adhan & Mosque Duas",
                                    style = banglaStyle(
                                        TextStyle(
                                            color = palette.onSurface,
                                            fontSize = theme.sp(15f),
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    ),
                                )
                                Text(
                                    text = if (isBn) "ছানা, তাশাহহুদ, দরুদ, দোয়া-এ-কুনূত ও সালামের পরের জিকির" else "Thana, Tashahhud, Durood, Qunoot & Post-Salah Adhkar",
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
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DuaCompactListRow(
    dua: DailyDuaItem,
    record: DuaReviewRecord,
    isBn: Boolean,
    indoPakFont: FontFamily,
    showTopDivider: Boolean,
    onClick: () -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette

    Column(modifier = Modifier.fillMaxWidth()) {
        if (showTopDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = palette.hairline,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onClick)
                .padding(vertical = 6.dp, horizontal = 2.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (isBn) dua.titleBn else dua.titleEn,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(16f),
                            fontWeight = FontWeight.Bold,
                        ),
                    ),
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Icon(
                    imageVector = if (record.mastery == DuaMasteryLevel.MEMORIZED) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.ChevronRight
                    },
                    contentDescription = null,
                    tint = if (record.mastery == DuaMasteryLevel.MEMORIZED) palette.brandPine else palette.mutedText,
                    modifier = Modifier.size(20.dp),
                )
            }

            Text(
                text = if (isBn) dua.occasionBn else dua.occasionEn,
                style = banglaStyle(
                    TextStyle(
                        color = palette.secondaryText,
                        fontSize = theme.sp(14f),
                    ),
                ),
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.arabicIndopak,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Right,
                    style = TextStyle(
                        fontFamily = indoPakFont,
                        color = palette.onSurface.copy(alpha = 0.88f),
                        fontSize = theme.sp(20f),
                        lineHeight = theme.sp(36f),
                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val gradeLabel = when (dua.grading) {
                    "sahih" -> if (isBn) "সহীহ হাদীস" else "Sahih"
                    else -> if (isBn) "হাসান হাদীস" else "Hasan"
                }
                MuqimePillBadge(
                    text = gradeLabel,
                    backgroundColor = palette.badgeSage,
                    contentColor = palette.onBadgeSage,
                    cornerRadius = 8.dp,
                    horizontalPadding = 8.dp,
                    verticalPadding = 2.dp,
                )
                val (mLabel, mBg, mFg) = when (record.mastery) {
                    DuaMasteryLevel.MEMORIZED -> Triple(
                        if (isBn) "মুখস্থ ✓" else "Memorized ✓",
                        palette.brandPine.copy(alpha = if (theme.isDark) 0.24f else 0.14f),
                        palette.brandPine,
                    )
                    DuaMasteryLevel.PRACTICING -> Triple(
                        if (isBn) "অনুশীলনে" else "Practicing",
                        palette.badgePeach,
                        palette.onBadgePeach,
                    )
                    DuaMasteryLevel.NEW -> Triple(
                        if (isBn) "নতুন" else "New",
                        palette.surfaceRecessed,
                        palette.mutedText,
                    )
                }
                MuqimePillBadge(
                    text = mLabel,
                    backgroundColor = mBg,
                    contentColor = mFg,
                    cornerRadius = 8.dp,
                    horizontalPadding = 8.dp,
                    verticalPadding = 2.dp,
                )
            }
        }
    }
}

internal fun categoryIcon(key: String): ImageVector = when (key) {
    "wb_sunny" -> Icons.Rounded.WbSunny
    "bedtime" -> Icons.Rounded.Bedtime
    "water" -> Icons.Rounded.WaterDrop
    "restaurant" -> Icons.Rounded.Restaurant
    "checkroom" -> Icons.Rounded.Checkroom
    "home" -> Icons.Rounded.Home
    "explore" -> Icons.Rounded.Explore
    "favorite" -> Icons.Rounded.Favorite
    "healing" -> Icons.Rounded.HealthAndSafety
    else -> Icons.Rounded.AutoStories
}

internal fun categoryMineralTone(tone: String, isDark: Boolean): Pair<Color, Color> = when (tone) {
    "indigo" -> if (isDark) Color(0xFF1C2738) to Color(0xFF9AC5F4) else Color(0xFFE7EFF8) to Color(0xFF1F456E)
    "teal" -> if (isDark) Color(0xFF132E2D) to Color(0xFF7AD8D1) else Color(0xFFE3F3F1) to Color(0xFF145954)
    "amber" -> if (isDark) Color(0xFF332614) to Color(0xFFF2C27A) else Color(0xFFFAF0DF) to Color(0xFF7A4E10)
    "plum" -> if (isDark) Color(0xFF2E1E30) to Color(0xFFDAA9E3) else Color(0xFFF3E9F5) to Color(0xFF5D2E66)
    "terracotta" -> if (isDark) Color(0xFF342019) to Color(0xFFF2AE91) else Color(0xFFFBECE5) to Color(0xFF8A3B12)
    else -> if (isDark) Color(0xFF162D20) to Color(0xFFA8EA3B) else Color(0xFFE7F2E8) to Color(0xFF123524)
}
