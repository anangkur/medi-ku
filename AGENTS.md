# AGENTS.md — Medi Ku

**Mandatory onboarding for any agent working in `medi-ku`.** Read this (and the linked docs) before touching anything.

## What this project is
An Android **health companion app** combining **menstrual period tracking**, **medical records**, **health news**, and **COVID-19 info**. Heavily integrated with **Firebase** (Auth, Firestore, Storage, Messaging, Analytics, Remote Config, In-App Messaging). Single-module MVVM app.

## Non-negotiable rules
1. **No direct pushes to `master`.** Feature branch → PR → review → merge (enforced by process discipline; branch protection on `master` is required but may not be hard-enabled yet).
2. **Respect the package architecture.** Screens live in `feature/view/<screen>` with a matching `{Screen}ViewModel`. Features use `data` services; keep `data`-level concerns out of views.
3. **Never commit `google-services.json` or real Firebase/API keys.** Keys are secrets: track `app/google-services.json.example` and keep the real file local. The build still compiles without it — the `com.google.gms.google-services` plugin is applied only when the file exists (`app/build.gradle:7-10`) — but Firebase features need a real project config at runtime.
4. **Add new library versions to the root `build.gradle` `ext` block** — do not hard-code versions in `app/build.gradle`.
5. **Prefer `base/` classes** (`BaseActivity`, `BaseFragment`, `BaseAdapter`, `BaseErrorView`) over duplicating boilerplate.
6. **ViewBinding** is the norm, full stop. The project does not apply `kotlin-android-extensions` and excludes its runtime from the classpath (`app/build.gradle:152`), so use the generated binding classes.
7. **Don't fabricate** credentials, API keys, Firebase data, or analytics identifiers. Use obviously fake placeholders in docs, examples and tests.

## Quick commands
```bash
./gradlew :app:assembleDebug   # build debug APK
./gradlew :app:installDebug    # install to device
./gradlew test                 # run unit tests
```

## Repo layout (package `com.anangkur.mediku`, under `app/src/main/java/`)
```
feature/
 ├── model/<area>      medical | menstrual | news | auth | newCovid19 | about
 ├── view/<screen>/    one package per screen + its ViewModel
 ├── mapper/           data-model ↔ feature-model mapping
 └── notification/     notification handling
data/
 ├── remote/service/   Retrofit service interfaces
 ├── remote/model|mapper
 ├── local/room        Room db + DAO
 ├── local/model|mapper
 └── model/BaseResult.kt
base/                  BaseActivity, BaseFragment, BaseAdapter, BaseDataSource, ...
util/                  helpers
```

## Key files to know
| File | Purpose |
|------|---------|
| `app/build.gradle` | All dependencies + versions (via root `ext`). |
| `build.gradle` (root) | AGP/Kotlin/Firebase plugins + the `ext` version block. |
| `feature/view/<screen>/{Screen}ViewModel.kt` | Per-screen state/logic. |
| `data/remote/service/*` | Network endpoints. |
| `data/local/room/*` | Local persistence. |
| `base/BaseActivity.kt`, `BaseFragment.kt` | Shared scaffold for screens. |
| `app/google-services.json` | **Secrets — never commit** (expected locally). |

## Tech stack at a glance
Kotlin 2.4.21 · Android Gradle Plugin 9.5.2 / Gradle 9.9.2 · compileSdk 37 / minSdk 24 / targetSdk 37 (Java 17) · ViewBinding (no `kotlin-android-extensions`) · Retrofit 3.0.0 + OkHttp 5.5.1 · Room 2.8.5 via KSP · Coil 2.7.0 · MPAndroidChart 4.0.1 · Firebase BOM 35.2.0 (Auth, Firestore, Storage, Messaging, Analytics, Remote Config, In-App Messaging) · Google Sign-In 21.6.0 · MVVM + LiveData + Coroutines. Versions live in the root `build.gradle` `ext` block; SDK levels and dependencies in `app/build.gradle`.

## Doc map
| Area | Start here |
|---|---|
| Project overview | [README.md](README.md) |
| Architecture & libraries | [docs/engineering/technical-spec.md](docs/engineering/technical-spec.md) |
| Agent rules | AGENTS.md (this file) |

## When in doubt
- **Architecture questions** → `technical-spec.md` §2–3.
- **Where to put a screen/feature** → follow the `feature/view/<screen>` convention.
- **Adding a library** → add version to root `ext`, update spec §5, note in PR.
