package com.paannounce.pro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paannounce.pro.PaViewModel
import com.paannounce.pro.data.AudioState

private data class NavItem(val label: String, val icon: ImageVector)

private val navItems = listOf(
    NavItem("Dashboard", Icons.Filled.Campaign),
    NavItem("Library", Icons.Filled.LibraryBooks),
    NavItem("Import", Icons.Filled.Description),
    NavItem("Record", Icons.Filled.Mic),
    NavItem("Settings", Icons.Filled.Settings)
)

@Composable
fun PaApp(vm: PaViewModel) {
    var tab by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding: PaddingValues ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            StatusStrip(vm)
            when (tab) {
                0 -> DashboardScreen(vm)
                1 -> LibraryScreen(vm)
                2 -> ImportScreen(vm, openDashboard = { tab = 0 })
                3 -> RecordScreen(vm)
                else -> SettingsScreen(vm)
            }
        }
    }
}

/** Always-visible audio status with a global STOP button. */
@Composable
private fun StatusStrip(vm: PaViewModel) {
    val color = when (vm.state) {
        AudioState.IDLE -> Color(0xFF455A64)
        AudioState.LISTENING -> Color(0xFF0277BD)
        AudioState.RECORDING -> EmergencyRed
        else -> GoGreen
    }
    Row(
        Modifier
            .fillMaxWidth()
            .background(color)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "AUDIO: ${vm.state.label.uppercase()}",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(vm.message, color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp, maxLines = 2)
        }
        if (vm.state != AudioState.IDLE) {
            IconButton(onClick = { vm.stopAll() }) {
                Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = Color.White)
            }
        }
    }
}
