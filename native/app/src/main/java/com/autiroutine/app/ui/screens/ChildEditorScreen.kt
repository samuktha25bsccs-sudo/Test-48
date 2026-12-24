package com.autiroutine.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.ChildProfile
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import com.autiroutine.app.util.Helpers

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChildEditorScreen(
    existing: ChildProfile?,
    parentId: Long,
    onBack: () -> Unit,
    onSave: (ChildProfile) -> Unit,
    onDelete: (ChildProfile) -> Unit
) {
    val c = AppTheme.colors
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var age by remember { mutableStateOf(existing?.age?.toString() ?: "") }
    var photoPath by remember { mutableStateOf(existing?.photoPath) }
    var language by remember { mutableStateOf(existing?.language ?: "English") }
    var preferences by remember { mutableStateOf(existing?.preferences ?: "Gentle transitions|Visual first|Extra time") }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) photoPath = Helpers.persistImage(context, uri, "child")
    }

    AppScaffold(title = if (existing == null) "Add Child Profile" else "Edit Child Profile", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(6.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Avatar(photoPath, name.ifBlank { "?" }, 96.dp)
                TextButton(onClick = { pickImage.launch("image/*") }) { Text("Choose Profile Picture", color = c.primaryDark) }
            }
            error?.let { ErrorBanner(it) { error = null } }
            OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Child's name") }, singleLine = true, shape = RoundedCornerShape(16.dp))
            OutlinedTextField(age, { age = it.filter { ch -> ch.isDigit() } }, modifier = Modifier.fillMaxWidth(), label = { Text("Age") }, singleLine = true, shape = RoundedCornerShape(16.dp))

            Text("Preferred language", style = MaterialTheme.typography.titleMedium, color = c.text)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("English", "தமிழ்", "Español", "Français").forEach { lang ->
                    SectionChip(lang, language == lang) { language = lang }
                }
            }

            Text("Routine preferences", style = MaterialTheme.typography.titleMedium, color = c.text)
            Text("Select what helps your child feel calm and ready.", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
            val prefsList = listOf("Gentle transitions", "Visual first", "Extra time", "No clock times", "Step-by-step prompts")
            val selectedPrefs = preferences.split('|').filter { it.isNotBlank() }.toSet()
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                prefsList.forEach { pref ->
                    SectionChip(pref, pref in selectedPrefs) {
                        val next = if (pref in selectedPrefs) selectedPrefs - pref else selectedPrefs + pref
                        preferences = next.joinToString("|")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            PrimaryButton("Save Profile", onClick = {
                val parsedAge = age.toIntOrNull()
                if (name.trim().length < 2) error = "Please enter your child's name."
                else if (parsedAge == null || parsedAge !in 1..25) error = "Please enter an age between 1 and 25."
                else {
                    onSave(
                        ChildProfile(
                            id = existing?.id ?: 0L,
                            parentId = parentId,
                            name = name.trim(),
                            age = parsedAge,
                            photoPath = photoPath,
                            language = language,
                            preferences = preferences,
                            starPoints = existing?.starPoints ?: 0
                        )
                    )
                }
            })

            if (existing != null) {
                SecondaryButton("Delete Child Profile", onClick = { confirmDelete = true }, modifier = Modifier.fillMaxWidth())
                if (confirmDelete) {
                    AlertDialog(
                        onDismissRequest = { confirmDelete = false },
                        title = { Text("Delete ${existing.name}?") },
                        text = { Text("This permanently removes their routines, completions and rewards. This cannot be undone.") },
                        confirmButton = {
                            TextButton(onClick = { onDelete(existing) }) { Text("Delete", color = c.error) }
                        },
                        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
