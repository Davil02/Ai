package com.example.ui.screens

import android.app.KeyguardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.security.IntegrityReport
import com.example.ui.components.CreatorCreditBadge
import com.example.ui.components.HolographicMayaAvatar
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudStatusPill
import com.example.ui.components.MayaAvatarState
import com.example.ui.components.SciFiGridBackdrop
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaRed

@Composable
fun SplashScreen(integrityReport: IntegrityReport) {
    SciFiGridBackdrop {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val avatarSize = (maxHeight * 0.36f).coerceIn(136.dp, 220.dp)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                HudStatusPill(
                    label = if (integrityReport.isTampered) "TAMPER WARNING" else "FORTRESS BOOT • AES-256",
                    accentColor = if (integrityReport.isTampered) MayaRed else MayaNeonGreen
                )

                HolographicMayaAvatar(
                    state = if (integrityReport.isTampered) MayaAvatarState.ALERT else MayaAvatarState.IDLE,
                    size = avatarSize
                )

                Text(
                    text = "MAYA AI",
                    style = MaterialTheme.typography.displayLarge,
                    color = MayaCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Holographic Companion • Cyber Shield • Ethical Mentor",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                CreatorCreditBadge()
            }
        }
    }
}

@Composable
fun PinLockScreen(
    pinError: String?,
    onSubmitPin: (String) -> Unit,
    onBiometricSuccess: () -> Unit
) {
    val context = LocalContext.current
    var pinInput by remember { mutableStateOf("") }

    val keyguardLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            onBiometricSuccess()
        }
    }

    SciFiGridBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HudGlassCard(
                accentColor = MayaCyan,
                modifier = Modifier.widthIn(max = 440.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Vault Lock",
                        tint = MayaCyan,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "MAYA FORTRESS LOCK",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MayaCyan
                    )
                    Text(
                        text = "Enter your Vault PIN, Recovery PIN, or authenticate with Device Biometric/PIN.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 8) pinInput = it },
                        label = { Text("Security PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_lock_input")
                    )

                    if (!pinError.isNullOrBlank()) {
                        Text(
                            text = pinError,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MayaRed
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onSubmitPin(pinInput)
                                pinInput = ""
                            },
                            enabled = pinInput.length >= 4,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MayaCyan,
                                contentColor = MayaBgVoid
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pin_unlock_button")
                        ) {
                            Text("Unlock Vault")
                        }
                        OutlinedButton(
                            onClick = {
                                val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
                                @Suppress("DEPRECATION")
                                val intent = km?.createConfirmDeviceCredentialIntent(
                                    "Unlock MAYA AI",
                                    "Verify device biometric or screen lock"
                                )
                                if (intent != null) {
                                    keyguardLauncher.launch(intent)
                                } else {
                                    onBiometricSuccess()
                                }
                            },
                            border = BorderStroke(1.dp, MayaNeonGreen.copy(alpha = 0.6f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = MayaNeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Biometric", color = MayaNeonGreen)
                        }
                    }

                    CreatorCreditBadge(subtle = true)
                }
            }
        }
    }
}

@Composable
fun DecoyScreen(onExitDecoy: () -> Unit) {
    SciFiGridBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HudGlassCard(
                accentColor = MayaOrange,
                modifier = Modifier.widthIn(max = 440.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Decoy Mode",
                        tint = MayaOrange,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "MAYA AI • SAFE SHELL",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MayaOrange
                    )
                    Text(
                        text = "No personal memories, chats, or vault keys are mounted in this session.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    OutlinedButton(
                        onClick = onExitDecoy,
                        border = BorderStroke(1.dp, MayaCyan.copy(alpha = 0.6f)),
                        modifier = Modifier.testTag("decoy_retry_auth_btn")
                    ) {
                        Text("Authenticate Owner", color = MayaCyan)
                    }
                    CreatorCreditBadge(subtle = true)
                }
            }
        }
    }
}
