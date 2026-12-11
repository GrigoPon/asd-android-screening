package com.example.asdscreening.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.asdscreening.ui.theme.Palette

/**
 * Простой слой «рисования» поверх пробы: ребёнок водит стилусом (или пальцем при отладке),
 * линия отрисовывается цветом #4A7C59.
 *
 * TODO (Input Engine): заменить detectDragGestures на сырой перехват MotionEvent
 *  (давление, наклон, исторические точки, TOOL_TYPE_STYLUS / palm rejection) и запись в CSV.
 */
@Composable
fun InkLayer(
    modifier: Modifier = Modifier,
    color: Color = Palette.Green,
    width: Float = 12f,
) {
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var current by remember { mutableStateOf(emptyList<Offset>()) }

    Canvas(
        modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { o -> current = listOf(toRef(o, size)) },
                    onDragEnd = { strokes.add(current); current = emptyList() },
                    onDragCancel = { strokes.add(current); current = emptyList() },
                    onDrag = { change, _ ->
                        change.consume()
                        current = current + toRef(change.position, size)
                    },
                )
            }
    ) {
        ref {
            strokes.forEach { drawStroke(it, color, width) }
            drawStroke(current, color, width)
        }
    }
}

private fun DrawScope.drawStroke(points: List<Offset>, color: Color, width: Float) {
    if (points.isEmpty()) return
    if (points.size == 1) {
        drawCircle(color, width / 2f, points[0])
        return
    }
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
