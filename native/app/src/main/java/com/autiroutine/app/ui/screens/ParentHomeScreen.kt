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
fun ParentHomeScreen(
    user: UserAccount,
    children: List<ChildProfile>,
    activeChild: ChildProfile?,
    activities: List<ActivityEntity>,
    completions: List<ActivityCompletion>,
    totalStars: Int,
    onSelectChild: (Long) -> Unit,
    onAddChild: () -> Unit,
    onEditChild: (ChildProfile) -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenRewards: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenCommunication: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenChildMode: () -> Unit,
    onLogout: () -> Unit
) {
    val c = AppTheme.colors
    val progress = if (activities.isEmpty()) 0f else completions.size.toFloat() / activities.size.toFloat()

    AppScaffold(
        title = "Parent Dashboard",
        subtitle = Helpers.prettyDate(),
        actions = {
            IconButton(onClick = onLogout) {
                Text("🚪", fontSize = 20.sp)
            }
        }
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(6.dp))
            Text("Hello, ${user.fullName.split(' ').first()} 👋", style = MaterialTheme.typography.headlineMedium, color = c.text, fontWeight = FontWeight.Bold)

            // Child switcher
            SectionTitle("Child Profiles", "Tap a profile to switch routines", action = {
                TextButton(onClick = onAddChild) { Text("+ Add Child", color = c.primaryDark) }
            })
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                children.forEach { child ->
                    SoftCard(
                        modifier = Modifier.weight(1f),
                        color = if (child.id == activeChild?.id) c.primary else c.surface,
                        onClick = { onSelectChild(child.id) },
                        padding = 12.dp
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Avatar(child.photoPath, child.name, 56.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(child.name, style = MaterialTheme.typography.titleMedium, color = c.text, maxLines = 1)
                            Text("Age ${child.age} · ⭐ ${child.starPoints}", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                            TextButton(onClick = { onEditChild(child) }) { Text("Edit", style = MaterialTheme.typography.bodySmall, color = c.primaryDark) }
                        }
                    }
                }
            }

            if (activeChild == null) {
                EmptyState("👶", "Add your first child", "Create a profile with name, age, picture and language to start building routines.") {
                    PrimaryButton("Add Child Profile", onAddChild)
                }
            } else {
                // Today's summary
                SoftCard(color = c.surfaceAlt) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ProgressRing(progress, "${completions.size}/${activities.size}", "done today", 130.dp)
                        Column(Modifier.weight(1f)) {
                            Text("${activeChild.name}'s Day", style = MaterialTheme.typography.titleLarge, color = c.text)
                            Text("⭐ ${activeChild.starPoints} star points", style = MaterialTheme.typography.bodyLarge, color = c.textSoft)
                            Spacer(Modifier.height(8.dp))
                            PrimaryButton("Open Child View →", onOpenChildMode, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                SectionTitle("Manage", "Everything for a calm, predictable day")
                val tiles = listOf(
                    Triple("📅", "Daily Schedule", onOpenSchedule),
                    Triple("🖼️", "Picture Library", onOpenLibrary),
                    Triple("📋", "Routine Templates", onOpenTemplates),
                    Triple("🎁", "Rewards", onOpenRewards),
                    Triple("📊", "Progress", onOpenProgress),
                    Triple("🗓️", "Calendar & History", onOpenCalendar),
                    Triple("💬", "Communication", onOpenCommunication),
                    Triple("⚙️", "Settings", onOpenSettings)
                )
                tiles.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (emoji, label, action) ->
                            SoftCard(modifier = Modifier.weight(1f), onClick = action, padding = 14.dp) {
                                Text(emoji, fontSize = 26.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(label, style = MaterialTheme.typography.titleMedium, color = c.text)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
