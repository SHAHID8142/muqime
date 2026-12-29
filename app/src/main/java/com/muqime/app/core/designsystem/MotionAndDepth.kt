package com.muqime.app.core.designsystem

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role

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

    fun <T> decelTween(ms: Int, enabled: Boolean): FiniteAnimationSpec<T> = tween(
        durationMillis = duration(ms, enabled),
        easing = EmphasizedDecelerate,
    )

    fun <T> accelTween(ms: Int, enabled: Boolean): FiniteAnimationSpec<T> = tween(
        durationMillis = duration(ms, enabled),
        easing = EmphasizedAccelerate,
    )

    fun colorTween(ms: Int = 180, enabled: Boolean): FiniteAnimationSpec<Color> = tween(
        durationMillis = duration(ms, enabled),
        easing = EmphasizedDecelerate,
    )
}

/**
 * Restrained native Android tactile press feedback:
 * preserves Material ripple indication while gently scaling compact targets (clamped >= 0.96f)
 * and gracefully reducing to instant feedback when system animations are disabled.
 */
fun Modifier.tactileClickable(
    enabled: Boolean = true,
    role: Role? = Role.Button,
    pressedScale: Float = 0.97f,
    useRipple: Boolean = true,
    onClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val motionEnabled = MuqimeMotion.rememberEnabled()
    val safeScale = pressedScale.coerceIn(0.96f, 1f)
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && motionEnabled) safeScale else 1f,
        animationSpec = MuqimeMotion.decelTween(140, motionEnabled),
        label = "tactileScale",
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = if (useRipple) LocalIndication.current else null,
            enabled = enabled,
            role = role,
            onClick = onClick,
        )
}
