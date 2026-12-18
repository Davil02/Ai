# MAYA AI

**Created by DAVIL-AKASH**

MAYA AI is a dark sci-fi HUD companion & personal assistant mobile app for Android (Kotlin + Jetpack Compose) featuring the provided holographic female avatar (`assets/images/maya_avatar.png` / `res/drawable/maya_avatar.png`), Bengali (`bn-IN`) spoken voice & chat replies, encrypted local Room + Keystore vault, Cyber Defense shield, legal Ethical Hacking mentor, doctor-support Health assistant, legal Earning ledger, Battery monitor, and Activity-Aware Routine engine.

## Build & Install Steps

1. Open the project in Android Studio or build from CLI:
   ```bash
   ./gradlew :app:assembleDebug
   ```
2. Run local JVM & Robolectric startup/UI tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
3. Install the generated debug APK (`app/build/outputs/apk/debug/app-debug.apk`) onto a physical Android device or emulator:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

## Startup & Black-Screen Fix Notes

- **Streaming Emulator / Screen Mirroring Compatibility:** `FLAG_SECURE` is disabled by default so Android virtual displays and streaming emulators render the UI cleanly instead of blacking out the window. Users can toggle `Screenshot Shield (FLAG_SECURE)` in **Fortress Settings** on physical devices.
- **Image-Only Avatar:** Removed heavy 3D/particle canvas rendering in favor of `maya_avatar.png` with lightweight Compose breathing (`1.0 -> 1.02`), float, glow pulse, scanline shimmer, and a `"MAYA"` fallback card.
- **Global ErrorBoundary:** `MainActivity` wraps composition in `MayaGlobalErrorBoundary` plus an uncaught-exception guard and defensive ViewModel initialization so runtime errors show a readable recovery card instead of a black screen.

## Honest Security & Feature Limitations

1. **AI Mode (Offline Placeholder vs Live Gemini):** Because Firebase setup was declined, all AI calls route through `OfflineMayaAiRepository` (labeled **LOCAL AI MODE** in-app) returning sample Bengali/Hindi replies. Connecting Firebase AI Logic (`Firebase.ai`) enables live Gemini inference with App Check and no client-side API keys.
2. **Cyber Defense Bodyguard Layer:** Performs app-level URL phishing/homograph inspection, installed-app permission auditing via `PackageManager`, network transport checks, and tamper/root heuristics. Android sandboxing prevents apps from acting as a kernel-level firewall or full antivirus replacement.
3. **Anti-Hack Fortress:** Uses Android Keystore AES-256-GCM encryption, `allowBackup="false"`, `usesCleartextTraffic="false"`, PIN/Decoy/Panic wipe, and optional `FLAG_SECURE`. No app is 100% unhackable on rooted devices or against physical extraction.
4. **Owner-Only Voice Lock:** Combines voiceprint verification with liveness prompts and PIN/biometric fallback so the owner is never permanently locked out.
5. **Health & Earning Boundaries:** Health guidance is doctor-support only (never diagnoses or prescribes). Earning tracking is manual only and never performs auto-transfers or asks for bKash/Nagad PINs or OTPs.
