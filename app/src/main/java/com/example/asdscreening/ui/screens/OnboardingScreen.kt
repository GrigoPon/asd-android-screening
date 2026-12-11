package com.example.asdscreening.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.asdscreening.ui.common.RefStage
import com.example.asdscreening.ui.common.RefText
import com.example.asdscreening.ui.common.ref
import com.example.asdscreening.ui.common.toRef
import com.example.asdscreening.ui.theme.Palette
import kotlinx.coroutines.withTimeoutOrNull

private val PAW = Offset(875f, 573f)

@Composable
fun OnboardingScreen(onStart: () -> Unit, onOpenSettings: () -> Unit) {
    var pawPressed by remember { mutableStateOf(false) }

    RefStage { m ->
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { o ->
                        val r = toRef(o, size)
                        if ((r - PAW).getDistance() < 110f) pawPressed = true
                    }
                }
        ) { ref { drawOnboardingBear() } }

        RefText(m, "Нажми на лапу", 822f, 456f)

        // Кнопка «Начать» плавно появляется после нажатия на лапу
        AnimatedVisibility(
            visible = pawPressed,
            enter = fadeIn(tween(700)),
            modifier = Modifier.offset(m.x(960f) - 110.dp, m.y(1010f) - 32.dp),
        ) {
            Button(
                onClick = onStart,
                modifier = Modifier.width(220.dp).height(64.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Green, contentColor = Palette.Ivory),
            ) {
                Icon(Icons.Default.Create, contentDescription = null, modifier = Modifier.size(22.dp))
                Text("  Начать", fontSize = 26.sp)
            }
        }

        // Скрытый вход в настройки исследователя: удержание значка 3 секунды
        Box(
            Modifier
                .padding(24.dp)
                .size(56.dp)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown()
                        val up = withTimeoutOrNull(3000L) { waitForUpOrCancellation() }
                        if (up == null) onOpenSettings()
                    }
                }
        ) {
            Icon(
                Icons.Default.Settings, contentDescription = null,
                tint = Palette.Pale.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp).padding(2.dp),
            )
        }
    }
}

private fun DrawScope.drawOnboardingBear() {
    val c = Palette.Brown
    drawCircle(c, 72f, Offset(1056f, 830f))
    drawCircle(c, 72f, Offset(1262f, 830f))
    drawOval(c, Offset(1003f, 521f), Size(300f, 346f))
    drawCircle(c, 52f, Offset(1038f, 278f))
    drawCircle(c, 52f, Offset(1258f, 278f))
    drawCircle(c, 146f, Offset(1150f, 413f))
    drawCircle(Palette.DarkGreen, 8f, Offset(1109f, 410f))
    drawCircle(Palette.DarkGreen, 8f, Offset(1192f, 410f))
    drawOval(Palette.DarkGreen, Offset(1138f, 424f), Size(24f, 18f))
    val smile = Path().apply {
        moveTo(1128f, 456f)
        quadraticBezierTo(1150f, 478f, 1172f, 456f)
    }
    drawPath(smile, Palette.DarkGreen, style = Stroke(5f, cap = StrokeCap.Round))
    // вытянутая лапа с «кнопкой»
    drawLine(c, Offset(1090f, 565f), Offset(880f, 573f), strokeWidth = 95f, cap = StrokeCap.Round)
    drawOval(Palette.Sand, Offset(834f, 538f), Size(82f, 70f))
    // «лист» в лапах и вторая лапа
    drawRoundRect(Palette.Paper, Offset(1035f, 563f), Size(235f, 237f), CornerRadius(20f))
    drawCircle(c, 34f, Offset(1262f, 640f))
}
