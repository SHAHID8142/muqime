package com.muqime.app.core.designsystem

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Calm, non-bouncy Material 3 motion specs honoring Android system animation scale.
 */
object MuqimeMotion {
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    fun areAnimationsEnabled(context: Context): Boolean {
        val globalScale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            )
        }.getOrDefault(1f)
        return globalScale > 0f && ValueAnimator.areAnimatorsEnabled()
    }

    @Composable
    fun rememberEnabled(): Boolean {
        val context = LocalContext.current
        return remember(context) { areAnimationsEnabled(context) }
    }

    fun duration(ms: Int, enabled: Boolean): Int = if (enabled) ms else 0
}

/**
 * Restrained tactile press feedback (subtle opacity dip, zero bouncy scaling).
 */
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    role: Role? = Role.Button,
    pressedScale: Float = 0.985f,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val alpha by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.78f else 1f,
        animationSpec = tween(
            durationMillis = MuqimeMotion.duration(140, motionEnabled),
            easing = MuqimeMotion.EmphasizedDecelerate,
        ),
        label = "tactileAlpha",
    )
    this
        .graphicsLayer {
            this.alpha = alpha
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
}

/**
 * Sculpted top-lit ceramic/glass card with subtle vertical sheen and luminous top edge
 * (zero shadowElevation clipping artifacts).
 */
@Composable
fun SculptedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalMuqimeTheme.current
    val palette = theme.palette
    val shape = RoundedCornerShape(cornerRadius)

    val topSheen = if (theme.isDark) {
        Color.White.copy(alpha = 0.04f)
    } else {
        Color.White
    }
    val topEdge = if (theme.isDark) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.95f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(topSheen, palette.surfaceCard),
                ),
            )
            .border(
                BorderStroke(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(topEdge, palette.hairline),
                    ),
                ),
                shape = shape,
            )
            .padding(contentPadding),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}
