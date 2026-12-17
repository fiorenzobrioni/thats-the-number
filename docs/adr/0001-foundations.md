# ADR 0001: Foundations

- Status: accepted
- Date: 2026-12-17

## Context

That's The Number starts from an empty repository: a set of number games, the counterpart of
That's The Word. The games are not decided yet, and there is no vision or plan. The owner asked for
the repository to be set up first, the same way as That's The Word and Tetto: configuration, stack,
structure, workflows, handling of the secrets, developer identity.

## Decisions

1. **Identity.** Developer namespace `callbackdev`, as the family: package and applicationId
   `com.callbackdev.thatsthenumber` (debug: `.debug`), the convention plugins `thatsthenumber.*`,
   the Gradle property `thatsthenumber.versionName`, the release properties `THATSTHENUMBER_*`.
   Author Fiorenzo Brioni, licence GPL-3.0-or-later, as That's The Word. The applicationId is final
   from the first release.
2. **The build is That's The Word's** (`origin/main` of 17 Dec 2026: the KSP runs one at a time and
   checked, the migration tests' schemas), **at Tetto's newer versions**: AGP 9.5.3, KSP 2.3.15,
   Compose BOM 2026.12.00, Hilt 2.61, Robolectric 4.18.1 with the tests on Android 17's image,
   compile SDK 37.2. Gradle is That's The Word's 9.9.1. Glance and WorkManager are left out of the
   catalog: there is no widget.
3. **The workflows**: CI is Tetto's (pull requests and `main` only, Google's mirror of Maven Central,
   Robolectric's images kept between runs). The release is That's The Word's, which refuses to
   publish while no fingerprint is pinned or when it does not match, with the same two steps added.
4. **The permission gate** is That's The Word's list, the widest of the two: what a game might be
   tempted by (the advertising id, accounts) is on it.
5. **A module joins the build with its first code**: `:app`, `:core:model` (the appearance's enums,
   which the theme reads), `:core:designsystem`, `:core:testing`. Nothing of the word game's own was
   carried: no tiles, no keyboard, no feedback colours, no words.
6. **Signing, as the family.** The game's own debug keystore, committed for good; the release key in
   the four repository secrets, put there by the owner on 17 Dec 2026. Its fingerprint,
   read by the owner the same day, is pinned in `release.yml`, which refuses an APK signed by any
   other key, and published in `keystore/README.md` and the root README.
7. **Three interface languages** (English, Italian, Spanish), as That's The Word. Assumed, not asked:
   the family's other apps have two. To be confirmed with the vision.
8. **Placeholders, to be replaced**: the start page (the name and «In the making»), the launcher icon
   (a number sign on blue) and the README's badge colour.

## Consequences

- A change in the sisters' build-logic is not inherited: it is copied here by hand when it matters.
- `VISION.md` and `PLANNING.md` do not exist. No comment in the code cites them; when they come, they
  take the family's form.
