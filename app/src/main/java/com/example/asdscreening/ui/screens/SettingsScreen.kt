package com.example.asdscreening.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.asdscreening.ui.theme.Palette

/** Данные текущей сессии. TODO: сохранять (DataStore/Room) и писать в session_metadata.csv. */
class SessionConfig {
    var subjectId by mutableStateOf("NPSY_ASD_001")
    var ageMonths by mutableStateOf("60")
    var hand by mutableStateOf("Правая")

    // для session_metadata.csv (UI для ввода пока нет)
    var gender: String = ""
    var diagnosisGroup: String = ""
    var lastMetaKey: String? = null   // чтобы не дублировать строку метаданных
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(session: SessionConfig, onClose: () -> Unit, onOpenTrial: (Int) -> Unit) {
    BackHandler(onBack = onClose)
    var handMenu by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(Palette.Ivory)) {
        Text(
            "Панель исследователя", color = Palette.DarkGreen.copy(alpha = 0.7f), fontSize = 14.sp,
            modifier = Modifier.align(Alignment.TopStart).padding(24.dp),
        )
        Surface(
            modifier = Modifier.align(Alignment.TopEnd).padding(24.dp),
            shape = RoundedCornerShape(8.dp),
            color = Palette.Pale.copy(alpha = 0.35f),
        ) {
            Text("Офлайн-режим", Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = Palette.DarkGreen, fontSize = 14.sp)
        }

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 72.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = Palette.Card,
            ) {
                Column(Modifier.padding(28.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Настройки", color = Palette.DarkGreen, fontSize = 28.sp, fontWeight = FontWeight.Medium)
                    Text("Данные для проведения скрининга", color = Palette.DarkGreen.copy(alpha = 0.6f), fontSize = 16.sp)

                    OutlinedTextField(
                        value = session.subjectId, onValueChange = { session.subjectId = it },
                        label = { Text("ID испытуемого") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = session.ageMonths, onValueChange = { session.ageMonths = it.filter(Char::isDigit) },
                        label = { Text("Возраст (месяцы)") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Box {
                        OutlinedButton(
                            onClick = { handMenu = true },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text("Ведущая рука: ${session.hand}", color = Palette.DarkGreen, fontSize = 16.sp)
                        }
                        DropdownMenu(expanded = handMenu, onDismissRequest = { handMenu = false }) {
                            listOf("Левая", "Правая", "Не определена").forEach { h ->
                                DropdownMenuItem(text = { Text(h) }, onClick = { session.hand = h; handMenu = false })
                            }
                        }
                    }
                    Button(
                        onClick = onClose,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Palette.Green, contentColor = Palette.Ivory),
                    ) { Text("Сохранить и выйти", fontSize = 18.sp) }

                    // DEV: быстрый переход к пробам (убрать в релизе)
                    Text("Режим разработчика: открыть пробу", color = Palette.DarkGreen.copy(alpha = 0.6f), fontSize = 14.sp)
                    for (row in listOf(1..5, 6..10)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (n in row) {
                                OutlinedButton(onClick = { onOpenTrial(n) }, modifier = Modifier.weight(1f)) {
                                    Text("$n", color = Palette.DarkGreen)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Данные сохраняются только на этом устройстве", color = Palette.DarkGreen.copy(alpha = 0.6f), fontSize = 13.sp)
        }
    }
}
