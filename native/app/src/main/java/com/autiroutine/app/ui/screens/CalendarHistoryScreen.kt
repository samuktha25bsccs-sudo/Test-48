package com.autiroutine.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.ActivityCompletion
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import com.autiroutine.app.util.Helpers
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun CalendarHistoryScreen(
    completions: List<ActivityCompletion>,
    onBack: () -> Unit
) {
    val c = AppTheme.colors
    var month by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf(Helpers.todayKey()) }
    val byDate = completions.groupBy { it.date }
    val days = Helpers.monthGrid(month)

    AppScaffold(title = "Calendar & History", subtitle = month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), onBack = onBack) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { month = month.minusMonths(1) }) { Text("◀ Prev") }
                Text(month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), style = MaterialTheme.typography.titleLarge, color = c.text)
                TextButton(onClick = { month = month.plusMonths(1) }) { Text("Next ▶") }
            }

            Row(Modifier.fillMaxWidth()) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, color = c.textSoft, style = MaterialTheme.typography.bodySmall)
                }
            }
            days.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth()) {
                    week.forEach { date ->
                        if (date == null) {
                            Spacer(Modifier.weight(1f).height(46.dp))
                        } else {
                            val key = date.toString()
                            val count = byDate[key]?.size ?: 0
                            Column(
                                Modifier.weight(1f).height(52.dp).padding(2.dp).clickableNoRipple { selected = key },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = when {
                                        selected == key -> c.primaryDark
                                        count > 0 -> c.mint
                                        else -> c.surface
                                    }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${date.dayOfMonth}", color = if (selected == key) androidx.compose.ui.graphics.Color.White else c.text)
                                    }
                                }
                                if (count > 0) Text("⭐$count", fontSize = 8.sp, color = c.primaryDark)
                            }
                        }
                    }
                }
            }

            Divider()
            SectionTitle("Activity History", selected)
            val items = byDate[selected] ?: emptyList()
            if (items.isEmpty()) {
                EmptyState("🗓️", "Nothing recorded", "Completed routines will appear here with their timestamps.")
            } else {
                items.forEach { item ->
                    SoftCard(padding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("✅", fontSize = 20.sp)
                            Column(Modifier.weight(1f)) {
                                Text(item.titleSnapshot, style = MaterialTheme.typography.titleMedium, color = c.text)
                                Text("Finished at ${Helpers.formattedTime(item.completedAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                            }
                            Text("+⭐", color = c.success)
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
