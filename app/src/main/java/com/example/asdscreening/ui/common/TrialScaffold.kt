package com.example.asdscreening.ui.common

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/** Заголовок пробы + скрытая dev-зона (долгое нажатие в правом верхнем углу = следующая проба). */
@Composable
fun BoxScope.TrialChrome(m: RefMetrics, title: String, onNext: () -> Unit) {
    RefText(m, title, 960f, 130f, sizeSp = 32)
    // DEV: в релизе убрать. Во время пробы по ТЗ не должно быть кнопок навигации.
    Box(
        Modifier
            .align(Alignment.TopEnd)
            .size(120.dp)
            .pointerInput(Unit) { detectTapGestures(onLongPress = { onNext() }) }
    )
}

/** Типовой экран пробы: статичная сцена + (опционально) слой рисования. */
@Composable
fun TrialScaffold(
    title: String,
    onNext: () -> Unit,
    ink: Boolean = true,
    inkWidth: Float = 12f,
    overlay: @Composable BoxScope.(RefMetrics) -> Unit = {},
    stage: DrawScope.() -> Unit,
) {
    RefStage { m ->
        RefCanvas(onDraw = stage)
        if (ink) InkLayer(width = inkWidth)
        overlay(m)
        TrialChrome(m, title, onNext)
    }
}
