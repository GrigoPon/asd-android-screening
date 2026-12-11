package com.example.asdscreening.ui.trials

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.asdscreening.ui.common.RefText
import com.example.asdscreening.ui.common.TrialScaffold
import com.example.asdscreening.ui.theme.Palette

private val DOTS = listOf(
    Offset(643f, 923f), Offset(643f, 601f), Offset(955f, 368f),
    Offset(1268f, 601f), Offset(1268f, 923f), Offset(955f, 923f),
)

/** Проба 4 «Соедини по точкам» (зрительно-моторная координация, II+III блоки). */
@Composable
fun Trial4Screen(onNext: () -> Unit) = TrialScaffold(
    "Соедини точки по порядку", onNext,
    overlay = { m ->
        DOTS.forEachIndexed { i, p -> RefText(m, "${i + 1}", p.x, p.y, sizeSp = 24, color = Palette.Ivory) }
    },
) {
    // уменьшенная схема-образец в правом верхнем углу
    val scheme = Path().apply {
        moveTo(1524f, 326f); lineTo(1524f, 197f); lineTo(1650f, 105f)
        lineTo(1775f, 197f); lineTo(1775f, 326f); close()
    }
    drawPath(scheme, Palette.Green, style = Stroke(4f, join = StrokeJoin.Round))
    DOTS.forEach { drawCircle(Palette.Green, 32f, it) }
}
