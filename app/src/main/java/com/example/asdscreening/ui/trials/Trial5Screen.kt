package com.example.asdscreening.ui.trials

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import com.example.asdscreening.ui.common.RefStage
import com.example.asdscreening.ui.common.TrialChrome
import com.example.asdscreening.ui.common.drawStar
import com.example.asdscreening.ui.common.ref
import com.example.asdscreening.ui.common.toRef
import com.example.asdscreening.ui.theme.Palette
import kotlin.random.Random

private enum class Kind { STAR, CIRCLE, SQUARE }
private data class Item(val kind: Kind, val pos: Offset)

private fun generate(): List<Item> {
    val rnd = Random(7)
    val placed = mutableListOf<Offset>()
    fun spot(): Offset {
        while (true) {
            val o = Offset(rnd.nextInt(170, 1750).toFloat(), rnd.nextInt(240, 1060).toFloat())
            if (placed.all { (it - o).getDistance() > 190f }) { placed.add(o); return o }
        }
    }
    val list = mutableListOf<Item>()
    repeat(5) { list.add(Item(Kind.STAR, spot())) }
    repeat(15) { i -> list.add(Item(if (i % 2 == 0) Kind.CIRCLE else Kind.SQUARE, spot())) }
    return list
}

/**
 * Проба 5 «Поиск звёздочек» (селективное внимание, III+I блоки): 5 целей + 15 дистракторов.
 * Заготовка: касание звёздочки скрывает её. TODO: счётчики commission/omission errors, порядок выбора, gaze.
 */
@Composable
fun Trial5Screen(onNext: () -> Unit) {
    val items = remember { generate() }
    val found = remember { mutableStateListOf<Offset>() }
    RefStage { m ->
        Canvas(
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectTapGestures { o ->
                    val r = toRef(o, size)
                    items.firstOrNull { it.kind == Kind.STAR && (it.pos - r).getDistance() < 70f }
                        ?.let { found.add(it.pos) }
                }
            }
        ) {
            ref {
                items.forEach { it ->
                    when (it.kind) {
                        Kind.STAR -> if (it.pos !in found) drawStar(it.pos.x, it.pos.y, 46f, Palette.Sand)
                        Kind.CIRCLE -> drawCircle(Palette.Blue, 38f, it.pos)
                        Kind.SQUARE -> drawRoundRect(
                            Palette.Green.copy(alpha = 0.85f),
                            Offset(it.pos.x - 36f, it.pos.y - 36f), Size(72f, 72f), CornerRadius(16f),
                        )
                    }
                }
            }
        }
        TrialChrome(m, "Найди все жёлтые звёздочки", onNext)
    }
}
