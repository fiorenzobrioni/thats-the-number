<div align="center">

# 🔢 That's The Number

**A set of number games. Played on your phone, sent nowhere.**

Free and open source, no account, no ads, no tracking, and no permission to use the internet
at all.

![Platform](https://img.shields.io/badge/platform-Android-007DB6?labelColor=FCFAF6)
![CI](https://img.shields.io/github/actions/workflow/status/fiorenzobrioni/thats-the-number/android-ci.yml?branch=main&label=CI&labelColor=FCFAF6&color=007DB6)
![License](https://img.shields.io/badge/license-GPL--3.0--or--later-007DB6?labelColor=FCFAF6)
![minSdk](https://img.shields.io/badge/minSdk-34-70569C?labelColor=FCFAF6)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-F1A000?labelColor=FCFAF6)
![Compose](https://img.shields.io/badge/UI-Compose%20Material%203-007DB6?labelColor=FCFAF6)
![Internet](https://img.shields.io/badge/INTERNET%20permission-none-007DB6?labelColor=FCFAF6)

</div>

> **Status: version 1.0.0 is built and not yet released.** It is the first of ten: today's number, a
> hidden number a day in three scripts (Factors, Digits and Numerals), with its page, its keyboards,
> its motion and the card a game ends on, saved row by row on the phone.
> [VISION.md](VISION.md) says what the app will be, [PLANNING.md](PLANNING.md) how it is made, one
> game at a time. There is no release to install yet: this page is a placeholder until there is.

## Principles

| | |
|---|---|
| 🔒 **Offline and private** | no `INTERNET` permission: That's The Number sends nothing. The build fails if a network, location, advertising id, camera, microphone, contacts, accounts, storage or installed-apps permission appears |
| 📖 **Open** | the code under the GPL, the APK built by CI |
| 🔋 **Battery is a feature** | no service, no polling, nothing running while the game is not on screen |

## Install

Android 14 (API 34) or newer. There is no release yet. When there is one, put the APK and its
`.sha256` file in one folder and run `sha256sum -c thats-the-number-vX.Y.Z.apk.sha256` to verify the
download. To check that the APK is genuine, compare its signing certificate
(`apksigner verify --print-certs`, or AppVerifier on the phone) with this SHA-256 fingerprint:

```
F4:6A:02:61:87:E0:51:58:B6:D9:E1:5F:CE:EC:9A:D7:31:A4:93:36:E4:83:08:10:30:E6:7A:A7:3A:60:4D:69
```

## Build

Requires JDK 21 (the one bundled with Android Studio works) and the Android SDK.

```bash
./gradlew :app:assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
./gradlew test                      # unit tests, every module
./gradlew :app:lintDebug            # lint, every module
./gradlew spotlessApply             # format the code
./gradlew :app:checkForbiddenPermissions
```

For an installable minified build to test with:
`./gradlew :app:assembleRelease -PsignReleaseWithDebugKey`. It is signed with the debug key
committed in `keystore/`, on purpose, so builds from CI and any machine share one signature.
Debug builds carry `applicationIdSuffix ".debug"` and install side by side with the release.

CI runs formatting, the permission check, the tests and lint **before** building the APKs,
so a red suite never produces an installable artifact. A `vX.Y.Z` tag runs the same gates,
then publishes the signed APK, its checksum and the R8 mapping, with the matching
[CHANGELOG.md](./CHANGELOG.md) section as the release notes.

## Tech stack

- **Kotlin** 2.4, **Jetpack Compose** with Material 3, Gradle 9.9 and AGP 9.5, minSdk **34**
  (Android 14), target and compile SDK **37**
- **Hilt**, **Coroutines** and **Flow**; **Room** and **DataStore** for what is kept;
  **Navigation 3** for the pages
- Compose UI tests with Robolectric, accessibility checks included

## Project structure

```text
thats-the-number/
├── app/                    # Application, MainActivity, the shell, DI
├── core/
│   ├── model/              # pure Kotlin data classes
│   ├── domain/             # pure Kotlin: the game engine, every rule tested on the JVM
│   ├── data/               # Room and DataStore: the games kept, the settings, the clock
│   ├── designsystem/       # theme, type, shapes, motion; the game's tiles and keys
│   └── testing/            # shared UI test helpers (accessibility, page walks)
├── feature/
│   └── game/               # the daily's page in its three scripts, the end card
├── build-logic/            # convention plugins, the forbidden-permission check
├── docs/adr/               # the architecture decision records
└── keystore/               # the shared debug key (deliberately committed)
```

Each module joins the build with its first code. `:core:model` and `:core:domain` are pure Kotlin: a
class in them that needs a `Context` is in the wrong module.

## Project documentation

| File | Contents |
|---|---|
| [docs/adr/](./docs/adr/) | the architecture decision records |
| [CHANGELOG.md](./CHANGELOG.md) | what shipped, per version; a section is written before its tag |
| [CLAUDE.md](./CLAUDE.md) | the operating rules for AI-assisted development in this repo |

## The family

That's The Number belongs to a family of focused apps with the same look and the same rules:
[Chiaro](https://github.com/fiorenzobrioni/chiaro) (weather),
[Passo](https://github.com/fiorenzobrioni/passo) (step counter),
[Tempo](https://github.com/fiorenzobrioni/tempo) (clock and agenda),
[Tetto](https://github.com/fiorenzobrioni/tetto) (budget),
[Saldo](https://github.com/fiorenzobrioni/saldo) (personal finance) and
[That's The Word](https://github.com/fiorenzobrioni/thats-the-word), the word game it is the
counterpart of. Each stands alone.

## License

[GPL-3.0-or-later](./LICENSE) © 2026 Fiorenzo Brioni. The name *That's The Number* and its mark are
not covered by the licence.

[Google Sans](https://fonts.google.com/specimen/Google+Sans) and
[Inter](https://github.com/rsms/inter) under the SIL Open Font License 1.1. Full attributions in
[licenses/](./licenses/).
