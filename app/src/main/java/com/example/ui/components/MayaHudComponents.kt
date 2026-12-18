package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MayaBgDeep
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaPink
import com.example.ui.theme.MayaRed
import com.example.ui.theme.MayaSurfaceGlass
import com.example.ui.theme.MayaTextMuted

/**
 * Animated sci-fi neon grid + subtle scanline backdrop (#05070A / #0B0F14 + #00E5FF @ 8%).
 */
@Composable
fun SciFiGridBackdrop(
    lowPowerMode: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "hud_grid")
    val scanProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (lowPowerMode) 9000 else 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(MayaBgVoid, MayaBgDeep, MayaBgVoid)
                )
            )
            .drawBehind {
                val gridStep = 34.dp.toPx()
                val gridColor = MayaCyan.copy(alpha = 0.08f)
                var x = 0f
                while (x <= size.width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                    x += gridStep
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                    y += gridStep
                }

                if (!lowPowerMode) {
                    val scanY = size.height * scanProgress
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MayaCyan.copy(alpha = 0.06f),
                                Color.Transparent
                            ),
                            startY = (scanY - 40f).coerceAtLeast(0f),
                            endY = scanY + 40f
                        ),
                        topLeft = Offset(0f, (scanY - 40f).coerceAtLeast(0f)),
                        size = androidx.compose.ui.geometry.Size(size.width, 80f)
                    )
                }
            }
    ) {
        content()
    }
}

/**
 * Glassmorphism sci-fi HUD card with glowing 1px border and subtle corner bracket accents.
 */
@Composable
fun HudGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = MayaCyan,
    cornerRadius: Dp = 16.dp,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val bracketLen = 14.dp.toPx()
                val stroke = 2.dp.toPx()
                // Top-left bracket
                drawLine(accentColor.copy(alpha = 0.7f), Offset(0f, 0f), Offset(bracketLen, 0f), stroke)
                drawLine(accentColor.copy(alpha = 0.7f), Offset(0f, 0f), Offset(0f, bracketLen), stroke)
                // Bottom-right bracket
                drawLine(
                    accentColor.copy(alpha = 0.7f),
                    Offset(size.width - bracketLen, size.height),
                    Offset(size.width, size.height),
                    stroke
                )
                drawLine(
                    accentColor.copy(alpha = 0.7f),
                    Offset(size.width, size.height - bracketLen),
                    Offset(size.width, size.height),
                    stroke
                )
            },
        shape = RoundedCornerShape(cornerRadius),
        color = MayaSurfaceGlass,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
fun HudStatusPill(
    label: String,
    accentColor: Color = MayaCyan,
    pulsing: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "status_pulse")
    val alpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(accentColor.copy(alpha = 0.12f))
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = if (pulsing) alpha else 1f))
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CreatorCreditBadge(
    modifier: Modifier = Modifier,
    subtle: Boolean = false
) {
    Text(
        text = "Created by DAVIL-AKASH",
        style = MaterialTheme.typography.labelSmall,
        color = if (subtle) MayaTextMuted.copy(alpha = 0.78f) else MayaCyan.copy(alpha = 0.9f),
        modifier = modifier
    )
}

@Composable
fun PlaceholderAiNoticeBanner(
    modifier: Modifier = Modifier
) {
    HudGlassCard(
        modifier = modifier,
        accentColor = MayaOrange,
        cornerRadius = 14.dp,
        contentPadding = 12.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HudStatusPill(label = "LOCAL AI MODE", accentColor = MayaOrange, pulsing = false)
            Text(
                text = "Placeholder AI Mode — Firebase AI Logic required for live Gemini responses.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun HudSectionHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color = MayaCyan,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 18.dp)
                    .background(accentColor, RoundedCornerShape(2.dp))
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 12.dp, top = 2.dp)
            )
        }
    }
}

enum class MayaAvatarState(val label: String, val accent: Color) {
    IDLE("IDLE", MayaCyan),
    LISTENING("LISTENING", MayaNeonGreen),
    THINKING("THINKING", MayaOrange),
    SPEAKING("SPEAKING", MayaCyan),
    FLIRTY("WARM / FLIRTY", MayaPink),
    ALERT("THREAT ALERT", MayaRed)
}

@Composable
fun HudReticleDivider(
    accentColor: Color = MayaCyan,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .size(height = 2.dp, width = 100.dp)
    ) {
        drawLine(
            color = accentColor.copy(alpha = 0.35f),
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )
    }
}
