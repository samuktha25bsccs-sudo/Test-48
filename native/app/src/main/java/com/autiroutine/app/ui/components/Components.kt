package com.autiroutine.app.ui.components

import android.graphics.BitmapFactory
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autiroutine.app.data.model.PictureIconKey
import com.autiroutine.app.ui.theme.AppTheme

/** Friendly routine-themed Autiroutine logo: soft pastel blue, lavender, mint and light yellow. */
@Composable
fun AutiroutineLogo(modifier: Modifier = Modifier, animated: Boolean = false) {
    val infinite = rememberInfiniteTransition(label = "logo")
    val scale by if (animated) infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    ) else remember { mutableFloatStateOf(1f) }

    val c = AppTheme.colors
    Box(
        modifier
            .size(150.dp)
            .clip(RoundedCornerShape(42.dp))
            .background(c.primary)
            .border(2.dp, c.primaryDark.copy(alpha = 0.25f), RoundedCornerShape(42.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(132.dp * scale)) {
            val w = size.width
            val h = size.height
            // Soft mint hill
            drawCircle(color = c.mint, radius = w * 0.34f, center = Offset(w * 0.22f, h * 0.78f))
            // Lavender routine card
            drawRoundRect(
                color = c.lavender,
                topLeft = Offset(w * 0.22f, h * 0.18f),
                size = Size(w * 0.56f, h * 0.66f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx())
            )
            // Yellow smiling sun / clock face
            drawCircle(color = c.yellow, radius = w * 0.24f, center = Offset(w * 0.5f, h * 0.44f))
            // Checklist ticks on the card
            val tickColor = c.primaryDark
            drawLine(tickColor, Offset(w * 0.34f, h * 0.72f), Offset(w * 0.38f, h * 0.76f), 4.dp.toPx())
            drawLine(tickColor, Offset(w * 0.38f, h * 0.76f), Offset(w * 0.46f, h * 0.67f), 4.dp.toPx())
            drawLine(tickColor, Offset(w * 0.52f, h * 0.72f), Offset(w * 0.68f, h * 0.72f), 4.dp.toPx())
            drawCircle(color = c.primaryDark, radius = 3.dp.toPx(), center = Offset(w * 0.42f, h * 0.41f))
            drawCircle(color = c.primaryDark, radius = 3.dp.toPx(), center = Offset(w * 0.58f, h * 0.41f))
            drawArc(
                color = c.primaryDark,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.41f, h * 0.43f),
                size = Size(w * 0.18f, h * 0.12f),
                style = Stroke(3.dp.toPx())
            )
        }
    }
}

@Composable
fun BrandHeader(modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(13.dp)).background(c.primary),
            contentAlignment = Alignment.Center
        ) {
            Text("🌈", fontSize = 22.sp)
        }
        Column {
            Text("Autiroutine", style = MaterialTheme.typography.titleMedium, color = c.text, fontWeight = FontWeight.ExtraBold)
            Text("My Day, My Way", style = MaterialTheme.typography.bodySmall, color = c.textSoft)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val c = AppTheme.colors
    Scaffold(
        containerColor = c.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = c.background, titleContentColor = c.text),
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = c.text)
                        }
                    }
                },
                title = {
                    Column {
                        Text(title, style = MaterialTheme.typography.titleLarge, color = c.text, maxLines = 1)
                        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSoft, maxLines = 1)
                    }
                },
                actions = actions
            )
        },
        bottomBar = bottomBar
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            content = content
        )
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.surface,
    borderColor: Color = AppTheme.colors.border,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color)
            .border(1.dp, borderColor, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content
    )
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.primaryDark,
    enabled: Boolean = true,
    icon: String? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)
    ) {
        if (icon != null) Text("$icon  ", fontSize = 18.sp)
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val c = AppTheme.colors
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.primaryDark),
        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.5.dp)
    ) { Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1) }
}

@Composable
fun SectionTitle(title: String, subtitle: String? = null, action: (@Composable RowScope.() -> Unit)? = null) {
    val c = AppTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = c.text)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSoft)
        }
        if (action != null) Row(content = action)
    }
}

@Composable
fun EmptyState(emoji: String, title: String, message: String, action: (@Composable () -> Unit)? = null) {
    val c = AppTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(emoji, fontSize = 48.sp)
        Text(title, style = MaterialTheme.typography.titleLarge, color = c.text, textAlign = TextAlign.Center)
        Text(message, style = MaterialTheme.typography.bodyMedium, color = c.textSoft, textAlign = TextAlign.Center)
        if (action != null) Spacer(Modifier.height(8.dp))
        action?.invoke()
    }
}

@Composable
fun ProgressRing(progress: Float, label: String, sublabel: String, sizeDp: Dp = 170.dp) {
    val c = AppTheme.colors
    val clamped = progress.coerceIn(0f, 1f)
    Box(Modifier.size(sizeDp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 15.dp.toPx()
            val diameter = size.minDimension - stroke
            val topLeft = Offset((size.width - diameter) / 2, (size.height - diameter) / 2)
            drawArc(c.primary, -90f, 360f, false, topLeft, Size(diameter, diameter), style = Stroke(stroke))
            if (clamped > 0f) {
                drawArc(c.primaryDark, -90f, 360f * clamped, false, topLeft, Size(diameter, diameter), style = Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.headlineLarge, color = c.text)
            Text(sublabel, style = MaterialTheme.typography.bodySmall, color = c.textSoft)
        }
    }
}

fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)

@Composable
fun PictureArt(
    iconKey: String = PictureIconKey.CUSTOM.name,
    imagePath: String? = null,
    size: Dp = 64.dp,
    emojiOverride: String? = null,
    onClick: (() -> Unit)? = null
) {
    val c = AppTheme.colors
    val key = PictureIconKey.from(iconKey)
    val bg = Color(android.graphics.Color.parseColor(key.tint))
    Box(
        Modifier.size(size).clip(RoundedCornerShape(20.dp)).background(bg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (!imagePath.isNullOrBlank()) {
            val bitmap = remember(imagePath) { runCatching { BitmapFactory.decodeFile(imagePath) }.getOrNull() }
            if (bitmap != null) {
                Image(bitmap.asImageBitmap(), contentDescription = "Picture card", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text(emojiOverride ?: key.glyph, fontSize = (size.value * 0.46f).sp)
            }
        } else {
            Text(emojiOverride ?: key.glyph, fontSize = (size.value * 0.46f).sp)
        }
    }
}

@Composable
fun Avatar(photoPath: String?, name: String, size: Dp = 56.dp) {
    val c = AppTheme.colors
    Box(
        Modifier.size(size).clip(CircleShape).background(c.lavender).border(2.dp, c.primaryDark.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        val bitmap = remember(photoPath) { photoPath?.let { runCatching { BitmapFactory.decodeFile(it) }.getOrNull() } }
        if (bitmap != null) {
            Image(bitmap.asImageBitmap(), contentDescription = name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Text(name.take(1).uppercase(), style = MaterialTheme.typography.titleLarge, color = c.text, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ErrorBanner(message: String, onDismiss: (() -> Unit)? = null) {
    val c = AppTheme.colors
    Surface(
        color = c.error.copy(alpha = 0.12f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("⚠️")
            Text(message, style = MaterialTheme.typography.bodyMedium, color = c.error, modifier = Modifier.weight(1f))
            if (onDismiss != null) TextButton(onClick = onDismiss) { Text("OK", color = c.error) }
        }
    }
}

@Composable
fun SectionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = AppTheme.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = c.primaryDark,
            selectedLabelColor = Color.White,
            containerColor = c.surface,
            labelColor = c.text
        )
    )
}
