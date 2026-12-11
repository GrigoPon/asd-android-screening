package com.example.asdscreening.ui.trials

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.asdscreening.ui.common.RefStage
import com.example.asdscreening.ui.common.TrialChrome
import com.example.asdscreening.ui.common.drawBear
import com.example.asdscreening.ui.common.drawDrum
import com.example.asdscreening.ui.common.ref
import com.example.asdscreening.ui.common.toRef
import com.example.asdscreening.ui.theme.Palette
import kotlinx.coroutines.delay

private val DRUM = Offset(1300f, 700f)
private val RHYTHM_X = listOf(700f, 810f, 1090f, 1200f)

/**
 * Проба 6 «Музыкальный ритм» (слухо-моторная координация, III+I блоки).
 * Фаза 0 — «Слушай»: медвежонок стучит по барабану, образец (точки) виден.
 * Фаза 1 — «Теперь ты»: образец затухает, ребёнок повторяет ритм стилусом.
 * TODO: реальное воспроизведение ритма по таймингам, межимпульсные интервалы и pressure_peak, мягкие аудиоподсказки.
 */
@Composable
fun Trial6Screen(onNext: () -> Unit) {
    var phase by remember { mutableStateOf(0) }
    var pressed by remember { mutableStateOf(false) }
    var taps by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) { delay(4000); phase = 1 }

    RefStage { m ->
        Canvas(
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectTapGestures(onPress = { o ->
                    val r = toRef(o, size)
                    if (phase == 1 && (r - DRUM).getDistance() < 300f) {
                        pressed = true
                        taps++
                        tryAwaitRelease()
                        pressed = false
                    }
                })
            }
        ) {
            ref {
                drawBear(560f, 640f, 1.9f)
                drawDrum(DRUM.x, DRUM.y, glow = true)
                if (phase == 0) {
                    drawLine(Palette.Brown, Offset(690f, 720f), Offset(1060f, 690f), 46f, StrokeCap.Round)
                    drawCircle(Palette.Brown, 30f, Offset(1060f, 690f))
                }
                if (phase == 0 || pressed) drawRings(DRUM.x, DRUM.y - 10f)
                RHYTHM_X.forEachIndexed { i, x ->
                    if (phase == 0 || i < taps) drawCircle(Palette.Sand, 26f, Offset(x, 380f))
                    else drawCircle(
                        Palette.Sand.copy(alpha = 0.8f), 24f, Offset(x, 380f),
                        style = Stroke(6f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4f, 10f))),
                    )
                }
            }
        }
        TrialChrome(m, if (phase == 0) "Слушай" else "Теперь ты", onNext)
    }
}

private fun DrawScope.drawRings(cx: Float, cy: Float) {
    for (i in 0 until 3) {
        drawOval(
            Palette.Sand.copy(alpha = 0.8f - i * 0.25f),
            Offset(cx - (70f + i * 50f), cy - (22f + i * 16f)),
            Size((70f + i * 50f) * 2, (22f + i * 16f) * 2),
            style = Stroke(8f),
        )
    }
}
