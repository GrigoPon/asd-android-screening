package com.example.asdscreening.ui.trials

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.asdscreening.ui.common.TrialScaffold
import com.example.asdscreening.ui.common.drawBear
import com.example.asdscreening.ui.theme.Palette
import kotlin.math.PI
import kotlin.math.sin

/** Проба 1 «Дорожка для Медвежонка» (динамический праксис, III блок, LSTM). */
@Composable
fun Trial1Screen(onNext: () -> Unit) = TrialScaffold("Проведи линию по дорожке", onNext) {
    val road = Path()
    var x = 380f
    road.moveTo(x, 600f)
    while (x <= 1560f) {
        road.lineTo(x, 600f - 60f * sin(2f * PI.toFloat() * (x - 380f) / 596f))
        x += 10f
    }
    drawPath(road, Palette.Pale, style = Stroke(120f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // домик
    drawRoundRect(Palette.Sand, Offset(1499f, 447f), Size(318f, 79f), CornerRadius(30f))
    drawRect(Palette.Sand, Offset(1538f, 526f), Size(238f, 201f))
    drawRoundRect(Palette.Brown, Offset(1538f, 567f), Size(80f, 80f), CornerRadius(12f))
    drawRoundRect(Palette.Brown, Offset(1640f, 550f), Size(44f, 44f), CornerRadius(8f))
    drawRoundRect(Palette.Brown, Offset(1706f, 550f), Size(44f, 44f), CornerRadius(8f))
    drawBear(260f, 570f, 1.4f)
}
