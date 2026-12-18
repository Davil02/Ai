package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ScreenShare
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.ChatMessageEntity
import com.example.data.local.HabitEntity
import com.example.data.local.MayaSettings
import com.example.data.local.TaskEntity
import com.example.security.IntegrityReport
import com.example.system.BatteryTelemetry
import com.example.ui.components.CreatorCreditBadge
import com.example.ui.components.HolographicMayaAvatar
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudStatusPill
import com.example.ui.components.MayaAvatarState
import com.example.ui.components.PlaceholderAiNoticeBanner
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaPink
import com.example.ui.theme.MayaRed

@Composable
fun HomeScreen(
    settings: MayaSettings,
    battery: BatteryTelemetry,
    integrity: IntegrityReport,
    avatarState: MayaAvatarState,
    latestMayaLine: String,
    chats: List<ChatMessageEntity>,
    decryptText: (String) -> String,
    liveCameraActive: Boolean,
    screenShareActive: Boolean,
    routineSuggestion: Pair<String, String>,
    habits: List<HabitEntity>,
    tasks: List<TaskEntity>,
    onToggleLiveCamera: () -> Unit,
    onToggleScreenShare: () -> Unit,
    onStopAi: () -> Unit,
    onSendQuickChat: (String) -> Unit,
    onOpenVoiceCall: () -> Unit,
    onAnnounceTime: () -> Unit,
    onIncrementHabit: (HabitEntity) -> Unit,
    onNavigateCompanion: () -> Unit,
    onNavigateCyber: () -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var quickInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_lazy_column"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Top Bar: MAYA AI + ● ONLINE + [LIVE CAMERA] [SHARE SCREEN]
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "MAYA AI",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MayaCyan,
                            fontWeight = FontWeight.Bold
                        )
                        CreatorCreditBadge(subtle = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        HudStatusPill(
                            label = avatarState.label,
                            accentColor = avatarState.accent
                        )
                        HudStatusPill(
                            label = "ONLINE",
                            accentColor = MayaNeonGreen,
                            pulsing = false
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = liveCameraActive,
                        onClick = onToggleLiveCamera,
                        leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("LIVE CAMERA") },
                        modifier = Modifier.testTag("dash_live_camera_chip")
                    )
                    FilterChip(
                        selected = screenShareActive,
                        onClick = onToggleScreenShare,
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ScreenShare, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("SHARE SCREEN") },
                        modifier = Modifier.testTag("dash_share_screen_chip")
                    )
                }
            }
        }

        item {
            PlaceholderAiNoticeBanner()
        }

        // 2. Provided Holographic Image Avatar Panel + Mood + Bottom Controls (Green Camera, Red STOP AI, Cyan Mic)
        item {
            HudGlassCard(accentColor = avatarState.accent) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HudStatusPill(
                            label = "VOICE: BN-IN",
                            accentColor = MayaCyan,
                            pulsing = false
                        )
                        HudStatusPill(
                            label = "SHIELD ${integrity.score}%",
                            accentColor = if (integrity.isTampered) MayaRed else MayaNeonGreen,
                            pulsing = false
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        HolographicMayaAvatar(
                            state = avatarState,
                            size = 216.dp,
                            lowPowerMode = battery.isLowPowerMode
                        )
                    }

                    Text(
                        text = latestMayaLine,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )

                    // Controls: Green Camera, Red STOP AI, Cyan Mic
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onToggleLiveCamera,
                            colors = ButtonDefaults.buttonColors(containerColor = MayaNeonGreen, contentColor = MayaBgVoid),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dash_camera_btn")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("CAM")
                        }
                        Button(
                            onClick = onStopAi,
                            colors = ButtonDefaults.buttonColors(containerColor = MayaRed, contentColor = Color.White),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("dash_stop_ai_btn")
                        ) {
                            Icon(Icons.Default.StopCircle, contentDescription = "Stop AI", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("STOP AI")
                        }
                        Button(
                            onClick = onOpenVoiceCall,
                            colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_voice_call_btn")
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Mic", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("MIC")
                        }
                    }
                }
            }
        }

        // 3. Node Cards: MEMORY / CHAT / SOUL / SETTINGS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardNodeCard(
                    title = "MEMORY",
                    subtitle = "Encrypted",
                    icon = Icons.Default.Memory,
                    accent = MayaOrange,
                    onClick = onNavigateCompanion,
                    modifier = Modifier.weight(1f)
                )
                DashboardNodeCard(
                    title = "CHAT",
                    subtitle = "${chats.size} msgs",
                    icon = Icons.Default.ChatBubble,
                    accent = MayaCyan,
                    onClick = onNavigateCompanion,
                    modifier = Modifier.weight(1f)
                )
                DashboardNodeCard(
                    title = "SOUL",
                    subtitle = "Lv ${settings.friendshipLevel}",
                    icon = Icons.Default.Psychology,
                    accent = MayaPink,
                    onClick = onNavigateSettings,
                    modifier = Modifier.weight(1f)
                )
                DashboardNodeCard(
                    title = "SETTINGS",
                    subtitle = "Fortress",
                    icon = Icons.Default.Settings,
                    accent = MayaNeonGreen,
                    onClick = onNavigateSettings,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. TRANSCRIPT Chat Panel
        item {
            HudGlassCard(accentColor = MayaOrange) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudSectionHeader(title = "TRANSCRIPT", accentColor = MayaOrange, modifier = Modifier.weight(1f))
                    OutlinedButton(
                        onClick = onNavigateCompanion,
                        border = BorderStroke(1.dp, MayaCyan.copy(alpha = 0.5f))
                    ) {
                        Text("Full Chat", color = MayaCyan)
                    }
                }

                chats.takeLast(3).forEach { msg ->
                    val isMaya = msg.sender == "MAYA"
                    Text(
                        text = "${if (isMaya) "MAYA (${msg.nicknameUsed})" else "YOU"}: ${decryptText(msg.encryptedText)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isMaya) MayaCyan else MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quickInput,
                        onValueChange = { quickInput = it },
                        placeholder = { Text("Ask Maya (replies in Bangla)...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dash_transcript_input")
                    )
                    IconButton(
                        onClick = {
                            if (quickInput.isNotBlank()) {
                                onSendQuickChat(quickInput)
                                quickInput = ""
                            }
                        },
                        modifier = Modifier.testTag("dash_transcript_send")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to Maya", tint = MayaCyan)
                    }
                }
            }
        }

        // 5. Headlines / Routine / Battery / Security Cards
        item {
            HudGlassCard(accentColor = MayaCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudSectionHeader(
                        title = "HEADLINES & ROUTINE • ${routineSuggestion.first}",
                        accentColor = MayaCyan,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onAnnounceTime,
                        border = BorderStroke(1.dp, MayaCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.testTag("home_time_chime_btn")
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = MayaCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Time", color = MayaCyan)
                    }
                }
                Text(
                    text = routineSuggestion.second,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HudGlassCard(
                    modifier = Modifier.weight(1f),
                    accentColor = if (battery.levelPercent <= 20 && !battery.isCharging) MayaRed else MayaNeonGreen
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.BatteryChargingFull,
                            contentDescription = "Battery",
                            tint = if (battery.levelPercent <= 20) MayaRed else MayaNeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("BATTERY", style = MaterialTheme.typography.labelLarge, color = MayaCyan)
                    }
                    Text("${battery.levelPercent}% • ${battery.temperatureC}°C", style = MaterialTheme.typography.titleMedium)
                    Text(battery.chargeSource, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                HudGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateCyber() },
                    accentColor = if (integrity.isTampered) MayaRed else MayaCyan
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = "Security",
                            tint = if (integrity.isTampered) MayaRed else MayaNeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("SECURITY", style = MaterialTheme.typography.labelLarge, color = MayaCyan)
                    }
                    Text("Fortress ${integrity.score}%", style = MaterialTheme.typography.titleMedium)
                    Text("AES-256 Vault Active", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // 6. Tasks & Habits Card
        item {
            HudGlassCard(accentColor = MayaNeonGreen) {
                HudSectionHeader(
                    title = "TASKS (${tasks.count { !it.isCompleted }} OPEN) & HABITS",
                    accentColor = MayaNeonGreen
                )
                tasks.filter { !it.isCompleted }.take(2).forEach { task ->
                    Text("• ${task.title} (${task.dueLabel})", style = MaterialTheme.typography.bodyMedium)
                }
                habits.take(2).forEach { habit ->
                    val progress = (habit.currentCount.toFloat() / habit.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${habit.title} (${habit.currentCount}/${habit.targetCount} ${habit.unit})", style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = MayaNeonGreen,
                                trackColor = MayaCyan.copy(alpha = 0.15f),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = { onIncrementHabit(habit) }) {
                            Text("+1", color = MayaNeonGreen)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardNodeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HudGlassCard(
        accentColor = accent,
        cornerRadius = 14.dp,
        contentPadding = 10.dp,
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("node_card_${title.lowercase()}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
