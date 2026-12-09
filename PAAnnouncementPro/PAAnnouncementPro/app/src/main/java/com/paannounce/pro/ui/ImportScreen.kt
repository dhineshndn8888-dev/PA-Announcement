package com.paannounce.pro.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paannounce.pro.PaViewModel

private val IMPORT_TYPES = arrayOf(
    "text/plain",
    "application/pdf",
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
)

@Composable
fun ImportScreen(vm: PaViewModel, openDashboard: () -> Unit) {
    var saving by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) vm.importFile(uri) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BigButton(
            label = "CHOOSE TXT / PDF / DOCX",
            icon = Icons.Filled.FolderOpen,
            color = Color(0xFF0277BD),
            modifier = Modifier.fillMaxWidth()
        ) { picker.launch(IMPORT_TYPES) }

        if (vm.importedName.isNotEmpty()) {
            Text("File: ${vm.importedName}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Text(
                "Pick a file to extract its text. You can edit the text before playing it.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = vm.importedText,
            onValueChange = { vm.importedText = it },
            modifier = Modifier.fillMaxWidth(),
            minLines = 8,
            maxLines = 16,
            label = { Text("Extracted text") },
            textStyle = TextStyle(fontSize = 16.sp)
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton("PLAY", Icons.Filled.PlayArrow, GoGreen, Modifier.weight(1f)) {
                vm.speak(vm.importedText)
            }
            BigButton("STOP", Icons.Filled.Stop, SlateGrey, Modifier.weight(1f)) {
                vm.stopAll()
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton(
                label = "SAVE TO LIBRARY",
                icon = Icons.Filled.Save,
                color = Color(0xFF6A1B9A),
                modifier = Modifier.weight(1f),
                enabled = vm.importedText.isNotBlank()
            ) { saving = true }
            BigButton(
                label = "OPEN IN DASHBOARD",
                icon = Icons.Filled.Campaign,
                color = Color(0xFF455A64),
                modifier = Modifier.weight(1f),
                enabled = vm.importedText.isNotBlank()
            ) {
                vm.text = vm.importedText
                openDashboard()
            }
        }
    }

    if (saving) {
        EditorDialog(
            heading = "Save to library",
            initialTitle = vm.importedName.substringBeforeLast('.').ifBlank { "Imported text" },
            initialText = vm.importedText,
            onDismiss = { saving = false },
            onSave = { t, b ->
                vm.saveAnnouncement(null, t, b)
                saving = false
            }
        )
    }
}
