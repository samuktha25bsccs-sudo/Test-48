package com.autiroutine.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.ChildProfile
import com.autiroutine.app.data.model.RewardEntity
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme

@Composable
fun RewardsScreen(
    child: ChildProfile?,
    rewards: List<RewardEntity>,
    totalCompletions: Int,
    onBack: () -> Unit,
    onRedeem: (RewardEntity) -> Unit,
    onAddReward: (String, String, Int, String) -> Unit,
    onDeleteReward: (RewardEntity) -> Unit
) {
    val c = AppTheme.colors
    var showAdd by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("5") }
    var icon by remember { mutableStateOf("🎁") }

    val badges = listOf(
        Triple("🌱", "First Step", totalCompletions >= 1),
        Triple("⭐", "Star Collector", (child?.starPoints ?: 0) >= 5 || totalCompletions >= 5),
        Triple("🔥", "On a Roll", totalCompletions >= 10),
        Triple("🏆", "Routine Hero", totalCompletions >= 25),
        Triple("🌈", "Calm Champion", totalCompletions >= 50)
    )

    AppScaffold(title = "Stars & Rewards", subtitle = "${child?.name ?: "Child"}'s achievements", onBack = onBack,
        actions = { TextButton(onClick = { showAdd = true }) { Text("+ Reward", color = c.primaryDark) } }
    ) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(6.dp))
            SoftCard(color = c.yellow) {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("⭐", fontSize = 48.sp)
                    Column {
                        Text("${child?.starPoints ?: 0} Stars", style = MaterialTheme.typography.headlineMedium, color = c.text, fontWeight = FontWeight.Bold)
                        Text("$totalCompletions activities completed all time", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                    }
                }
            }

            SectionTitle("Badges", "Celebrate every milestone")
            badges.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { (emoji, label, earned) ->
                        SoftCard(modifier = Modifier.weight(1f), color = if (earned) c.mint else c.surfaceAlt, padding = 12.dp) {
                            Text(emoji, fontSize = 28.sp)
                            Text(label, style = MaterialTheme.typography.titleMedium, color = c.text)
                            Text(if (earned) "Unlocked ✅" else "Keep going", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                        }
                    }
                }
            }

            SectionTitle("Rewards to Earn", "Tap to redeem with stars")
            if (rewards.isEmpty()) {
                EmptyState("🎁", "No rewards yet", "Add a reward your child will love working towards.")
            } else {
                rewards.forEach { reward ->
                    val canRedeem = (child?.starPoints ?: 0) >= reward.starsCost
                    SoftCard(color = if (canRedeem) c.surface else c.surfaceAlt, padding = 14.dp) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(reward.icon, fontSize = 34.sp)
                            Column(Modifier.weight(1f)) {
                                Text(reward.title, style = MaterialTheme.typography.titleMedium, color = c.text)
                                Text(reward.description, style = MaterialTheme.typography.bodySmall, color = c.textSoft)
                                Text("⭐ ${reward.starsCost} stars · Redeemed ${reward.redeemedCount}x", style = MaterialTheme.typography.bodySmall, color = c.primaryDark)
                            }
                            Column {
                                TextButton(enabled = canRedeem, onClick = { onRedeem(reward) }) { Text("Redeem") }
                                TextButton(onClick = { onDeleteReward(reward) }) { Text("Delete", color = c.error, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add a Reward") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("🎁", "🧸", "🍎", "📖", "🌳", "🎨", "🎵", "🚲").forEach { e ->
                            SectionChip(e, icon == e) { icon = e }
                        }
                    }
                    OutlinedTextField(title, { title = it }, label = { Text("Reward name") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(desc, { desc = it }, label = { Text("Description") }, shape = RoundedCornerShape(12.dp))
                    OutlinedTextField(cost, { cost = it.filter { ch -> ch.isDigit() } }, label = { Text("Stars needed") }, singleLine = true, shape = RoundedCornerShape(12.dp))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val stars = cost.toIntOrNull()
                    if (title.isNotBlank() && stars != null && stars > 0) {
                        onAddReward(title.trim(), desc.trim(), stars, icon)
                        title = ""; desc = ""; cost = "5"; showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
