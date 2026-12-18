package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.MayaSettings
import com.example.data.local.SuggestionFrequency
import com.example.security.IntegrityReport
import com.example.security.NetworkStatusSummary
import com.example.system.BatteryTelemetry
import com.example.ui.components.CreatorCreditBadge
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudStatusPill
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaPink
import com.example.ui.theme.MayaRed

@Composable
fun SettingsScreen(
    settings: MayaSettings,
    battery: BatteryTelemetry,
    integrity: IntegrityReport,
    networkStatus: NetworkStatusSummary,
    onLanguageChange: (String) -> Unit,
    onToggleTts: (Boolean) -> Unit,
    onToggleOfflineMode: (Boolean) -> Unit,
    onToggleFlagSecure: (Boolean) -> Unit,
    onToggleClipboardClear: (Boolean) -> Unit,
    onToggleDecoyMode: (Boolean) -> Unit,
    onConfigurePin: (String, String, String) -> Unit,
    onDisablePin: () -> Unit,
    onEnrollVoicePhrase: (String) -> Unit,
    onToggleOwnerVoiceLock: (Boolean) -> Unit,
    onClearVoiceprint: () -> Unit,
    onToggleHourlyChime: (Boolean) -> Unit,
    onToggleRoutineLearning: (Boolean) -> Unit,
    onChangeSuggestionFreq: (SuggestionFrequency) -> Unit,
    onUpdateQuietHours: (Int, Int) -> Unit,
    onUpdateCloudSync: (Boolean, String) -> Unit,
    onUpdateSoul: (Float, Float, Float, Float, Float, Float) -> Unit,
    onWipeVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pinInput by remember { mutableStateOf("") }
    var panicPinInput by remember { mutableStateOf("") }
    var recoveryPinInput by remember { mutableStateOf("") }
    var syncServerInput by remember(settings.syncServerUrl) { mutableStateOf(settings.syncServerUrl) }
    var showWipeConfirm by remember { mutableStateOf(false) }

    var caring by remember(settings.caringLevel) { mutableFloatStateOf(settings.caringLevel) }
    var humor by remember(settings.humorLevel) { mutableFloatStateOf(settings.humorLevel) }
    var flirty by remember(settings.flirtyLevel) { mutableFloatStateOf(settings.flirtyLevel) }
    var formal by remember(settings.formalLevel) { mutableFloatStateOf(settings.formalLevel) }
    var cyberDepth by remember(settings.cyberMentorDepth) { mutableFloatStateOf(settings.cyberMentorDepth) }
    var hintLevel by remember(settings.hintLevel) { mutableFloatStateOf(settings.hintLevel) }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Crypto-Shred All Vault Data?") },
            text = { Text("This permanently deletes encrypted memories, journals, chat transcripts, and destroys the Keystore AES-256 key.") },
            confirmButton = {
                Button(
                    onClick = {
                        showWipeConfirm = false
                        onWipeVault()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaRed)
                ) {
                    Text("Shred Vault")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Security Fortress Dashboard
        item {
            HudGlassCard(accentColor = if (integrity.isTampered) MayaRed else MayaNeonGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = MayaNeonGreen)
                        Text("ANTI-HACK FORTRESS", style = MaterialTheme.typography.titleLarge, color = MayaNeonGreen)
                    }
                    HudStatusPill(
                        label = "AES-256 ${if (integrity.keystoreActive) "HW" else "SW"}",
                        accentColor = MayaNeonGreen,
                        pulsing = false
                    )
                }
                Text(
                    text = "Integrity Score: ${integrity.score}% • Network: ${networkStatus.transport} • Backups: Disabled (allowBackup=false)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SettingSwitchRow(
                    title = "Screenshot Shield (FLAG_SECURE)",
                    subtitle = "Blocks screenshots (may black out screen-casting/emulators)",
                    checked = settings.flagSecureEnabled,
                    onCheckedChange = onToggleFlagSecure
                )
                SettingSwitchRow(
                    title = "100% Offline Mode",
                    subtitle = "Keep all processing and storage strictly on-device",
                    checked = settings.offlineMode,
                    onCheckedChange = onToggleOfflineMode
                )
                SettingSwitchRow(
                    title = "Clipboard Auto-Clear (20s)",
                    subtitle = "Wipes copied sensitive data automatically",
                    checked = settings.clipboardAutoClear,
                    onCheckedChange = onToggleClipboardClear
                )
                SettingSwitchRow(
                    title = "Wrong-PIN Decoy Shell",
                    subtitle = "Shows empty shell after 2 invalid PIN attempts",
                    checked = settings.decoyModeEnabled,
                    onCheckedChange = onToggleDecoyMode
                )
            }
        }

        // 2. PIN, Panic PIN & Recovery PIN
        item {
            HudGlassCard(accentColor = MayaCyan) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = MayaCyan)
                    Text("VAULT PIN & PANIC SELF-DESTRUCT", style = MaterialTheme.typography.titleMedium, color = MayaCyan)
                }
                Text(
                    text = if (settings.pinLockEnabled) "PIN Lock is ACTIVE" else "PIN Lock is currently OFF",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (settings.pinLockEnabled) MayaNeonGreen else MayaOrange
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 8) pinInput = it },
                    label = { Text("Vault PIN (4–8 digits)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = panicPinInput,
                        onValueChange = { if (it.length <= 8) panicPinInput = it },
                        label = { Text("Panic Wipe PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = recoveryPinInput,
                        onValueChange = { if (it.length <= 8) recoveryPinInput = it },
                        label = { Text("Master Recovery PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            if (pinInput.length >= 4) {
                                onConfigurePin(pinInput, panicPinInput, recoveryPinInput)
                                pinInput = ""
                                panicPinInput = ""
                                recoveryPinInput = ""
                            }
                        },
                        enabled = pinInput.length >= 4,
                        colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save PINs")
                    }
                    if (settings.pinLockEnabled) {
                        OutlinedButton(onClick = onDisablePin, modifier = Modifier.weight(1f)) {
                            Text("Disable PIN", color = MayaOrange)
                        }
                    }
                }
                OutlinedButton(
                    onClick = { showWipeConfirm = true },
                    border = BorderStroke(1.dp, MayaRed.copy(alpha = 0.75f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MayaRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Panic Crypto-Shred Vault", color = MayaRed)
                }
            }
        }

        // 3. Owner-Only Voice Lock
        item {
            HudGlassCard(accentColor = MayaNeonGreen) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Mic, contentDescription = null, tint = MayaNeonGreen)
                    Text("OWNER-ONLY VOICE LOCK", style = MaterialTheme.typography.titleMedium, color = MayaNeonGreen)
                }
                Text(
                    text = "Enrolled Phrases: ${settings.voiceEnrolledPhrases}/3 • Stored locally in encrypted Keystore vault",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { onEnrollVoicePhrase("voice_sample_${System.currentTimeMillis()}") },
                        colors = ButtonDefaults.buttonColors(containerColor = MayaNeonGreen, contentColor = MayaBgVoid),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (settings.voiceEnrolledPhrases < 3) "Enroll Phrase (${settings.voiceEnrolledPhrases + 1}/3)" else "Re-enroll Sample")
                    }
                    OutlinedButton(
                        onClick = onClearVoiceprint,
                        border = BorderStroke(1.dp, MayaRed.copy(alpha = 0.6f)),
                        modifier = Modifier.weight(0.7f)
                    ) {
                        Text("Clear", color = MayaRed)
                    }
                }
                SettingSwitchRow(
                    title = "Enforce Owner-Only Voice Lock",
                    subtitle = "Ignores unknown voices; supports liveness + PIN fallback",
                    checked = settings.ownerVoiceLockEnabled,
                    onCheckedChange = onToggleOwnerVoiceLock
                )
            }
        }

        // 4. Language & Voice TTS (Bangla / Hindi)
        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(
                    title = "Maya Spoken Voice & Reply Language",
                    subtitle = "UI always remains English; Maya speaks & replies in Bangla or Hindi",
                    accentColor = MayaCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = settings.languageCode == "bn",
                        onClick = { onLanguageChange("bn") },
                        label = { Text("Bengali (bn-IN)") },
                        modifier = Modifier.testTag("lang_chip_bn")
                    )
                    FilterChip(
                        selected = settings.languageCode == "hi",
                        onClick = { onLanguageChange("hi") },
                        label = { Text("Hindi (hi-IN)") },
                        modifier = Modifier.testTag("lang_chip_hi")
                    )
                }
                SettingSwitchRow(
                    title = "Magical Voice TTS Playback",
                    subtitle = "Automatically speaks Maya replies in bn-IN / hi-IN",
                    checked = settings.ttsEnabled,
                    onCheckedChange = onToggleTts
                )
            }
        }

        // 5. Activity-Aware Routine & Hourly Time Engine
        item {
            HudGlassCard(accentColor = MayaCyan) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = MayaCyan)
                    Text("ACTIVITY-AWARE ROUTINE & TIME", style = MaterialTheme.typography.titleMedium, color = MayaCyan)
                }
                SettingSwitchRow(
                    title = "Hourly Time Announcement",
                    subtitle = "Maya announces the hour in Bangla/Hindi outside quiet hours",
                    checked = settings.hourlyChimeEnabled,
                    onCheckedChange = onToggleHourlyChime
                )
                SettingSwitchRow(
                    title = "Private On-Device Routine Learning",
                    subtitle = "Learns sleep, meal, work & rest patterns locally",
                    checked = settings.routineLearningEnabled,
                    onCheckedChange = onToggleRoutineLearning
                )
                Text(
                    text = "Quiet Hours: ${settings.quietStartHour}:00 to ${settings.quietEndHour}:00",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onUpdateQuietHours(23, 7) }) { Text("11 PM – 7 AM") }
                    OutlinedButton(onClick = { onUpdateQuietHours(22, 6) }) { Text("10 PM – 6 AM") }
                }
                Text("Suggestion Frequency", style = MaterialTheme.typography.labelLarge, color = MayaCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SuggestionFrequency.entries.forEach { freq ->
                        FilterChip(
                            selected = settings.suggestionFrequency == freq,
                            onClick = { onChangeSuggestionFreq(freq) },
                            label = { Text(freq.name) }
                        )
                    }
                }
            }
        }

        // 6. SOUL Matrix & Cyber Mentor Sliders
        item {
            HudGlassCard(accentColor = MayaPink) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = MayaPink)
                    Text("SOUL MATRIX & CYBER MENTOR", style = MaterialTheme.typography.titleMedium, color = MayaPink)
                }
                SoulSlider("Caring & Warmth", caring) { caring = it }
                SoulSlider("Playful Humor", humor) { humor = it }
                SoulSlider("Light Flirty Tone (Wholesome Only)", flirty) { flirty = it }
                SoulSlider("Formal Tone", formal) { formal = it }
                SoulSlider("Cyber Mentor Technical Depth", cyberDepth) { cyberDepth = it }
                SoulSlider("CTF Hint Guidance Level", hintLevel) { hintLevel = it }
                Button(
                    onClick = { onUpdateSoul(caring, humor, flirty, formal, cyberDepth, hintLevel) },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaPink, contentColor = MayaBgVoid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Apply SOUL Calibration")
                }
            }
        }

        // 7. Battery & Optional Encrypted Cloud Sync
        item {
            HudGlassCard(accentColor = MayaOrange) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = MayaNeonGreen)
                    Text("BATTERY & ENCRYPTED SYNC", style = MaterialTheme.typography.titleMedium, color = MayaOrange)
                }
                Text(
                    text = "Live Battery: ${battery.levelPercent}% • ${battery.temperatureC}°C • ${battery.chargeSource}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SettingSwitchRow(
                    title = "Optional E2E Encrypted Backup Sync",
                    subtitle = "OFF = zero data leaves device; Firebase currently disabled",
                    checked = settings.cloudSyncEnabled,
                    onCheckedChange = { onUpdateCloudSync(it, syncServerInput) }
                )
                OutlinedTextField(
                    value = syncServerInput,
                    onValueChange = { syncServerInput = it },
                    label = { Text("Self-Hosted E2E Endpoint (HTTPS)") },
                    leadingIcon = { Icon(Icons.Default.CloudOff, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 8. About & Honest Security Limitations
        item {
            HudGlassCard(accentColor = MayaCyan) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MayaCyan)
                    Text("ABOUT MAYA AI", style = MaterialTheme.typography.titleMedium, color = MayaCyan)
                }
                Text(
                    text = "MAYA AI • Female Holographic Companion & Personal Defense Suite",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Honest Limitations: No mobile app is 100% unhackable on rooted devices or physical compromise. Voiceprint matching includes liveness checks and biometric/PIN recovery fallback. Cyber Defense provides an app-level bodyguard layer, not a full kernel antivirus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                CreatorCreditBadge()
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SoulSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MayaPink)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = MayaPink,
                activeTrackColor = MayaPink,
                inactiveTrackColor = MayaCyan.copy(alpha = 0.2f)
            )
        )
    }
}
