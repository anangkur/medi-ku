# Security Policy

## Supported versions

Only the `master` branch is supported. Fixes are made there; older commits and forks are not patched.

## Reporting a vulnerability

**Do not open a public issue for a security problem.**

Report it privately through GitHub Security Advisories:

<https://github.com/anangkur/medi-ku/security/advisories/new>

Please include: the affected screen or file, steps to reproduce, the impact you think it has, and
the app version (`versionName` in `app/build.gradle`) or commit hash. Expect an initial response
within about a week; this is a personal project maintained in spare time, not a commercial SLA.

## Threat model, in plain terms

What the app handles:

- **Account identity** — email/password and Google sign-in through Firebase Authentication.
- **Health data** — menstrual period entries and medical records, stored per user in Firebase
  Firestore and cached locally in Room. Profile photos go to Firebase Storage.
- **Third-party content** — health news headlines from newsapi.org and COVID-19 statistics from
  public APIs. Nothing from these services is user-specific.

What the app does *not* do today, and what that means:

- There is no certificate pinning and no custom transport security configuration; traffic relies on
  platform TLS defaults.
- Input validation is done in the client only. Firestore security rules in the Firebase project are
  the real access boundary — anyone running their own build of the app talks to their own project,
  not to yours.
- Release builds ship with R8 minification disabled (`minifyEnabled false`), so the release APK is
  not obfuscated.
- The bundled news key is a client-side credential: it is compiled into `BuildConfig`, so anyone with
  the APK can read it. Treat it as a quota-limited identifier, never as a secret you rely on.
- Google Sign-In uses the legacy `com.google.android.gms.auth.api.signin` API (see the note in the
  root `build.gradle`); migration to Credential Manager is a known, tracked gap.

## Secrets: what may and may not be committed

Never commit:

- Android signing material: `*.jks`, `*.keystore`, `*.pepk`, `keystore.properties`.
- `app/google-services.json` — it identifies your Firebase project and must be supplied per
  developer (see `app/google-services.json.example`).
- `local.properties`, which holds your SDK path and your own `news.api.key`.
- Service-account JSON, Play Console credentials, or any API key with write access.

Safe by design, but worth understanding:

- The Firebase *client* API key inside `google-services.json` is not a secret — it is embedded in
  every build of every Firebase Android app. Restrict it in the Google Cloud console by Android
  package name and signing-certificate SHA-1 instead of trying to hide it.
- Keys read at build time from `local.properties` or environment variables end up in the APK if
  they are wired into `BuildConfig`. Assume any value that reaches the client is public.

If you find key material committed in this repository or its history, report it privately using the
advisory link above. The maintainer rotates the credential and purges it; do not open a PR that
"helpfully" deletes the file without telling anyone — the credential still needs rotating.

## Out of scope

- Vulnerabilities in Firebase, Google Play services, Retrofit, OkHttp or other dependencies —
  report those upstream (we track them with Dependabot).
- Vulnerabilities in newsapi.org or the public COVID-19 APIs.
- Reports that only say "the APK can be decompiled", "debug builds allow debugging", or "the
  Firebase client key is in the APK" — these are expected behaviour, documented above.
- Denial of service against a personal Firebase project.
