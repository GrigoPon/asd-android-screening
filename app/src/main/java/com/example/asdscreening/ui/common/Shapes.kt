package com.example.asdscreening.ui.common

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.asdscreening.ui.theme.Palette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Временные «векторные» фигуры из макетов. Их позже можно заменить на свой векторный ассет.

/** Медвежонок (вид спереди). (cx, cy) — центр головы-тела, s — масштаб. */
fun DrawScope.drawBear(cx: Float, cy: Float, s: Float = 1f) {
    withTransform({ translate(cx, cy); scale(s, s, Offset.Zero) }) {
        val c = Palette.Brown
        drawCircle(c, 30f, Offset(-70f, 85f))
        drawCircle(c, 30f, Offset(70f, 85f))
        drawOval(c, Offset(-85f, -55f), Size(170f, 190f))
        drawCircle(c, 32f, Offset(-62f, -70f))
        drawCircle(c, 32f, Offset(62f, -70f))
        drawCircle(c, 82f, Offset(0f, -30f))
        drawCircle(Palette.DarkGreen, 8f, Offset(-30f, -38f))
        drawCircle(Palette.DarkGreen, 8f, Offset(30f, -38f))
        drawOval(Palette.DarkGreen, Offset(-12f, -21f), Size(24f, 18f))
        val smile = Path().apply {
            moveTo(-14f, 8f)
            quadraticBezierTo(0f, 22f, 14f, 8f)
        }
        drawPath(smile, Palette.DarkGreen, style = Stroke(5f, cap = StrokeCap.Round))
    }
}

fun DrawScope.drawStar(cx: Float, cy: Float, radius: Float, color: Color) {
    val inner = radius * 0.48f
    val p = Path()
    for (i in 0 until 10) {
        val a = -PI.toFloat() / 2f + i * PI.toFloat() / 5f
        val r = if (i % 2 == 0) radius else inner
        val x = cx + r * cos(a)
        val y = cy + r * sin(a)
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, color)
    drawPath(p, color, style = Stroke(10f, join = StrokeJoin.Round))
}

fun DrawScope.drawBasket(cx: Float, cy: Float, color: Color, w: Float = 380f, h: Float = 230f) {
    val body = Path().apply {
        moveTo(cx - w / 2, cy - h / 2)
        lineTo(cx + w / 2, cy - h / 2)
        lineTo(cx + w / 2 - 30f, cy + h / 2)
        quadraticBezierTo(cx, cy + h / 2 + 20f, cx - w / 2 + 30f, cy + h / 2)
        close()
    }
    drawPath(body, color)
    drawRoundRect(color, Offset(cx - w / 2 - 14f, cy - h / 2 - 22f), Size(w + 28f, 44f), CornerRadius(22f))
    val line = Palette.Ivory.copy(alpha = 0.35f)
    drawRoundRect(line, Offset(cx - w / 2 + 30f, cy - h / 2 + 50f), Size(w - 60f, 10f), CornerRadius(5f))
    drawRoundRect(line, Offset(cx - w / 2 + 50f, cy - h / 2 + 100f), Size(w - 100f, 10f), CornerRadius(5f))
}

fun DrawScope.drawBall(cx: Float, cy: Float, color: Color, r: Float = 115f) {
    drawCircle(color, r, Offset(cx, cy))
    val k = r / 115f
    val a1 = Path().apply {
        moveTo(cx - 80f * k, cy - 40f * k)
        quadraticBezierTo(cx, cy - 100f * k, cx + 80f * k, cy - 40f * k)
    }
    val a2 = Path().apply {
        moveTo(cx - 110f * k, cy + 10f * k)
        quadraticBezierTo(cx, cy + 100f * k, cx + 110f * k, cy + 10f * k)
    }
    drawPath(a1, Palette.Ivory.copy(alpha = 0.45f), style = Stroke(12f * k, cap = StrokeCap.Round))
    drawPath(a2, Palette.Ivory.copy(alpha = 0.30f), style = Stroke(10f * k, cap = StrokeCap.Round))
}

fun DrawScope.drawCube(cx: Float, cy: Float, color: Color, side: Float = 190f) {
    drawRoundRect(color, Offset(cx - side / 2, cy - side / 2), Size(side, side), CornerRadius(26f))
    drawRoundRect(
        Palette.Ivory.copy(alpha = 0.35f),
        Offset(cx - side / 2 + 22f, cy - side / 2 + 22f),
        Size(side - 44f, side - 44f),
        CornerRadius(14f),
        style = Stroke(8f),
    )
}

fun DrawScope.drawDrum(cx: Float, cy: Float, glow: Boolean) {
    if (glow) drawOval(Palette.Sand.copy(alpha = 0.22f), Offset(cx - 300f, cy - 120f), Size(600f, 240f))
    drawOval(Palette.DarkGreen.copy(alpha = 0.15f), Offset(cx - 250f, cy + 155f), Size(500f, 140f))
    drawRoundRect(Palette.Green, Offset(cx - 250f, cy), Size(500f, 220f), CornerRadius(30f))
    drawOval(Palette.Pale, Offset(cx - 250f, cy - 75f), Size(500f, 150f))
    drawOval(Palette.Green, Offset(cx - 250f, cy - 75f), Size(500f, 150f), style = Stroke(10f))
    drawOval(Palette.Ivory.copy(alpha = 0.7f), Offset(cx - 190f, cy - 52f), Size(380f, 104f))
    val c = Palette.Ivory.copy(alpha = 0.5f)
    drawLine(c, Offset(cx - 230f, cy + 60f), Offset(cx - 150f, cy + 220f), 6f)
    drawLine(c, Offset(cx - 70f, cy + 60f), Offset(cx, cy + 220f), 6f)
    drawLine(c, Offset(cx + 70f, cy + 60f), Offset(cx + 150f, cy + 220f), 6f)
    drawLine(c, Offset(cx + 230f, cy + 60f), Offset(cx + 170f, cy + 220f), 6f)
}

fun DrawScope.drawApple(cx: Float, cy: Float) {
    drawOval(Palette.Apple, Offset(cx - 62f, cy - 53f), Size(124f, 116f))
    val stem = Path().apply {
        moveTo(cx, cy - 50f)
        quadraticBezierTo(cx + 4f, cy - 80f, cx + 10f, cy - 88f)
    }
    drawPath(stem, Palette.DarkGreen, style = Stroke(8f, cap = StrokeCap.Round))
    rotate(-25f, Offset(cx + 34f, cy - 70f)) {
        drawOval(Palette.Green, Offset(cx + 8f, cy - 83f), Size(52f, 26f))
    }
}

fun DrawScope.drawButterfly(cx: Float, cy: Float, s: Float = 1f, rot: Float = 0f) {
    withTransform({
        translate(cx, cy)
        rotate(rot, Offset.Zero)
        scale(s, s, Offset.Zero)
    }) {
        rotate(-20f, Offset(-62f, -38f)) { drawOval(Palette.Sand, Offset(-124f, -86f), Size(124f, 96f)) }
        rotate(20f, Offset(62f, -38f)) { drawOval(Palette.Sand, Offset(0f, -86f), Size(124f, 96f)) }
        rotate(20f, Offset(-46f, 38f)) { drawOval(Palette.Brown, Offset(-88f, 4f), Size(84f, 68f)) }
        rotate(-20f, Offset(46f, 38f)) { drawOval(Palette.Brown, Offset(4f, 4f), Size(84f, 68f)) }
        drawRoundRect(Palette.DarkGreen, Offset(-9f, -48f), Size(18f, 110f), CornerRadius(9f))
        val ant = Path().apply {
            moveTo(-4f, -48f); quadraticBezierTo(-24f, -88f, -40f, -92f)
            moveTo(4f, -48f); quadraticBezierTo(24f, -88f, 40f, -92f)
        }
        drawPath(ant, Palette.DarkGreen, style = Stroke(5f, cap = StrokeCap.Round))
    }
}

/** Светлячок: жёлтый круг с мягким свечением. */
fun DrawScope.drawFirefly(c: Offset) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Palette.Sand.copy(alpha = 0.35f), Color.Transparent),
            center = c, radius = 80f,
        ),
        radius = 80f, center = c,
    )
    drawCircle(Palette.Sand, 22f, c)
}
