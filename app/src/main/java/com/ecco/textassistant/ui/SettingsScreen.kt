package com.ecco.textassistant.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ecco.textassistant.data.AssistantSettings

private val COOLDOWNS = listOf(
    1 to "1 min",
    5 to "5 min",
    30 to "30 min",
    60 to "1 hour",
    360 to "6 hours",
)

@Composable
fun SettingsScreen(
    settings: AssistantSettings,
    onCooldownChange: (Int) -> Unit,
    onSkipGroupsChange: (Boolean) -> Unit,
    onOpenBatterySettings: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Reply at most once per chat every", style = MaterialTheme.typography.titleMedium)
            Text(
                "Stops reply loops and avoids sending the same message again and again " +
                    "when someone sends several texts.",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                COOLDOWNS.forEach { (minutes, label) ->
                    FilterChip(
                        selected = settings.cooldownMinutes == minutes,
                        onClick = { onCooldownChange(minutes) },
                        label = { Text(label) },
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Skip group chats", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Don't auto-reply to group conversations.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Switch(checked = settings.skipGroups, onCheckedChange = onSkipGroupsChange)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Keep it running", style = MaterialTheme.typography.titleMedium)
            Text(
                "Some phones stop background apps to save battery. If replies stop " +
                    "arriving, set ECCO Text Assistant to \"Unrestricted\" or \"Don't optimize\".",
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedButton(onClick = onOpenBatterySettings) { Text("Battery settings") }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("How it works", style = MaterialTheme.typography.titleMedium)
            Text(
                "ECCO only replies to notifications that show an inline Reply button. " +
                    "If an app doesn't offer one, it can't be answered automatically.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text("Version 1.0.0", style = MaterialTheme.typography.labelSmall)
        }
    }
}
