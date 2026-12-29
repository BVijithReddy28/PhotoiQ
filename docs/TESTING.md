# PhotoIQ AI — Testing Report

## 1. Automated Tests Executed Locally

| Suite | Command | Status | Coverage |
| --- | --- | --- | --- |
| Backend Proxy Build & Unit Tests | `cd backend && npm run build && node --test dist/server.test.js` | Passed (2/2) | Payload validation, max base64 payload limit, MIME allowlist, sliding-window IP rate limiter |

## 2. Android JVM & Compose Tests Authored (Verified via GitHub Actions CI)

| Suite | File | Scope |
| --- | --- | --- |
| On-Device CV Quality Analyzer | `app/src/test/java/com/photoiq/ai/LocalImageAnalyzerTest.kt` | Laplacian sharpness vs. box-blur differentiation, clipped-highlight warning hints |
| Solar & Offline Guidance | `app/src/test/java/com/photoiq/ai/SolarAndOfflineGuidanceTest.kt` | NOAA astronomical sunrise/sunset/golden hour calculation; transparent offline Moon guidance fallback |
| Home Screen Compose UI | `app/src/androidTest/java/com/photoiq/ai/HomeScreenUiTest.kt` | Verifies Hero headline, AI Camera / Ask AI cards, Rule of Thirds tip, and subtle `Designed & Developed by B. Vijith Reddy` credit |

## 3. Environment Note
- Shared cloud NAT IP inside this VM receives `HTTP 429` rate-limiting from Maven Central (`repo.maven.apache.org`), so full Android Gradle compilation (`testDebugUnitTest`, `assembleRelease`, `bundleRelease`) is executed via GitHub Actions CI (`.github/workflows/build-photoiq-android.yml`) on `BVijithReddy28/PhotoiQ`.
