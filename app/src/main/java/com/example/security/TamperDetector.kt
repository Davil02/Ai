package com.example.security

import android.content.Context
import android.os.Build
import android.os.Debug
import android.provider.Settings
import java.io.File

data class IntegrityReport(
    val score: Int,
    val isRootedSuspected: Boolean,
    val isDebuggerAttached: Boolean,
    val isAdbEnabled: Boolean,
    val isTestKeys: Boolean,
    val isHookingSuspected: Boolean,
    val isEmulator: Boolean,
    val keystoreActive: Boolean,
    val findings: List<String>
) {
    val isTampered: Boolean
        get() = isRootedSuspected || isDebuggerAttached || isHookingSuspected
}

/**
 * Runtime self-defense and tamper detection checks for MAYA AI Anti-Hack Fortress.
 */
object TamperDetector {

    private val suPaths = listOf(
        "/system/bin/su",
        "/system/xbin/su",
        "/sbin/su",
        "/system/app/Superuser.apk",
        "/data/local/xbin/su",
        "/data/local/bin/su",
        "/system/sd/xbin/su",
        "/data/adb/magisk"
    )

    private val hookArtifacts = listOf(
        "/data/local/tmp/frida-server",
        "/data/local/tmp/re.frida.server",
        "/system/framework/XposedBridge.jar",
        "/sbin/.magisk"
    )

    fun runAudit(context: Context): IntegrityReport {
        val findings = mutableListOf<String>()
        var penalty = 0

        val suDetected = suPaths.any { path -> runCatching { File(path).exists() }.getOrDefault(false) }
        if (suDetected) {
            findings += "SU / Root binary detected on filesystem"
            penalty += 35
        }

        val hookDetected = hookArtifacts.any { path -> runCatching { File(path).exists() }.getOrDefault(false) } ||
            checkStackForHooks()
        if (hookDetected) {
            findings += "Instrumentation / hooking artifact detected"
            penalty += 35
        }

        val debuggerAttached = Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        if (debuggerAttached) {
            findings += "Active debugger attached to process"
            penalty += 25
        }

        val adbEnabled = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.ADB_ENABLED, 0) == 1
        }.getOrDefault(false)
        if (adbEnabled) {
            findings += "USB Debugging (ADB) is currently enabled"
            penalty += 10
        }

        val testKeys = Build.TAGS?.contains("test-keys") == true
        if (testKeys) {
            findings += "OS image signed with non-release test-keys"
            penalty += 10
        }

        val isEmulator = Build.FINGERPRINT.contains("generic", ignoreCase = true) ||
            Build.MODEL.contains("Emulator", ignoreCase = true) ||
            Build.MODEL.contains("Android SDK", ignoreCase = true) ||
            Build.HARDWARE.contains("ranchu", ignoreCase = true) ||
            Build.HARDWARE.contains("goldfish", ignoreCase = true)

        val keystoreActive = CryptoVault.isHardwareVaultAvailable()
        if (!keystoreActive) {
            findings += "Hardware Keystore unavailable"
            penalty += 20
        }

        if (findings.isEmpty()) {
            findings += "Zero tamper, root, or hooking anomalies detected"
        }

        val score = (100 - penalty).coerceIn(10, 100)
        return IntegrityReport(
            score = score,
            isRootedSuspected = suDetected,
            isDebuggerAttached = debuggerAttached,
            isAdbEnabled = adbEnabled,
            isTestKeys = testKeys,
            isHookingSuspected = hookDetected,
            isEmulator = isEmulator,
            keystoreActive = keystoreActive,
            findings = findings
        )
    }

    private fun checkStackForHooks(): Boolean {
        return runCatching {
            val trace = Thread.currentThread().stackTrace
            trace.any { elem ->
                val cls = elem.className.lowercase()
                cls.contains("xposed") || cls.contains("frida") || cls.contains("substrate")
            }
        }.getOrDefault(false)
    }
}
