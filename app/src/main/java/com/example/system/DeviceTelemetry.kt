package com.example.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class BatteryTelemetry(
    val levelPercent: Int = 85,
    val temperatureC: Float = 31.5f,
    val isCharging: Boolean = false,
    val chargeSource: String = "Battery",
    val isLowPowerMode: Boolean = false
)

class BatteryMonitor(context: Context) {
    private val appContext = context.applicationContext
    private val _battery = MutableStateFlow(readInitialBattery())
    val battery: StateFlow<BatteryTelemetry> = _battery.asStateFlow()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            _battery.value = parseBatteryIntent(intent)
        }
    }

    private var registered = false

    fun start() {
        if (registered) return
        runCatching {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val sticky = appContext.registerReceiver(receiver, filter)
            if (sticky != null) {
                _battery.value = parseBatteryIntent(sticky)
            }
            registered = true
        }
    }

    fun stop() {
        if (!registered) return
        runCatching {
            appContext.unregisterReceiver(receiver)
            registered = false
        }
    }

    private fun readInitialBattery(): BatteryTelemetry {
        val bm = appContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: 85
        return BatteryTelemetry(levelPercent = pct, isLowPowerMode = pct < 20)
    }

    private fun parseBatteryIntent(intent: Intent): BatteryTelemetry {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        val pct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 85
        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 310)
        val tempC = tempTenths / 10f
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast Charge"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Power"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Pad"
            else -> "On Battery"
        }
        return BatteryTelemetry(
            levelPercent = pct,
            temperatureC = tempC,
            isCharging = isCharging,
            chargeSource = source,
            isLowPowerMode = pct < 20 && !isCharging
        )
    }
}

/**
 * Maya TTS Engine: selects bn-IN (Bengali) or hi-IN (Hindi) voice exclusively for Maya's speech.
 */
class MayaVoiceEngine(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _activeLocaleTag = MutableStateFlow("bn-IN")
    val activeLocaleTag: StateFlow<String> = _activeLocaleTag.asStateFlow()

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    isReady = true
                    tts?.setPitch(1.08f)
                    tts?.setSpeechRate(0.98f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }
                    })
                }
            }
        }
    }

    fun speak(text: String, languageCode: String) {
        if (!isReady || text.isBlank()) return
        val locale = if (languageCode == "hi") Locale("hi", "IN") else Locale("bn", "IN")
        _activeLocaleTag.value = if (languageCode == "hi") "hi-IN" else "bn-IN"
        runCatching {
            val res = tts?.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Fallback within bn-IN / hi-IN / default engine
                tts?.setLanguage(Locale("bn", "IN"))
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "maya_${System.currentTimeMillis()}")
        }
    }

    fun stop() {
        runCatching {
            tts?.stop()
            _isSpeaking.value = false
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
            isReady = false
            _isSpeaking.value = false
        }
    }
}
