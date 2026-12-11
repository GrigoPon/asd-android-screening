package com.example.asdscreening.ui.trials

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.asdscreening.ui.common.TrialScaffold
import com.example.asdscreening.ui.common.drawBear
import com.example.asdscreening.ui.theme.Palette

/**
 * Проба 9 «Закрась круг» (микромоторика, I+II блоки).
 * ВНИМАНИЕ: в ТЗ диаметр круга 80dp; на макете взят ~460 для наглядности — уточнить.
 * TODO: fill_density, pressure_std, border_overflow.
 */
@Composable
fun Trial9Screen(onNext: () -> Unit) = TrialScaffold("Закрась круг", onNext, inkWidth = 40f) {
    drawCircle(Palette.Green, 230f, Offset(960f, 680f), style = Stroke(12f))
    drawBear(300f, 900f, 0.9f)
}
