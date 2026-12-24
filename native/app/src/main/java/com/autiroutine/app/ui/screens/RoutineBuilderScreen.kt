package com.autiroutine.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.autiroutine.app.data.model.PictureCard
import com.autiroutine.app.data.model.RoutinePeriod
import com.autiroutine.app.data.model.RoutineTemplate
import com.autiroutine.app.data.model.StepCodec
import com.autiroutine.app.data.model.StepItem
import com.autiroutine.app.data.model.TemplateActivity
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun RoutineBuilderScreen(
    templates: List<RoutineTemplate>,
    cards: List<PictureCard>,
    onBack: () -> Unit,
    onSaveTemplate: (String, String, String) -> Unit,
    onDeleteTemplate: (RoutineTemplate) -> Unit,
    onApplyTemplate: (RoutineTemplate) -> Unit
) {
    val c = AppTheme.colors
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf<List<TemplateActivity>>(emptyList()) }
    var editing by remember { mutableStateOf(false) }

    AppScaffold(title = "Custom Routine Builder", subtitle = "Save reusable picture routines", onBack = onBack,
        actions = { TextButton(onClick = { editing = !editing }) { Text(if (editing) "Done" else "+ Build", color = c.primaryDark) } }
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(6.dp))
            SectionTitle("Saved Templates", "${templates.size} available")
            if (templates.isEmpty()) {
                SoftCard(color = c.surfaceAlt) {
                    Text("No templates yet. Tap + Build to pick picture cards and create a reusable routine.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                }
            } else {
                templates.forEach { template ->
                    SoftCard {
                        Text(template.icon + "  " + template.name, style = MaterialTheme.typography.titleLarge, color = c.text)
                        Text(template.description, style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                        val count = runCatching { JSONArray(template.activitiesJson).length() }.getOrDefault(0)
                        Text("$count activities", style = MaterialTheme.typography.bodySmall, color = c.primaryDark)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { onApplyTemplate(template) }) { Text("Apply to Child") }
                            TextButton(onClick = { onDeleteTemplate(template) }) { Text("Delete", color = c.error) }
                        }
                    }
                }
            }

            if (editing) {
                Divider()
                SectionTitle("Build a Template", "Pick cards, set duration and steps")
                OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Template name") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(desc, { desc = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Description") }, shape = RoundedCornerShape(14.dp))

                cards.take(12).forEach { card ->
                    SoftCard(padding = 12.dp) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PictureArt(card.iconKey, card.imagePath, 48.dp)
                            Text(card.title, style = MaterialTheme.typography.titleMedium, color = c.text, modifier = Modifier.weight(1f))
                            TextButton(onClick = {
                                chosen = chosen + TemplateActivity(
                                    title = card.title,
                                    description = card.description,
                                    iconKey = card.iconKey,
                                    period = RoutinePeriod.MORNING.name,
                                    durationMinutes = 10,
                                    steps = StepCodec.encode(listOf(StepItem(card.iconKey.split('_').firstOrNull() ?: "✅", card.title)))
                                )
                            }) { Text("+ Add") }
                        }
                    }
                }

                if (chosen.isNotEmpty()) {
                    SectionTitle("Selected (${chosen.size})", "Reorder or remove")
                    chosen.forEachIndexed { index, item ->
                        SoftCard(padding = 10.dp) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${index + 1}.", color = c.primaryDark)
                                Text(item.title, modifier = Modifier.weight(1f), color = c.text)
                                IconButton(onClick = {
                                    if (index > 0) chosen = chosen.toMutableList().also {
                                        val t = it[index - 1]; it[index - 1] = it[index]; it[index] = t
                                    }
                                }) { Text("▲") }
                                IconButton(onClick = { chosen = chosen.toMutableList().also { it.removeAt(index) } }) { Text("✖️") }
                            }
                        }
                    }
                    PrimaryButton("Save Reusable Template", onClick = {
                        if (name.isNotBlank() && chosen.isNotEmpty()) {
                            val arr = JSONArray()
                            chosen.forEach { a ->
                                arr.put(JSONObject().apply {
                                    put("title", a.title); put("description", a.description); put("iconKey", a.iconKey)
                                    put("period", a.period); put("durationMinutes", a.durationMinutes); put("steps", a.steps)
                                })
                            }
                            onSaveTemplate(name.trim(), desc.trim(), arr.toString())
                            name = ""; desc = ""; chosen = emptyList(); editing = false
                        }
                    })
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
