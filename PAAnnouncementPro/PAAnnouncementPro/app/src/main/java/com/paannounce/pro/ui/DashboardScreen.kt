package com.paannounce.pro.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paannounce.pro.PaViewModel
import com.paannounce.pro.data.AudioState
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(vm: PaViewModel) {
    var confirmEmergency by remember { mutableStateOf(false) }
    val askMic = rememberMicPermission { vm.startListening() }
    val pickAudio = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) vm.playAudio(uri) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BigButton(
            label = "EMERGENCY - EVACUATE",
            icon = Icons.Filled.Warning,
            color = EmergencyRed,
            modifier = Modifier.fillMaxWidth().height(96.dp)
        ) { confirmEmergency = true }

        OutlinedTextField(
            value = vm.text,
            onValueChange = { vm.text = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 8,
            label = { Text("Announcement text") },
            textStyle = TextStyle(fontSize = 18.sp),
            trailingIcon = {
                if (vm.text.isNotEmpty()) {
                    IconButton(onClick = { vm.text = "" }) { ClearIcon() }
                }
            }
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton("PLAY", Icons.Filled.PlayArrow, GoGreen, Modifier.weight(1f)) {
                vm.speak(vm.text)
            }
            BigButton("STOP", Icons.Filled.Stop, SlateGrey, Modifier.weight(1f)) {
                vm.stopAll()
            }
            BigButton(
                label = if (vm.repeat) "REPEAT ON" else "REPEAT",
                icon = Icons.Filled.Repeat,
                color = if (vm.repeat) Amber else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (vm.repeat) Color.Black else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            ) { vm.toggleRepeat() }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val listening = vm.state == AudioState.LISTENING
            BigButton(
                label = if (listening) "DONE" else "SPEAK",
                icon = Icons.Filled.Mic,
                color = if (listening) EmergencyRed else Color(0xFF0277BD),
                modifier = Modifier.weight(1f)
            ) { if (listening) vm.finishListening() else askMic() }
            BigButton(
                label = "AUDIO FILE",
                icon = Icons.Filled.AudioFile,
                color = Color(0xFF6A1B9A),
                modifier = Modifier.weight(1f)
            ) { pickAudio.launch(arrayOf("audio/*")) }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.VolumeUp, contentDescription = "Volume", modifier = Modifier.size(32.dp))
            Slider(
                value = vm.volume,
                onValueChange = { vm.changeVolume(it) },
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )
            Text("${(vm.volume * 100).roundToInt()}%", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }

        SectionTitle("Favourites")
        val favs = vm.allAnnouncements.filter { it.id in vm.favorites }
        if (favs.isEmpty()) {
            Text(
                "Tap the star on an announcement in the Library to pin it here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                favs.forEach { a ->
                    FilledTonalButton(
                        onClick = { vm.playAnnouncement(a) },
                        modifier = Modifier.defaultButtonHeight()
                    ) { Text(a.title, fontSize = 15.sp, maxLines = 1) }
                }
            }
        }
    }

    if (confirmEmergency) {
        AlertDialog(
            onDismissRequest = { confirmEmergency = false },
            title = { Text("Broadcast evacuation?") },
            text = { Text("This plays the Evacuation announcement on the PA system immediately.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmEmergency = false
                        vm.emergency()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed, contentColor = Color.White)
                ) { Text("BROADCAST NOW") }
            },
            dismissButton = { TextButton(onClick = { confirmEmergency = false }) { Text("Cancel") } }
        )
    }
}

private fun Modifier.defaultButtonHeight(): Modifier = this.height(56.dp)
