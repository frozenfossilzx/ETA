package com.ecco.textassistant.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

private enum class Tab(val label: String, val icon: ImageVector) {
    Home("Home", Icons.Default.Home),
    Replies("Replies", Icons.Default.Email),
    Apps("Apps", Icons.Default.Menu),
    Settings("Settings", Icons.Default.Settings),
}

@Composable
fun EccoRoot(
    viewModel: MainViewModel,
    accessGranted: Boolean,
    onOpenAccessSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenBatterySettings: () -> Unit,
) {
    val settings by viewModel.settings.collectAsState()
    val apps by viewModel.apps.collectAsState()
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = tabIndex == index,
                        onClick = { tabIndex = index },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (Tab.entries[tabIndex]) {
                Tab.Home -> HomeScreen(
                    settings = settings,
                    accessGranted = accessGranted,
                    onToggle = viewModel::setEnabled,
                    onOpenAccessSettings = onOpenAccessSettings,
                    onOpenAppInfo = onOpenAppInfo,
                )
                Tab.Replies -> RepliesScreen(
                    settings = settings,
                    onSelect = viewModel::setActiveReply,
                    onAdd = viewModel::addReply,
                    onUpdate = viewModel::updateReply,
                    onDelete = viewModel::deleteReply,
                )
                Tab.Apps -> AppsScreen(
                    apps = apps,
                    selected = settings.selectedPackages,
                    onSelectedChange = viewModel::setAppSelected,
                )
                Tab.Settings -> SettingsScreen(
                    settings = settings,
                    onCooldownChange = viewModel::setCooldownMinutes,
                    onSkipGroupsChange = viewModel::setSkipGroups,
                    onOpenBatterySettings = onOpenBatterySettings,
                )
            }
        }
    }
}
