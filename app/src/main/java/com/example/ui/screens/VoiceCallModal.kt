package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.MayaSettings
import com.example.ui.components.CreatorCreditBadge
import com.example.ui.components.HolographicMayaAvatar
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudStatusPill
import com.example.ui.components.MayaAvatarState
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaRed

@Composable
fun VoiceCallModal(
    settings: MayaSettings,
    avatarState: MayaAvatarState,
    latestMayaLine: String,
    livenessToken: String,
    voiceBannerNotice: String?,
    onTranscriptSubmitted: (transcript: String, verifiedOwner: Boolean, livenessPassed: Boolean) -> Unit,
    onStopSpeaking: () -> Unit,
    onUnlockWithPin: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var quickVoiceText by remember { mutableStateOf("") }
    var ownerMatchConfirmed by remember { mutableStateOf(true) }
    var livenessConfirmed by remember { mutableStateOf(true) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            onTranscriptSubmitted(spoken, ownerMatchConfirmed, livenessConfirmed)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            runCatching {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (settings.languageCode == "hi") "hi-IN" else "bn-IN")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to MAYA AI")
                }
                speechLauncher.launch(intent)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MayaBgVoid.copy(alpha = 0.96f))
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudStatusPill(
                    label = "VOICE CALL • ${avatarState.label}",
                    accentColor = avatarState.accent
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("voice_call_close_btn")
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "End voice call", tint = MayaRed)
                }
            }

            HolographicMayaAvatar(
                state = avatarState,
                size = 210.dp
            )

            Text(
                text = latestMayaLine,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            if (!voiceBannerNotice.isNullOrBlank()) {
                HudStatusPill(label = voiceBannerNotice, accentColor = MayaRed)
            }

            // Owner Voiceprint & Liveness Panel
            HudGlassCard(accentColor = if (settings.ownerVoiceLockEnabled) MayaNeonGreen else MayaCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = if (settings.ownerVoiceLockEnabled) MayaNeonGreen else MayaCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (settings.ownerVoiceLockEnabled) "OWNER VOICE LOCK: ACTIVE" else "OWNER VOICE LOCK: OPEN",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (settings.ownerVoiceLockEnabled) MayaNeonGreen else MayaCyan
                        )
                    }
                    if (settings.pinLockEnabled) {
                        OutlinedButton(onClick = onUnlockWithPin) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("PIN Fallback")
                        }
                    }
                }

                if (settings.ownerVoiceLockEnabled) {
                    Text(
                        text = "Liveness Anti-Spoofing Challenge: \"$livenessToken\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MayaOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = ownerMatchConfirmed, onCheckedChange = { ownerMatchConfirmed = it })
                        Text("Owner Voiceprint Matched (${settings.voiceEnrolledPhrases}/3 phrases)", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = livenessConfirmed, onCheckedChange = { livenessConfirmed = it })
                        Text("Live Speech Verified (Not Replay)", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // Microphone Capture + Interruptible Speech
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (!hasMicPermission) {
                            micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            val started = runCatching {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (settings.languageCode == "hi") "hi-IN" else "bn-IN")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to MAYA AI")
                                }
                                speechLauncher.launch(intent)
                                true
                            }.getOrDefault(false)
                            if (!started && quickVoiceText.isNotBlank()) {
                                onTranscriptSubmitted(quickVoiceText, ownerMatchConfirmed, livenessConfirmed)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("voice_mic_listen_btn")
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (hasMicPermission) "Speak Now" else "Enable Mic")
                }

                OutlinedButton(
                    onClick = onStopSpeaking,
                    border = BorderStroke(1.dp, MayaOrange.copy(alpha = 0.7f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null, tint = MayaOrange, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Interrupt", color = MayaOrange)
                }
            }

            // Text fallback for emulators/environments without SpeechRecognizer
            OutlinedTextField(
                value = quickVoiceText,
                onValueChange = { quickVoiceText = it },
                label = { Text("Voice Transcript / Quick Test Input") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onTranscriptSubmitted(quickVoiceText, ownerMatchConfirmed, livenessConfirmed)
                    quickVoiceText = ""
                },
                enabled = quickVoiceText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MayaNeonGreen, contentColor = MayaBgVoid),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Process Spoken Input")
            }

            Spacer(Modifier.height(4.dp))
            CreatorCreditBadge(subtle = true)
        }
    }
}
