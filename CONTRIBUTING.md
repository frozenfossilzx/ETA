# Contributing to ECCO Text Assistant

Thanks for helping out! The workflow is simple:

1. **Fork** the repo (or create a branch if you have write access).
2. Branch from `main`: `git checkout -b feature/short-description` (or `fix/...`).
3. Keep changes focused. One feature or fix per pull request.
4. Run `./gradlew testDebugUnitTest assembleDebug` before pushing. CI runs the same.
5. Open a pull request against `main` and describe what changed and how you tested it.

## Commit messages

Short, imperative subject line, e.g. `Add per-app reply override` or `Fix duplicate replies on WhatsApp`.

## Reporting bugs

Please include: phone model, Android version, the messaging app (and its version), and whether
that app's notification shows a **Reply** button. Without an inline Reply button ECCO cannot answer.

## Code layout

See the *Project structure* section of the README. Business logic that can be tested without
Android (like `ReplyThrottle`) should live in plain Kotlin classes with unit tests.
