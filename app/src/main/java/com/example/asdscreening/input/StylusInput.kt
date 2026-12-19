package com.example.asdscreening.input

import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.MotionEvent
import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.asdscreening.ui.common.REF_H
import com.example.asdscreening.ui.common.REF_W

/**
 * Одна точка траектории пера.
 * x, y — пиксели экрана (как требует ТЗ: абсолютные координаты кончика стилуса);
 * refX, refY — те же координаты в системе макета 1920x1200 (для проверки выхода за коридор).
 */
data class PenSample(
    val eventTimeMs: Long,   // SystemClock.uptimeMillis-время события
    val type: String,        // DOWN / MOVE / UP
    val x: Float,
    val y: Float,
    val pressure: Float,     // 0..1
    val tiltDeg: Float,      // AXIS_TILT в градусах: 0 = перо перпендикулярно экрану
    val refX: Float,
    val refY: Float,
)

/**
 * Input Engine: кастомный View, который
 *  - принимает только касания стилуса (palm rejection); пальцем/мышью — только в debug-сборке (эмулятор);
 *  - просит несбуферизованную доставку событий (requestUnbufferedDispatch);
 *  - разворачивает «исторические» точки между кадрами (именно они дают 120–240 Гц);
 *  - рисует линию ребёнка (#4A7C59) поверх сцены.
 */
class StylusInkView(context: Context) : View(context) {

    var onSample: ((PenSample) -> Unit)? = null

    private val debuggable = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF4A7C59.toInt()
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val strokes = ArrayList<Path>()
    private var current: Path? = null
    private var activeId = -1

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        paint.strokeWidth = 12f * minOf(w / REF_W, h / REF_H)
    }

    private fun accepts(tool: Int): Boolean =
        tool == MotionEvent.TOOL_TYPE_STYLUS ||
            (debuggable && (tool == MotionEvent.TOOL_TYPE_FINGER || tool == MotionEvent.TOOL_TYPE_MOUSE))

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val pi = e.actionIndex
                // Ладонь (TOOL_TYPE_FINGER) игнорируем, но остаёмся получателем жеста,
                // чтобы подхватить перо, если оно коснётся экрана позже ладони.
                if (activeId == -1 && accepts(e.getToolType(pi))) {
                    activeId = e.getPointerId(pi)
                    requestUnbufferedDispatch(e)
                    emitCurrent("DOWN", e, pi)
                }
            }
            MotionEvent.ACTION_MOVE -> {
                val pi = if (activeId == -1) -1 else e.findPointerIndex(activeId)
                if (pi >= 0) {
                    for (h in 0 until e.historySize) emitHistorical(e, pi, h)
                    emitCurrent("MOVE", e, pi)
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (e.getPointerId(e.actionIndex) == activeId) {
                    emitCurrent("UP", e, e.actionIndex)
                    activeId = -1
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (activeId != -1) {
                    val pi = e.findPointerIndex(activeId)
                    if (pi >= 0) emitCurrent("UP", e, pi) else endStroke()
                    activeId = -1
                }
            }
        }
        invalidate()
        return true
    }

    private fun toDeg(rad: Float): Float = Math.toDegrees(rad.toDouble()).toFloat()

    private fun emitCurrent(type: String, e: MotionEvent, pi: Int) = emit(
        type, e.eventTime, e.getX(pi), e.getY(pi), e.getPressure(pi),
        toDeg(e.getAxisValue(MotionEvent.AXIS_TILT, pi)),
    )

    private fun emitHistorical(e: MotionEvent, pi: Int, h: Int) = emit(
        "MOVE", e.getHistoricalEventTime(h), e.getHistoricalX(pi, h), e.getHistoricalY(pi, h),
        e.getHistoricalPressure(pi, h), toDeg(e.getHistoricalAxisValue(MotionEvent.AXIS_TILT, pi, h)),
    )

    private fun emit(type: String, time: Long, x: Float, y: Float, pressure: Float, tilt: Float) {
        // линия на экране
        when (type) {
            "DOWN" -> current = Path().apply { moveTo(x, y); lineTo(x + 0.1f, y) }
            else -> current?.lineTo(x, y)
        }
        if (type == "UP") endStroke()

        val s = minOf(width / REF_W, height / REF_H)
        val refX = (x - (width - REF_W * s) / 2f) / s
        val refY = (y - (height - REF_H * s) / 2f) / s
        onSample?.invoke(PenSample(time, type, x, y, pressure.coerceIn(0f, 1f), tilt, refX, refY))
    }

    private fun endStroke() {
        current?.let { strokes.add(it) }
        current = null
    }

    override fun onDraw(canvas: Canvas) {
        for (p in strokes) canvas.drawPath(p, paint)
        current?.let { canvas.drawPath(it, paint) }
    }
}

/** Compose-обёртка: прозрачный слой для рисования пером поверх сцены пробы. */
@Composable
fun StylusInkLayer(onSample: (PenSample) -> Unit, modifier: Modifier = Modifier) {
    AndroidView(
        factory = { ctx -> StylusInkView(ctx).apply { this.onSample = onSample } },
        modifier = modifier.fillMaxSize(),
        update = { it.onSample = onSample },
    )
}
