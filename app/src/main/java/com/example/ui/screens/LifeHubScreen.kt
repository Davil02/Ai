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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.EarningEntryEntity
import com.example.data.local.HealthMetricEntity
import com.example.data.local.MedicineEntity
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudStatusPill
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaPink
import com.example.ui.theme.MayaRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifeHubScreen(
    healthMetrics: List<HealthMetricEntity>,
    medicines: List<MedicineEntity>,
    healthGuidanceResult: String?,
    earnings: List<EarningEntryEntity>,
    earningIdeaResult: String?,
    onAskHealthGuidance: (String) -> Unit,
    onLogHealthMetric: (String, String, String) -> Unit,
    onAddMedicine: (String, String, String) -> Unit,
    onMarkMedicineDose: (MedicineEntity) -> Unit,
    onAddEarningEntry: (String, Double, String, String) -> Unit,
    onSettleInvoice: (EarningEntryEntity) -> Unit,
    onGenerateEarningIdea: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Health Support", "Legal Earning")

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MayaBgVoid.copy(alpha = 0.85f),
            contentColor = MayaNeonGreen
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("life_tab_$idx")
                )
            }
        }

        if (selectedTab == 0) {
            HealthSupportTab(
                healthMetrics = healthMetrics,
                medicines = medicines,
                healthGuidanceResult = healthGuidanceResult,
                onAskHealthGuidance = onAskHealthGuidance,
                onLogHealthMetric = onLogHealthMetric,
                onAddMedicine = onAddMedicine,
                onMarkMedicineDose = onMarkMedicineDose
            )
        } else {
            LegalEarningTab(
                earnings = earnings,
                earningIdeaResult = earningIdeaResult,
                onAddEarningEntry = onAddEarningEntry,
                onSettleInvoice = onSettleInvoice,
                onGenerateEarningIdea = onGenerateEarningIdea
            )
        }
    }
}

@Composable
private fun HealthSupportTab(
    healthMetrics: List<HealthMetricEntity>,
    medicines: List<MedicineEntity>,
    healthGuidanceResult: String?,
    onAskHealthGuidance: (String) -> Unit,
    onLogHealthMetric: (String, String, String) -> Unit,
    onAddMedicine: (String, String, String) -> Unit,
    onMarkMedicineDose: (MedicineEntity) -> Unit
) {
    var symptomInput by remember { mutableStateOf("") }
    var metricType by remember { mutableStateOf("BP") }
    var metricValue by remember { mutableStateOf("") }
    var medName by remember { mutableStateOf("") }
    var medSchedule by remember { mutableStateOf("After Meal") }
    var breathingActive by remember { mutableStateOf(false) }
    var breathPhase by remember { mutableStateOf("Ready • 4-4-4 Calm Breathing") }

    LaunchedEffect(breathingActive) {
        if (breathingActive) {
            val phases = listOf("Inhale slowly (4s)...", "Hold gently (4s)...", "Exhale softly (4s)...")
            var idx = 0
            while (breathingActive) {
                breathPhase = phases[idx % phases.size]
                delay(4000)
                idx++
            }
        } else {
            breathPhase = "Ready • 4-4-4 Calm Breathing"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mandatory Medical Disclaimer
        item {
            HudGlassCard(accentColor = MayaRed) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.LocalHospital, contentDescription = null, tint = MayaRed)
                    Text("DOCTOR-SUPPORT ONLY (NOT A DOCTOR)", style = MaterialTheme.typography.titleMedium, color = MayaRed, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "আমি AI, ডাক্তার নই। জরুরি অবস্থায় দ্রুত ডাক্তারের কাছে যাও।",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Emergency Red Flags (chest pain, breathing trouble, severe bleeding, sudden numbness): call local emergency services or visit a hospital immediately.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Symptom Guidance
        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(
                    title = "Symptom & Report Helper",
                    subtitle = "No diagnosis or prescriptions — helps prepare for doctor visits",
                    accentColor = MayaCyan
                )
                OutlinedTextField(
                    value = symptomInput,
                    onValueChange = { symptomInput = it },
                    label = { Text("Describe symptom or medical term") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onAskHealthGuidance(symptomInput) },
                    enabled = symptomInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Get Safe Guidance")
                }
                if (!healthGuidanceResult.isNullOrBlank()) {
                    Text(healthGuidanceResult, style = MaterialTheme.typography.bodyLarge, color = MayaNeonGreen)
                }
            }
        }

        // Mental Wellness Breathing Exercise
        item {
            HudGlassCard(accentColor = MayaPink) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = MayaPink)
                        Column {
                            Text("Calm Breathing Assistant", style = MaterialTheme.typography.titleMedium, color = MayaPink)
                            Text(breathPhase, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    OutlinedButton(
                        onClick = { breathingActive = !breathingActive },
                        border = BorderStroke(1.dp, MayaPink.copy(alpha = 0.7f))
                    ) {
                        Text(if (breathingActive) "Stop" else "Start", color = MayaPink)
                    }
                }
            }
        }

        // Vitals Logger
        item {
            HudGlassCard(accentColor = MayaNeonGreen) {
                HudSectionHeader(title = "Health Vitals Tracker", accentColor = MayaNeonGreen)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("BP", "SUGAR", "WEIGHT", "SLEEP").forEach { type ->
                        FilterChip(
                            selected = metricType == type,
                            onClick = { metricType = type },
                            label = { Text(type) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = metricValue,
                        onValueChange = { metricValue = it },
                        label = { Text("Reading (e.g. 120/80)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onLogHealthMetric(metricType, metricValue, "NORMAL")
                            metricValue = ""
                        },
                        enabled = metricValue.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MayaNeonGreen, contentColor = MayaBgVoid)
                    ) {
                        Text("Log")
                    }
                }
                healthMetrics.take(4).forEach { m ->
                    Text(
                        text = "• ${m.metricType}: ${m.valueText} (${m.statusFlag})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // User's Own Prescription Medicine Reminders
        item {
            HudGlassCard(accentColor = MayaOrange) {
                HudSectionHeader(
                    title = "My Prescription Reminders",
                    subtitle = "Logs doses from your own doctor's prescription only",
                    accentColor = MayaOrange
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = medName,
                        onValueChange = { medName = it },
                        label = { Text("Medicine name (from Rx)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = medSchedule,
                        onValueChange = { medSchedule = it },
                        label = { Text("Time") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                Button(
                    onClick = {
                        onAddMedicine(medName, medSchedule, "User Prescription")
                        medName = ""
                    },
                    enabled = medName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MayaOrange, contentColor = MayaBgVoid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Medication, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Prescribed Medicine")
                }
            }
        }

        items(medicines, key = { it.id }) { med ->
            HudGlassCard(accentColor = MayaCyan, contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(med.name, style = MaterialTheme.typography.titleMedium, color = MayaCyan)
                        Text("${med.scheduleLabel} • Taken today: ${med.dosesTakenToday}", style = MaterialTheme.typography.bodyMedium)
                    }
                    OutlinedButton(onClick = { onMarkMedicineDose(med) }) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MayaNeonGreen, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Mark Dose", color = MayaNeonGreen)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegalEarningTab(
    earnings: List<EarningEntryEntity>,
    earningIdeaResult: String?,
    onAddEarningEntry: (String, Double, String, String) -> Unit,
    onSettleInvoice: (EarningEntryEntity) -> Unit,
    onGenerateEarningIdea: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var entryType by remember { mutableStateOf("INCOME") }
    var channel by remember { mutableStateOf("bKash") }
    var skillTopic by remember { mutableStateOf("Android / UI Freelancing") }

    val totalIncome = earnings.filter { it.entryType == "INCOME" }.sumOf { it.amountBdt }
    val totalExpense = earnings.filter { it.entryType == "EXPENSE" }.sumOf { it.amountBdt }
    val totalPending = earnings.filter { it.entryType == "PENDING_INVOICE" && !it.isSettled }.sumOf { it.amountBdt }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Strict Safety Banner
        item {
            HudGlassCard(accentColor = MayaOrange) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MayaOrange)
                    Text("MANUAL TRACKER ONLY — NO AUTO-PAYMENTS", style = MaterialTheme.typography.titleMedium, color = MayaOrange, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Maya never connects to bKash/Nagad APIs, never auto-sends money, and never asks for your PIN or OTP.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Balance Summary
        item {
            HudGlassCard(accentColor = MayaNeonGreen) {
                HudSectionHeader(title = "Manual Earnings & Budget Summary", accentColor = MayaNeonGreen)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("INCOME", style = MaterialTheme.typography.labelSmall, color = MayaNeonGreen)
                        Text("৳${totalIncome.toInt()}", style = MaterialTheme.typography.titleLarge, color = MayaNeonGreen)
                    }
                    Column {
                        Text("EXPENSE", style = MaterialTheme.typography.labelSmall, color = MayaRed)
                        Text("৳${totalExpense.toInt()}", style = MaterialTheme.typography.titleLarge, color = MayaRed)
                    }
                    Column {
                        Text("PENDING", style = MaterialTheme.typography.labelSmall, color = MayaOrange)
                        Text("৳${totalPending.toInt()}", style = MaterialTheme.typography.titleLarge, color = MayaOrange)
                    }
                }
            }
        }

        // Legal Earning / Gig Idea Generator
        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(
                    title = "Gig, Content & Proposal Assistant",
                    subtitle = "Ideas for freelancing, tuition, YouTube/TikTok & local services",
                    accentColor = MayaCyan
                )
                OutlinedTextField(
                    value = skillTopic,
                    onValueChange = { skillTopic = it },
                    label = { Text("Your skill or content niche") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { onGenerateEarningIdea(skillTopic) },
                    enabled = skillTopic.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Draft Legal Earning Plan")
                }
                if (!earningIdeaResult.isNullOrBlank()) {
                    Text(earningIdeaResult, style = MaterialTheme.typography.bodyLarge, color = MayaNeonGreen)
                }
            }
        }

        // Manual Invoice & Expense Entry Form
        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(title = "Log Income / Expense / Pending Invoice", accentColor = MayaCyan)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("INCOME", "EXPENSE", "PENDING_INVOICE").forEach { type ->
                        FilterChip(
                            selected = entryType == type,
                            onClick = { entryType = type },
                            label = { Text(type.replace("_", " ")) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("bKash", "Nagad", "Cash", "Bank").forEach { ch ->
                        FilterChip(
                            selected = channel == ch,
                            onClick = { channel = ch },
                            label = { Text(ch) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Client / Item description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Amount (BDT)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0.0) {
                                onAddEarningEntry(title, amt, entryType, channel)
                                title = ""
                                amountText = ""
                            }
                        },
                        enabled = title.isNotBlank() && (amountText.toDoubleOrNull() ?: 0.0) > 0.0,
                        colors = ButtonDefaults.buttonColors(containerColor = MayaNeonGreen, contentColor = MayaBgVoid)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Record")
                    }
                }
            }
        }

        items(earnings, key = { it.id }) { entry ->
            val accent = when (entry.entryType) {
                "INCOME" -> MayaNeonGreen
                "EXPENSE" -> MayaRed
                else -> MayaOrange
            }
            HudGlassCard(accentColor = accent, contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Column {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text("${entry.channel} • ৳${entry.amountBdt.toInt()}", style = MaterialTheme.typography.bodyMedium, color = accent)
                        }
                    }
                    if (entry.entryType == "PENDING_INVOICE" && !entry.isSettled) {
                        OutlinedButton(onClick = { onSettleInvoice(entry) }) {
                            Text("Mark Paid", color = MayaNeonGreen)
                        }
                    } else {
                        HudStatusPill(label = entry.entryType, accentColor = accent, pulsing = false)
                    }
                }
            }
        }
    }
}
