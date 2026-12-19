package com.example.asdscreening.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.asdscreening.ui.screens.OnboardingScreen
import com.example.asdscreening.ui.screens.SessionConfig
import com.example.asdscreening.ui.screens.SettingsScreen
import com.example.asdscreening.ui.trials.*

sealed interface Screen {
    object Onboarding : Screen
    object Settings : Screen
    data class Trial(val n: Int) : Screen
}

@Composable
fun AppNav() {
    var screen by remember { mutableStateOf<Screen>(Screen.Onboarding) }
    val session = remember { SessionConfig() }

    // Системная кнопка «Назад» заблокирована на время пробы (прообраз kiosk-режима из ТЗ)
    BackHandler(enabled = screen is Screen.Trial) { }

    when (val s = screen) {
        Screen.Onboarding -> OnboardingScreen(
            onStart = { screen = Screen.Trial(1) },
            onOpenSettings = { screen = Screen.Settings },
        )
        Screen.Settings -> SettingsScreen(
            session = session,
            onClose = { screen = Screen.Onboarding },
            onOpenTrial = { screen = Screen.Trial(it) },
        )
        is Screen.Trial -> {
            val next = { screen = if (s.n < 10) Screen.Trial(s.n + 1) else Screen.Onboarding }
            when (s.n) {
                1 -> Trial1Screen(session, next)
                2 -> Trial2Screen(next)
                3 -> Trial3Screen(next)
                4 -> Trial4Screen(next)
                5 -> Trial5Screen(next)
                6 -> Trial6Screen(next)
                7 -> Trial7Screen(next)
                8 -> Trial8Screen(next)
                9 -> Trial9Screen(next)
                else -> Trial10Screen(next)
            }
        }
    }
}
