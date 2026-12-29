# PhotoIQ AI — Clean Architecture & System Design

> **"Your Personal AI Photography Assistant"**  
> *Designed & Developed by B. Vijith Reddy*

## 1. Layer Breakdown

```text
app/src/main/java/com/photoiq/ai/
├── core/
│   ├── theme/              # Cinematic dark + polished light Material 3 design tokens
│   ├── util/               # Solar astronomical calculator (sunrise/sunset/golden hour)
│   └── components/         # Reusable PhotoCards, CreatorCredit, BottomBar, GridOverlays
├── domain/
│   ├── model/              # Immutable domain entities (PhotoAnalysis, CameraCapabilities, PoseGuide, SceneGuide, AiGuidance)
│   └── repository/         # Repository interfaces
├── data/
│   ├── local/
│   │   ├── db/             # Room database, DAOs, Entities (analysis history, AI chat/tips)
│   │   ├── datastore/      # DataStore user preferences (theme, consent, backend URL, language)
│   │   └── media/          # MediaStore & ExifInterface gallery repository
│   ├── remote/             # Retrofit + Kotlinx Serialization API client for Gemini Proxy
│   └── repository/         # Repository implementations
├── camera/
│   ├── CameraController.kt # CameraX lifecycle, zoom, tap-to-focus, exposure, flash, capture
│   └── LevelSensor.kt      # Device accelerometer/gravity horizon tilt monitor
├── ai/
│   ├── LocalImageAnalyzer.kt # On-device Laplacian sharpness, luminance/exposure, contrast, noise, rule-of-thirds balance
│   └── OnDeviceSceneHeuristics.kt # Local scene hints before/without cloud Gemini
└── presentation/
    ├── splash/             # Branded splash / launch transition
    ├── home/               # Reference-matched Home Dashboard
    ├── camera/             # Live AI Camera screen + manual Ask AI sheet
    ├── askai/              # Hybrid Ask AI Assistant + follow-up chat
    ├── studio/             # PhotoIQ Studio (quality metrics, AI Critic, live non-destructive adjustments)
    ├── gallery/            # Local MediaStore Gallery, Full-screen Viewer, EXIF, Share, Confirmed Delete
    ├── poses/              # 12-category Pose Director + camera pose guidance
    ├── scenes/             # Scene Guide & Special Photography Modes (Moon, Night, Portrait, Landscape, Food, Travel, Nature, Wildlife)
    └── settings/           # Settings, Privacy, Optional Location, About PhotoIQ AI
```

## 2. Hybrid AI & Privacy Flow

1. **Local-First Analysis**: Every photo capture or Studio inspection runs on-device analysis (`LocalImageAnalyzer`) using Kotlin pixel-buffer math (Laplacian edge variance, luminance histogram, clipped highlights/shadows, RMS contrast, color temperature bias, and Rule-of-Thirds subject energy).
2. **Manual Consent Gate for Cloud AI**: Camera frames are **never** streamed or uploaded automatically. Only when the user explicitly taps **Ask AI** or **Request AI Photo Critic** AND grants Cloud AI Consent does the app send a downscaled JPEG preview (`<= 1024px`) over HTTPS to the secure backend proxy (`backend/`).
3. **Zero Embedded Secrets**: The Gemini API key lives exclusively on the backend proxy (`GEMINI_API_KEY`), never in Android `BuildConfig`, `strings.xml`, or source code.

## 3. Astronomical Location Features

When the user optionally grants location permission, `SolarCalculator` computes accurate local **Sunrise**, **Sunset**, and **Golden Hour** windows deterministically on-device using NOAA solar equations (no continuous background location tracking).
