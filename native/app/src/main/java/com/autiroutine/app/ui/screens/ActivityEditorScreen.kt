package com.autiroutine.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.*
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import com.autiroutine.app.util.Helpers

@Composable
fun ActivityEditorScreen(
    existing: ActivityEntity?,
    childId: Long,
    defaultPeriod: String,
    cards: List<PictureCard>,
    onBack: () -> Unit,
    onSave: (ActivityEntity) -> Unit,
    onDelete: ((ActivityEntity) -> Unit)? = null
) {
    val c = AppTheme.colors
    val context = LocalContext.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var desc by remember { mutableStateOf(existing?.description ?: "") }
    var iconKey by remember { mutableStateOf(existing?.iconKey ?: PictureIconKey.WAKE_UP.name) }
    var imagePath by remember { mutableStateOf(existing?.imagePath) }
    var cardId by remember { mutableStateOf(existing?.cardId) }
    var period by remember { mutableStateOf(RoutinePeriod.from(existing?.period ?: defaultPeriod)) }
    var duration by remember { mutableStateOf((existing?.durationMinutes ?: 10).toString()) }
    var alertEnabled by remember { mutableStateOf(existing?.alertEnabled ?: true) }
    var alertLead by remember { mutableStateOf((existing?.transitionAlertSeconds ?: 30).toString()) }
    var stepsText by remember { mutableStateOf(StepCodec.decode(existing?.steps ?: "").joinToString("\n") { "${it.glyph} ${it.text}" }) }
    var error by remember { mutableStateOf<String?>(null) }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) imagePath = Helpers.persistImage(context, uri, "activity")
    }

    AppScaffold(title = if (existing == null) "New Activity" else "Edit Activity", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(6.dp))
            error?.let { ErrorBanner(it) { error = null } }

            Text("Picture card", style = MaterialTheme.typography.titleMedium, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PictureIconKey.entries.take(8).forEach { key ->
                    Box(Modifier.weight(1f)) {
                        SectionChip(key.label.split(' ').first(), iconKey == key.name && imagePath == null) {
                            iconKey = key.name; imagePath = null; cardId = null
                        }
                    }
                }
            }
            if (cards.any { !it.isBuiltIn }) {
                Text("Custom cards", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cards.filter { !it.isBuiltIn }.take(6).forEach { card ->
                        SectionChip(card.title, cardId == card.id) {
                            cardId = card.id; iconKey = card.iconKey; imagePath = card.imagePath
                        }
                    }
                }
            }
            TextButton(onClick = { pickImage.launch("image/*") }) { Text("📷 Upload Own Picture", color = c.primaryDark) }
            if (!imagePath.isNullOrBlank()) PictureArt(iconKey, imagePath, 96.dp)

            OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Activity name") }, singleLine = true, shape = RoundedCornerShape(16.dp))
            OutlinedTextField(desc, { desc = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Short description") }, shape = RoundedCornerShape(16.dp))

            Text("Time of day", style = MaterialTheme.typography.titleMedium, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RoutinePeriod.entries.forEach { p ->
                    SectionChip("${p.icon} ${p.label}", period == p) { period = p }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(duration, { duration = it.filter { ch -> ch.isDigit() } }, modifier = Modifier.weight(1f), label = { Text("Minutes") }, singleLine = true, shape = RoundedCornerShape(16.dp))
                OutlinedTextField(alertLead, { alertLead = it.filter { ch -> ch.isDigit() } }, modifier = Modifier.weight(1f), label = { Text("Alert before end (sec)") }, singleLine = true, shape = RoundedCornerShape(16.dp))
            }
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Switch(checked = alertEnabled, onCheckedChange = { alertEnabled = it })
                Text("Gentle transition alert", style = MaterialTheme.typography.bodyMedium, color = c.text)
            }

            SoftCard(color = c.surfaceAlt) {
                Text("Step-by-step", style = MaterialTheme.typography.titleMedium, color = c.text)
                Text("One step per line. Example:\n🪥 Take toothbrush\n🧴 Apply toothpaste\n🦷 Brush teeth\n💧 Rinse mouth", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(stepsText, { stepsText = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Steps") }, minLines = 4, shape = RoundedCornerShape(14.dp))
            }

            PrimaryButton("Save Activity", onClick = {
                val mins = duration.toIntOrNull()
                val lead = alertLead.toIntOrNull() ?: 30
                if (title.isBlank()) error = "Please give this activity a name."
                else if (mins == null || mins !in 1..120) error = "Duration must be between 1 and 120 minutes."
                else {
                    val steps = stepsText.lines().map { it.trim() }.filter { it.isNotBlank() }.map { line ->
                        val bits = line.split(' ', limit = 2)
                        if (bits.size == 2) StepItem(bits[0], bits[1]) else StepItem("✅", line)
                    }
                    onSave(
                        ActivityEntity(
                            id = existing?.id ?: 0L,
                            childId = childId,
                            title = title.trim(),
                            description = desc.trim(),
                            iconKey = iconKey,
                            cardId = cardId,
                            imagePath = imagePath,
                            period = period.name,
                            durationMinutes = mins,
                            steps = StepCodec.encode(steps),
                            orderIndex = existing?.orderIndex ?: 999,
                            transitionAlertSeconds = lead.coerceIn(5, 120),
                            alertEnabled = alertEnabled,
                            reminderHour = existing?.reminderHour ?: -1,
                            reminderMinute = existing?.reminderMinute ?: -1
                        )
                    )
                }
            })
            if (existing != null && onDelete != null) {
                SecondaryButton("Delete Activity", onClick = { onDelete(existing) }, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
