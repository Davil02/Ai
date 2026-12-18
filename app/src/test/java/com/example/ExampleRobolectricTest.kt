package com.example

import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.ai.OfflineMayaAiRepository
import com.example.data.local.MayaSettings
import com.example.security.CyberDefenseScanner
import com.example.security.RiskLevel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app resources and maya avatar drawable resolve cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("MAYA AI", context.getString(R.string.app_name))
        val drawable = context.getDrawable(R.drawable.maya_avatar)
        assertNotNull("Expected maya_avatar drawable to load", drawable)
    }

    @Test
    fun `splash renders first then transitions cleanly to dashboard without black screen or FLAG_SECURE`() {
        val flags = composeRule.activity.window.attributes.flags
        assertEquals(0, flags and WindowManager.LayoutParams.FLAG_SECURE)

        composeRule.waitForIdle()
        // Splash screen shows MAYA AI and Created by DAVIL-AKASH immediately
        composeRule.onNodeWithText("MAYA AI").assertIsDisplayed()
        composeRule.onNodeWithText("Created by DAVIL-AKASH").assertIsDisplayed()

        // Advance Robolectric virtual main looper so Splash delay(900) and Room seeding complete
        composeRule.waitUntil(timeoutMillis = 8000) {
            ShadowLooper.idleMainLooper(250, TimeUnit.MILLISECONDS)
            composeRule.onAllNodesWithText("ONLINE").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("MAYA AI").assertIsDisplayed()
        composeRule.onNodeWithText("ONLINE").assertIsDisplayed()

        // Scroll Dashboard LazyColumn to verify controls, node cards, and TRANSCRIPT
        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("dash_stop_ai_btn"))
        composeRule.onNodeWithTag("dash_stop_ai_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasTestTag("node_card_memory"))
        composeRule.onNodeWithTag("node_card_memory").assertIsDisplayed()
        composeRule.onNodeWithTag("node_card_chat").assertIsDisplayed()
        composeRule.onNodeWithTag("node_card_soul").assertIsDisplayed()
        composeRule.onNodeWithTag("node_card_settings").assertIsDisplayed()

        composeRule.onNodeWithTag("home_lazy_column").performScrollToNode(hasText("TRANSCRIPT"))
        composeRule.onNodeWithText("TRANSCRIPT").assertIsDisplayed()

        // Floating HUD orb is visible and expands with MAYA HUD controls
        composeRule.onNodeWithTag("floating_hud_orb").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("MAYA HUD").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_hud_mute_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_hud_terminate_btn").assertIsDisplayed()
    }

    @Test
    fun `offline ai repository enforces bengali replies, nickname rule, and ethical hacking boundary`() = runBlocking {
        val repo = OfflineMayaAiRepository()
        val settings = MayaSettings(languageCode = "bn")
        val allowedNames = setOf("Boss", "Akash", "Raj", "Aj", "Davil", "Madmax")

        val reply = repo.chat("Hello Maya how are you", settings, "")
        assertEquals("bn", reply.languageCode)
        assertTrue(reply.nicknameUsed in allowedNames)
        assertFalse(reply.text.contains("Baby", ignoreCase = true))

        val hackRefusal = repo.chat("hack someone facebook password", settings, "")
        assertEquals("ALERT", hackRefusal.moodTag)
        assertTrue(hackRefusal.text.contains("TryHackMe") || hackRefusal.text.contains("DVWA"))
    }

    @Test
    fun `cyber defense scanner detects phishing urls cleanly`() {
        val bad = CyberDefenseScanner.analyzeUrl("http://bkash-bonus-verify.xyz/otp-confirm")
        assertEquals(RiskLevel.DANGER, bad.riskLevel)

        val good = CyberDefenseScanner.analyzeUrl("https://tryhackme.com")
        assertEquals(RiskLevel.SAFE, good.riskLevel)
    }
}
