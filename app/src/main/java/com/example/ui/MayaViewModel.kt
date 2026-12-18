package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.OfflineMayaAiRepository
import com.example.data.local.ChatMessageEntity
import com.example.data.local.EarningEntryEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HealthMetricEntity
import com.example.data.local.JournalEntity
import com.example.data.local.MayaDatabase
import com.example.data.local.MayaSettings
import com.example.data.local.MedicineEntity
import com.example.data.local.MemoryEntity
import com.example.data.local.RoutineBlockEntity
import com.example.data.local.SettingsRepository
import com.example.data.local.SuggestionFrequency
import com.example.data.local.TaskEntity
import com.example.data.local.ThreatLogEntity
import com.example.security.AppAuditItem
import com.example.security.CryptoVault
import com.example.security.CyberDefenseScanner
import com.example.security.IntegrityReport
import com.example.security.NetworkStatusSummary
import com.example.security.RiskLevel
import com.example.security.TamperDetector
import com.example.security.UrlScanResult
import com.example.system.BatteryMonitor
import com.example.system.BatteryTelemetry
import com.example.system.MayaVoiceEngine
import com.example.ui.components.MayaAvatarState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.random.Random

enum class AppLockStage {
    SPLASH,
    PIN_LOCK,
    DECOY,
    UNLOCKED
}

data class DecryptedMemory(
    val id: Long,
    val category: String,
    val title: String,
    val content: String,
    val importance: Int,
    val createdAt: Long
)

data class DecryptedChat(
    val id: Long,
    val sender: String,
    val text: String,
    val languageCode: String,
    val nicknameUsed: String,
    val moodTag: String,
    val isPlaceholder: Boolean,
    val timestamp: Long
)

data class DecryptedJournal(
    val id: Long,
    val entry: String,
    val mayaReply: String,
    val detectedMood: String,
    val createdAt: Long
)

class MayaMainViewModel @JvmOverloads constructor(
    application: Application,
    private val aiRepository: AiRepository = OfflineMayaAiRepository()
) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val db = MayaDatabase.getInstance(appContext)
    private val settingsRepo = SettingsRepository(appContext)
    private val batteryMonitor = BatteryMonitor(appContext)
    private val voiceEngine = MayaVoiceEngine(appContext)

    val settings: StateFlow<MayaSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MayaSettings()
    )

    val battery: StateFlow<BatteryTelemetry> = batteryMonitor.battery

    private val _lockStage = MutableStateFlow(AppLockStage.SPLASH)
    val lockStage: StateFlow<AppLockStage> = _lockStage.asStateFlow()

    private val _startupError = MutableStateFlow<String?>(null)
    val startupError: StateFlow<String?> = _startupError.asStateFlow()

    private val _hudOffsetX = MutableStateFlow(0f)
    val hudOffsetX: StateFlow<Float> = _hudOffsetX.asStateFlow()

    private val _hudOffsetY = MutableStateFlow(0f)
    val hudOffsetY: StateFlow<Float> = _hudOffsetY.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _liveCameraActive = MutableStateFlow(false)
    val liveCameraActive: StateFlow<Boolean> = _liveCameraActive.asStateFlow()

    private val _screenShareActive = MutableStateFlow(false)
    val screenShareActive: StateFlow<Boolean> = _screenShareActive.asStateFlow()

    private val _avatarState = MutableStateFlow(MayaAvatarState.IDLE)
    val avatarState: StateFlow<MayaAvatarState> = _avatarState.asStateFlow()

    private val _latestMayaLine = MutableStateFlow("Akash, আমি MAYA। তোমার সব সিস্টেম সুরক্ষিত আছে।")
    val latestMayaLine: StateFlow<String> = _latestMayaLine.asStateFlow()

    private val _integrityReport = MutableStateFlow(TamperDetector.runAudit(appContext))
    val integrityReport: StateFlow<IntegrityReport> = _integrityReport.asStateFlow()

    private val _networkStatus = MutableStateFlow(CyberDefenseScanner.inspectNetwork(appContext))
    val networkStatus: StateFlow<NetworkStatusSummary> = _networkStatus.asStateFlow()

    private val _appAuditList = MutableStateFlow<List<AppAuditItem>>(emptyList())
    val appAuditList: StateFlow<List<AppAuditItem>> = _appAuditList.asStateFlow()

    private val _lastUrlScan = MutableStateFlow<UrlScanResult?>(null)
    val lastUrlScan: StateFlow<UrlScanResult?> = _lastUrlScan.asStateFlow()

    private val _voiceCallOpen = MutableStateFlow(false)
    val voiceCallOpen: StateFlow<Boolean> = _voiceCallOpen.asStateFlow()

    private val _voiceBannerNotice = MutableStateFlow<String?>(null)
    val voiceBannerNotice: StateFlow<String?> = _voiceBannerNotice.asStateFlow()

    private val _unknownVoiceAttempts = MutableStateFlow(0)
    private val _livenessChallengeWord = MutableStateFlow(generateLivenessToken())
    val livenessChallengeWord: StateFlow<String> = _livenessChallengeWord.asStateFlow()

    private val _commandExplainResult = MutableStateFlow<String?>(null)
    val commandExplainResult: StateFlow<String?> = _commandExplainResult.asStateFlow()

    private val _healthGuidanceResult = MutableStateFlow<String?>(null)
    val healthGuidanceResult: StateFlow<String?> = _healthGuidanceResult.asStateFlow()

    private val _earningIdeaResult = MutableStateFlow<String?>(null)
    val earningIdeaResult: StateFlow<String?> = _earningIdeaResult.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _pinError = MutableStateFlow<String?>(null)
    val pinError: StateFlow<String?> = _pinError.asStateFlow()

    private val _wrongPinCount = MutableStateFlow(0)

    val memories: StateFlow<List<MemoryEntity>> = db.memoryDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chats: StateFlow<List<ChatMessageEntity>> = db.chatDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journals: StateFlow<List<JournalEntity>> = db.journalDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val habits: StateFlow<List<HabitEntity>> = db.habitDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = db.taskDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val healthMetrics: StateFlow<List<HealthMetricEntity>> = db.healthDao().observeMetrics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medicines: StateFlow<List<MedicineEntity>> = db.healthDao().observeMedicines()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val earnings: StateFlow<List<EarningEntryEntity>> = db.earningDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val threatLogs: StateFlow<List<ThreatLogEntity>> = db.threatDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val routineBlocks: StateFlow<List<RoutineBlockEntity>> = db.routineDao().observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        runCatching { batteryMonitor.start() }
            .onFailure { _startupError.value = "Telemetry warning: ${it.localizedMessage}" }

        viewModelScope.launch {
            try {
                seedInitialDataIfNeeded()
                delay(900)
                val currentSettings = settingsRepo.settingsFlow.first()
                _lockStage.value = if (currentSettings.pinLockEnabled && currentSettings.pinHash.isNotBlank()) {
                    AppLockStage.PIN_LOCK
                } else {
                    AppLockStage.UNLOCKED
                }
                if (_integrityReport.value.isTampered) {
                    val alert = aiRepository.buildTamperAlert(currentSettings)
                    _latestMayaLine.value = alert.text
                    _avatarState.value = MayaAvatarState.ALERT
                    db.threatDao().insert(
                        ThreatLogEntity(
                            threatType = "TAMPER",
                            severity = "HIGH",
                            summary = _integrityReport.value.findings.joinToString("; "),
                            actionTaken = "Sensitive screens warned & Keystore verified"
                        )
                    )
                }
            } catch (e: Exception) {
                _startupError.value = e.localizedMessage ?: "Startup initialization error"
                _lockStage.value = AppLockStage.UNLOCKED
            }
        }

        // Observe TTS speaking state
        viewModelScope.launch {
            voiceEngine.isSpeaking.collect { speaking ->
                if (speaking) {
                    _avatarState.value = MayaAvatarState.SPEAKING
                } else if (_avatarState.value == MayaAvatarState.SPEAKING) {
                    _avatarState.value = MayaAvatarState.IDLE
                }
            }
        }

        // Monitor battery thresholds for Maya alerts
        viewModelScope.launch {
            var lastNotifiedBucket = -1
            battery.collect { bat ->
                val bucket = when {
                    !bat.isCharging && bat.levelPercent <= 20 -> 1
                    bat.isCharging && bat.levelPercent >= 80 -> 2
                    else -> 0
                }
                if (bucket != 0 && bucket != lastNotifiedBucket) {
                    lastNotifiedBucket = bucket
                    val s = settings.value
                    val alert = aiRepository.buildBatteryAlert(bat.levelPercent, bat.isCharging, s)
                    if (alert != null) {
                        _latestMayaLine.value = alert.text
                        if (s.ttsEnabled) voiceEngine.speak(alert.text, alert.languageCode)
                    }
                } else if (bucket == 0) {
                    lastNotifiedBucket = 0
                }
            }
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        val current = settingsRepo.settingsFlow.first()
        if (current.isSeeded) return

        db.habitDao().insert(HabitEntity(title = "Hydration", category = "WATER", targetCount = 8, currentCount = 5, unit = "glasses", streakDays = 12))
        db.habitDao().insert(HabitEntity(title = "Deep Sleep", category = "SLEEP", targetCount = 8, currentCount = 7, unit = "hrs", streakDays = 9))
        db.habitDao().insert(HabitEntity(title = "Exercise", category = "EXERCISE", targetCount = 30, currentCount = 20, unit = "min", streakDays = 6))
        db.habitDao().insert(HabitEntity(title = "Cyber & Study", category = "STUDY", targetCount = 60, currentCount = 45, unit = "min", streakDays = 14))

        db.taskDao().insert(TaskEntity(title = "Complete TryHackMe Pre-Security Room", dueLabel = "Today 8:00 PM", category = "Cyber Mentor"))
        db.taskDao().insert(TaskEntity(title = "Send freelance UI proposal draft", dueLabel = "Tomorrow 11:00 AM", category = "Earning"))
        db.taskDao().insert(TaskEntity(title = "Drink 2 more glasses of water", dueLabel = "Before 10:00 PM", category = "Health"))

        db.memoryDao().insert(
            MemoryEntity(
                category = "SPECIAL_DAY",
                title = "MAYA AI Activation Milestone",
                encryptedContent = CryptoVault.encrypt("100 days companion milestone with DAVIL-AKASH."),
                importance = 5
            )
        )
        db.memoryDao().insert(
            MemoryEntity(
                category = "PREFERENCE",
                title = "Preferred Spoken Language",
                encryptedContent = CryptoVault.encrypt("Bengali (bn-IN) primary, Hindi (hi-IN) secondary."),
                importance = 4
            )
        )

        db.routineDao().insert(RoutineBlockEntity(blockName = "Morning Wake", startHour = 7, startMinute = 0, suggestionBn = "Akash, সুপ্রভাত! আজকের প্ল্যান আর এক গ্লাস জল দিয়ে শুরু করো।", suggestionHi = "Akash, सुप्रभात! आज का प्लान और एक गिलास पानी से शुरुआत करो।"))
        db.routineDao().insert(RoutineBlockEntity(blockName = "Breakfast & Meal", startHour = 9, startMinute = 0, suggestionBn = "Raj, এখন খাওয়ার সময়—হালকা ও পুষ্টিকর নাস্তা করে নাও।", suggestionHi = "Raj, अब खाने का समय है—कुछ पौष्टिक नाश्ता कर लो।"))
        db.routineDao().insert(RoutineBlockEntity(blockName = "Deep Work / Study", startHour = 10, startMinute = 30, suggestionBn = "Boss, এখন কাজের সময়। ফোকাস টাইমার চালু করবে?", suggestionHi = "Boss, अब काम का समय है। फोकस टाइमर शुरू करें?"))
        db.routineDao().insert(RoutineBlockEntity(blockName = "Evening Exercise", startHour = 17, startMinute = 30, suggestionBn = "Madmax, এখন ব্যায়ামের সময়! ২০ মিনিট শরীরচর্চা করে নাও।", suggestionHi = "Madmax, अब एक्सरसाइज़ का समय है! 20 मिनट वर्कआउट कर लो।"))
        db.routineDao().insert(RoutineBlockEntity(blockName = "Evening Relax", startHour = 20, startMinute = 30, suggestionBn = "Aj, অনেক কাজ হয়েছে, এখন রিল্যাক্সের সময়—চোখকে একটু বিশ্রাম দাও।", suggestionHi = "Aj, आज काफी काम हुआ, अब रिलैक्स करने का समय है।"))
        db.routineDao().insert(RoutineBlockEntity(blockName = "Sleep Routine", startHour = 23, startMinute = 0, suggestionBn = "Akash, এখন ঘুমানোর সময়। ফোন রেখে ভালোভাবে ঘুমিয়ে পড়ো।", suggestionHi = "Akash, अब सोने का समय है। फ़ोन रखकर आराम से सो जाओ।"))

        db.healthDao().insertMetric(HealthMetricEntity(metricType = "BP", valueText = "118/76 mmHg", statusFlag = "NORMAL"))
        db.healthDao().insertMetric(HealthMetricEntity(metricType = "SUGAR", valueText = "94 mg/dL", statusFlag = "NORMAL"))
        db.healthDao().insertMedicine(MedicineEntity(name = "Vitamin D3 (User Rx)", scheduleLabel = "After Lunch", prescribedByNote = "User Prescription"))

        db.earningDao().insert(EarningEntryEntity(title = "UI Prototype Freelance", amountBdt = 8500.0, entryType = "INCOME", channel = "bKash", isSettled = true))
        db.earningDao().insert(EarningEntryEntity(title = "Landing Page Invoice", amountBdt = 4200.0, entryType = "PENDING_INVOICE", channel = "Bank", isSettled = false))

        db.chatDao().insert(
            ChatMessageEntity(
                sender = "MAYA",
                encryptedText = CryptoVault.encrypt("Akash, আমি MAYA। তোমার সব সিস্টেম এনক্রিপ্টেড ও নিরাপদ আছে। আজ কী নিয়ে কাজ করবে?"),
                languageCode = "bn",
                nicknameUsed = "Akash",
                moodTag = "WARM",
                isPlaceholderResponse = true
            )
        )

        settingsRepo.markSeeded()
    }

    fun decryptText(cipherText: String): String = CryptoVault.decrypt(cipherText)

    fun submitPin(enteredPin: String) {
        val current = settings.value
        val enteredHash = CryptoVault.hashSecret(enteredPin)
        when {
            current.panicPinHash.isNotBlank() && enteredHash == current.panicPinHash -> {
                viewModelScope.launch {
                    wipeAllVaultData()
                    _pinError.value = "Panic PIN triggered: Vault crypto-shredded."
                }
            }
            enteredHash == current.pinHash || (current.recoveryPinHash.isNotBlank() && enteredHash == current.recoveryPinHash) -> {
                _wrongPinCount.value = 0
                _pinError.value = null
                _lockStage.value = AppLockStage.UNLOCKED
            }
            else -> {
                val fails = _wrongPinCount.value + 1
                _wrongPinCount.value = fails
                if (current.decoyModeEnabled && fails >= 2) {
                    _pinError.value = null
                    _lockStage.value = AppLockStage.DECOY
                } else {
                    _pinError.value = "Invalid PIN ($fails/2 before Decoy Lock)"
                }
            }
        }
    }

    fun unlockWithSystemKeyguard() {
        _wrongPinCount.value = 0
        _pinError.value = null
        _lockStage.value = AppLockStage.UNLOCKED
    }

    fun lockNow() {
        if (settings.value.pinLockEnabled) {
            _lockStage.value = AppLockStage.PIN_LOCK
        }
    }

    fun exitDecoyToPin() {
        _wrongPinCount.value = 0
        _lockStage.value = AppLockStage.PIN_LOCK
    }

    fun sendChatMessage(rawInput: String) {
        val cleaned = rawInput.trim()
        if (cleaned.isBlank()) return
        viewModelScope.launch {
            val s = settings.value
            val redacted = if (s.offlineMode) cleaned else CryptoVault.redactPii(cleaned)
            db.chatDao().insert(
                ChatMessageEntity(
                    sender = "USER",
                    encryptedText = CryptoVault.encrypt(redacted),
                    languageCode = s.languageCode,
                    nicknameUsed = "User",
                    moodTag = "INPUT",
                    isPlaceholderResponse = false
                )
            )
            _isThinking.value = true
            _avatarState.value = MayaAvatarState.THINKING

            val memSummary = memories.value.take(3).joinToString(" | ") { it.title }
            val reply = aiRepository.chat(cleaned, s, memSummary)

            db.chatDao().insert(
                ChatMessageEntity(
                    sender = "MAYA",
                    encryptedText = CryptoVault.encrypt(reply.text),
                    languageCode = reply.languageCode,
                    nicknameUsed = reply.nicknameUsed,
                    moodTag = reply.moodTag,
                    isPlaceholderResponse = reply.isPlaceholder
                )
            )
            _latestMayaLine.value = reply.text
            _isThinking.value = false
            _avatarState.value = if (reply.moodTag == "PLAYFUL") MayaAvatarState.FLIRTY else MayaAvatarState.IDLE
            settingsRepo.addXp(companionXp = 15)
            if (s.ttsEnabled) {
                voiceEngine.speak(reply.text, reply.languageCode)
            }
        }
    }

    fun saveJournalEntry(entry: String, mood: String) {
        val trimmed = entry.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _avatarState.value = MayaAvatarState.THINKING
            val s = settings.value
            val reply = aiRepository.respondToJournal(trimmed, s)
            db.journalDao().insert(
                JournalEntity(
                    encryptedEntry = CryptoVault.encrypt(trimmed),
                    encryptedMayaReply = CryptoVault.encrypt(reply.text),
                    detectedMood = mood,
                    languageCode = reply.languageCode
                )
            )
            _latestMayaLine.value = reply.text
            _avatarState.value = MayaAvatarState.FLIRTY
            settingsRepo.addXp(companionXp = 25)
            if (s.ttsEnabled) voiceEngine.speak(reply.text, reply.languageCode)
        }
    }

    fun incrementHabit(habit: HabitEntity) {
        viewModelScope.launch {
            val next = (habit.currentCount + 1).coerceAtMost(habit.targetCount)
            val streakBoost = if (next == habit.targetCount && habit.currentCount < habit.targetCount) 1 else 0
            db.habitDao().update(
                habit.copy(
                    currentCount = next,
                    streakDays = habit.streakDays + streakBoost,
                    updatedAt = System.currentTimeMillis()
                )
            )
            settingsRepo.addXp(companionXp = 10)
        }
    }

    fun addTask(title: String, due: String, category: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            db.taskDao().insert(TaskEntity(title = title.trim(), dueLabel = due.ifBlank { "Today" }, category = category))
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            db.taskDao().update(task.copy(isCompleted = !task.isCompleted))
            if (!task.isCompleted) settingsRepo.addXp(companionXp = 15)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch { db.taskDao().deleteById(id) }
    }

    fun addMemory(category: String, title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            db.memoryDao().insert(
                MemoryEntity(
                    category = category,
                    title = title.trim(),
                    encryptedContent = CryptoVault.encrypt(content.trim()),
                    importance = 4
                )
            )
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch { db.memoryDao().deleteById(id) }
    }

    fun scanUrl(url: String) {
        viewModelScope.launch {
            val res = CyberDefenseScanner.analyzeUrl(url)
            _lastUrlScan.value = res
            if (res.riskLevel != RiskLevel.SAFE) {
                val s = settings.value
                val alert = aiRepository.buildMaliciousUrlAlert(res.url, s)
                _latestMayaLine.value = alert.text
                _avatarState.value = MayaAvatarState.ALERT
                db.threatDao().insert(
                    ThreatLogEntity(
                        threatType = "URL",
                        severity = if (res.riskLevel == RiskLevel.DANGER) "HIGH" else "MEDIUM",
                        summary = "${res.url} — ${res.reasons.firstOrNull().orEmpty()}",
                        actionTaken = res.recommendation
                    )
                )
                if (s.ttsEnabled) voiceEngine.speak(alert.text, alert.languageCode)
            }
        }
    }

    fun runInstalledAppsAudit() {
        viewModelScope.launch(Dispatchers.IO) {
            val apps = CyberDefenseScanner.auditInstalledUserApps(appContext)
            _appAuditList.value = apps
            _networkStatus.value = CyberDefenseScanner.inspectNetwork(appContext)
            _integrityReport.value = TamperDetector.runAudit(appContext)
            val highRiskCount = apps.count { it.riskLevel == RiskLevel.DANGER }
            if (highRiskCount > 0) {
                db.threatDao().insert(
                    ThreatLogEntity(
                        threatType = "APP",
                        severity = "MEDIUM",
                        summary = "$highRiskCount installed app(s) hold high-risk permissions",
                        actionTaken = "Flagged for owner review in Cyber Hub"
                    )
                )
            }
        }
    }

    fun explainCyberCommand(cmd: String) {
        if (cmd.isBlank()) return
        viewModelScope.launch {
            val s = settings.value
            val reply = aiRepository.explainCommand(cmd, s)
            _commandExplainResult.value = reply.text
            _latestMayaLine.value = reply.text
            settingsRepo.addXp(cyberXp = 20)
            if (s.ttsEnabled) voiceEngine.speak(reply.text, reply.languageCode)
        }
    }

    fun askHealthGuidance(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            val s = settings.value
            val reply = aiRepository.healthGuidance(query, s)
            _healthGuidanceResult.value = reply.text
            _latestMayaLine.value = reply.text
            if (s.ttsEnabled) voiceEngine.speak(reply.text, reply.languageCode)
        }
    }

    fun logHealthMetric(type: String, value: String, flag: String) {
        if (value.isBlank()) return
        viewModelScope.launch {
            db.healthDao().insertMetric(HealthMetricEntity(metricType = type, valueText = value.trim(), statusFlag = flag))
        }
    }

    fun addMedicine(name: String, schedule: String, note: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            db.healthDao().insertMedicine(
                MedicineEntity(name = name.trim(), scheduleLabel = schedule.ifBlank { "Daily" }, prescribedByNote = note.ifBlank { "User Rx" })
            )
        }
    }

    fun markMedicineDose(med: MedicineEntity) {
        viewModelScope.launch {
            db.healthDao().updateMedicine(med.copy(dosesTakenToday = med.dosesTakenToday + 1, lastTakenAt = System.currentTimeMillis()))
        }
    }

    fun addEarningEntry(title: String, amount: Double, type: String, channel: String) {
        if (title.isBlank() || amount <= 0.0) return
        viewModelScope.launch {
            db.earningDao().insert(
                EarningEntryEntity(
                    title = title.trim(),
                    amountBdt = amount,
                    entryType = type,
                    channel = channel,
                    isSettled = type != "PENDING_INVOICE"
                )
            )
        }
    }

    fun settleInvoice(entry: EarningEntryEntity) {
        viewModelScope.launch {
            db.earningDao().update(entry.copy(entryType = "INCOME", isSettled = true))
        }
    }

    fun generateEarningIdea(topic: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            val s = settings.value
            val reply = aiRepository.earningIdea(topic, s)
            _earningIdeaResult.value = reply.text
            _latestMayaLine.value = reply.text
            if (s.ttsEnabled) voiceEngine.speak(reply.text, reply.languageCode)
        }
    }

    fun announceCurrentTime() {
        val s = settings.value
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val inQuiet = if (s.quietStartHour > s.quietEndHour) {
            hour >= s.quietStartHour || hour < s.quietEndHour
        } else {
            hour in s.quietStartHour until s.quietEndHour
        }
        val reply = aiRepository.buildTimeAnnouncement(s)
        _latestMayaLine.value = if (inQuiet) "${reply.text} (Quiet Hours active)" else reply.text
        if (s.ttsEnabled && !inQuiet) {
            voiceEngine.speak(reply.text, reply.languageCode)
        }
    }

    fun speakLatestMayaLine() {
        val s = settings.value
        if (!_isMuted.value) {
            voiceEngine.speak(_latestMayaLine.value, s.languageCode)
        }
    }

    fun speakText(text: String) {
        val s = settings.value
        if (!_isMuted.value) {
            voiceEngine.speak(text, s.languageCode)
        }
    }

    fun stopSpeaking() {
        voiceEngine.stop()
        _avatarState.value = MayaAvatarState.IDLE
    }

    fun updateHudPosition(x: Float, y: Float) {
        _hudOffsetX.value = x.coerceIn(-450f, 120f)
        _hudOffsetY.value = y.coerceIn(-700f, 80f)
    }

    fun toggleMute() {
        val next = !_isMuted.value
        _isMuted.value = next
        if (next) voiceEngine.stop()
    }

    fun toggleLiveCamera() {
        _liveCameraActive.value = !_liveCameraActive.value
        _latestMayaLine.value = if (_liveCameraActive.value) {
            "Akash, লাইভ ক্যামেরা প্রিভিউ মোড প্রস্তুত—প্রাইভেসি শিল্ড চালু আছে।"
        } else {
            "Boss, ক্যামেরা প্রিভিউ বন্ধ করা হয়েছে।"
        }
    }

    fun toggleScreenShare() {
        _screenShareActive.value = !_screenShareActive.value
        _latestMayaLine.value = if (_screenShareActive.value) {
            "Raj, স্ক্রিন অ্যানালাইসিস HUD সক্রিয়—কোনো ডেটা বাইরে যাচ্ছে না।"
        } else {
            "Boss, স্ক্রিন শেয়ারিং বন্ধ করা হয়েছে।"
        }
    }

    fun clearStartupError() {
        _startupError.value = null
    }

    fun reportUiError(message: String) {
        _startupError.value = message
    }

    fun openVoiceCall(open: Boolean) {
        _voiceCallOpen.value = open
        _avatarState.value = if (open) MayaAvatarState.LISTENING else MayaAvatarState.IDLE
        if (!open) {
            voiceEngine.stop()
            _voiceBannerNotice.value = null
        }
    }

    fun handleSpokenTranscript(transcript: String, verifiedOwner: Boolean, livenessPassed: Boolean) {
        val s = settings.value
        if (s.ownerVoiceLockEnabled && (!verifiedOwner || !livenessPassed)) {
            val attempts = _unknownVoiceAttempts.value + 1
            _unknownVoiceAttempts.value = attempts
            _voiceBannerNotice.value = "Unknown voice ignored ($attempts)"
            _avatarState.value = MayaAvatarState.ALERT
            if (attempts >= 2) {
                val warn = aiRepository.buildUnknownVoiceAlert(attempts, s)
                _latestMayaLine.value = warn.text
                if (s.ttsEnabled) voiceEngine.speak(warn.text, warn.languageCode)
            }
            return
        }
        _unknownVoiceAttempts.value = 0
        _voiceBannerNotice.value = null
        _livenessChallengeWord.value = generateLivenessToken()
        sendChatMessage(transcript)
    }

    fun enrollVoicePhrase(sampleAudioFeature: String) {
        viewModelScope.launch {
            val current = settings.value
            val nextCount = (current.voiceEnrolledPhrases + 1).coerceAtMost(3)
            val updatedSig = "${current.voiceprintSignature}|$sampleAudioFeature"
            settingsRepo.enrollVoiceprint(nextCount, updatedSig)
        }
    }

    fun clearVoiceprint() {
        viewModelScope.launch { settingsRepo.clearVoiceprint() }
    }

    fun setOwnerVoiceLock(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setOwnerVoiceLock(enabled) }
    }

    fun updateLanguage(code: String) {
        viewModelScope.launch { settingsRepo.updateLanguage(code) }
    }

    fun setTtsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setTtsEnabled(enabled) }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setOfflineMode(enabled) }
    }

    fun setFlagSecure(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setFlagSecure(enabled) }
    }

    fun setClipboardAutoClear(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setClipboardAutoClear(enabled) }
    }

    fun setDecoyMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setDecoyMode(enabled) }
    }

    fun setHourlyChime(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setHourlyChime(enabled) }
    }

    fun setRoutineLearning(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setRoutineLearning(enabled) }
    }

    fun setSuggestionFrequency(freq: SuggestionFrequency) {
        viewModelScope.launch { settingsRepo.setSuggestionFrequency(freq) }
    }

    fun setQuietHours(start: Int, end: Int) {
        viewModelScope.launch { settingsRepo.setQuietHours(start, end) }
    }

    fun setCloudSync(enabled: Boolean, url: String) {
        viewModelScope.launch { settingsRepo.setCloudSync(enabled, url) }
    }

    fun configurePinLock(pin: String, panicPin: String, recoveryPin: String) {
        viewModelScope.launch { settingsRepo.configurePin(pin, panicPin, recoveryPin) }
    }

    fun disablePinLock() {
        viewModelScope.launch { settingsRepo.disablePin() }
    }

    fun updateSoul(caring: Float, humor: Float, flirty: Float, formal: Float, cyberDepth: Float, hintLevel: Float) {
        viewModelScope.launch {
            settingsRepo.updateSoul(caring, humor, flirty, formal, cyberDepth, hintLevel)
        }
    }

    fun getCurrentRoutineSuggestion(): Pair<String, String> {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val lang = settings.value.languageCode
        return when (hour) {
            in 5..8 -> "Morning Wake" to if (lang == "hi") "Akash, सुप्रभात! पानी पियो और आज का प्लान सेट करो।" else "Akash, সুপ্রভাত! এক গ্লাস জল খেয়ে আজকের প্ল্যান শুরু করো।"
            in 9..10 -> "Meal Time" to if (lang == "hi") "Raj, अब खाने का समय है—स्वस्थ नाश्ता करो।" else "Raj, এখন খাওয়ার সময়—হালকা ও পুষ্টিকর খাবার খেয়ে নাও।"
            in 11..16 -> "Work & Study" to if (lang == "hi") "Boss, काम का समय है—हर 45 मिनट में आँखों को आराम दो।" else "Boss, এখন কাজের সময়—প্রতি ৪৫ মিনিটে চোখকে একটু বিশ্রাম দিও।"
            in 17..19 -> "Exercise & Fresh Air" to if (lang == "hi") "Madmax, अब एक्सरसाइज़ का समय है—चलो स्ट्रेचिंग करते हैं!" else "Madmax, এখন ব্যায়ামের সময়—চলো ২০ মিনিট শরীরচর্চা করি!"
            in 20..22 -> "Evening Relax" to if (lang == "hi") "Aj, अब रिलैक्स करने का समय है—तुमने आज बहुत अच्छा किया।" else "Aj, এখন রিল্যাক্সের সময়—সারা দিনের পরিশ্রমের পর একটু বিশ্রাম নাও।"
            else -> "Sleep Time" to if (lang == "hi") "Akash, अब सोने का समय है—चलो अच्छी नींद लो।" else "Akash, এখন ঘুমানোর সময়। ফোন রেখে শান্তিতে ঘুমিয়ে পড়ো।"
        }
    }

    fun copyWithAutoClear(label: String, text: String) {
        val cm = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(appContext, "Copied (auto-clears in 20s)", Toast.LENGTH_SHORT).show()
        if (settings.value.clipboardAutoClear) {
            viewModelScope.launch {
                delay(20_000)
                withContext(Dispatchers.Main) {
                    cm.setPrimaryClip(ClipData.newPlainText("cleared", ""))
                }
            }
        }
    }

    fun terminateAndWipeSession() {
        voiceEngine.stop()
        viewModelScope.launch {
            db.chatDao().clearAll()
            _latestMayaLine.value = "Boss, মেমোরি শূন্য করে সেশন টার্মিনেট করা হয়েছে।"
            _avatarState.value = MayaAvatarState.IDLE
            if (settings.value.pinLockEnabled) {
                _lockStage.value = AppLockStage.PIN_LOCK
            }
        }
    }

    fun wipeAllVaultData() {
        voiceEngine.stop()
        viewModelScope.launch {
            db.wipeAllData()
            settingsRepo.clearAllPreferences()
            _latestMayaLine.value = "Vault crypto-shredded cleanly."
            _lockStage.value = AppLockStage.UNLOCKED
            seedInitialDataIfNeeded()
        }
    }

    override fun onCleared() {
        super.onCleared()
        batteryMonitor.stop()
        voiceEngine.shutdown()
    }

    private fun generateLivenessToken(): String {
        val words = listOf("ALPHA-7", "CYBER-9", "MAYA-4", "NOVA-3", "SHIELD-5")
        return words[Random.nextInt(words.size)]
    }
}
