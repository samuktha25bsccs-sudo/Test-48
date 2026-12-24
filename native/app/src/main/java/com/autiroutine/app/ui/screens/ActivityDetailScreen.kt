package com.autiroutine.app.ui.screens

import androidx.compose.foundation.clickable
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
import com.autiroutine.app.data.model.ActivityEntity
import com.autiroutine.app.data.model.StepCodec
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme

@Composable
fun ActivityDetailScreen(
    activity: ActivityEntity?,
    isCompleted: Boolean,
    existingStepStates: String,
    onBack: () -> Unit,
    onStartTimer: () -> Unit,
    onDone: (String) -> Unit,
    onUndo: () -> Unit,
    onEdit: () -> Unit
) {
    val c = AppTheme.colors
    val steps = remember(activity) { StepCodec.decode(activity?.steps ?: "") }
    var checked by remember(activity, existingStepStates) {
        mutableStateOf(existingStepStates.split('|').map { it.toBoolean() }.toMutableList().also {
            while (it.size < steps.size) it.add(false)
        })
    }

    AppScaffold(title = activity?.title ?: "Activity", subtitle = activity?.description, onBack = onBack,
        actions = { TextButton(onClick = onEdit) { Text("Edit", color = c.primaryDark) } }
    ) {
        if (activity == null) {
            EmptyState("🖼️", "Activity not found", "It may have been removed by a caregiver.")
            return@AppScaffold
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Spacer(Modifier.height(8.dp))
            SoftCard(color = c.surfaceAlt) {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    PictureArt(activity.iconKey, activity.imagePath, 140.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(activity.title, style = MaterialTheme.typography.headlineMedium, color = c.text, fontWeight = FontWeight.Bold)
                    Text("${activity.durationMinutes} minutes · ${steps.size} steps", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
                }
            }

            if (steps.isNotEmpty()) {
                SectionTitle("Step by Step", "Tap each step as you finish it")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.forEachIndexed { index, step ->
                        val done = checked.getOrElse(index) { false }
                        SoftCard(
                            color = if (done) c.mint else c.surface,
                            padding = 12.dp,
                            onClick = {
                                checked = checked.toMutableList().also { it[index] = !done }
                            }
                        ) {
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("${index + 1}.", style = MaterialTheme.typography.titleLarge, color = c.primaryDark)
                                Text(step.glyph, fontSize = 24.sp)
                                Text(step.text, style = MaterialTheme.typography.bodyLarge, color = c.text, modifier = Modifier.weight(1f))
                                Text(if (done) "✅" else "⬜", fontSize = 20.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            PrimaryButton("⏳ Start Countdown Timer", onStartTimer, Modifier.fillMaxWidth())
            if (isCompleted) {
                PrimaryButton("✅ Completed — Undo", onUndo, Modifier.fillMaxWidth(), color = c.success)
            } else {
                PrimaryButton("⭐ Done — Earn a Star", {
                    onDone(checked.joinToString("|"))
                }, Modifier.fillMaxWidth(), color = c.success)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

