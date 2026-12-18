package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.MayaBgDeep
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan

/**
 * Image-only holographic female Maya avatar using the provided maya_avatar.png asset.
 * No 3D models, Three.js, GLB, or particle-silhouette canvas rendering.
 * Features subtle breathing (1.0 -> 1.02), gentle float, glow pulse, scanline shimmer,
 * mood-based tint, and a safe fallback card with "MAYA" text if resource loading fails.
 */
@Composable
fun HolographicMayaAvatar(
    state: MayaAvatarState = MayaAvatarState.IDLE,
    size: Dp = 220.dp,
    lowPowerMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasAvatarAsset = runCatching {
        context.resources.getResourceName(R.drawable.maya_avatar)
        true
    }.getOrDefault(false)

    val transition = rememberInfiniteTransition(label = "maya_avatar_fx")

    val breathingScale by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (lowPowerMode) 1.008f else 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    MayaAvatarState.SPEAKING -> 900
                    MayaAvatarState.LISTENING -> 1400
                    else -> 2600
                }
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_scale"
    )

    val floatOffsetDp by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (lowPowerMode) 4500 else 3000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gentle_float"
    )

    val glowAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = if (state == MayaAvatarState.SPEAKING || state == MayaAvatarState.ALERT) 0.85f else 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (state == MayaAvatarState.SPEAKING) 600 else 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    val shimmerProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (lowPowerMode) 5000 else 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline_shimmer"
    )

    val accent = state.accent
    val shape = RoundedCornerShape(20.dp)

    Surface(
        modifier = modifier
            .size(width = size * 1.18f, height = size)
            .offset(y = floatOffsetDp.dp)
            .graphicsLayer {
                scaleX = breathingScale
                scaleY = breathingScale
            },
        shape = shape,
        color = MayaBgVoid,
        border = BorderStroke(1.5.dp, accent.copy(alpha = glowAlpha)),
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.18f),
                            MayaBgDeep,
                            MayaBgVoid
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (hasAvatarAsset) {
                val moodTint = when (state) {
                    MayaAvatarState.IDLE -> null
                    MayaAvatarState.LISTENING -> ColorFilter.tint(accent.copy(alpha = 0.12f), BlendMode.SrcAtop)
                    MayaAvatarState.THINKING -> ColorFilter.tint(accent.copy(alpha = 0.14f), BlendMode.SrcAtop)
                    MayaAvatarState.SPEAKING -> ColorFilter.tint(accent.copy(alpha = 0.10f), BlendMode.SrcAtop)
                    MayaAvatarState.FLIRTY -> ColorFilter.tint(accent.copy(alpha = 0.16f), BlendMode.SrcAtop)
                    MayaAvatarState.ALERT -> ColorFilter.tint(accent.copy(alpha = 0.24f), BlendMode.SrcAtop)
                }

                Image(
                    painter = painterResource(id = R.drawable.maya_avatar),
                    contentDescription = "MAYA AI Holographic Female Avatar",
                    contentScale = ContentScale.Fit,
                    colorFilter = moodTint,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .drawWithContent {
                            drawContent()
                            if (!lowPowerMode) {
                                val scanY = this.size.height * shimmerProgress
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            accent.copy(alpha = 0.18f),
                                            Color.Transparent
                                        ),
                                        startY = (scanY - 18f).coerceAtLeast(0f),
                                        endY = scanY + 18f
                                    )
                                )
                            }
                        }
                )
            } else {
                // Safe dark fallback card if image asset is unavailable — never crash
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MayaBgDeep)
                        .border(1.dp, MayaCyan.copy(alpha = 0.4f), shape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MAYA",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MayaCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Subtle top-right state indicator inside avatar frame
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, MayaBgVoid.copy(alpha = 0.85f))
                        )
                    )
            )
            Text(
                text = state.label,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .alpha(0.92f)
            )
        }
    }
}
