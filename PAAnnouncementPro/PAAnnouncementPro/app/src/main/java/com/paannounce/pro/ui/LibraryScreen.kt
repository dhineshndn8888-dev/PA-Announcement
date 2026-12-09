package com.paannounce.pro.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paannounce.pro.PaViewModel
import com.paannounce.pro.data.Announcement

@Composable
fun LibraryScreen(vm: PaViewModel) {
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Announcement?>(null) }
    var deleting by remember { mutableStateOf<Announcement?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(vm.allAnnouncements, key = { it.id }) { a ->
                AnnouncementCard(
                    a = a,
                    favorite = a.id in vm.favorites,
                    onPlay = { vm.playAnnouncement(a) },
                    onFavorite = { vm.toggleFavorite(a.id) },
                    onEdit = { editing = a },
                    onDelete = { deleting = a }
                )
            }
        }
        ExtendedFloatingActionButton(
            onClick = { creating = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("New announcement") }
        )
    }

    if (creating) {
        EditorDialog(
            heading = "New announcement",
            initialTitle = "",
            initialText = "",
            onDismiss = { creating = false },
            onSave = { t, b ->
                vm.saveAnnouncement(null, t, b)
                creating = false
            }
        )
    }

    editing?.let { a ->
        EditorDialog(
            heading = "Edit announcement",
            initialTitle = a.title,
            initialText = a.text,
            onDismiss = { editing = null },
            onSave = { t, b ->
                vm.saveAnnouncement(a.id, t, b)
                editing = null
            }
        )
    }

    deleting?.let { a ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete announcement?") },
            text = { Text(a.title) },
            confirmButton = {
                Button(
                    onClick = {
                        vm.deleteAnnouncement(a.id)
                        deleting = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed, contentColor = Color.White)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AnnouncementCard(
    a: Announcement,
    favorite: Boolean,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    a.title,
                    modifier = Modifier.weight(1f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (favorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = "Favourite",
                        tint = if (favorite) Amber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                a.text,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = GoGreen, contentColor = Color.White)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Text("PLAY")
                }
                Box(Modifier.weight(1f))
                if (!a.builtIn) {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }
                    IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Delete") }
                }
            }
        }
    }
}
