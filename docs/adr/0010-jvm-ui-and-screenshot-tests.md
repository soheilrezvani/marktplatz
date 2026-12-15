# 0010 — UI and screenshot tests on the JVM

**Status:** Accepted

## Context
Logic was covered by unit tests, but nothing verified what users see: each screen state, user interactions,
dark mode, large fonts and accessibility labels. Tests should run in CI on every pull request without an emulator.

## Decision
- **Compose UI tests and screenshot tests run on the JVM with Robolectric**, set up by one convention plugin
  (`markplatz.android.roborazzi`) applied to all feature modules and the design system.
- **UI tests** drive the stateless screens with fake state and record the actions they send. Nodes are found by
  text and content description, with strings read from resources.
- **Screenshot tests** use **Roborazzi** to capture every screen state in **light, dark and 150% font size**.
  Reference images are committed next to the tests (`src/test/screenshots/`).
- CI runs `verifyRoborazziDebug` and uploads difference images when verification fails.
- Previews and tests share the same sample data, so they cannot drift apart.

## Alternatives considered
- **Instrumented tests on an emulator:** closest to a real device, but slow and fragile in CI.
- **Paparazzi:** renders with layoutlib without Robolectric, but doesn't support the same interaction tests,
  so UI and screenshot tests would need two setups.
- **Manual checks only:** visual regressions (e.g. broken dark mode) would reach `main` unnoticed.

## Consequences
- Fast, device-free tests for every screen state; visual changes are visible in pull requests as image diffs.
- Robolectric rendering is not pixel-identical to real devices. References are recorded on macOS and verified on
  Linux in CI; text rendering can differ slightly between the two. If that causes failures, references will be
  recorded on Linux in CI rather than adding a pixel tolerance, so that real regressions are not hidden.
- Robolectric is pinned to SDK 36 until it supports the app's compile SDK.
- Intended UI changes require re-recording and reviewing the reference images in the same pull request.
