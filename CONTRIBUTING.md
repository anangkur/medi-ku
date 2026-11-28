# Contributing to Medi Ku

Thanks for taking the time to contribute. This document covers everything you need to build the
app, run the checks, and get a change merged.

By participating you agree to the [Code of Conduct](CODE_OF_CONDUCT.md). To report a security
issue, follow [SECURITY.md](SECURITY.md) instead of opening a public issue.

## Ways to contribute

- **Open an issue.** Use the issue templates — `Bug report` and `Feature request` — from
  <https://github.com/anangkur/medi-ku/issues/new/choose>; blank issues are disabled, so pick a
  template. For a bug, include the app version, the Android version, the device and the steps that
  reproduce it.
- **Open a pull request.** Pick up an open issue, or describe the problem and the fix in the PR
  itself. The repository's [pull request template](.github/pull_request_template.md) asks for what
  changed, why, how it was verified and the checklist.
- **Improve the documentation or the test suite.** Both are as valuable as feature code.

## Local setup

Requirements:

- JDK 17 (`java -version` should report 17).
- Android Studio (any recent version) with **Android SDK Platform 37** and build-tools installed.
- An emulator or a device running Android 7.0 (API 24) or newer.

The fresh-clone commands — `git clone`, `cp local.properties.example local.properties`, then
`./gradlew :app:assembleDebug` — are written out once, in
[README § Local setup](README.md#local-setup). Run those first, then supply the values below.

## Configuration

Nothing below is committed to the repository. The values you supply live in `local.properties`
(gitignored) or in files you create locally.

| What | Read from | Required | Notes |
|---|---|---|---|
| Android SDK path | `local.properties` → `sdk.dir` | yes | Template in `local.properties.example`. |
| newsapi.org key | `local.properties` → `news.api.key`, or env `NEWS_API_KEY` | for the news feed | Compiled into `BuildConfig.NEWS_API_KEY`. A blank key makes the news screen raise a clear "API key missing" error. Get one at <https://newsapi.org/register>. |
| Firebase project config | `app/google-services.json` | for auth, sync, push | Template in `app/google-services.json.example`. Without it the app builds; sign-in and cloud features fail at runtime. |
| Firebase web OAuth client id | generated from `google-services.json` | for Google Sign-In | If your Firebase project has no web client (`client_type 3`), the build substitutes a clearly fake `default_web_client_id` so the app still compiles. |
| Firebase App Distribution app id and service credentials | GitHub Actions secrets `FIREBASE_APP_ID`, `CREDENTIAL_FILE_CONTENT` | only for the manual deploy workflow | Never committed. |

HTTP endpoints the app calls (hardcoded in `util/Const.kt`; only newsapi.org needs a key):

| Endpoint | Used for |
|---|---|
| `https://newsapi.org/v2/` | Health news (`apiKey` query parameter). |
| `https://api.covid19api.com/` | COVID-19 summary and per-country data. |
| `https://pomber.github.io/` | Historical COVID-19 time-series data. |
| `https://www.halodoc.com/tanya-jawab-seputar-virus-corona/` | External Q&A page opened from the COVID-19 screen. |

Release signing is not part of this repository: signing material is gitignored (`*.keystore`,
`*.pepk`, `keystore.properties`), and release builds are produced with a keystore you own.

## Build and test

```bash
./gradlew :app:assembleDebug      # build the debug APK
./gradlew :app:installDebug       # install it on a connected device/emulator
./gradlew testDebugUnitTest       # unit tests (JVM, no device needed)
./gradlew check                   # unit tests + lint
```

Unit tests live in `app/src/test/` and run on the JVM. CI runs `./gradlew lint`, `assembleDebug`,
`assembleRelease` and `testDebugUnitTest` on every pull request and every push to `master`.

## Debugging

- **Logcat.** Repository and network failures surface as `BaseResult.ERROR` and are logged; filter by
  package `com.anangkur.mediku`.
- **Database Inspector.** `mediku_database` is a Room database; use Android Studio's App Inspection →
  Database Inspector while a debug build runs.
- **Reproducing a bug.** Install a clean debug build and clear app data
  (`./gradlew :app:installDebug && adb shell pm clear com.anangkur.mediku`), then re-run the steps from
  the issue. Attach the relevant logcat lines to the issue or the PR.
- **Without a device.** The JVM unit tests in `app/src/test/` exercise the data layer and its mappers
  (`./gradlew testDebugUnitTest`); screen behaviour needs a device or emulator.

Known failures:

- **The news screen says the API key is missing.** `news.api.key` is blank in `local.properties` and
  `NEWS_API_KEY` is unset. Add the key and rebuild — it is compiled in, not read at runtime.
- **Sign-in fails, or the app behaves as if logged out.** Check that `app/google-services.json` exists
  and belongs to a project whose package is `com.anangkur.mediku`. Without it the Firebase plugin is
  not applied and auth cannot work.
- **Google Sign-In fails with `DEVELOPER_ERROR`.** The OAuth client in your Firebase project does not
  match the signing certificate of the build you installed. Register the debug keystore's SHA-1 in the
  Firebase / Google Cloud project, or build with the certificate that is already registered.
- **Lists are empty after a fresh install.** Reads are offline-first; the first load needs a network to
  fill the Room cache. This is not a bug.
- **Dependency problems.** `./gradlew :app:dependencies` prints the resolved graph;
  `./gradlew --refresh-dependencies` re-resolves after a version change.
- **A Gradle/AGP plugin resolution error after changing versions.** New versions belong in the `ext`
  block of the root `build.gradle`, not in `app/build.gradle`.

## Branching model

Trunk-based development. `master` is the only long-lived branch and must always build.

1. Branch off the latest `master` with a short-lived, descriptively named branch:
   `feat/menstrual-reminders`, `fix/news-paging`, `docs/contributing`.
2. Keep the branch small and rebase on `master` rather than merging it back in.
3. Open a pull request against `master`. Do not push directly to `master`.
4. Delete the branch after the merge.

## Commit messages

[Conventional Commits](https://www.conventionalcommits.org/): `<type>(<scope>): <subject>` in the
imperative mood, subject under ~72 characters.

| Type | Use for |
|---|---|
| `feat` | A user-visible feature. |
| `fix` | A bug fix. |
| `docs` | Documentation only. |
| `refactor` | Code change that neither fixes a bug nor adds a feature. |
| `test` | Adding or fixing tests. |
| `build` | Build system, Gradle, dependency or toolchain changes. |
| `ci` | Workflow changes. |
| `chore` | Maintenance that fits nothing above. |

Examples: `feat(news): cache articles for offline reading`, `fix(auth): handle cancelled Google sign-in`.

## Pull request checklist

- [ ] The branch is up to date with `master` and targets `master`.
- [ ] `./gradlew assembleDebug testDebugUnitTest` passes locally (that is what CI runs).
- [ ] A new behaviour has a unit test, or the PR explains why it cannot be tested.
- [ ] No secrets: no `google-services.json`, keystore, `.pepk`, `service-account*.json` or API key
      in the diff. Keys come from `local.properties` / environment variables only.
- [ ] Screens or layouts follow the existing package layout (see below) and use ViewBinding.
- [ ] New library versions are added to the `ext` block in the root `build.gradle`.
- [ ] The PR description says what changed, why, and how it was verified (commands, device, screenshots).
- [ ] Documentation that the change contradicts is updated in the same PR.

## Code conventions

- **Package layout:** screens live in `feature/view/<screen>/` with a matching `{Screen}ViewModel`;
  data access goes through `data/`; cross-cutting helpers live in `base/` and `util/`.
- **Architecture:** MVVM with `LiveData`. Views observe ViewModels; ViewModels call repositories.
  There is no DI framework — dependencies are obtained through the existing singletons and base classes.
- **Base classes first:** extend `BaseActivity`, `BaseFragment`, `BaseAdapter`, `BaseErrorView`
  instead of duplicating boilerplate.
- **Versions** are declared once in the root `build.gradle` `ext` block.
- **Formatting:** Kotlin style as used in the codebase (4-space indent, trailing commas in
  multi-line argument lists, no wildcard imports).

## Review

A maintainer reviews every pull request. Expect comments about scope, tests and secrets hygiene
before anything else. Small PRs get merged fastest.

## Related documents

- [README.md](README.md) — what the app is, install and use, project structure, architecture summary.
- [docs/engineering/technical-spec.md](docs/engineering/technical-spec.md) — the detailed architecture,
  patterns, library inventory and testing strategy.
- [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) — the standards every participant agrees to.
- [SECURITY.md](SECURITY.md) — threat model and the private vulnerability-reporting route.
- [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) — licenses of bundled third-party assets.
