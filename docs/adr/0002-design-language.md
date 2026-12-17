# ADR 0002: The family's design language

- Status: accepted
- Date: 2026-12-17

## Context

The family's apps share one visual language, kept as code and copied from app to app. That's The
Word already bent it to a game: capitals, livelier springs.

## Decisions

1. **The design system is copied** into `:core:designsystem` from That's The Word: `Scheme.kt` (two
   generated dresses, Paper and Vivid, made by Chiaro's `tools/gen_scheme.py` and never hand-edited;
   when Chiaro regenerates them, they are copied again), `Type.kt` (Google Sans by default, Inter,
   the phone's sans), `Shape.kt`, `Motion.kt` (springs, a 100 ms fade under reduced motion),
   `PageWidth.kt` (the centred column on an open foldable). Vivid is the default, dynamic colour is
   off by default. Both fonts are the same files.
2. **A game's type roles are kept**: `wordmark` (the name), `eyebrow` (a short line in capitals),
   `heroNumber` (one large number, tabular), and the `playful` spring. The capitals are drawn, never
   written in a string.
3. **What belongs to the word game stays there**: the letter tile, the keyboard, the feedback's
   colours and shapes, the sounds. This game's own come with its design.
4. **The tests come along**: every Material role follows the typeface setting, every text ink is at
   4.5:1 on every ground in both dresses and themes, and the shared accessibility checks of
   `:core:testing`.

## Consequences

- The code does not name the sister apps (the family's rule): the provenance lives in this record.
