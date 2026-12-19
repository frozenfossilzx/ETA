package com.ecco.textassistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ecco.textassistant.data.AssistantSettings

@Composable
fun HomeScreen(
    settings: AssistantSettings,
    accessGranted: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenAccessSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
) {
    val running = settings.enabled && accessGranted

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "ECCO Text Assistant",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
        )

        if (!accessGranted) {
            AccessCard(onOpenAccessSettings, onOpenAppInfo)
        }

        // Big ON / OFF button
        Surface(
            onClick = { onToggle(!settings.enabled) },
            shape = CircleShape,
            color = if (settings.enabled) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (settings.enabled) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            shadowElevation = if (settings.enabled) 8.dp else 0.dp,
            modifier = Modifier
                .padding(top = 12.dp)
                .size(168.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    if (settings.enabled) "ON" else "OFF",
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Text(
            text = when {
                running -> "Auto-reply is active"
                settings.enabled -> "Waiting for notification access"
                else -> "Auto-reply is paused"
            },
            style = MaterialTheme.typography.titleMedium,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Current reply", style = MaterialTheme.typography.labelLarge)
                val reply = settings.activeReply
                if (reply != null) {
                    if (reply.title.isNotBlank()) {
                        Text(reply.title, style = MaterialTheme.typography.titleSmall)
                    }
                    Text(reply.text, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Apps", settings.selectedPackages.size.toString(), Modifier.weight(1f))
            StatCard("Replies sent", settings.repliesSent.toString(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AccessCard(onOpenAccessSettings: () -> Unit, onOpenAppInfo: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Notification access needed", style = MaterialTheme.typography.titleMedium)
            Text(
                "ECCO reads incoming message notifications to send your reply. " +
                    "Turn on access for ECCO Text Assistant in the next screen.",
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(onClick = onOpenAccessSettings) { Text("Grant access") }
            Text(
                "Switch greyed out? Open App info, tap the ⋮ menu, choose " +
                    "\"Allow restricted settings\", then try again.",
                style = MaterialTheme.typography.bodySmall,
            )
            TextButton(onClick = onOpenAppInfo) { Text("Open App info") }
        }
    }
}
