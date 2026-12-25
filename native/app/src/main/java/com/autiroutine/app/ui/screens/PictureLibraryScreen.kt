package com.autiroutine.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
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
import com.autiroutine.app.data.model.ActivityCategory
import com.autiroutine.app.data.model.PictureCard
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import com.autiroutine.app.util.Helpers

@Composable
fun PictureLibraryScreen(
    cards: List<PictureCard>,
    onBack: () -> Unit,
    onCreateCard: suspend (String, String, String?) -> Unit,
    onDeleteCard: (PictureCard) -> Unit,
    onUseCard: (PictureCard) -> Unit
) {
    val c = AppTheme.colors
    val context = LocalContext.current
    var showEditor by remember { mutableStateOf(false) }
    var tempPath by remember { mutableStateOf<String?>(null) }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) tempPath = Helpers.persistImage(context, uri, "card")
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ActivityCategory.ALL) }

    val filtered = cards.filter { card ->
        val matchesQuery = searchQuery.isBlank() ||
            card.title.contains(searchQuery.trim(), ignoreCase = true) ||
            card.description.contains(searchQuery.trim(), ignoreCase = true)
        val matchesCat = selectedCategory == ActivityCategory.ALL ||
            ActivityCategory.classify(card.iconKey, card.title, card.description) == selectedCategory
        matchesQuery && matchesCat
    }

    AppScaffold(
        title = "Picture Card Library",
        subtitle = "Tap a card to create an activity",
        onBack = onBack,
        actions = { TextButton(onClick = { showEditor = true }) { Text("+ Custom", color = c.primaryDark) } }
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search picture cards…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Text("🔍", fontSize = 16.sp) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { searchQuery = "" }) { Text("Clear") }
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActivityCategory.entries.forEach { cat ->
                    SectionChip("${cat.icon} ${cat.label}", selectedCategory == cat) {
                        selectedCategory = cat
                    }
                }
            }

            val builtIn = filtered.filter { it.isBuiltIn }
            SectionTitle("Built-in Illustrations", "${builtIn.size} routine cards")
            if (builtIn.isEmpty()) {
                SoftCard(color = c.surfaceAlt) {
                    Text("No built-in cards match this filter.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                }
            } else {
                builtIn.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { card ->
                            SoftCard(modifier = Modifier.weight(1f), onClick = { onUseCard(card) }, padding = 12.dp) {
                                PictureArt(card.iconKey, null, 72.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(card.title, style = MaterialTheme.typography.titleMedium, color = c.text)
                                Text(card.description, style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            SectionTitle("My Custom Cards", "Upload your own pictures")
            val custom = filtered.filter { !it.isBuiltIn }
            if (custom.isEmpty()) {
                SoftCard(color = c.surfaceAlt) {
                    Text("No custom cards yet. Tap + Custom to upload a real photo for any activity.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                }
            } else {
                custom.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { card ->
                            SoftCard(modifier = Modifier.weight(1f), onClick = { onUseCard(card) }, padding = 12.dp) {
                                PictureArt(card.iconKey, card.imagePath, 72.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(card.title, style = MaterialTheme.typography.titleMedium, color = c.text)
                                Text(card.description, style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                                TextButton(onClick = { onDeleteCard(card) }) { Text("Delete", color = c.error, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text("Create Custom Picture Card") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    error?.let { ErrorBanner(it) { error = null } }
                    TextButton(onClick = { pickImage.launch("image/*") }) { Text("📷 Choose Picture") }
                    if (tempPath != null) PictureArt(imagePath = tempPath, size = 90.dp)
                    OutlinedTextField(title, { title = it }, label = { Text("Activity name") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(description, { description = it }, label = { Text("Description") }, shape = RoundedCornerShape(12.dp))
                }
            },
            confirmButton = {
                TextButton(enabled = !saving, onClick = {
                    if (title.isBlank()) { error = "Please enter an activity name."; return@TextButton }
                    saving = true
                }) { Text(if (saving) "Saving…" else "Save Card") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("Cancel") } }
        )
        LaunchedEffect(saving) {
            if (!saving) return@LaunchedEffect
            onCreateCard(title.trim(), description.trim(), tempPath)
            saving = false
            title = ""; description = ""; tempPath = null; showEditor = false
        }
    }
}
