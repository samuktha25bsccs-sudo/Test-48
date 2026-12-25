package com.autiroutine.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.autiroutine.app.ui.components.AutiroutineLogo
import com.autiroutine.app.ui.theme.AppTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    reducedMotion: Boolean = false,
    onFinished: () -> Unit
) {
    val c = AppTheme.colors
    var progress by remember { mutableFloatStateOf(0f) }
    var visible by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        visible = true
        for (step in 1..20) {
            progress = step / 20f
            delay(if (reducedMotion) 45 else 80)
        }
        onFinished()
    }

    val fadeAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else 500),
        label = "splashFade"
    )

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(c.primary, c.lavender, c.pink, c.mint, c.yellow))
        ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.alpha(fadeAlpha).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AutiroutineLogo(animated = !reducedMotion)
            Text(
                "AutiRoutine",
                style = MaterialTheme.typography.displayLarge,
                color = c.text,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                "My Day, My Way",
                style = MaterialTheme.typography.titleLarge,
                color = c.textSoft,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(c.primaryDark, c.lavender, c.mint, c.yellow, c.pink).forEach { dot ->
                    Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
                }
            }
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.width(196.dp).height(10.dp).clip(RoundedCornerShape(8.dp)),
                color = c.primaryDark,
                trackColor = c.surface.copy(alpha = 0.78f)
            )
            Text(
                "Getting your day ready…",
                style = MaterialTheme.typography.bodySmall,
                color = c.textSoft
            )
        }
    }
}
