package com.autiroutine.app.ui.screens

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.ActivityEntity
import com.autiroutine.app.data.prefs.AppSettings
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(
    activity: ActivityEntity?,
    settings: AppSettings,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    val c = AppTheme.colors
    val context = LocalContext.current
    val initialMinutes = (activity?.durationMinutes ?: settings.timerDefaultMinutes).coerceIn(1, 60)
    var totalSeconds by remember(activity?.id) { mutableIntStateOf(initialMinutes * 60) }
    var remaining by remember(activity?.id) { mutableIntStateOf(totalSeconds) }
    var running by remember(activity?.id) { mutableStateOf(false) }
    var started by remember(activity?.id) { mutableStateOf(false) }
    var finished by remember(activity?.id) { mutableStateOf(false) }
    var warningShown by remember(activity?.id) { mutableStateOf(false) }

    val alertEnabled = settings.transitionAlertEnabled && (activity?.alertEnabled ?: true)
    val leadSeconds = (activity?.transitionAlertSeconds ?: settings.alertLeadSeconds).coerceIn(5, 120)

    LaunchedEffect(running, remaining) {
        if (running && remaining > 0) {
            delay(1000)
            remaining -= 1
            if (alertEnabled && !warningShown && remaining <= leadSeconds && settings.soundEnabled) {
                warningShown = true
                playGentleChime(context)
                if (settings.vibrationEnabled) gentleVibrate(context)
            }
            if (remaining == 0) {
                running = false
                finished = true
                if (settings.soundEnabled) playGentleChime(context, long = true)
                if (settings.vibrationEnabled) gentleVibrate(context, long = true)
            }
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (totalSeconds == 0) 0f else remaining.toFloat() / totalSeconds.toFloat(),
        label = "timerProgress"
    )
    val mins = remaining / 60
    val secs = remaining % 60

    AppScaffold(title = "Visual Timer", subtitle = activity?.title ?: "Activity countdown", onBack = onBack) {
        Column(Modifier.fillMaxSize().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(8.dp))
            PictureArt(activity?.iconKey ?: "CUSTOM", activity?.imagePath, 84.dp)
            Spacer(Modifier.height(10.dp))
            Text("Take your time — you are doing great!", style = MaterialTheme.typography.bodyLarge, color = c.textSoft, textAlign = TextAlign.Center)

            if (alertEnabled && warningShown && !finished) {
                Spacer(Modifier.height(10.dp))
                Surface(color = c.yellow, shape = RoundedCornerShape(14.dp)) {
                    Text("🔔 Almost there! Get ready to finish.", modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = c.text, style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(Modifier.size(250.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 18.dp.toPx()
                    val diameter = size.minDimension - stroke
                    val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
                    drawArc(c.primary, -90f, 360f, false, topLeft, Size(diameter, diameter), style = Stroke(stroke, cap = StrokeCap.Round))
                    drawArc(c.primaryDark, -90f, 360f * progress, false, topLeft, Size(diameter, diameter), style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(String.format("%02d:%02d", mins, secs), style = MaterialTheme.typography.displayMedium, color = c.text)
                    Text(
                        when {
                            finished -> "Time is up! ✅"
                            running -> "Counting down…"
                            started -> "Paused"
                            else -> "Ready when you are"
                        },
                        style = MaterialTheme.typography.bodyMedium, color = c.textSoft
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Quick duration", style = MaterialTheme.typography.titleMedium, color = c.text)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 5, 10, 15, 30).forEach { m ->
                    SectionChip("$m min", totalSeconds == m * 60 && !started) {
                        totalSeconds = m * 60
                        remaining = totalSeconds
                        running = false; started = false; finished = false; warningShown = false
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryButton(
                    text = if (running) "Pause" else if (started) "Resume" else "Start",
                    onClick = { if (remaining == 0) remaining = totalSeconds; running = true; started = true },
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Reset",
                    onClick = { running = false; started = false; finished = false; warningShown = false; remaining = totalSeconds },
                    modifier = Modifier.weight(0.8f)
                )
            }
            Spacer(Modifier.height(10.dp))
            PrimaryButton("✅ Complete Activity", onComplete, Modifier.fillMaxWidth(), color = c.success)
            Spacer(Modifier.height(8.dp))
            Text(
                if (alertEnabled) "Gentle alert ${leadSeconds}s before the end"
                else if (!settings.soundEnabled) "Sound is off in Settings"
                else "Transition alert is off",
                style = MaterialTheme.typography.bodySmall, color = c.textSoft
            )
        }
    }
}

private fun playGentleChime(context: Context, long: Boolean = false) {
    runCatching {
        val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
        tone.startTone(ToneGenerator.TONE_CDMA_PIP, if (long) 500 else 220)
        if (long) {
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                runCatching { tone.startTone(ToneGenerator.TONE_PROP_BEEP, 280) }
            }, 300)
        }
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ tone.release() }, 1400)
    }
}

private fun gentleVibrate(context: Context, long: Boolean = false) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(if (long) 500L else 220L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION") vibrator.vibrate(if (long) 500L else 220L)
        }
    }
}
