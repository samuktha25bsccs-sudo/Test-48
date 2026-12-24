package com.autiroutine.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.*
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import com.autiroutine.app.util.Helpers

@Composable
fun ChildDashboardScreen(
    child: ChildProfile?,
    activities: List<ActivityEntity>,
    completions: List<ActivityCompletion>,
    onOpenActivity: (Long) -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenCommunication: () -> Unit,
    onOpenParent: () -> Unit
) {
    val c = AppTheme.colors
    val completedIds = completions.map { it.activityId }.toSet()
    val next = activities.firstOrNull { it.id !in completedIds }
    val progress = if (activities.isEmpty()) 0f else completedIds.size.toFloat() / activities.size.toFloat()

    AppScaffold(title = "My Day", subtitle = Helpers.prettyDate(), onBack = onOpenParent) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(6.dp))
            if (child == null) {
                EmptyState("👶", "No child profile yet", "Ask your parent to add a child profile in the Parent Dashboard.") {
                    PrimaryButton("Parent Dashboard", onOpenParent)
                }
            } else {
                SoftCard(color = c.primary) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Avatar(child.photoPath, child.name, 68.dp)
                        Column(Modifier.weight(1f)) {
                            Text("Hi, ${child.name}!", style = MaterialTheme.typography.headlineMedium, color = c.text, fontWeight = FontWeight.Bold)
                            Text("⭐ ${child.starPoints} stars · ${child.language}", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                        }
                    }
                }

                SoftCard(color = c.surfaceAlt) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        ProgressRing(progress, "${completedIds.size}/${activities.size}", "activities done", 140.dp)
                        Column(Modifier.weight(1f)) {
                            Text("Today's Progress", style = MaterialTheme.typography.titleLarge, color = c.text)
                            Spacer(Modifier.height(6.dp))
                            Text(if (completedIds.size == activities.size && activities.isNotEmpty()) "All done! Amazing work 🎉"
                                 else "One picture card at a time.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                        }
                    }
                }

                if (next != null) {
                    SectionTitle("Up Next", "Tap the card to start")
                    SoftCard(color = c.yellow, onClick = { onOpenActivity(next.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            PictureArt(next.iconKey, next.imagePath, 72.dp)
                            Column(Modifier.weight(1f)) {
                                Text(next.title, style = MaterialTheme.typography.titleLarge, color = c.text)
                                Text("${RoutinePeriod.from(next.period).label} · ${next.durationMinutes} min", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                                Text("Start →", style = MaterialTheme.typography.labelLarge, color = c.primaryDark)
                            }
                        }
                    }
                }

                SectionTitle("Today's Schedule", action = { TextButton(onClick = onOpenSchedule) { Text("See all", color = c.primaryDark) } })
                if (activities.isEmpty()) {
                    EmptyState("🖼️", "No activities yet", "Your parent can add picture-schedule activities.")
                } else {
                    activities.take(6).forEach { act ->
                        val done = act.id in completedIds
                        SoftCard(
                            onClick = { onOpenActivity(act.id) },
                            color = if (done) c.mint else c.surface,
                            padding = 12.dp
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PictureArt(act.iconKey, act.imagePath, 56.dp)
                                Column(Modifier.weight(1f)) {
                                    Text(act.title, style = MaterialTheme.typography.titleMedium, color = c.text)
                                    Text("${RoutinePeriod.from(act.period).icon} ${RoutinePeriod.from(act.period).label} · ${act.durationMinutes} min", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                                }
                                Text(if (done) "✅" else "▶️", fontSize = 22.sp)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SoftCard(modifier = Modifier.weight(1f), color = c.lavender, onClick = onOpenRewards) {
                        Text("⭐", fontSize = 26.sp)
                        Text("Rewards", style = MaterialTheme.typography.titleMedium, color = c.text)
                    }
                    SoftCard(modifier = Modifier.weight(1f), color = c.mint, onClick = onOpenCommunication) {
                        Text("💬", fontSize = 26.sp)
                        Text("I Need", style = MaterialTheme.typography.titleMedium, color = c.text)
                    }
                }
                SecondaryButton("See Progress & History", onOpenProgress, Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
