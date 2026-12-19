package com.example.asdscreening.ui.trials

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import com.example.asdscreening.data.TrialLogger
import com.example.asdscreening.input.StylusInkLayer
import com.example.asdscreening.ui.common.TrialScaffold
import com.example.asdscreening.ui.common.drawBear
import com.example.asdscreening.ui.screens.SessionConfig
import com.example.asdscreening.ui.theme.Palette

/**
 * Проба 1 «Дорожка для Медвежонка» (динамический праксис, III блок, LSTM).
 * Перо -> Input Engine (StylusInkLayer) -> TrialLogger -> CSV (trial_id = praxis_pattern).
 * CSV записывается при выходе из пробы.
 */
@Composable
fun Trial1Screen(session: SessionConfig, onNext: () -> Unit) {
    val context = LocalContext.current
    val logger = remember { TrialLogger(context, session, trialType = "praxis_pattern") }
    DisposableEffect(Unit) { onDispose { logger.finish() } }

    TrialScaffold(
        title = "Проведи линию по дорожке",
        onNext = onNext,
        ink = false, // рисование теперь делает StylusInkLayer
        overlay = {
            StylusInkLayer(onSample = { s -> logger.log(s, Trial1Geometry.isOffRoad(s.refX, s.refY)) })
        },
    ) {
        val pts = Trial1Geometry.roadPoints
        val road = Path().apply {
            moveTo(pts[0].x, pts[0].y)
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
        }
        drawPath(
            road, Palette.Pale,
            style = Stroke(Trial1Geometry.ROAD_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        // домик
        drawRoundRect(Palette.Sand, Offset(1499f, 447f), Size(318f, 79f), CornerRadius(30f))
        drawRect(Palette.Sand, Offset(1538f, 526f), Size(238f, 201f))
        drawRoundRect(Palette.Brown, Offset(1538f, 567f), Size(80f, 80f), CornerRadius(12f))
        drawRoundRect(Palette.Brown, Offset(1640f, 550f), Size(44f, 44f), CornerRadius(8f))
        drawRoundRect(Palette.Brown, Offset(1706f, 550f), Size(44f, 44f), CornerRadius(8f))
        drawBear(260f, 570f, 1.4f)
    }
}
