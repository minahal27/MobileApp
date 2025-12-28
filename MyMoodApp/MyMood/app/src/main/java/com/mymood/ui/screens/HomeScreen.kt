package com.mymood.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mymood.viewmodel.MoodViewModel
import java.util.Calendar

private fun getGreeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning ☀️"
        in 12..16 -> "Good afternoon 🌤️"
        else -> "Good evening 🌙"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    moodVm: MoodViewModel,
    onAdd: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val entries by moodVm.entries.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MyMood") },
                actions = {
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(horizontal = 16.dp)
        ) {
            Text(getGreeting(), style = MaterialTheme.typography.headlineMedium)
            Text("How are you feeling today?", style = MaterialTheme.typography.bodyMedium)

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(modifier = Modifier.weight(1f), onClick = onAdd) { Text("Add Mood") }
                Button(modifier = Modifier.weight(1f), onClick = onHistory) { Text("History") }
            }

            Spacer(Modifier.height(18.dp))
            Text("Recent entries", style = MaterialTheme.typography.titleMedium)

            Spacer(Modifier.height(8.dp))

            val recent = entries.take(3)
            if (recent.isEmpty()) {
                Text("No entries yet. Tap “Add Mood” to start.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recent) { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEdit(entry.id) }
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text(entry.mood, style = MaterialTheme.typography.titleLarge)
                                Text(formatEpochDay(entry.epochDay), style = MaterialTheme.typography.bodySmall)
                                if (entry.note.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(entry.note, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
