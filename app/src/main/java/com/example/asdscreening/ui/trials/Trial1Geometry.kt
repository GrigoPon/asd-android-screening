package com.example.asdscreening.ui.trials

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/** Геометрия дорожки пробы 1 (в координатах макета 1920x1200). Используется и для отрисовки, и для is_error. */
object Trial1Geometry {
    const val ROAD_WIDTH = 120f        // ширина дорожки; допустимый коридор = ±ROAD_WIDTH/2 от оси
    private const val X0 = 380f
    private const val X1 = 1560f
    private const val Y0 = 600f
    private const val AMPLITUDE = 60f
    private const val PERIOD = 596f
    private const val STEP = 10f

    val roadPoints: List<Offset> = buildList {
        var x = X0
        while (x <= X1) {
            add(Offset(x, Y0 - AMPLITUDE * sin(2f * PI.toFloat() * (x - X0) / PERIOD)))
            x += STEP
        }
    }

    /** Расстояние от точки до оси дорожки. */
    fun distanceToRoad(x: Float, y: Float): Float {
        var best = Float.MAX_VALUE
        for (i in 0 until roadPoints.size - 1) {
            val a = roadPoints[i]
            val b = roadPoints[i + 1]
            val dx = b.x - a.x
            val dy = b.y - a.y
            val len2 = dx * dx + dy * dy
            val t = (((x - a.x) * dx + (y - a.y) * dy) / len2).coerceIn(0f, 1f)
            val px = a.x + t * dx
            val py = a.y + t * dy
            val d = sqrt((x - px) * (x - px) + (y - py) * (y - py))
            if (d < best) best = d
        }
        return best
    }

    /** is_error из ТЗ: выход за допустимый коридор траектории. */
    fun isOffRoad(refX: Float, refY: Float): Boolean = distanceToRoad(refX, refY) > ROAD_WIDTH / 2f
}
