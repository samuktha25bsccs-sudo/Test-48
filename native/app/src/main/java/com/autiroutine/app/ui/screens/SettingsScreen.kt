package com.autiroutine.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autiroutine.app.data.model.UserAccount
import com.autiroutine.app.data.prefs.AppSettings
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme

@Composable
fun SettingsScreen(
    settings: AppSettings,
    user: UserAccount?,
    onBack: () -> Unit,
    onUpdate: (AppSettings) -> Unit,
    onExportBackup: suspend () -> String,
    onDeleteAccount: () -> Unit,
    onGoParent: () -> Unit,
    onLogout: () -> Unit
) {
    val c = AppTheme.colors
    var draft by remember(settings) { mutableStateOf(settings) }
    var backupText by remember { mutableStateOf<String?>(null) }
    var exportRequested by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(exportRequested) {
        if (!exportRequested) return@LaunchedEffect
        backupText = onExportBackup()
        exportRequested = false
    }

    fun commit(transform: (AppSettings) -> AppSettings) {
        draft = transform(draft)
    }

    AppScaffold(title = "Settings", subtitle = "Make the app work for your family", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(6.dp))

            SectionTitle("Appearance & Accessibility", "Comfortable for every child")
            Text("Theme", style = MaterialTheme.typography.titleMedium, color = c.text)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "light" to "💙 Blue",
                    "lavender" to "💜 Lavender",
                    "mint" to "💚 Mint",
                    "pink" to "💗 Pink",
                    "yellow" to "💛 Yellow",
                    "dark" to "🌙 Calm Dark",
                    "high_contrast" to "⬛ High Contrast"
                ).forEach { (id, label) ->
                    SectionChip(label, draft.themeName == id) { commit { it.copy(themeName = id) } }
                }
            }
            ToggleRow("High contrast", "Stronger outlines and darker text", draft.highContrast) { v -> commit { s -> s.copy(highContrast = v) } }
            ToggleRow("Larger text", "Bigger, clearer labels everywhere", draft.largeText) { v -> commit { s -> s.copy(largeText = v) } }
            ToggleRow("Reduced motion", "Calmer transitions and animations", draft.reducedMotion) { v -> commit { s -> s.copy(reducedMotion = v) } }
            ToggleRow("Hide clock times", "Show picture cards without minutes", draft.hideClockTimes) { v -> commit { s -> s.copy(hideClockTimes = v) } }

            SectionTitle("Language", "Preferred display language")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("English", "தமிழ்", "Español", "Français").forEach { lang ->
                    SectionChip(lang, draft.language == lang) { commit { it.copy(language = lang) } }
                }
            }

            SectionTitle("Sound, Alerts & Notifications", "Gentle cues")
            ToggleRow("Gentle sounds", "Play soft chimes for transitions", draft.soundEnabled) { v -> commit { s -> s.copy(soundEnabled = v) } }
            ToggleRow("Vibration", "Soft haptic cue when time is up", draft.vibrationEnabled) { v -> commit { s -> s.copy(vibrationEnabled = v) } }
            ToggleRow("Transition alerts", "Warn before an activity finishes", draft.transitionAlertEnabled) { v -> commit { s -> s.copy(transitionAlertEnabled = v) } }
            ToggleRow("Daily reminders", "Local notification for the day's routine", draft.notificationsEnabled) { v -> commit { s -> s.copy(notificationsEnabled = v) } }
            Text("Alert before activity ends: ${draft.alertLeadSeconds}s", style = MaterialTheme.typography.titleMedium, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 30, 60, 120).forEach { sec ->
                    SectionChip("${sec}s", draft.alertLeadSeconds == sec) { commit { it.copy(alertLeadSeconds = sec) } }
                }
            }
            Text("Default timer: ${draft.timerDefaultMinutes} min", style = MaterialTheme.typography.titleMedium, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 5, 10, 15).forEach { min ->
                    SectionChip("$min min", draft.timerDefaultMinutes == min) { commit { it.copy(timerDefaultMinutes = min) } }
                }
            }
            Text("Daily reminder time: ${draft.reminderHour}:${String.format("%02d", draft.reminderMinute)}", style = MaterialTheme.typography.titleMedium, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 8, 9, 17, 20).forEach { hr ->
                    SectionChip("$hr:00", draft.reminderHour == hr) { commit { it.copy(reminderHour = hr, reminderMinute = 0) } }
                }
            }

            PrimaryButton("Save Settings", onClick = { onUpdate(draft) })

            SectionTitle("Account & Privacy", "Your family data stays on your device")
            SoftCard {
                Text(user?.fullName ?: "Parent", style = MaterialTheme.typography.titleMedium, color = c.text)
                Text(user?.email ?: "", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                Text("Cloud sync activates automatically when Firebase is configured; otherwise everything is stored locally.", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                Spacer(Modifier.height(8.dp))
                SecondaryButton("Export Backup (JSON)", onClick = { exportRequested = true }, modifier = Modifier.fillMaxWidth())
                SecondaryButton("Parent Dashboard", onGoParent, Modifier.fillMaxWidth())
                SecondaryButton("Log Out", onLogout, Modifier.fillMaxWidth())
                TextButton(onClick = { confirmDelete = true }) { Text("Delete Account & All Data", color = c.error) }
            }
            if (confirmDelete) {
                AlertDialog(
                    onDismissRequest = { confirmDelete = false },
                    title = { Text("Delete account?") },
                    text = { Text("This permanently deletes your account, child profiles, routines, rewards and history.") },
                    confirmButton = { TextButton(onClick = { onDeleteAccount() }) { Text("Delete Everything", color = c.error) } },
                    dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
                )
            }
            backupText?.let {
                Surface(color = c.surfaceAlt, shape = RoundedCornerShape(14.dp)) {
                    Text(it, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

}

@Composable
private fun ToggleRow(title: String, hint: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = AppTheme.colors
    SoftCard(padding = 12.dp) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = c.text)
                Text(hint, style = MaterialTheme.typography.bodySmall, color = c.textSoft)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}
