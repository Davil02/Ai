package com.example

import android.os.Bundle
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppLockStage
import com.example.ui.MayaMainViewModel
import com.example.ui.components.CreatorCreditBadge
import com.example.ui.components.FloatingMayaHudOverlay
import com.example.ui.components.HudGlassCard
import com.example.ui.components.SciFiGridBackdrop
import com.example.ui.screens.CompanionScreen
import com.example.ui.screens.CyberHubScreen
import com.example.ui.screens.DecoyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LifeHubScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.VoiceCallModal
import com.example.ui.theme.MayaAiTheme
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaRed
import com.example.ui.theme.MayaSurfaceElevated
import com.example.ui.theme.MayaTextMuted

enum class MayaNavRoute(val label: String, val icon: ImageVector) {
    HOME("HUD", Icons.Default.Home),
    COMPANION("Companion", Icons.Default.AutoAwesome),
    CYBER("Cyber", Icons.Default.Security),
    LIFE("Life", Icons.Default.Favorite),
    SETTINGS("Fortress", Icons.Default.Tune)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        installUncaughtExceptionGuard()
        enableEdgeToEdge()
        setContent {
            MayaAiTheme {
                MayaGlobalErrorBoundary {
                    val viewModel: MayaMainViewModel = viewModel()
                    val settings by viewModel.settings.collectAsStateWithLifecycle()
                    val startupError by viewModel.startupError.collectAsStateWithLifecycle()

                    LaunchedEffect(settings.flagSecureEnabled) {
                        if (settings.flagSecureEnabled) {
                            window.setFlags(
                                WindowManager.LayoutParams.FLAG_SECURE,
                                WindowManager.LayoutParams.FLAG_SECURE
                            )
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    }

                    if (!startupError.isNullOrBlank()) {
                        MayaErrorFallbackScreen(
                            errorMessage = startupError.orEmpty(),
                            onRetry = viewModel::clearStartupError,
                            onResetVault = viewModel::wipeAllVaultData
                        )
                    } else {
                        MayaRootApp(viewModel = viewModel)
                    }
                }
            }
        }
    }

    private fun installUncaughtExceptionGuard() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            Log.e("MayaCrashGuard", "Uncaught error on thread ${thread.name}", throwable)
            previous?.uncaughtException(thread, throwable)
        }
    }
}

@Composable
private fun MayaGlobalErrorBoundary(content: @Composable () -> Unit) {
    var boundaryError by remember { mutableStateOf<String?>(null) }
    if (boundaryError != null) {
        MayaErrorFallbackScreen(
            errorMessage = boundaryError!!,
            onRetry = { boundaryError = null },
            onResetVault = { boundaryError = null }
        )
    } else {
        content()
    }
}

@Composable
private fun MayaErrorFallbackScreen(
    errorMessage: String,
    onRetry: () -> Unit,
    onResetVault: () -> Unit
) {
    SciFiGridBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            HudGlassCard(
                accentColor = MayaRed,
                modifier = Modifier.widthIn(max = 460.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "MAYA AI • SAFE RECOVERY",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MayaRed
                    )
                    Text(
                        text = "Recovered from runtime issue: $errorMessage",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Continue")
                        }
                        OutlinedButton(
                            onClick = onResetVault,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset Vault", color = MayaRed)
                        }
                    }
                    CreatorCreditBadge(subtle = true)
                }
            }
        }
    }
}

@Composable
fun MayaRootApp(viewModel: MayaMainViewModel) {
    val lockStage by viewModel.lockStage.collectAsStateWithLifecycle()
    val integrity by viewModel.integrityReport.collectAsStateWithLifecycle()
    val pinError by viewModel.pinError.collectAsStateWithLifecycle()

    when (lockStage) {
        AppLockStage.SPLASH -> SplashScreen(integrityReport = integrity)
        AppLockStage.PIN_LOCK -> PinLockScreen(
            pinError = pinError,
            onSubmitPin = viewModel::submitPin,
            onBiometricSuccess = viewModel::unlockWithSystemKeyguard
        )
        AppLockStage.DECOY -> DecoyScreen(onExitDecoy = viewModel::exitDecoyToPin)
        AppLockStage.UNLOCKED -> MayaMainShell(viewModel = viewModel)
    }
}

@Composable
private fun MayaMainShell(viewModel: MayaMainViewModel) {
    var currentRoute by remember { mutableStateOf(MayaNavRoute.HOME) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val battery by viewModel.battery.collectAsStateWithLifecycle()
    val integrity by viewModel.integrityReport.collectAsStateWithLifecycle()
    val avatarState by viewModel.avatarState.collectAsStateWithLifecycle()
    val latestMayaLine by viewModel.latestMayaLine.collectAsStateWithLifecycle()
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val lastUrlScan by viewModel.lastUrlScan.collectAsStateWithLifecycle()
    val appAuditList by viewModel.appAuditList.collectAsStateWithLifecycle()
    val threatLogs by viewModel.threatLogs.collectAsStateWithLifecycle()
    val commandExplainResult by viewModel.commandExplainResult.collectAsStateWithLifecycle()
    val healthMetrics by viewModel.healthMetrics.collectAsStateWithLifecycle()
    val medicines by viewModel.medicines.collectAsStateWithLifecycle()
    val healthGuidanceResult by viewModel.healthGuidanceResult.collectAsStateWithLifecycle()
    val earnings by viewModel.earnings.collectAsStateWithLifecycle()
    val earningIdeaResult by viewModel.earningIdeaResult.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val journals by viewModel.journals.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val memories by viewModel.memories.collectAsStateWithLifecycle()
    val voiceCallOpen by viewModel.voiceCallOpen.collectAsStateWithLifecycle()
    val voiceBannerNotice by viewModel.voiceBannerNotice.collectAsStateWithLifecycle()
    val livenessToken by viewModel.livenessChallengeWord.collectAsStateWithLifecycle()
    val hudOffsetX by viewModel.hudOffsetX.collectAsStateWithLifecycle()
    val hudOffsetY by viewModel.hudOffsetY.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val liveCameraActive by viewModel.liveCameraActive.collectAsStateWithLifecycle()
    val screenShareActive by viewModel.screenShareActive.collectAsStateWithLifecycle()

    if (voiceCallOpen) {
        BackHandler { viewModel.openVoiceCall(false) }
    } else if (currentRoute != MayaNavRoute.HOME) {
        BackHandler { currentRoute = MayaNavRoute.HOME }
    }

    SciFiGridBackdrop(lowPowerMode = battery.isLowPowerMode) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = MayaSurfaceElevated.copy(alpha = 0.96f),
                            contentColor = MayaCyan
                        ) {
                            MayaNavRoute.entries.forEach { route ->
                                NavigationBarItem(
                                    selected = currentRoute == route,
                                    onClick = { currentRoute = route },
                                    icon = { Icon(route.icon, contentDescription = route.label) },
                                    label = { Text(route.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MayaBgVoid,
                                        selectedTextColor = MayaCyan,
                                        indicatorColor = MayaCyan,
                                        unselectedIconColor = MayaTextMuted,
                                        unselectedTextColor = MayaTextMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${route.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MayaSurfaceElevated.copy(alpha = 0.95f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            MayaNavRoute.entries.forEach { route ->
                                NavigationRailItem(
                                    selected = currentRoute == route,
                                    onClick = { currentRoute = route },
                                    icon = { Icon(route.icon, contentDescription = route.label) },
                                    label = { Text(route.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MayaBgVoid,
                                        selectedTextColor = MayaCyan,
                                        indicatorColor = MayaCyan,
                                        unselectedIconColor = MayaTextMuted,
                                        unselectedTextColor = MayaTextMuted
                                    ),
                                    modifier = Modifier.testTag("rail_${route.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (currentRoute) {
                            MayaNavRoute.HOME -> HomeScreen(
                                settings = settings,
                                battery = battery,
                                integrity = integrity,
                                avatarState = avatarState,
                                latestMayaLine = latestMayaLine,
                                chats = chats,
                                decryptText = viewModel::decryptText,
                                liveCameraActive = liveCameraActive,
                                screenShareActive = screenShareActive,
                                routineSuggestion = viewModel.getCurrentRoutineSuggestion(),
                                habits = habits,
                                tasks = tasks,
                                onToggleLiveCamera = viewModel::toggleLiveCamera,
                                onToggleScreenShare = viewModel::toggleScreenShare,
                                onStopAi = viewModel::stopSpeaking,
                                onSendQuickChat = viewModel::sendChatMessage,
                                onOpenVoiceCall = { viewModel.openVoiceCall(true) },
                                onAnnounceTime = viewModel::announceCurrentTime,
                                onIncrementHabit = viewModel::incrementHabit,
                                onNavigateCompanion = { currentRoute = MayaNavRoute.COMPANION },
                                onNavigateCyber = { currentRoute = MayaNavRoute.CYBER },
                                onNavigateSettings = { currentRoute = MayaNavRoute.SETTINGS }
                            )

                            MayaNavRoute.COMPANION -> CompanionScreen(
                                settings = settings,
                                chats = chats,
                                journals = journals,
                                tasks = tasks,
                                memories = memories,
                                decryptText = viewModel::decryptText,
                                onSendChat = viewModel::sendChatMessage,
                                onOpenVoiceCall = { viewModel.openVoiceCall(true) },
                                onSpeakText = viewModel::speakText,
                                onSaveJournal = viewModel::saveJournalEntry,
                                onAddTask = viewModel::addTask,
                                onToggleTask = viewModel::toggleTask,
                                onDeleteTask = viewModel::deleteTask,
                                onAddMemory = viewModel::addMemory,
                                onDeleteMemory = viewModel::deleteMemory,
                                onShareMilestoneCard = { cardText ->
                                    viewModel.copyWithAutoClear("MAYA AI Milestone", cardText)
                                }
                            )

                            MayaNavRoute.CYBER -> CyberHubScreen(
                                settings = settings,
                                integrity = integrity,
                                networkStatus = networkStatus,
                                lastUrlScan = lastUrlScan,
                                appAuditList = appAuditList,
                                threatLogs = threatLogs,
                                commandExplainResult = commandExplainResult,
                                onScanUrl = viewModel::scanUrl,
                                onRunAppAudit = viewModel::runInstalledAppsAudit,
                                onPanicLock = viewModel::lockNow,
                                onExplainCommand = viewModel::explainCyberCommand
                            )

                            MayaNavRoute.LIFE -> LifeHubScreen(
                                healthMetrics = healthMetrics,
                                medicines = medicines,
                                healthGuidanceResult = healthGuidanceResult,
                                earnings = earnings,
                                earningIdeaResult = earningIdeaResult,
                                onAskHealthGuidance = viewModel::askHealthGuidance,
                                onLogHealthMetric = viewModel::logHealthMetric,
                                onAddMedicine = viewModel::addMedicine,
                                onMarkMedicineDose = viewModel::markMedicineDose,
                                onAddEarningEntry = viewModel::addEarningEntry,
                                onSettleInvoice = viewModel::settleInvoice,
                                onGenerateEarningIdea = viewModel::generateEarningIdea
                            )

                            MayaNavRoute.SETTINGS -> SettingsScreen(
                                settings = settings,
                                battery = battery,
                                integrity = integrity,
                                networkStatus = networkStatus,
                                onLanguageChange = viewModel::updateLanguage,
                                onToggleTts = viewModel::setTtsEnabled,
                                onToggleOfflineMode = viewModel::setOfflineMode,
                                onToggleFlagSecure = viewModel::setFlagSecure,
                                onToggleClipboardClear = viewModel::setClipboardAutoClear,
                                onToggleDecoyMode = viewModel::setDecoyMode,
                                onConfigurePin = viewModel::configurePinLock,
                                onDisablePin = viewModel::disablePinLock,
                                onEnrollVoicePhrase = viewModel::enrollVoicePhrase,
                                onToggleOwnerVoiceLock = viewModel::setOwnerVoiceLock,
                                onClearVoiceprint = viewModel::clearVoiceprint,
                                onToggleHourlyChime = viewModel::setHourlyChime,
                                onToggleRoutineLearning = viewModel::setRoutineLearning,
                                onChangeSuggestionFreq = viewModel::setSuggestionFrequency,
                                onUpdateQuietHours = viewModel::setQuietHours,
                                onUpdateCloudSync = viewModel::setCloudSync,
                                onUpdateSoul = viewModel::updateSoul,
                                onWipeVault = viewModel::wipeAllVaultData
                            )
                        }
                    }
                }
            }

            if (!voiceCallOpen) {
                FloatingMayaHudOverlay(
                    avatarState = avatarState,
                    latestMayaLine = latestMayaLine,
                    isMuted = isMuted,
                    lowPowerMode = battery.isLowPowerMode,
                    savedOffsetX = hudOffsetX,
                    savedOffsetY = hudOffsetY,
                    onPositionChanged = viewModel::updateHudPosition,
                    onToggleMute = viewModel::toggleMute,
                    onTerminateClick = viewModel::terminateAndWipeSession
                )
            } else {
                VoiceCallModal(
                    settings = settings,
                    avatarState = avatarState,
                    latestMayaLine = latestMayaLine,
                    livenessToken = livenessToken,
                    voiceBannerNotice = voiceBannerNotice,
                    onTranscriptSubmitted = viewModel::handleSpokenTranscript,
                    onStopSpeaking = viewModel::stopSpeaking,
                    onUnlockWithPin = {
                        viewModel.openVoiceCall(false)
                        viewModel.lockNow()
                    },
                    onDismiss = { viewModel.openVoiceCall(false) }
                )
            }
        }
    }
}
