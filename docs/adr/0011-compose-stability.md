# 0011 — Compose stability configuration

**Status:** Accepted

## Context
Compose compiler reports (enabled with `-Pmarkplatz.composeReports=true`) showed 5 unstable classes in
UI modules:
- `UiText.Resource` holds `args: List<Any>`, and a plain `List` is not known to be immutable, so every UI state
  containing a message was unstable.
- Domain models (`ProductId`, `Availability`, …) come from `core:model`, which is compiled without the Compose
  compiler, so Compose treats them as unstable.

With strong skipping (default since Kotlin 2.0.20), composables with unstable parameters can still skip, but they
compare those parameters by identity. UI state objects are recreated on each emission, so equal-but-new instances
caused unnecessary recompositions.

## Decision
- Mark `UiText.Dynamic` and `UiText.Resource` as `@Immutable` — they are never modified after creation.
- Add a [stability configuration file](../../compose_compiler_config.conf) that declares `core:model` classes stable.
  `core:model` stays free of Compose dependencies.
- Use `ImmutableList` in UI models (e.g. the gallery's image list).
- Keep compiler reports available behind a Gradle property, off by default.

## Alternatives considered
- **Annotate domain models with `@Stable`/`@Immutable`:** requires a Compose runtime dependency in the pure-Kotlin
  model module.
- **Wrap every domain type in a UI-specific class:** works, but duplicates models for little benefit.
- **Rely on strong skipping alone:** acceptable for parameters that keep their identity (e.g. `LazyPagingItems`),
  but not for state objects that are recreated with equal content.

## Consequences
- Unstable classes in UI modules: 5 → 0.
- The configuration file is a promise: `core:model` must stay immutable (`val`s, data and value classes, enums).
  A mutable class added there would be wrongly treated as stable.
