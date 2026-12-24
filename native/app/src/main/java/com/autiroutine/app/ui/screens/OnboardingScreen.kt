package com.autiroutine.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.ui.components.BrandHeader
import com.autiroutine.app.ui.components.PrimaryButton
import com.autiroutine.app.ui.components.SecondaryButton
import com.autiroutine.app.ui.theme.AppTheme
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val emoji: String,
    val title: String,
    val body: String,
    val tint: Color,
    val tip: String
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    val c = AppTheme.colors
    val pages = listOf(
        OnboardingPage(
            "🖼️", "Picture Schedules",
            "See each activity as a friendly picture card. Follow the steps one at a time, at your own pace.",
            c.primary, "Morning, Afternoon, Evening and Night"
        ),
        OnboardingPage(
            "⏳", "Countdown Timers",
            "A calm visual timer shows how much time is left, with gentle alerts before an activity ends.",
            c.mint, "Start, pause, resume and reset anytime"
        ),
        OnboardingPage(
            "⭐", "Rewards & Stars",
            "Every finished activity earns a star and a cheerful celebration. Exchange stars for favourite rewards!",
            c.yellow, "Celebrate every small win"
        )
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val current = pagerState.currentPage

    Column(
        Modifier.fillMaxSize().background(c.background).padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            BrandHeader(Modifier.weight(1f))
            TextButton(onClick = onComplete) { Text("Skip", color = c.primaryDark) }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { index ->
            val page = pages[index]
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    Modifier.size(220.dp).clip(RoundedCornerShape(48.dp)).background(page.tint),
                    contentAlignment = Alignment.Center
                ) { Text(page.emoji, fontSize = 104.sp) }

                Spacer(Modifier.height(28.dp))
                Text(page.title, style = MaterialTheme.typography.displaySmall, color = c.text, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(page.body, style = MaterialTheme.typography.bodyLarge, color = c.textSoft, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Surface(color = c.surfaceAlt, shape = RoundedCornerShape(14.dp)) {
                    Text(page.tip, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.bodySmall, color = c.primaryDark)
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            pages.indices.forEach { i ->
                Box(
                    Modifier.padding(4.dp)
                        .size(if (i == current) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (i == current) c.primaryDark else c.border)
                )
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (current > 0) {
                SecondaryButton("Back", onClick = { scope.launch { pagerState.animateScrollToPage(current - 1) } }, modifier = Modifier.weight(1f))
            }
            PrimaryButton(
                text = if (current == pages.lastIndex) "Get Started" else "Next",
                onClick = {
                    if (current == pages.lastIndex) onComplete()
                    else scope.launch { pagerState.animateScrollToPage(current + 1) }
                },
                modifier = Modifier.weight(1.4f)
            )
        }
    }
}
