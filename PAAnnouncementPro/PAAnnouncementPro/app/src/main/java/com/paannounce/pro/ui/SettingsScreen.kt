package com.paannounce.pro.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paannounce.pro.PaViewModel
import com.paannounce.pro.data.AppLang
import com.paannounce.pro.data.VoiceGender
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: PaViewModel) {
    val s = vm.settings
    var voiceMenu by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle("Language")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLang.values().forEach { lang ->
                FilterChip(
                    selected = s.lang == lang,
                    onClick = { vm.setLanguage(lang) },
                    label = { Text(lang.label, fontSize = 16.sp) }
                )
            }
        }

        SectionTitle("Voice")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VoiceGender.values().forEach { g ->
                FilterChip(
                    selected = s.gender == g,
                    onClick = { vm.setGender(g) },
                    label = {
                        Text(if (g == VoiceGender.MALE) "Male" else "Female", fontSize = 16.sp)
                    }
                )
            }
        }

        Box {
            OutlinedButton(
                onClick = {
                    vm.refreshVoices()
                    voiceMenu = true
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(s.voiceName ?: "Automatic voice (by Male / Female)") }
            DropdownMenu(expanded = voiceMenu, onDismissRequest = { voiceMenu = false }) {
                DropdownMenuItem(
                    text = { Text("Automatic (by Male / Female)") },
                    onClick = {
                        vm.update { it.copy(voiceName = null) }
                        voiceMenu = false
                    }
                )
                vm.voices.forEach { v ->
                    DropdownMenuItem(
                        text = { Text(v.label) },
                        onClick = {
                            vm.update { it.copy(voiceName = v.name) }
                            voiceMenu = false
                        }
                    )
                }
            }
        }
        if (vm.voices.isEmpty()) {
            Text(
                "No ${s.lang.label} voices found. Install the voice in Android's Text-to-speech settings.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        LabeledSlider(
            label = "Speech speed",
            value = s.speed,
            range = 0.5f..1.5f,
            valueText = "${(s.speed * 100).roundToInt()}%"
        ) { v -> vm.update { it.copy(speed = v) } }

        LabeledSlider(
            label = "Pitch",
            value = s.pitch,
            range = 0.5f..1.5f,
            valueText = "${(s.pitch * 100).roundToInt()}%"
        ) { v -> vm.update { it.copy(pitch = v) } }

        LabeledSlider(
            label = "Output volume",
            value = vm.volume,
            range = 0f..1f,
            valueText = "${(vm.volume * 100).roundToInt()}%"
        ) { v -> vm.changeVolume(v) }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark mode", modifier = Modifier.weight(1f), fontSize = 16.sp)
            Switch(
                checked = s.darkMode,
                onCheckedChange = { on -> vm.update { it.copy(darkMode = on) } }
            )
        }

        BigButton(
            label = "TEST VOICE",
            icon = Icons.Filled.PlayArrow,
            color = GoGreen,
            modifier = Modifier.fillMaxWidth()
        ) { vm.testVoice() }

        TextButton(onClick = { vm.openTtsSettings() }, modifier = Modifier.fillMaxWidth()) {
            Text("Open Android Text-to-speech settings (install voices)")
        }
    }
}
