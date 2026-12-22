# M.E.T — UniMate

**Your University Companion.** A Jetpack Compose university portal for Android, with a Wear OS companion that puts the student ID QR code on your wrist.

[![Android CI](https://img.shields.io/github/actions/workflow/status/Vexxo-Dev/met_system_mobile/android-build.yml?branch=main&label=build&logo=github&style=flat-square)](https://github.com/Vexxo-Dev/met_system_mobile/actions/workflows/android-build.yml)
![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?logo=android&logoColor=white&style=flat-square)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white&style=flat-square)
![Compose](https://img.shields.io/badge/Compose%20BOM-2026.09.00-4285F4?logo=jetpackcompose&logoColor=white&style=flat-square)
![Wear OS](https://img.shields.io/badge/Wear%20OS-companion-4285F4?style=flat-square)
![Status](https://img.shields.io/badge/status-demo%20build-FF9800?style=flat-square)

---

## Overview

M.E.T is a local, backend-free demo of a university portal. It ships two experiences behind one sign-in screen:

- **Student portal** — home dashboard, weekly schedule, lectures and sections, midterm grades, attendance, academic services, learning centre, electronic exams, fees, course materials library, slide/PDF reader and a live lecture classroom.
- **Staff portal** — instructor and doctor dashboards (Arabic, RTL) with an attendance sheet, QR student check-in via Google Code Scanner, course services, schedule and performance.
- **Wear OS companion** — displays the signed-in student's ID QR code and attendance receipt area, synced from the phone over the Wearable Data Layer.

All data is compiled into the app. Nothing is fetched from a server, and no password is validated beyond a minimum length.

## Demo accounts

| Role | Identifier | Password | Lands on |
|---|---|---|---|
| Student | `20210489` | any 6+ characters | Student Home |
| Teaching Assistant | `INS-2048` | any 6+ characters | Teaching assistant dashboard |
| Doctor | `DOC-1094` | any 6+ characters | Doctor dashboard |
| Admin | register via **Sign Up** with the Admin role | any 6+ characters | Student Home |

Any unknown identifier also signs in as a student. See [demo login data](docs/application-and-wear-os-documentation.md#2-demo-login-data) for role resolution and how to reset demo state.

## Tech stack

- **Kotlin 2.2.10**, **Jetpack Compose** (BOM 2026.09.00), Material 3
- **AGP 9.4.1**, **Gradle 9.6.0**, `compileSdk`/`targetSdk` 37
- **ZXing** for QR generation, **Google Code Scanner** for scanning
- **Wear Compose 1.7.1** and **Play services Wearable** in the watch module
- Single-activity Compose shell with `rememberSaveable` routing; no backend, no database

## Getting started

**Requirements:** Android Studio with Android SDK 37, JDK 17+ (CI uses JDK 25).

```bash
git clone https://github.com/Vexxo-Dev/met_system_mobile.git
cd met_system_mobile

./gradlew :app:assembleDebug     # phone APK
./gradlew :wear:assembleDebug    # Wear OS APK
./gradlew testDebugUnitTest      # unit tests
```

**Phone APK:** `app/build/outputs/apk/debug/app-debug.apk`

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**Watch APK:** `wear/build/outputs/apk/debug/wear-debug.apk`

```bash
adb -s <wear-serial> install -r wear/build/outputs/apk/debug/wear-debug.apk
```

The Wear OS demo needs an emulator or device with Google Play services paired to the phone. Sign in as a student and open the phone dashboard once to publish the profile; the watch then shows the name, QR and student ID.

## Project structure

```
.
├── app/                                  # phone app (com.met.mainsystem)
│   └── src/main/java/com/met/mainsystem/
│       ├── ui/auth/                      # login, sign-up, demo role store
│       ├── ui/dashboard/                 # portal shell and feature screens
│       ├── ui/*/                         # thin route activities
│       └── wear/StudentWearSync.kt       # phone → watch Data Layer publisher
├── wear/                                 # Wear OS companion (com.met.mainsystem.wear)
├── docs/                                 # product, design and feature documentation
├── .github/workflows/android-build.yml   # tests + debug APK
├── gradle/libs.versions.toml             # version catalog
└── settings.gradle.kts                   # :app and :wear modules
```

## Documentation

- **[Application & Wear OS documentation](docs/application-and-wear-os-documentation.md)** — full feature reference, architecture, demo data, data-layer contract, design tokens, demo walkthrough and known limitations.
- [Stitch design exports](docs/stitch/uni-mate/README.md) — 14 portal screen references (HTML + PNG).
- Design process docs: [design brief](docs/design-brief.md), [design tokens](docs/design-tokens.md), [UX vocabulary](docs/ux-vocabulary.md), [interaction system](docs/interaction-system.md), [flow doc convention](docs/flow-doc-convention.md).

## Contributors

- ياسين أحمد أمين عباس جعفر عباس
- أبرام هاني أنيس يوسف إبراهيم
- أحمد البسيوني محمد تعلب
- ندي السعيد علي العوضي

## CI

The [Android CI workflow](.github/workflows/android-build.yml) runs on every push, on pull requests to `main`, and on manual dispatch. It runs `testDebugUnitTest`, builds the debug APK, uploads it as an artifact, and attaches it to a GitHub Release for `v*` tags. The Wear OS module is not built by CI yet.

## Known limitations

- No backend, authentication, session or database — every student account sees the same demo data.
- Any password of 6+ characters is accepted; Admin has no dedicated portal.
- Payments, downloads, PDF export, audio/video playback and sharing are placeholders.
- The staff portals have Dashboard and Services tabs. The doctor can open the local live classroom from either tab.
- The Wear attendance receipt writer exists but is not called by the UI, so the watch normally shows "No new attendance record yet."

See [Known limitations and next steps](docs/application-and-wear-os-documentation.md#13-known-limitations-and-next-steps) for the complete list.
