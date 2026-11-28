# Medi Ku

<p align="center">
  <img src="screenshots/ic_mediku_512.png" alt="Medi Ku logo" width="100" height="100">
  <h3 align="center">Medi Ku</h3>
  <p align="center">Health record and period tracker for Android</p>
</p>

![Platform](https://img.shields.io/badge/platform-Android-green)
![Language](https://img.shields.io/badge/language-Kotlin-purple)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)
[![Google Play](https://img.shields.io/badge/Google%20Play-download-green?logo=google-play)](https://play.google.com/store/apps/details?id=com.anangkur.mediku)

## What it is

Medi Ku is a free Android app that keeps a person's health information in one place: menstrual
period history, personal medical records, health news and COVID-19 statistics. Data is stored per
account, synced to the cloud, and available offline through a local database.

It is a native Kotlin app — XML layouts, ViewBinding, MVVM with `LiveData`, Firebase for accounts and
sync. No Compose, no DI framework, no backend of its own: the app talks directly to Firebase and to
three public HTTP APIs.

## Why it exists

Period and medical information is normally scattered across notes apps, paper cards and clinic
portals, and none of it travels with you. Medi Ku started as a personal project to answer a simple
question — *when was my last cycle, and what did the doctor actually say last time?* — with one app
that works offline and syncs when there is a network. It is published as open source so the approach
(and its mistakes) can be read, reused and corrected by others building the same kind of app.

## Features

- **Menstrual period tracking** — log cycles, see the current cycle summary, and view recorded cycles
  on a calendar.
- **Medical records** — create records with a category (sick / checkup / hospital), date, notes and an
  optional image; browse them per month.
- **Health news** — health headlines from newsapi.org with an article detail screen.
- **COVID-19 information** — global and per-country statistics, plus a link to a public Q&A page.
- **Accounts** — email/password and Google sign-in (Firebase Authentication).
- **Cloud sync and profile** — profile, photo and records stored per user (Firestore + Storage).
- **Push notifications** — Firebase Cloud Messaging, with a local notification channel.
- **Remote config and in-app messaging** — Firebase Remote Config and In-App Messaging.
- **Offline-first reads** — Room caches what the app has already loaded.

## Screenshots

<p align="center">
  <img src="screenshots/mediku_splash.png" width="150" alt="Splash">
  <img src="screenshots/mediku_signin.png" width="150" alt="Sign in">
  <img src="screenshots/mediku_home.png" width="150" alt="Home">
  <img src="screenshots/mediku_medical_record.png" width="150" alt="Medical record">
  <img src="screenshots/mediku_menstrual_period.png" width="150" alt="Menstrual period">
  <img src="screenshots/mediku_profile.png" width="150" alt="Profile">
</p>

## Install

### From Google Play

Install the published build from the [Play Store listing](https://play.google.com/store/apps/details?id=com.anangkur.mediku).
Requires Android 7.0 (API 24) or newer.

### From source

Build from a fresh clone following [Local setup](#local-setup), then install the debug build on a
connected device or emulator:

```bash
./gradlew :app:installDebug
```

A source build without `app/google-services.json` starts and runs, but sign-in, cloud sync and push
notifications do not work — those features need a Firebase project of your own. See
[Configuration](CONTRIBUTING.md#configuration).

## How to use

1. **Sign in.** Create an account with an email and password, or continue with Google. The first
   sign-in creates the user document everything else hangs off.
2. **Home.** Shows the current menstrual cycle summary, recent medical records and the news feed.
3. **Menstrual period.** Log the start and end of a cycle. The calendar view shows recorded cycles per
   month; the summary card shows the current cycle length.
4. **Medical records.** Add a record: pick a category, set the date, write notes, optionally attach a
   photo. Records are listed per month and open into a detail screen.
5. **News.** Browse health headlines; open an article for its summary and a link to the source.
6. **COVID-19.** View global and per-country numbers, and open the linked Q&A page.
7. **Profile.** Change your photo and details; sign out from here.

Everything except the public news and COVID-19 feeds requires an account. Data belongs to that
account: signing in on another device shows the same records once sync completes.

## Tech stack

| Layer | What is used |
|---|---|
| Language | Kotlin 2.4.21, JVM target 17 |
| Build | Gradle 9.9.2, Android Gradle Plugin 9.5.2, KSP 2.3.14 |
| SDK levels | `minSdk 24`, `compileSdk` / `targetSdk` 37 |
| UI | XML layouts + ViewBinding, Material Components 1.14.0, `material-calendar-view` 1.9.2 |
| Architecture | Single-module MVVM: `{Screen}ViewModel` + `LiveData`, coroutines 1.11.0 |
| Persistence | Room 2.8.5 (KSP), Firebase Firestore + Storage |
| Networking | Retrofit 3.0.0, OkHttp 5.5.1, Gson converter |
| Images | Coil 2.7.0, `android-image-picker` 3.1.0, `Android-Image-Cropper` 4.5.0, `circleimageview` 3.1.0 |
| Charts | MPChartLib 4.0.1 |
| Backend services | Firebase (Auth, Firestore, Storage, Messaging, Analytics, Remote Config, In-App Messaging) via BOM 35.2.0 |
| Auth | Firebase Authentication + `play-services-auth` 21.6.0 (legacy Google Sign-In API) |
| Tests | JUnit 4, Mockito / mockito-kotlin, `kotlinx-coroutines-test`, Hamcrest; Espresso for instrumented tests |

Versions are declared once in the root `build.gradle` `ext` block and applied in `app/build.gradle`.

## Project structure

One Gradle module, `:app`, package `com.anangkur.mediku`.

| Package | Responsibility |
|---|---|
| `feature/view/<screen>/` | One package per screen: Activity/Fragment, layout wiring, and its `{Screen}ViewModel`. |
| `feature/model/<area>/` | Feature-level models (`medical`, `menstrual`, `news`, `auth`, `covid19`, `about`). |
| `feature/mapper/` | Data model ↔ feature model mapping. |
| `feature/notification/` | Push and local notification handling. |
| `data/remote/` | Retrofit services (`service/`), wire DTOs (`model/`) and their mappers. |
| `data/local/` | Room database and DAO (`room/`), entities (`model/`) and their mappers. |
| `data/model/` | Shared data models, including `BaseResult`. |
| `base/` | Reusable scaffolding: `BaseActivity`, `BaseFragment`, `BaseAdapter`, `BaseDataSource`, `BaseErrorView`, `BaseFirebaseListener`, `BaseEndlessScrollAdapter`, `SingleSourceOfTruthStrategy`. |
| `util/` | Helpers: constants (`Const.kt`), extensions, image compression, force-update check, idling resource. |
| `widget/` | Locally maintained views, e.g. `MaterialLoadingButton`. |

## Architecture

```
feature/view ──> {Screen}ViewModel ──> data (Repository / DataSource)
                                           ├── remote: Retrofit services, Firebase SDKs
                                           └── local : Room DAO
```

- **MVVM.** Views observe `LiveData` from a ViewModel; the ViewModel owns state and calls the data
  layer. ViewModels never touch a `View`.
- **Repository / data source abstraction.** `data/Repository`, `data/RemoteRepository`,
  `data/LocalRepository` and `BaseDataSource` normalize results into `BaseResult`
  (`SUCCESS` / `ERROR` / `LOADING`), so views render one shape regardless of source.
- **Mappers.** `data/*/mapper` translates wire DTOs and Room entities; `feature/mapper` translates
  data models into the feature models views consume.
- **No DI framework.** Singletons (`Injection`, `ViewModelFactory`, Firebase SDK instances) are
  obtained directly; `ViewModelFactory` constructs each screen's ViewModel.
- **Offline behaviour.** Reads come from Room; the remote layer fills that cache.
  `SingleSourceOfTruthStrategy` decides which source wins for a screen.
- **Notifications.** `feature/notification` handles FCM messages and the local channel declared in the
  manifest.

More detail, including the per-package pattern table and the library inventory, is in
[`docs/engineering/technical-spec.md`](docs/engineering/technical-spec.md). Agent-oriented rules are in
[`AGENTS.md`](AGENTS.md).

## Local setup

Requirements:

- **JDK 17** (`java -version`). The build targets JVM 17; newer JDKs are untested.
- **Android Studio** with **Android SDK Platform 37** and a matching build-tools / emulator image.
- **Android 7.0 (API 24)** or newer on the device or emulator you run it on.

```bash
git clone https://github.com/anangkur/medi-ku.git
cd medi-ku
cp local.properties.example local.properties
# edit local.properties: sdk.dir=/path/to/Android/sdk
./gradlew :app:assembleDebug
```

Two files are yours to create; nothing else is needed for a build:

| File | Needed for | Where it comes from |
|---|---|---|
| `local.properties` | every build (`sdk.dir`); the news feed (`news.api.key`, or the `NEWS_API_KEY` env var, compiled into `BuildConfig.NEWS_API_KEY`) | copy `local.properties.example`; SDK path from your Android SDK install, key from <https://newsapi.org/register>. A blank key builds and makes the news screen report a clear "API key missing" error. |
| `app/google-services.json` | sign-in, cloud sync, push | optional — copy `app/google-services.json.example` and replace it with the real file from **your own** Firebase project (application id `com.anangkur.mediku`). The `com.google.gms.google-services` plugin is applied only when the file exists, so a fresh clone builds and runs without it. |

The full list of values — the Firebase web OAuth client id, the GitHub Actions secrets the deploy
workflow needs, the HTTP endpoints the app calls, and the release-signing note — is in
[CONTRIBUTING.md § Configuration](CONTRIBUTING.md#configuration).

## Build and test

`./gradlew :app:assembleDebug` builds the debug APK (`app/build/outputs/apk/debug/`);
`./gradlew testDebugUnitTest` runs the JVM unit tests. Every other command — `installDebug`, `check`,
lint, instrumented tests, dependency reports — is listed in
[CONTRIBUTING.md § Build and test](CONTRIBUTING.md#build-and-test).

CI: [`.github/workflows/build_and_test_on_open_pr.yml`](.github/workflows/build_and_test_on_open_pr.yml)
runs `lint`, `assembleDebug`, `assembleRelease` and `testDebugUnitTest` on every pull request and on
every push to `master`. A
second, manual workflow builds a debug or release variant and uploads it to Firebase App Distribution.

Unit tests live in `app/src/test/` and run on the JVM without a device. `app/src/androidTest/` is
reserved for instrumented tests and is currently empty; those need a device
(`./gradlew connectedDebugAndroidTest`).

## Debugging

- **Logcat.** Repository and network failures surface as `BaseResult.ERROR` and are logged; filter by
  package `com.anangkur.mediku`.
- **Database Inspector.** `mediku_database` is a Room database; use Android Studio's App Inspection →
  Database Inspector while a debug build runs.
- **Reproducing a failing case.** Install a clean debug build, then clear app data —
  `./gradlew :app:installDebug && adb shell pm clear com.anangkur.mediku` — and re-run the steps that
  failed. An empty list right after install is expected: reads are offline-first and the first load
  needs a network to fill the Room cache.
- **Without a device.** The JVM unit tests in `app/src/test/` exercise the data layer and its mappers —
  `./gradlew testDebugUnitTest`, no emulator involved. Screen behaviour still needs a device or
  emulator.

The catalogue of known failures — missing API key, sign-in broken without `google-services.json`,
Google Sign-In `DEVELOPER_ERROR`, dependency resolution — is in
[CONTRIBUTING.md § Debugging](CONTRIBUTING.md#debugging).

## Contributing

Three routes, all welcome; the detail — setup, commit convention, PR checklist, review expectation —
is in [CONTRIBUTING.md](CONTRIBUTING.md).

1. **Create an issue.** Bugs and feature requests go through the
   [issue templates](https://github.com/anangkur/medi-ku/issues/new/choose) (`Bug report`,
   `Feature request`); the issue form is the only public tracker. Security problems never go in a
   public issue — see [SECURITY.md](SECURITY.md).
2. **Create a pull request.** Branch, commit with
   [Conventional Commits](https://www.conventionalcommits.org/), and open the PR against `master`
   using the [pull request template](.github/pull_request_template.md). CI must be green and the
   checklist filled in.
3. **Branching strategy: trunk-based.** `master` is the trunk and must always build. Branches are
   short-lived (`feat/…`, `fix/…`, `docs/…`), rebase on `master` instead of merging it back, and are
   deleted after the merge. Direct pushes to `master` are not accepted.

## Security

Report vulnerabilities privately — see [SECURITY.md](SECURITY.md) for the threat model, what counts as
a secret here, and the advisory link. Never open a public issue for a security problem, and never
commit key material.

## License

[MIT](LICENSE) © 2021 Anang Kurniawan.

Bundled third-party assets and their licenses: [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)
(Comfortaa font, SIL OFL-1.1).

## Contact

**Anang Kurniawan** — [@anang_kur](https://twitter.com/anang_kur).

Bug reports and feature requests: [issue templates](https://github.com/anangkur/medi-ku/issues/new/choose).
Security reports: [SECURITY.md](SECURITY.md) (private advisory, not a public issue).
