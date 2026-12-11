package com.example.asdscreening.ui.trials

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import com.example.asdscreening.ui.common.RefStage
import com.example.asdscreening.ui.common.TrialChrome
import com.example.asdscreening.ui.common.drawBall
import com.example.asdscreening.ui.common.drawBasket
import com.example.asdscreening.ui.common.drawBear
import com.example.asdscreening.ui.common.drawCube
import com.example.asdscreening.ui.common.ref
import com.example.asdscreening.ui.common.toRef
import com.example.asdscreening.ui.theme.Palette
import kotlin.random.Random

private enum class Shape { BALL, CUBE }
private enum class Hue { BLUE, GREEN }
private data class Toy(val shape: Shape, val hue: Hue)

private fun randomToy() = Toy(Shape.values().random(), Hue.values().random())

private val START = Offset(960f, 800f)

/**
 * Проба 8 «Сортировка игрушек» (когнитивная гибкость, III блок; аналог WCST).
 * Первые 5 верных сортировок — правило по ЦВЕТУ (синий -> левая корзина, зелёный -> правая),
 * затем правило скрыто меняется на ФОРМУ (мяч -> левая, куб -> правая). Без слов и подсказок.
 * TODO: логирование попыток, rule_switch_trials и perseverative_errors; мягкая обратная связь.
 */
@Composable
fun Trial8Screen(onNext: () -> Unit) {
    var toy by remember { mutableStateOf(randomToy()) }
    var pos by remember { mutableStateOf(START) }
    var dragging by remember { mutableStateOf(false) }
    var solved by remember { mutableStateOf(0) }

    fun drop() {
        val basket = when {
            pos.y < 560f && pos.x < 960f -> 0
            pos.y < 560f -> 1
            else -> -1
        }
        if (basket >= 0) {
            val byShape = solved >= 5
            val expected = if (!byShape) (if (toy.hue == Hue.BLUE) 0 else 1) else (if (toy.shape == Shape.BALL) 0 else 1)
            if (basket == expected) solved++
            toy = randomToy()
        }
        pos = START
    }

    RefStage { m ->
        Canvas(
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { o -> dragging = (toRef(o, size) - pos).getDistance() < 160f },
                    onDragEnd = { if (dragging) drop(); dragging = false },
                    onDragCancel = { dragging = false; pos = START },
                    onDrag = { change, _ ->
                        change.consume()
                        if (dragging) pos = toRef(change.position, size)
                    },
                )
            }
        ) {
            ref {
                drawBasket(560f, 350f, Palette.Blue)
                drawBasket(1360f, 350f, Palette.Green)
                val col = if (toy.hue == Hue.BLUE) Palette.Blue else Palette.Green
                if (toy.shape == Shape.BALL) drawBall(pos.x, pos.y, col) else drawCube(pos.x, pos.y, col)
                drawBear(250f, 980f, 0.7f)
            }
        }
        TrialChrome(m, "Положи в корзинку", onNext)
    }
}
