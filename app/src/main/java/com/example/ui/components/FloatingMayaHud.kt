package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaRed
import com.example.ui.theme.MayaSurfaceElevated
import kotlin.math.roundToInt

/**
 * Floating Sci-Fi HUD overlay layered across all screens inside MAYA AI.
 * Header: "● MAYA HUD – ×", provided maya_avatar image, state label, TERMINATE + MUTE,
 * subtle DAVIL-AKASH watermark, and remembers dragged position via ViewModel callbacks.
 */
@Composable
fun FloatingMayaHudOverlay(
    avatarState: MayaAvatarState,
    latestMayaLine: String,
    isMuted: Boolean,
    lowPowerMode: Boolean,
    savedOffsetX: Float,
    savedOffsetY: Float,
    onPositionChanged: (Float, Float) -> Unit,
    onToggleMute: () -> Unit,
    onTerminateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }

    if (!visible) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(end = 14.dp, bottom = 92.dp),
            contentAlignment = Alignment.BottomEnd
        ) {
            OutlinedButton(
                onClick = { visible = true; expanded = true },
                border = BorderStroke(1.dp, MayaCyan.copy(alpha = 0.7f)),
                modifier = Modifier.testTag("floating_hud_restore")
            ) {
                Text("● MAYA HUD", color = MayaCyan, style = MaterialTheme.typography.labelSmall)
            }
        }
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(end = 14.dp, bottom = 92.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier
                .offset { IntOffset(savedOffsetX.roundToInt(), savedOffsetY.roundToInt()) }
                .pointerInput(savedOffsetX, savedOffsetY) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onPositionChanged(savedOffsetX + dragAmount.x, savedOffsetY + dragAmount.y)
                    }
                }
        ) {
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MayaSurfaceElevated,
                    border = BorderStroke(1.2.dp, avatarState.accent.copy(alpha = 0.7f)),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .width(304.dp)
                        .padding(bottom = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Header: "● MAYA HUD – ×"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MayaNeonGreen)
                                )
                                Text(
                                    text = "MAYA HUD",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MayaCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { expanded = false },
                                    modifier = Modifier.testTag("floating_hud_minimize")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Minimize,
                                        contentDescription = "Minimize floating HUD",
                                        tint = MayaCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { expanded = false; visible = false },
                                    modifier = Modifier.testTag("floating_hud_close")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close floating HUD",
                                        tint = MayaRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            HolographicMayaAvatar(
                                state = avatarState,
                                size = 122.dp,
                                lowPowerMode = lowPowerMode
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HudStatusPill(
                                label = avatarState.label,
                                accentColor = avatarState.accent
                            )
                            CreatorCreditBadge(subtle = true)
                        }

                        Text(
                            text = latestMayaLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onToggleMute,
                                border = BorderStroke(
                                    1.dp,
                                    if (isMuted) MayaOrange.copy(alpha = 0.7f) else MayaCyan.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("floating_hud_mute_btn")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    tint = if (isMuted) MayaOrange else MayaCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (isMuted) "UNMUTE" else "MUTE",
                                    color = if (isMuted) MayaOrange else MayaCyan,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Button(
                                onClick = onTerminateClick,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MayaRed,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("floating_hud_terminate_btn")
                            ) {
                                Icon(
                                    Icons.Default.DeleteSweep,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("TERMINATE", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Collapsed Draggable Floating Orb with Provided Image
            Surface(
                shape = CircleShape,
                color = MayaSurfaceElevated,
                border = BorderStroke(1.5.dp, avatarState.accent),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .clickable { expanded = !expanded }
                    .testTag("floating_hud_orb")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MayaBgVoid.copy(alpha = 0.6f))
                ) {
                    HolographicMayaAvatar(
                        state = avatarState,
                        size = 56.dp,
                        lowPowerMode = true
                    )
                }
            }
        }
    }
}
