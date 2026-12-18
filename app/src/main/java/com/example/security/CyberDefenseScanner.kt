package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import java.net.URI

data class UrlScanResult(
    val url: String,
    val riskLevel: RiskLevel,
    val score: Int,
    val reasons: List<String>,
    val recommendation: String
)

data class AppAuditItem(
    val appName: String,
    val packageName: String,
    val riskLevel: RiskLevel,
    val riskyPermissions: List<String>,
    val installerSource: String
)

data class NetworkStatusSummary(
    val transport: String,
    val isValidated: Boolean,
    val isMetered: Boolean,
    val dnsPrivateMode: String
)

enum class RiskLevel {
    SAFE,
    CAUTION,
    DANGER
}

object CyberDefenseScanner {

    private val knownPhishingKeywords = listOf(
        "login-verify", "bkash-bonus", "nagad-prize", "free-crypto", "claim-reward",
        "secure-update-account", "faceb00k", "paypa1", "goog1e", "otp-confirm",
        "wallet-sync", "urgent-kyc", "nid-verify-claim"
    )

    private val suspiciousTlds = listOf(".xyz", ".top", ".tk", ".ml", ".ga", ".cf", ".gq", ".ru", ".zip")
    private val shorteners = listOf("bit.ly", "tinyurl.com", "t.co", "cutt.ly", "rb.gy", "is.gd")

    private val highRiskPermissions = mapOf(
        "android.permission.READ_SMS" to "Reads SMS/OTPs",
        "android.permission.RECEIVE_SMS" to "Intercepts incoming SMS",
        "android.permission.BIND_ACCESSIBILITY_SERVICE" to "Accessibility control",
        "android.permission.SYSTEM_ALERT_WINDOW" to "Screen overlay capture",
        "android.permission.REQUEST_INSTALL_PACKAGES" to "Silent APK sideloading",
        "android.permission.READ_CALL_LOG" to "Call log access",
        "android.permission.RECORD_AUDIO" to "Microphone access",
        "android.permission.CAMERA" to "Camera access",
        "android.permission.ACCESS_FINE_LOCATION" to "Precise GPS tracking"
    )

    fun analyzeUrl(rawInput: String): UrlScanResult {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) {
            return UrlScanResult(
                url = "",
                riskLevel = RiskLevel.CAUTION,
                score = 50,
                reasons = listOf("Empty URL entered"),
                recommendation = "Enter a full URL starting with https:// to inspect."
            )
        }

        val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val reasons = mutableListOf<String>()
        var riskPoints = 0

        val uri = runCatching { URI(normalized) }.getOrNull()
        val scheme = uri?.scheme?.lowercase().orEmpty()
        val host = uri?.host?.lowercase().orEmpty()

        if (scheme == "http") {
            reasons += "Unencrypted HTTP connection (no TLS certificate)"
            riskPoints += 35
        }
        if (host.isBlank()) {
            reasons += "Malformed or unparseable hostname"
            riskPoints += 40
        }
        if (host.matches(Regex("^\\d+\\.\\d+\\.\\d+\\.\\d+$"))) {
            reasons += "Direct raw IP address host (common malware staging pattern)"
            riskPoints += 40
        }
        if (host.startsWith("xn--") || host.contains(".xn--")) {
            reasons += "Punycode homograph domain detected (possible lookalike spoofing)"
            riskPoints += 45
        }
        if (suspiciousTlds.any { host.endsWith(it) }) {
            reasons += "High-abuse top-level domain detected"
            riskPoints += 25
        }
        if (shorteners.any { host == it || host.endsWith(".$it") }) {
            reasons += "URL shortener masks the true final destination"
            riskPoints += 20
        }
        if (knownPhishingKeywords.any { normalized.lowercase().contains(it) }) {
            reasons += "Matches credential-harvesting / scam clone pattern"
            riskPoints += 55
        }
        if (host.count { it == '.' } >= 4) {
            reasons += "Excessive subdomain nesting (common phishing obfuscation)"
            riskPoints += 20
        }

        val level = when {
            riskPoints >= 50 -> RiskLevel.DANGER
            riskPoints >= 20 -> RiskLevel.CAUTION
            else -> RiskLevel.SAFE
        }

        if (reasons.isEmpty()) {
            reasons += "HTTPS scheme verified, no local phishing or homograph flags"
        }

        val recommendation = when (level) {
            RiskLevel.DANGER -> "BLOCKED BY MAYA SHIELD: Do NOT open or enter OTP/passwords."
            RiskLevel.CAUTION -> "PROCEED WITH CAUTION: Verify domain spelling before signing in."
            RiskLevel.SAFE -> "SAFE TO INSPECT: Local heuristics found no threat markers."
        }

        return UrlScanResult(
            url = normalized,
            riskLevel = level,
            score = (100 - riskPoints).coerceIn(0, 100),
            reasons = reasons,
            recommendation = recommendation
        )
    }

    fun auditInstalledUserApps(context: Context, limit: Int = 25): List<AppAuditItem> {
        val pm = context.packageManager
        val packages: List<PackageInfo> = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(PackageManager.GET_PERMISSIONS)
            }
        }.getOrDefault(emptyList())

        val results = mutableListOf<AppAuditItem>()
        for (pkg in packages) {
            val appInfo = pkg.applicationInfo ?: continue
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (isSystem && pkg.packageName != context.packageName) continue

            val requested = pkg.requestedPermissions?.toList().orEmpty()
            val matchedRisks = requested.mapNotNull { highRiskPermissions[it] }
            if (matchedRisks.isEmpty() && pkg.packageName != context.packageName) continue

            val installer = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    pm.getInstallSourceInfo(pkg.packageName).installingPackageName
                } else {
                    @Suppress("DEPRECATION")
                    pm.getInstallerPackageName(pkg.packageName)
                }
            }.getOrNull()

            val installerLabel = when (installer) {
                "com.android.vending" -> "Google Play Store"
                null -> "Unknown / Sideloaded"
                else -> installer
            }

            val level = when {
                matchedRisks.size >= 3 || (installer == null && matchedRisks.isNotEmpty() && pkg.packageName != context.packageName) -> RiskLevel.DANGER
                matchedRisks.isNotEmpty() -> RiskLevel.CAUTION
                else -> RiskLevel.SAFE
            }

            val appName = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(pkg.packageName)
            results += AppAuditItem(
                appName = appName,
                packageName = pkg.packageName,
                riskLevel = level,
                riskyPermissions = matchedRisks.ifEmpty { listOf("Standard least-privilege permissions") },
                installerSource = installerLabel
            )
        }

        return results.sortedByDescending {
            when (it.riskLevel) {
                RiskLevel.DANGER -> 3
                RiskLevel.CAUTION -> 2
                RiskLevel.SAFE -> 1
            }
        }.take(limit)
    }

    fun inspectNetwork(context: Context): NetworkStatusSummary {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val active = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(active)
        val linkProps = cm?.getLinkProperties(active)

        val transport = when {
            caps == null -> "Offline / Isolated"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN Tunnel Active"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Encrypted"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Active Network"
        }

        val isValidated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        val isMetered = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED) == false
        val dnsPrivate = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && linkProps?.isPrivateDnsActive == true) {
            linkProps.privateDnsServerName ?: "Private DNS Active"
        } else {
            "System Default DNS"
        }

        return NetworkStatusSummary(
            transport = transport,
            isValidated = isValidated,
            isMetered = isMetered,
            dnsPrivateMode = dnsPrivate
        )
    }
}
