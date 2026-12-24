package com.autiroutine.app.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.NeedKey
import com.autiroutine.app.ui.components.*
import com.autiroutine.app.ui.theme.AppTheme

@Composable
fun CommunicationScreen(
    soundEnabled: Boolean,
    onBack: () -> Unit
) {
    val c = AppTheme.colors
    var selected by remember { mutableStateOf<NeedKey?>(null) }

    AppScaffold(title = "I Need…", subtitle = "Tap a card to communicate", onBack = onBack) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(6.dp))
            Text("Simple visual cards for everyday needs.", style = MaterialTheme.typography.bodyMedium, color = c.textSoft)
            NeedKey.entries.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { need ->
                        SoftCard(
                            modifier = Modifier.weight(1f),
                            color = Color(android.graphics.Color.parseColor(need.color)),
                            padding = 18.dp,
                            onClick = {
                                selected = need
                                if (soundEnabled) runCatching {
                                    val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 35)
                                    tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ tone.release() }, 500)
                                }
                            }
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(need.glyph, fontSize = 52.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(need.label, style = MaterialTheme.typography.titleLarge, color = c.text)
                            }
                        }
                    }
                }
            }
            if (selected != null) {
                Spacer(Modifier.height(6.dp))
                SoftCard(color = c.surfaceAlt, padding = 22.dp) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(selected!!.glyph, fontSize = 72.sp)
                        Text("I need ${selected!!.label.lowercase()}", style = MaterialTheme.typography.headlineMedium, color = c.text, textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
