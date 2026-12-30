package com.muqime.app.feature.dua

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.AppLanguage
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.banglaStyle
import com.muqime.app.core.designsystem.banglaTabularStyle

@Composable
fun DuaCategoryScreen(
    categoryId: String,
    refreshKey: Int,
    onBack: () -> Unit,
    onOpenTrainer: (String, Int) -> Unit,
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

    val category = remember(treasury, categoryId) {
        treasury?.categories?.firstOrNull { it.id == categoryId }
    }
    val duas = remember(treasury, categoryId) {
        treasury?.duas?.filter { it.categoryId == categoryId }.orEmpty()
    }
    val records = remember(refreshKey, duas) { store.allRecords(duas.map { it.id }) }
    val memorizedCount = records.values.count { it.mastery == DuaMasteryLevel.MEMORIZED }
    val progress = if (duas.isEmpty()) 0f else memorizedCount.toFloat() / duas.size.toFloat()
    val indoPakFont = remember { FontFamily(Font(R.font.indopak_quran)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.surface)
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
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
                    text = if (isBn) category?.titleBn ?: "দোয়া" else category?.titleEn ?: "Duas",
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
                        "${toBnDigitsDua(memorizedCount)} / ${toBnDigitsDua(duas.size)}টি মুখস্থ"
                    } else {
                        "$memorizedCount / ${duas.size} memorized"
                    },
                    style = banglaTabularStyle(
                        TextStyle(
                            color = palette.mutedText,
                            fontSize = theme.sp(14f),
                        ),
                    ),
                )
            }
        }

        LinearProgressIndicator(
            progress = { progress.coerceIn(0.03f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = palette.brandPine,
            trackColor = palette.surfaceRecessed,
            drawStopIndicator = {},
        )

        if (category != null) {
            val (tintBg, tintInk) = categoryMineralTone(category.accentTone, theme.isDark)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 10.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tintBg.copy(alpha = 0.72f))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tintBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = categoryIcon(category.iconKey),
                        contentDescription = null,
                        tint = tintInk,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Text(
                    text = if (isBn) category.subtitleBn else category.subtitleEn,
                    style = banglaStyle(
                        TextStyle(
                            color = tintInk,
                            fontSize = theme.sp(14.5f),
                            lineHeight = theme.sp(21.5f),
                        ),
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = palette.hairline)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(duas, key = { _, d -> "cat_dua_${d.id}" }) { idx, dua ->
                DuaCompactListRow(
                    dua = dua,
                    record = records[dua.id] ?: DuaReviewRecord(),
                    isBn = isBn,
                    indoPakFont = indoPakFont,
                    showTopDivider = idx > 0,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenTrainer(dua.id, 0)
                    },
                )
            }
        }
    }
}
