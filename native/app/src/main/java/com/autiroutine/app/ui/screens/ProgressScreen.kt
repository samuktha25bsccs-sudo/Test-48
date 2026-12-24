package com.autiroutine.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.ActivityCompletion
import com.autiroutine.app.data.model.ActivityEntity
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import com.autiroutine.app.util.Helpers
import java.time.format.DateTimeFormatter

@Composable
fun ProgressScreen(
    activities: List<ActivityEntity>,
    completions: List<ActivityCompletion>,
    todayCompletions: List<ActivityCompletion>,
    totalStars: Int,
    onBack: () -> Unit,
    onOpenCalendar: () -> Unit
) {
    val c = AppTheme.colors
    val week = Helpers.weekDates()
    val byDay = week.map { date -> completions.count { it.date == date.toString() } }
    val maxDay = (byDay.maxOrNull() ?: 0).coerceAtLeast(activities.size.coerceAtLeast(1))
    val todayProgress = if (activities.isEmpty()) 0f else todayCompletions.size.toFloat() / activities.size.toFloat()

    AppScaffold(title = "Progress", subtitle = "Daily & weekly achievements", onBack = onBack) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(6.dp))
            SoftCard(color = c.surfaceAlt) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    ProgressRing(todayProgress, "${todayCompletions.size}/${activities.size}", "completed today", 180.dp)
                    Spacer(Modifier.height(8.dp))
                    Text("⭐ $totalStars total stars", style = MaterialTheme.typography.titleLarge, color = c.text)
                    Text("${activities.size - todayCompletions.size} pending today", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                }
            }

            SectionTitle("This Week", "Completed activities per day")
            SoftCard {
                Row(
                    Modifier.fillMaxWidth().height(210.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    week.forEachIndexed { index, date ->
                        val count = byDay[index]
                        val ratio = count.toFloat() / maxDay.toFloat()
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("$count", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier.fillMaxWidth(0.55f)
                                    .height((12 + ratio * 130).dp)
                                    .align(Alignment.CenterHorizontally)
                            ) {
                                Canvas(Modifier.fillMaxSize()) {
                                    val barColor = if (count == 0) c.border else c.primaryDark
                                    drawRect(
                                        color = barColor,
                                        topLeft = Offset(size.width * 0.15f, 0f),
                                        size = Size(size.width * 0.7f, size.height)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(date.format(DateTimeFormatter.ofPattern("EEE")), style = MaterialTheme.typography.bodySmall, color = c.text, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            SectionTitle("Recent Achievements", "Newest first")
            if (completions.isEmpty()) {
                EmptyState("🌟", "Your story starts today", "Complete an activity to see your achievement history.")
            } else {
                completions.take(8).forEach { item ->
                    SoftCard(padding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("⭐", fontSize = 22.sp)
                            Column(Modifier.weight(1f)) {
                                Text(item.titleSnapshot, style = MaterialTheme.typography.titleMedium, color = c.text)
                                Text("${item.date} · ${Helpers.formattedTime(item.completedAt)}", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                            }
                            Text("+${item.starsEarned}", color = c.success, style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
            SecondaryButton("Open Calendar & History", onOpenCalendar, Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
        }
    }
}
