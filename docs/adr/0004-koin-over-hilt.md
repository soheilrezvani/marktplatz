# 0004 — Koin instead of Hilt

**Status:** Accepted

## Context
The app needs dependency injection across modules, ViewModel injection with runtime parameters (the product id),
and `SavedStateHandle` support. A future goal is to share the data layer with iOS via Kotlin Multiplatform.

## Decision
Use **Koin**. Each module provides its own Koin module (`networkModule`, `databaseModule`, `dataModule`, one per
feature), and `app` starts Koin with all of them. Runtime parameters are passed with `parametersOf(...)`.
The domain layer stays free of DI annotations; use cases are registered in the feature modules that use them.

## Alternatives considered
- **Hilt:** compile-time verification of the dependency graph and first-party Android support, but
  Android-only — it would block sharing the data layer with iOS.
- **kotlin-inject / Metro:** compile-time and multiplatform, but smaller ecosystems and less familiar to most
  Android teams.
- **Manual DI:** no library, but a lot of boilerplate as the graph grows.

## Consequences
- The data layer (Ktor, Room 3, Koin) is ready for Kotlin Multiplatform.
- Missing bindings are found at **runtime**, not compile time. Mitigation: every screen is exercised in tests,
  and a Koin module verification test can be added to CI.
- No annotation processing for DI, which keeps builds a little faster.
