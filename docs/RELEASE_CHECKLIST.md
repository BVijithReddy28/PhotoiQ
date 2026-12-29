# PhotoIQ AI — Play Store Release Checklist & Assets Guide

## Identity
- **App Name:** PhotoIQ AI
- **Tagline:** Your Personal AI Photography Assistant
- **Creator Credit:** Designed & Developed by B. Vijith Reddy
- **Package ID:** `com.photoiq.ai`
- **Version:** `1.0.0` (`versionCode = 1`)
- **Monetization:** 100% Free — No ads, no subscriptions, no paywalls.

## Pre-Release Verification
- [x] Minimal permissions in `AndroidManifest.xml` (`CAMERA`, `READ_MEDIA_IMAGES`, `INTERNET`, `ACCESS_NETWORK_STATE`, optional `ACCESS_COARSE_LOCATION`).
- [x] Zero hardcoded Gemini API keys in client APK (`backend/` proxy architecture).
- [x] R8/ProGuard minification & resource shrinking configured in `app/build.gradle.kts`.
- [x] Adaptive launcher icons generated in `res/mipmap-*` (`ic_launcher.png`, `ic_launcher_round.png`).
- [x] Android 12+ `Theme.PhotoIQ.Splash` + branded `BrandSplashOverlay`.
- [x] Privacy Policy authored in `PRIVACY_POLICY.md`.
- [ ] Configure production upload keystore (`signingConfigs.release`) before Google Play Console upload.
- [ ] Capture final screenshots on physical Android 13/14/15 device for Play Store listing (Phone + 7"/10" tablet if supported).
- [ ] Host `backend/` over HTTPS and set `PHOTOIQ_BACKEND_URL` for production build.
