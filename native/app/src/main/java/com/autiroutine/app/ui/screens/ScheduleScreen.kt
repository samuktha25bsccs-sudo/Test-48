package com.autiroutine.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.*
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme

@Composable
fun ScheduleScreen(
    activities: List<ActivityEntity>,
    completions: List<ActivityCompletion>,
    hideClockTimes: Boolean,
    onBack: () -> Unit,
    onAdd: (String) -> Unit,
    onEdit: (ActivityEntity) -> Unit,
    onDelete: (ActivityEntity) -> Unit,
    onMove: (ActivityEntity, Int) -> Unit,
    onOpenActivity: (Long) -> Unit
) {
    val c = AppTheme.colors
    val doneIds = completions.map { it.activityId }.toSet()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ActivityCategory.ALL) }

    val filteredActivities = activities.filter { act ->
        val matchesQuery = searchQuery.isBlank() ||
            act.title.contains(searchQuery.trim(), ignoreCase = true) ||
            act.description.contains(searchQuery.trim(), ignoreCase = true)
        val matchesCategory = selectedCategory == ActivityCategory.ALL ||
            ActivityCategory.classify(act.iconKey, act.title, act.description) == selectedCategory
        matchesQuery && matchesCategory
    }

    AppScaffold(title = "Daily Routine", subtitle = "Morning · Afternoon · Evening · Night", onBack = onBack) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(4.dp))

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search activities…") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Text("🔍", fontSize = 16.sp) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { searchQuery = "" }) { Text("Clear") }
                    }
                }
            )

            // Category filter chips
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

            RoutinePeriod.entries.sortedBy { it.order }.forEach { period ->
                val list = filteredActivities.filter { RoutinePeriod.from(it.period) == period }
                val showEmpty = selectedCategory == ActivityCategory.ALL && searchQuery.isBlank()
                if (list.isEmpty() && !showEmpty) return@forEach

                SectionTitle("${period.icon} ${period.label}", "${list.count { it.id in doneIds }}/${list.size} completed", action = {
                    TextButton(onClick = { onAdd(period.name) }) { Text("+ Add", color = c.primaryDark) }
                })
                if (list.isEmpty()) {
                    SoftCard(color = c.surfaceAlt, padding = 14.dp) {
                        Text("No activities in ${period.label.lowercase()} yet.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                    }
                } else {
                    list.forEachIndexed { index, act ->
                        val done = act.id in doneIds
                        SoftCard(
                            color = if (done) c.mint else c.surface,
                            padding = 12.dp
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                PictureArt(act.iconKey, act.imagePath, 56.dp, onClick = { onOpenActivity(act.id) })
                                Column(Modifier.weight(1f).clickableNoRipple { onOpenActivity(act.id) }) {
                                    Text(act.title, style = MaterialTheme.typography.titleMedium, color = c.text, fontWeight = FontWeight.SemiBold)
                                    val time = if (hideClockTimes) "" else " · ${act.durationMinutes} min"
                                    val steps = StepCodec.decode(act.steps).size
                                    val cat = ActivityCategory.classify(act.iconKey, act.title, act.description)
                                    Text(
                                        "${if (steps > 0) "$steps steps" else "Picture card"}$time${if (cat != ActivityCategory.ALL) " · ${cat.label}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textSoft
                                    )
                                }
                                if (selectedCategory == ActivityCategory.ALL && searchQuery.isBlank()) {
                                    Column {
                                        IconButton(onClick = { onMove(act, -1) }, enabled = index > 0) { Text("▲", fontSize = 13.sp) }
                                        IconButton(onClick = { onMove(act, 1) }, enabled = index < list.lastIndex) { Text("▼", fontSize = 13.sp) }
                                    }
                                }
                                Column {
                                    IconButton(onClick = { onEdit(act) }) { Text("✏️", fontSize = 17.sp) }
                                    IconButton(onClick = { onDelete(act) }) { Text("🗑️", fontSize = 17.sp) }
                                }
                            }
                        }
                    }
                }
            }

            if (filteredActivities.isEmpty()) {
                SoftCard(color = c.surfaceAlt, padding = 18.dp) {
                    Text(
                        "No activities match your search or category filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.textSoft
                    )
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { searchQuery = ""; selectedCategory = ActivityCategory.ALL }) {
                        Text("Show All Activities", color = c.primaryDark)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
