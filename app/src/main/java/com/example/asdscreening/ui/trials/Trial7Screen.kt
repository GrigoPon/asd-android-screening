package com.example.asdscreening.ui.trials

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.asdscreening.ui.common.TrialScaffold
import com.example.asdscreening.ui.common.drawApple
import com.example.asdscreening.ui.common.drawBear
import com.example.asdscreening.ui.theme.Palette

private val MAIN = listOf(
    300f to 300f, 1000f to 300f, 1000f to 520f, 500f to 520f, 500f to 760f,
    1250f to 760f, 1250f to 420f, 1620f to 420f, 1620f to 900f,
)

/**
 * Проба 7 «Лабиринт» (планирование, III блок). Ширина коридора 130 (в ТЗ — не менее 60dp).
 * TODO: проверка выходов за границы коридора (is_error), задержки на развилках, возвраты назад.
 */
@Composable
fun Trial7Screen(onNext: () -> Unit) = TrialScaffold("Проведи мишку к яблоку", onNext) {
    val st = Stroke(130f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun path(vararg pts: Pair<Float, Float>) = Path().apply {
        moveTo(pts[0].first, pts[0].second)
        for (i in 1 until pts.size) lineTo(pts[i].first, pts[i].second)
    }
    drawPath(path(*MAIN.toTypedArray()), Palette.Pale, style = st)
    drawPath(path(500f to 760f, 500f to 1000f, 850f to 1000f), Palette.Pale, style = st) // тупик
    drawPath(path(1250f to 760f, 1250f to 1000f), Palette.Pale, style = st)              // тупик
    drawBear(300f, 285f, 0.62f)
    drawApple(1620f, 925f)
}
