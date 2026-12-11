package com.example.asdscreening.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.asdscreening.ui.theme.Palette

/**
 * Все макеты нарисованы на «референсном» холсте 1920x1200.
 * Эти хелперы масштабируют его на любой экран планшета (с полями по краям),
 * так что координаты в коде совпадают с координатами в макете.
 */
const val REF_W = 1920f
const val REF_H = 1200f

class RefMetrics(val s: Float, val offX: Float, val offY: Float) {
    fun x(v: Float): Dp = (offX + v * s).dp
    fun y(v: Float): Dp = (offY + v * s).dp
    fun len(v: Float): Dp = (v * s).dp
}

@Composable
fun RefStage(modifier: Modifier = Modifier, content: @Composable BoxScope.(RefMetrics) -> Unit) {
    BoxWithConstraints(modifier.fillMaxSize().background(Palette.Ivory)) {
        val w = maxWidth.value
        val h = maxHeight.value
        val s = minOf(w / REF_W, h / REF_H)
        val m = RefMetrics(s, (w - REF_W * s) / 2f, (h - REF_H * s) / 2f)
        content(this, m)
    }
}

/** Переводит рисование в систему координат 1920x1200. */
fun DrawScope.ref(block: DrawScope.() -> Unit) {
    val s = minOf(size.width / REF_W, size.height / REF_H)
    val dx = (size.width - REF_W * s) / 2f
    val dy = (size.height - REF_H * s) / 2f
    withTransform({
        translate(dx, dy)
        scale(s, s, Offset.Zero)
    }) { block() }
}

/** Пиксели экрана -> координаты макета 1920x1200. */
fun toRef(p: Offset, size: IntSize): Offset {
    val s = minOf(size.width / REF_W, size.height / REF_H)
    return Offset(
        (p.x - (size.width - REF_W * s) / 2f) / s,
        (p.y - (size.height - REF_H * s) / 2f) / s,
    )
}

@Composable
fun RefCanvas(modifier: Modifier = Modifier, onDraw: DrawScope.() -> Unit) {
    Canvas(modifier.fillMaxSize()) { ref { onDraw() } }
}

/** Текст, центр которого стоит в точке (cx, cy) референсного холста. Размер в sp (не менее 24sp по ТЗ). */
@Composable
fun RefText(
    m: RefMetrics,
    text: String,
    cx: Float,
    cy: Float,
    sizeSp: Int = 28,
    color: Color = Palette.DarkGreen,
) {
    Box(
        Modifier.offset(m.x(cx - 450f), m.y(cy - 60f)).size(m.len(900f), m.len(120f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = color, fontSize = sizeSp.sp, textAlign = TextAlign.Center)
    }
}
