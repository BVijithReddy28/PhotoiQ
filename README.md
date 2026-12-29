# PhotoIQ AI

> **Your Personal AI Photography Assistant**  
> *Designed & Developed by B. Vijith Reddy*

**PhotoIQ AI** is a native **Kotlin + Jetpack Compose + Material 3** Android photography assistant combining a real **CameraX** viewfinder, **on-device pixel analysis**, **PhotoIQ Studio** editing, **Pose Director**, **Scene Guide** (Moon, Night, Portrait, Landscape, Food, Travel, Nature, Wildlife), a **local MediaStore Gallery**, and a **privacy-first hybrid Ask AI proxy** powered optionally by Google Gemini.

---

## Core Capabilities

- **Reference-Matched Home Experience**: Deep midnight-navy dark theme (plus polished Light & System themes), photography-first visual cards, daily photography tip with 3×3 Rule-of-Thirds overlay, mode explorer, real MediaStore recent shots, and subtle creator credit.
- **AI Camera (`CameraX`)**: Live preview, front/rear switch, flash modes (`OFF`/`AUTO`/`ON`), pinch/tap-to-focus reticle, hardware-checked zoom & exposure compensation, 3×3 grid, real `SensorManager` horizon level indicator, countdown timer (`0s`/`3s`/`10s`), resolution selector, MediaStore capture, and throttled real-time on-device framing/sharpness guidance.
- **Hybrid Ask AI**: Camera frames are **never** uploaded automatically. Manually tap **Ask AI**, grant explicit Cloud AI Consent, and send a downscaled preview through the rate-limited `backend/` proxy to Gemini (`gemini-2.5-flash`)—with automatic offline fallback to local pixel analysis.
- **PhotoIQ Studio**: Local quality scoring (Sharpness, Blur, Exposure, Brightness, Contrast, Noise Estimate, Color Balance, Composition), AI Photo Critic, and live non-destructive adjustments (Exposure, Contrast, Saturation, Warmth, Shadows, Highlights, Straighten) with real JPEG export to `Pictures/PhotoIQ Studio`.
- **Pose Director & Scene Guide**: 12 inclusive pose categories + 8 photography modes with hardware capability checks (zoom/exposure/flash) and optional on-device astronomical Golden Hour / Sunrise / Sunset calculation.
- **100% Free & Privacy-First**: Zero ads, paywalls, or embedded API keys.

---

## Project Structure

```text
├── app/                         # Native Android Kotlin + Jetpack Compose app
│   ├── src/main/java/com/photoiq/ai/
│   │   ├── ai/                  # LocalImageAnalyzer (Laplacian, contrast, noise, thirds)
│   │   ├── camera/              # LevelSensor (SensorManager)
│   │   ├── core/                # Theme, SolarCalculator, DI, shared Compose UI
│   │   ├── data/                # Room DB, DataStore, MediaStoreRepository, Retrofit API, Catalog
│   │   ├── domain/              # Immutable domain models
│   │   └── presentation/        # Splash, Home, Camera, AskAI, Studio, Gallery, Poses, Scenes, Settings
│   ├── src/test/                # JVM unit tests
│   └── src/androidTest/         # Compose UI instrumentation tests
├── backend/                     # Secure Express + TypeScript Gemini proxy (rate limiting, validation)
├── docs/                        # ARCHITECTURE.md, DEVELOPMENT_STATUS.md, TESTING.md, RELEASE_CHECKLIST.md
├── PRIVACY_POLICY.md
└── .env.example
```

---

## Building & Running

### 1. Run Secure Gemini Proxy (`backend/`)
```bash
cd backend
cp .env.example .env   # Add your GEMINI_API_KEY
npm install
npm run build
npm start
```

### 2. Build Android App (Local or CI)
```bash
# Unit tests
./gradlew testDebugUnitTest

# Debug APK
./gradlew assembleDebug

# Release APK & Play Store App Bundle
./gradlew assembleRelease bundleRelease
```

Download automated builds directly from the repository **Releases** page when GitHub Actions completes (`PhotoIQ-AI.apk`).
