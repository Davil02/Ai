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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Terminal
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MayaSettings
import com.example.data.local.ThreatLogEntity
import com.example.security.AppAuditItem
import com.example.security.IntegrityReport
import com.example.security.NetworkStatusSummary
import com.example.security.RiskLevel
import com.example.security.UrlScanResult
import com.example.ui.components.HudGlassCard
import com.example.ui.components.HudSectionHeader
import com.example.ui.components.HudStatusPill
import com.example.ui.theme.MayaBgVoid
import com.example.ui.theme.MayaCyan
import com.example.ui.theme.MayaNeonGreen
import com.example.ui.theme.MayaOrange
import com.example.ui.theme.MayaRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CyberHubScreen(
    settings: MayaSettings,
    integrity: IntegrityReport,
    networkStatus: NetworkStatusSummary,
    lastUrlScan: UrlScanResult?,
    appAuditList: List<AppAuditItem>,
    threatLogs: List<ThreatLogEntity>,
    commandExplainResult: String?,
    onScanUrl: (String) -> Unit,
    onRunAppAudit: () -> Unit,
    onPanicLock: () -> Unit,
    onExplainCommand: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Defense Shield", "Cyber Mentor")

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MayaBgVoid.copy(alpha = 0.85f),
            contentColor = MayaCyan
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("cyber_tab_$idx")
                )
            }
        }

        if (selectedTab == 0) {
            DefenseShieldTab(
                integrity = integrity,
                networkStatus = networkStatus,
                lastUrlScan = lastUrlScan,
                appAuditList = appAuditList,
                threatLogs = threatLogs,
                onScanUrl = onScanUrl,
                onRunAppAudit = onRunAppAudit,
                onPanicLock = onPanicLock
            )
        } else {
            CyberMentorTab(
                settings = settings,
                commandExplainResult = commandExplainResult,
                onExplainCommand = onExplainCommand
            )
        }
    }
}

@Composable
private fun DefenseShieldTab(
    integrity: IntegrityReport,
    networkStatus: NetworkStatusSummary,
    lastUrlScan: UrlScanResult?,
    appAuditList: List<AppAuditItem>,
    threatLogs: List<ThreatLogEntity>,
    onScanUrl: (String) -> Unit,
    onRunAppAudit: () -> Unit,
    onPanicLock: () -> Unit
) {
    var urlInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HudGlassCard(accentColor = if (integrity.isTampered) MayaRed else MayaNeonGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudSectionHeader(
                        title = "Bodyguard Shield • ${integrity.score}%",
                        subtitle = "Honest Note: App-level bodyguard layer, not a full kernel antivirus.",
                        accentColor = if (integrity.isTampered) MayaRed else MayaNeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onPanicLock,
                        border = BorderStroke(1.dp, MayaRed.copy(alpha = 0.8f)),
                        modifier = Modifier.testTag("cyber_panic_lock_btn")
                    ) {
                        Text("Panic Lock", color = MayaRed)
                    }
                }
                integrity.findings.forEach { finding ->
                    Text("• $finding", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    text = "Network: ${networkStatus.transport} • DNS: ${networkStatus.dnsPrivateMode}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MayaCyan
                )
            }
        }

        // Malicious Site & Phishing URL Scanner
        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(
                    title = "Phishing & Malicious URL Guard",
                    subtitle = "Checks HTTP/TLS, punycode homographs, raw IPs & clone keywords",
                    accentColor = MayaCyan
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Paste URL to inspect before opening") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cyber_url_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onScanUrl(urlInput) },
                        enabled = urlInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cyber_scan_url_btn")
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Inspect URL")
                    }
                    OutlinedButton(
                        onClick = {
                            urlInput = "http://bkash-bonus-verify.xyz/otp-confirm"
                            onScanUrl(urlInput)
                        },
                        border = BorderStroke(1.dp, MayaOrange.copy(alpha = 0.6f))
                    ) {
                        Text("Test Scam", color = MayaOrange)
                    }
                }

                if (lastUrlScan != null) {
                    val color = when (lastUrlScan.riskLevel) {
                        RiskLevel.SAFE -> MayaNeonGreen
                        RiskLevel.CAUTION -> MayaOrange
                        RiskLevel.DANGER -> MayaRed
                    }
                    Spacer(Modifier.height(4.dp))
                    HudStatusPill(label = "${lastUrlScan.riskLevel.name} • SCORE ${lastUrlScan.score}", accentColor = color, pulsing = false)
                    Text(lastUrlScan.recommendation, style = MaterialTheme.typography.bodyMedium, color = color, fontWeight = FontWeight.SemiBold)
                    lastUrlScan.reasons.forEach { reason ->
                        Text("• $reason", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        // Installed App Permission & Sideload Auditor
        item {
            HudGlassCard(accentColor = MayaOrange) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudSectionHeader(
                        title = "App Permission Auditor",
                        subtitle = "Flags SMS/Accessibility/Overlay & unknown-source apps",
                        accentColor = MayaOrange,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onRunAppAudit,
                        colors = ButtonDefaults.buttonColors(containerColor = MayaOrange, contentColor = MayaBgVoid),
                        modifier = Modifier.testTag("cyber_audit_apps_btn")
                    ) {
                        Icon(Icons.Default.Radar, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Scan")
                    }
                }

                if (appAuditList.isEmpty()) {
                    Text(
                        text = "Tap Scan to inspect installed user apps for risky permissions.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    appAuditList.take(8).forEach { app ->
                        val color = when (app.riskLevel) {
                            RiskLevel.SAFE -> MayaNeonGreen
                            RiskLevel.CAUTION -> MayaOrange
                            RiskLevel.DANGER -> MayaRed
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.appName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    "${app.installerSource} • ${app.riskyPermissions.joinToString()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            HudStatusPill(label = app.riskLevel.name, accentColor = color, pulsing = false)
                        }
                    }
                }
            }
        }

        // Security Threat Log
        item {
            HudGlassCard(accentColor = MayaRed) {
                HudSectionHeader(title = "Security Threat Log (${threatLogs.size})", accentColor = MayaRed)
                if (threatLogs.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.GppGood, contentDescription = null, tint = MayaNeonGreen)
                        Text("No active threats recorded.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        items(threatLogs.take(10), key = { it.id }) { log ->
            HudGlassCard(accentColor = if (log.severity == "HIGH") MayaRed else MayaOrange, contentPadding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MayaRed, modifier = Modifier.size(16.dp))
                    Text("${log.threatType} • ${log.severity}", style = MaterialTheme.typography.labelLarge, color = MayaRed)
                }
                Text(log.summary, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(log.actionTaken, style = MaterialTheme.typography.bodyMedium, color = MayaCyan)
            }
        }
    }
}

@Composable
private fun CyberMentorTab(
    settings: MayaSettings,
    commandExplainResult: String?,
    onExplainCommand: (String) -> Unit
) {
    var commandInput by remember { mutableStateOf("nmap -sV localhost") }
    var activeLab by remember { mutableStateOf("TryHackMe") }

    val labs = listOf(
        "TryHackMe" to "Pre-Security & Complete Beginner: Network Fundamentals + Linux Basics.",
        "HackTheBox" to "Starting Point Tier 0: Enumeration, Telnet, FTP, and SMB safe labs.",
        "OverTheWire" to "Bandit Level 0–15: SSH keys, pipes, grep, permissions, and file forensics.",
        "PortSwigger" to "Web Security Academy: SQLi, XSS, CSRF, and Burp Suite Proxy lab."
    )

    val localSetups = listOf(
        "DVWA (Damn Vulnerable Web App)" to "Run locally in Docker on 127.0.0.1:8080 for OWASP Top 10 practice.",
        "OWASP Juice Shop" to "Modern intentionally insecure web app on localhost for Burp Suite training.",
        "Wireshark & tcpdump" to "Inspect your own Wi-Fi/localhost packets to spot cleartext leaks.",
        "Termux Linux Basics" to "Practice dig, curl -I, ssh-keygen, and openssl cert checks safely."
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HudGlassCard(accentColor = MayaNeonGreen) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudSectionHeader(
                        title = "Ethical Hacker Path • LV ${settings.hackerLevel}",
                        subtitle = "Legal Labs & Defense Only • ${settings.hackerXp} XP",
                        accentColor = MayaNeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                    HudStatusPill(label = "ETHICS LOCKED", accentColor = MayaNeonGreen, pulsing = false)
                }
                Text(
                    text = "Strict Ethics Policy: Maya refuses unauthorized scanning/hacking of external accounts or networks and guides you in legal sandboxes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Command Explainer
        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(
                    title = "Command Explainer (Bangla / Hindi)",
                    subtitle = "Learn nmap, dig, curl, tcpdump step by step",
                    accentColor = MayaCyan
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("nmap -sV", "dig example.com", "curl -I", "tcpdump").forEach { preset ->
                        FilterChip(
                            selected = commandInput.startsWith(preset.substringBefore(" ")),
                            onClick = { commandInput = preset },
                            label = { Text(preset.substringBefore(" ")) }
                        )
                    }
                }
                OutlinedTextField(
                    value = commandInput,
                    onValueChange = { commandInput = it },
                    label = { Text("Enter security command") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mentor_command_input")
                )
                Button(
                    onClick = { onExplainCommand(commandInput) },
                    enabled = commandInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = MayaCyan, contentColor = MayaBgVoid),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mentor_explain_btn")
                ) {
                    Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Explain Command (+20 Hacker XP)")
                }

                if (!commandExplainResult.isNullOrBlank()) {
                    Text(
                        text = commandExplainResult,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MayaNeonGreen
                    )
                }
            }
        }

        // Daily Learning Path
        item {
            HudGlassCard(accentColor = MayaOrange) {
                HudSectionHeader(title = "Authorized Lab Challenges", accentColor = MayaOrange)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    labs.forEach { (name, _) ->
                        FilterChip(
                            selected = activeLab == name,
                            onClick = { activeLab = name },
                            label = { Text(name) }
                        )
                    }
                }
                val selectedDesc = labs.firstOrNull { it.first == activeLab }?.second.orEmpty()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.School, contentDescription = null, tint = MayaOrange)
                    Text(selectedDesc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Local Lab Setup Guides
        item {
            HudGlassCard(accentColor = MayaCyan) {
                HudSectionHeader(title = "Own-Machine Lab Setup Guides", accentColor = MayaCyan)
                localSetups.forEach { (title, guide) ->
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 3.dp)
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = null, tint = MayaCyan, modifier = Modifier.size(18.dp))
                        Column {
                            Text(title, style = MaterialTheme.typography.titleMedium, color = MayaCyan)
                            Text(guide, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
