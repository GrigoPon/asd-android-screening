package com.example.asdscreening.ui.trials

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import com.example.asdscreening.ui.common.TrialScaffold
import com.example.asdscreening.ui.common.drawButterfly
import com.example.asdscreening.ui.theme.Palette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun lemniscate(theta: Float) = Offset(960f + 600f * cos(theta), 640f + 250f * sin(2f * theta))

/**
 * Проба 10 «Полёт бабочки» (плавное прослеживание, I+III блоки).
 * Бабочка летит по восьмёрке с постоянной скоростью. TODO: запись obj_x/y, pen_x/y, gaze_x/y, sync_lag_ms.
 */
@Composable
fun Trial10Screen(onNext: () -> Unit) {
    val t by rememberInfiniteTransition(label = "fly").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "t",
    )
    TrialScaffold("Следуй за бабочкой", onNext) {
        // пунктир траектории
        for (i in 0 until 90) {
            drawCircle(Palette.Pale, 4f, lemniscate(i / 90f * 2f * PI.toFloat()))
        }
        val p = lemniscate(t * 2f * PI.toFloat())
        drawButterfly(p.x, p.y, 1.1f, 0f)
    }
}
