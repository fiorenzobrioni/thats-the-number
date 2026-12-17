# Keystores

One keystore lives in this folder, committed **on purpose**. It is not secret: its passwords are
written below.

| File | Alias | Store / key password | What it signs |
|---|---|---|---|
| `debug.keystore` | `thatsthenumber-debug` | `android` / `android` | Debug builds, and the debug-signed release APK CI builds for testing (`-PsignReleaseWithDebugKey`) |

Do not regenerate it: every debug install would have to be uninstalled. Committing it means
debug APKs from CI and from any machine share one signature and update each other in place, the
same arrangement as the family's apps. It is the game's own key (created on 17 Dec 2026, RSA 2048,
PKCS12, `CN=That's The Number Debug, O=callbackdev, C=IT`), not a copy of a sister's: each app's
debug builds are signed apart.

SHA-256 certificate fingerprints:

- `debug.keystore`: `71:C9:3B:62:6C:B8:DD:4E:6B:D9:99:16:BD:DD:96:80:19:2D:33:64:D2:06:E9:F6:B9:57:F4:07:A2:D6:AF:66`
- release key: `F4:6A:02:61:87:E0:51:58:B6:D9:E1:5F:CE:EC:9A:D7:31:A4:93:36:E4:83:08:10:30:E6:7A:A7:3A:60:4D:69`
  (the one published in the root README and pinned in `release.yml`; read by the owner with
  `keytool` on their own keystore, 17 Dec 2026)

## The release key

It must **never** enter the repo (`.gitignore` refuses `*.jks`, `*.keystore`, `*.p12`, `*.pfx`
outside `debug.keystore`). It signs every release for the life of the app, and a future Google
Play listing must reuse it, so losing it means players cannot update without uninstalling. It is
kept outside the repo, with the family's keys and an offline backup.

Reading its fingerprint (keytool asks for the store password):

```bash
keytool -list -v -keystore <the release keystore> -alias <its alias>
```

### In GitHub Actions

`release.yml` reads the key from four repository secrets (Settings, Secrets and variables, Actions),
the same names as the family's:

- `KEYSTORE_BASE64`: the keystore file, through `base64 -w0`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

The workflow decodes the keystore into the runner's temp folder, passes the rest to Gradle as
`ORG_GRADLE_PROJECT_*` variables, and stops by name if a secret is missing. Nothing secret is
written to the logs or to the command line. It then checks the APK's signature against the
fingerprint above, and refuses any other key. Run by hand (Actions, Release, "Run workflow") it is
a rehearsal: the same build and the same check, nothing published.

### Locally

Put the four properties in `~/.gradle/gradle.properties`:

```properties
THATSTHENUMBER_KEYSTORE=/absolute/path/to/the-release-keystore
THATSTHENUMBER_KEYSTORE_PASSWORD=...
THATSTHENUMBER_KEY_ALIAS=...
THATSTHENUMBER_KEY_PASSWORD=...
```

With all four set, `./gradlew :app:assembleRelease` signs with the release key; without them the
release build is unsigned, and `-PsignReleaseWithDebugKey` signs it with the debug key for
testing only.
