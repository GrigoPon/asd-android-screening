package com.example.asdscreening.ui.trials

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import com.example.asdscreening.ui.common.RefStage
import com.example.asdscreening.ui.common.TrialChrome
import com.example.asdscreening.ui.common.drawBear
import com.example.asdscreening.ui.common.drawFirefly
import com.example.asdscreening.ui.common.ref
import com.example.asdscreening.ui.common.toRef
import kotlinx.coroutines.delay

/**
 * Проба 3 «Ловля светлячков» (простая сенсомоторная реакция, I блок).
 * Заготовка: касание светлячка убирает его, через 1–3 с появляется новый.
 * TODO: ровно 15–20 стимулов, fade-in 300 мс / fade-out, логирование stimulus_time / touch_time / latency_ms.
 */
@Composable
fun Trial3Screen(onNext: () -> Unit) {
    val flies = remember {
        mutableStateListOf(Offset(452f, 434f), Offset(1115f, 306f), Offset(1460f, 700f))
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay((1000..3000).random().toLong())
            if (flies.size < 3) {
                flies.add(Offset((200..1700).random().toFloat(), (260..900).random().toFloat()))
            }
        }
    }
    RefStage { m ->
        Canvas(
            Modifier.fillMaxSize().pointerInput(Unit) {
                detectTapGestures { o ->
                    val r = toRef(o, size)
                    flies.removeAll { (it - r).getDistance() < 90f }
                }
            }
        ) {
            ref {
                flies.forEach { drawFirefly(it) }
                drawBear(950f, 1040f, 1.2f)
            }
        }
        TrialChrome(m, "Лови светлячков", onNext)
    }
}
