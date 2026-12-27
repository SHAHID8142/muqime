package com.muqime.app.feature.learn

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muqime.app.R
import com.muqime.app.core.designsystem.LocalMuqimeStrings
import com.muqime.app.core.designsystem.LocalMuqimeTheme
import com.muqime.app.core.designsystem.MuqimeRadius
import com.muqime.app.core.designsystem.MuqimeSpacing
import com.muqime.app.core.designsystem.banglaStyle

@Composable
fun LearnPlaceholderScreen(modifier: Modifier = Modifier) {
    val theme = LocalMuqimeTheme.current
    val strings = LocalMuqimeStrings.current
    val palette = theme.palette

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(MuqimeSpacing.base),
        verticalArrangement = Arrangement.spacedBy(MuqimeSpacing.base),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = strings.learnTitle,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(22f),
                            fontWeight = FontWeight.Bold,
                        )
                    ),
                )
                Text(
                    text = strings.learnSubtitle,
                    style = banglaStyle(
                        TextStyle(color = palette.secondaryText, fontSize = theme.sp(14.5f))
                    ),
                )
            }
        }

        item {
            LearnPreviewCard(
                iconRes = R.drawable.wudu_hero_clay,
                badge = strings.learnStep1Badge,
                title = strings.learnStep1Title,
                subtitle = strings.learnStep1Sub,
            )
        }

        item {
            LearnPreviewCard(
                iconRes = R.drawable.fard_salah_unit_clay,
                badge = strings.learnStep2Badge,
                title = strings.learnStep2Title,
                subtitle = strings.learnStep2Sub,
            )
        }

        item {
            LearnPreviewCard(
                iconRes = R.drawable.recitation_audio_unit_clay,
                badge = strings.learnStep3Badge,
                title = strings.learnStep3Title,
                subtitle = strings.learnStep3Sub,
            )
        }
    }
}

@Composable
private fun LearnPreviewCard(
    @DrawableRes iconRes: Int,
    badge: String,
    title: String,
    subtitle: String,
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
        Row(
            modifier = Modifier.padding(MuqimeSpacing.base),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(54.dp),
            )
            Spacer(Modifier.width(MuqimeSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    color = palette.badgeSage,
                    shape = RoundedCornerShape(MuqimeRadius.pill),
                ) {
                    Text(
                        text = badge,
                        style = banglaStyle(
                            TextStyle(
                                color = palette.onBadgeSage,
                                fontSize = theme.sp(14f),
                                fontWeight = FontWeight.SemiBold,
                            )
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = title,
                    style = banglaStyle(
                        TextStyle(
                            color = palette.onSurface,
                            fontSize = theme.sp(17f),
                            fontWeight = FontWeight.Bold,
                        )
                    ),
                )
                Text(
                    text = subtitle,
                    style = banglaStyle(
                        TextStyle(color = palette.secondaryText, fontSize = theme.sp(14f))
                    ),
                )
            }
        }
    }
}
