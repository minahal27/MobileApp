package com.mymood.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.mymood.viewmodel.AuthState
import com.mymood.viewmodel.AuthViewModel
import com.mymood.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsVm: SettingsViewModel,
    authVm: AuthViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isDark by settingsVm.isDark.collectAsState()
    val reminderEnabled by settingsVm.reminderEnabled.collectAsState()
    var showPasswordDialog by remember { mutableStateOf(false) }
    val authState by authVm.authState.collectAsState()

    if (showPasswordDialog) {
        ChangePasswordDialog(
            authState = authState,
            onDismiss = { 
                showPasswordDialog = false
                authVm.resetAuthState()
            },
            onChange = { old, new -> 
                authVm.changePassword(old, new)
            }
        )
    }

    LaunchedEffect(authState) {
        if (authState is AuthState.Success) {
            showPasswordDialog = false
            Toast.makeText(context, "Password changed!", Toast.LENGTH_SHORT).show()
            authVm.resetAuthState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Dark theme", style = MaterialTheme.typography.titleMedium)
                    Text("Toggle light/dark mode", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = { settingsVm.setDark(it) }
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily reminder", style = MaterialTheme.typography.titleMedium)
                    Text("Remind me at 9:00 PM", style = MaterialTheme.typography.bodySmall)
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { settingsVm.setReminderEnabled(context, it) }
                )
            }

            Spacer(Modifier.height(24.dp))
            Button(onClick = { showPasswordDialog = true }) {
                Text("Change Password")
            }

            Spacer(Modifier.height(24.dp))
            Text(
                "This app is offline-only. Your mood entries are stored on your phone.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ChangePasswordDialog(
    authState: AuthState,
    onDismiss: () -> Unit,
    onChange: (String, String) -> Unit
) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val isError = authState is AuthState.WrongPassword || authState is AuthState.Error

    Dialog(onDismissRequest = onDismiss) {
        Card {
            Column(Modifier.padding(16.dp)) {
                Text("Change Password", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = { oldPassword = it },
                    label = { Text("Old Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = isError
                )
                if (isError) {
                    Text(
                        text = if (authState is AuthState.Error) authState.message else "Wrong password",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it },
                    label = { Text("Confirm New Password") },
                    visualTransformation = PasswordVisualTransformation()
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { onChange(oldPassword, newPassword) },
                        enabled = newPassword == confirmPassword && authState !is AuthState.Working
                    ) {
                        Text("Change")
                    }
                }
            }
        }
    }
}
