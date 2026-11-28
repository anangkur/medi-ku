# Medi Ku — Technical Specification

**Status:** Active · **Module:** `Mediku` (Android) · **Updated:** See git history

This is the authoritative technical reference for the Medi Ku codebase — architecture, technical standards, design patterns, and the languages/frameworks/third-party libraries used. AI agents: read **AGENTS.md** first, then use this spec to reason about any change.

---

## 1. Overview

Medi Ku is a health companion Android app combining **menstrual period tracking**, **medical records management**, **health & COVID-19 information**, and a **news feed** with full **Firebase** backend integration (auth, cloud storage, push, analytics, remote config, in-app messaging). It is built as a **single-module** app following an **MVVM** architecture with a feature-area package layout.

## 2. Module & Package Architecture

This is a single-module Gradle app (`include ':app'`), so architecture is enforced at the **package** level rather than by Gradle modules.

```
app (com.anangkur.mediku)
 ├── feature/                      # feature presentation + feature models
 │    ├── model/<area>             #   medical, menstrual, news, auth, covid19, about
 │    ├── view/<screen>/           #   one package per screen (Activity/Fragment + ViewModel)
 │    ├── mapper/                  #   data-model ↔ feature-model mapping
 │    └── notification/            #   notification handling
 ├── data/                         # data layer
 │    ├── model/<area>             #   data models per domain area
 │    ├── remote/service/          #   Retrofit service interfaces
 │    ├── remote/model|mapper      #   remote DTOs + mappers
 │    ├── local/room               #   Room db + DAO
 │    ├── local/model|mapper       #   local entities + mappers
 │    └── model/BaseResult.kt      #   common wrapper (sealed/success-data)
 ├── base/                         # reusable base classes (BaseActivity, BaseFragment, ...)
 └── util/                         # helpers
```

### Dependency flow

```
feature/view -> feature/ViewModel -> feature/model
feature -> data  (via repository/service calls)
data -> data/remote (Retrofit, Firebase)  and  data/local (Room)
```

Views depend on ViewModels (MVVM); ViewModels and features use `data` services; `base` classes are shared building blocks. Mappers translate between `data` DTOs/entities and `feature` models.

## 3. Design Patterns

| Pattern | Where | Notes |
|---------|-------|-------|
| **MVVM** (Model-View-ViewModel) | Per-screen `{Screen}ViewModel` + `BaseFragment`/`BaseActivity` | ViewModels expose `LiveData`; views observe. Examples: `HomeViewModel`, `ProfileViewModel`, `MenstrualViewModel`. |
| **Repository/source abstraction** | `BaseDataSource`, `data/local`, `data/remote`, `data/remote/service` | Data comes via REST services (remote) or Room (local); `BaseResult` normalizes outcomes. |
| **DTO / Mapper** | `feature/mapper`, `data/*/mapper` | Separates wire/db models from feature models. |
| **Service (REST)** | `data/remote/service/*` | Retrofit interfaces for network endpoints. |
| **Base class reuse** | `base/` | `BaseActivity`, `BaseFragment`, `BaseAdapter`, `BaseErrorView`, `BaseFirebaseListener`, `BaseEndlessScrollAdapter` reduce duplication. |
| **Singleton (Firebase)** | Firebase SDK singletons (`FirebaseAuth`, `FirebaseFirestore`, etc.) | Direct SDK usage; no custom DI framework. |
| **Observer (LiveData)** | ViewModels → views | Reactive UI state. |
| **ViewBinding** | All screens | `viewBinding.enabled = true`; `kotlin-android-extensions` is no longer applied, so synthetic accessors are not available. |

> **No DI framework.** Dependencies (repository, Firebase instances, services) are obtained directly (typically via `BaseActivity`/base helpers or singletons) rather than through Dagger/Hilt/Koin.

## 4. Language & Framework Configuration

- **Language:** Kotlin `2.4.21`.
- **Android Gradle:** AGP `9.5.2`, Gradle `9.9.2`, KSP `2.3.14` (Room uses KSP, not KAPT).
- **SDK levels:** `minSdk 24`, `compileSdk 37`, `targetSdk 37`.
- **JVM target:** Java 17 (`compileOptions` + `kotlin.compilerOptions.jvmTarget`).
- **ViewBinding:** enabled. There is no `kotlin-android-extensions` plugin; do not use synthetic accessors.
- **Google Services:** `com.google.gms.google-services` `4.6.0` is applied **only when `app/google-services.json` exists**; without it the app still builds, and a placeholder `default_web_client_id` is generated so Google Sign-In compiles.
- **UI paradigm:** XML layouts + fragments/activities. *No Jetpack Compose.*
- **Reactive state:** LiveData + ViewModel + Lifecycle.
- **Version control note:** dependency versions are centralized in the root `build.gradle` `ext` block and referenced as Gradle variables (`$kotlin_version`, `$retrofitVersion`, etc.). Dependency repositories are declared in `settings.gradle` (`dependencyResolutionManagement`), as AGP 9 requires.
- **Configuration:** `news.api.key` comes from `local.properties` (or the `NEWS_API_KEY` environment variable) and is exposed as `BuildConfig.NEWS_API_KEY`.

## 5. Third-Party Libraries

### Networking
| Library | Version | Purpose |
|---------|---------|---------|
| Retrofit (`converter-gson`) | 3.0.0 | REST client. |
| OkHttp + logging-interceptor | 5.5.1 | HTTP engine + logging. |

### Persistence & Storage
| Library | Version | Purpose |
|---------|---------|---------|
| Room (`room-runtime`, `room-ktx`) | 2.8.5 | Local database (KSP-compiled). |
| Firebase Firestore (`firebase-firestore`) | BOM 35.2.0 | Cloud document store. |
| Firebase Storage (`firebase-storage`) | BOM 35.2.0 | Cloud media storage. |

### Firebase / Cloud Services
| Library | Version | Purpose |
|---------|---------|---------|
| firebase-analytics | BOM 35.2.0 | Analytics. |
| firebase-auth | BOM 35.2.0 | Authentication (email + Google). |
| firebase-messaging | BOM 35.2.0 | Push notifications. |
| firebase-inappmessaging-display | BOM 35.2.0 | In-app messaging. |
| firebase-config | BOM 35.2.0 | Remote config. |
| play-services-auth | 21.6.0 | Google Sign-In (legacy `GoogleSignIn` API). |

### Image Loading & UI
| Library | Version | Purpose |
|---------|---------|---------|
| Coil (`io.coil-kt:coil`) | 2.7.0 | Image loading. |
| MPChartLib (`com.github.PhilJay.MPAndroidChart`) | 4.0.1 | Charts (COVID/stats). |
| circleimageview | 3.1.0 | Circular avatars. |
| Android Image Picker (`com.github.esafirm`) | 3.1.0 | Pick images. |
| Android-Image-Cropper (`com.github.CanHub`) | 4.5.0 | Crop picked images. |
| Material Calendar View (`com.applandeo`) | 1.9.2 | Menstrual calendar. |
| `widget/MaterialLoadingButton` | vendored | Loading button, maintained in-tree (no external dependency). |
| androidx material | 1.14.0 | Material components. |

### AndroidX / Architecture
| Library | Version | Purpose |
|---------|---------|---------|
| appcompat | 1.8.0 | Support. |
| cardview / recyclerview / constraintlayout / swiperefreshlayout | 1.0.0 / 1.4.0 / 2.2.2 / 1.2.0 | Core UI. |
| lifecycle-runtime-ktx / lifecycle-viewmodel-ktx / lifecycle-livedata-ktx | 2.11.1 | ViewModel + LiveData. |
| annotation | 1.11.0 | Support annotations. |
| kotlinx-coroutines-core / -android | 1.11.0 | Async. |

### Testing
| Library | Version | Purpose |
|---------|---------|---------|
| junit | 4.13.2 | Unit tests. |
| Mockito / mockito-kotlin | 5.24.0 / 6.4.0 | Mocking (`mockito-android` for instrumented tests). |
| hamcrest-all | 1.3 | Assertions. |
| kotlinx-coroutines-test | 1.11.0 | Coroutine tests. |
| androidx.test ext-junit / core / rules / espresso | 1.3.0 / 1.7.0 / 1.7.0 / 3.7.0 | Instrumented tests. |
| Room compiler (via KSP) | 2.8.5 | Compiler. |

## 6. Data Sources

| Source | Responsibility |
|--------|----------------|
| **REST APIs** (`data/remote/service`) | Health/news/COVID data via Retrofit. |
| **Firebase Firestore** | User data, profiles, cloud-synced records. |
| **Firebase Storage** | Media/images. |
| **Firebase Auth + Google Sign-In** | Identity & login. |
| **Room local DB** (`data/local/room`) | Offline/local persistence. |

## 7. Testing Strategy

- **Unit tests** live in `app/src/test/` and run on the JVM (`./gradlew testDebugUnitTest`): JUnit 4 plus Mockito / mockito-kotlin and coroutines-test for ViewModels and pure logic. CI runs Android Lint, a debug and a release build, and the JVM unit tests (`lint`, `assembleDebug`, `assembleRelease`, `testDebugUnitTest`) on every pull request and every push to `master`.
- **Instrumented tests** would live in `app/src/androidTest/` (AndroidX Test + Espresso). That source set is currently empty.
- **Firebase usage** is exercised through the SDK at runtime, not in unit tests; keep `google-services.json` out of version control.

## 8. Conventions & Standards

- **Package root:** `com.anangkur.mediku`.
- **Screen-per-package** under `feature/view/<screen>`; a screen typically has an Activity/Fragment + a `{Screen}ViewModel`.
- **Base classes for reuse** — prefer extending `base/` classes over duplicating common logic.
- **Versions in root `build.gradle` `ext` block**; add new versions there.
- **Keep `google-services.json` and API keys out of VCS.**
- **No direct pushes to `master`:** feature branch → PR → merge.
- **Single-module today** — if it grows, consider extracting `feature/*` into Gradle modules following the package boundaries.

## 9. Build Commands

```bash
./gradlew :app:assembleDebug   # build debug APK
./gradlew :app:installDebug    # install to device
./gradlew testDebugUnitTest    # run unit tests
./gradlew check                # unit tests + lint
```

## 10. Related Documents

- [../README.md](../../README.md) — project overview, screenshots, license.
- [../AGENTS.md](../../AGENTS.md) — mandatory agent onboarding.
- [../CONTRIBUTING.md](../../CONTRIBUTING.md) — setup, branching model, commit convention, PR checklist.
- [../SECURITY.md](../../SECURITY.md) — threat model and private vulnerability reporting.
- [../THIRD_PARTY_NOTICES.md](../../THIRD_PARTY_NOTICES.md) — bundled asset licenses.
