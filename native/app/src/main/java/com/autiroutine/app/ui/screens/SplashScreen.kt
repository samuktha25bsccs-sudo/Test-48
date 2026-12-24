package com.autiroutine.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.ui.components.AutiroutineLogo
import com.autiroutine.app.ui.theme.AppTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val c = AppTheme.colors
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        for (step in 1..20) {
            progress = step / 20f
            delay(85)
        }
        onFinished()
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(c.primary, c.lavender, c.mint, c.yellow))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AutiroutineLogo(animated = true)
            Text("Autiroutine", style = MaterialTheme.typography.displayLarge, color = c.text, fontWeight = FontWeight.ExtraBold)
            Text("My Day, My Way", style = MaterialTheme.typography.titleLarge, color = c.textSoft)
            Spacer(Modifier.height(20.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.width(180.dp).height(10.dp).clip(RoundedCornerShape(8.dp)),
                color = c.primaryDark,
                trackColor = c.surface.copy(alpha = 0.7f)
            )
            Text("Getting your day ready…", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
        }
    }
}
