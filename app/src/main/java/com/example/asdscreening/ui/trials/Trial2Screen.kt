package com.example.asdscreening.ui.trials

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.asdscreening.ui.common.TrialScaffold
import com.example.asdscreening.ui.theme.Palette

/** Проба 2 «Собери домик» (пространственный гнозис, II блок, CNN). Слева эталон, справа холст. */
@Composable
fun Trial2Screen(onNext: () -> Unit) = TrialScaffold("Скопируй фигуру", onNext) {
    val c = Palette.DarkGreen
    val st = Stroke(5f, join = StrokeJoin.Round)
    drawRect(c, Offset(282f, 614f), Size(399f, 279f), style = st)
    drawLine(c, Offset(282f, 614f), Offset(681f, 893f), 5f)
    drawLine(c, Offset(681f, 614f), Offset(282f, 893f), 5f)
    val roof = Path().apply { moveTo(282f, 614f); lineTo(481f, 456f); lineTo(681f, 614f) }
    drawPath(roof, c, style = st)
    drawLine(
        Palette.Pale.copy(alpha = 0.6f), Offset(960f, 230f), Offset(960f, 1120f), 3f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 14f)),
    )
    // TODO: ограничить рисование правой половиной экрана
}
