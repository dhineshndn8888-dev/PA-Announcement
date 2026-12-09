package com.paannounce.pro.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paannounce.pro.PaViewModel
import com.paannounce.pro.data.AudioState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordScreen(vm: PaViewModel) {
    var exportTarget by remember { mutableStateOf<File?>(null) }
    val exporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("audio/mp4")
    ) { uri ->
        val f = exportTarget
        if (uri != null && f != null) vm.exportRecording(f, uri)
    }
    val askMic = rememberMicPermission { vm.startRecording() }
    val recording = vm.state == AudioState.RECORDING
    val fmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BigButton(
                label = if (recording) "STOP RECORDING" else "START RECORDING",
                icon = if (recording) Icons.Filled.Stop else Icons.Filled.Mic,
                color = if (recording) EmergencyRed else GoGreen,
                modifier = Modifier.fillMaxWidth().height(96.dp)
            ) { if (recording) vm.stopRecording() else askMic() }
        }
        item {
            Text(
                "Recordings are saved as AAC (.m4a) inside the app. Use the export button to copy one to storage or a USB drive.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
        if (vm.recordings.isEmpty()) {
            item { Text("No recordings yet.") }
        }
        items(vm.recordings, key = { it.absolutePath }) { f ->
            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(start = 14.dp, top = 6.dp, end = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(f.name, fontWeight = FontWeight.Bold)
                        Text(
                            fmt.format(Date(f.lastModified())),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                    IconButton(onClick = { vm.playRecording(f) }) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play")
                    }
                    IconButton(onClick = {
                        exportTarget = f
                        exporter.launch(f.name)
                    }) { Icon(Icons.Filled.SaveAlt, contentDescription = "Export") }
                    IconButton(onClick = { vm.deleteRecording(f) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete")
                    }
                }
            }
        }
    }
}
