# Privacy Policy — PhotoIQ AI

**Last Updated:** December 29, 2026  
**Creator:** B. Vijith Reddy

PhotoIQ AI ("the App") is built with a strict **local-first, privacy-conscious architecture** and is 100% free with zero advertisements, paywalls, or tracking SDKs.

## 1. Camera & Photo Library Data
- CameraX preview frames are analyzed locally in device memory (`LocalImageAnalyzer`) for sharpness, exposure, contrast, and composition hints.
- **No automatic cloud uploads**: Frames are never streamed or transmitted in the background.
- Photographs are sent to the optional Gemini backend proxy **only** when you manually trigger *Ask AI* or *AI Photo Critic* AND explicitly grant Cloud AI Consent.

## 2. Local Storage
- Quality analysis scores and recent AI guidance summaries are cached locally on your device using Android Room (`photoiq_ai.db`) and DataStore Preferences. You may clear this cache anytime in **Settings**.

## 3. Optional Location
- Coarse location is requested **only** if you explicitly enable Golden Hour / Sunrise / Sunset calculation in Settings. Solar times are computed locally on-device using astronomical geometry, with zero background location tracking.

## 4. Security
- No Gemini API keys or private credentials are embedded in the Android APK. Cloud requests route through a validated, rate-limited HTTPS backend proxy.
