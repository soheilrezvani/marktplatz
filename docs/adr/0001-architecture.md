# 0001 — Clean Architecture, UDF and feature modules

**Status:** Accepted

## Context
The app needs a structure that is easy to test, keeps Android details out of business logic, and lets features be
developed and built independently. It should also be easy for a new reader to navigate.

## Decision
- **Layers:** UI → Domain ← Data. The domain (`core:domain`, `core:model`) is pure Kotlin and depends on nothing
  Android-specific. The data layer implements the domain's repository interfaces.
- **Unidirectional data flow:** each ViewModel exposes state (`StateFlow`, or `Flow<PagingData>` for paged lists)
  and receives input through one `onAction(action)` function with a sealed action type.
- **Stateless screens:** every screen is split into a `Route` (connects to the ViewModel) and a `Screen`
  (state in, callbacks out), so it can be previewed and tested without a ViewModel.
- **Modules by feature and by layer.** Features never depend on each other; only `app` connects them.
  Implementations in `core:data` are `internal` and exposed only as interfaces through dependency injection.
- **Dependency visibility follows the public API:** a module uses `api` for a dependency whose types appear in its
  public signatures, and `implementation` otherwise.
- **Shared build configuration** lives in convention plugins (`build-logic`), so each module's build file only
  states what is specific to it.
- **Use cases only where they add logic.** `ObserveProductDetailUseCase` (combines two repositories) and
  `SearchProductsUseCase` (query rules) exist; a toggle-favorite use case would only forward one call, so
  ViewModels call that repository directly.

## Alternatives considered
- **Single module:** simpler at first, but the dependency rules would be conventions, not enforced by the build.
- **A use case for every repository call:** uniform, but adds many classes without logic and hides where the real
  logic is.
- **MVI with reducers:** more ceremony than this app's state needs; UDF with sealed actions gives the same
  predictability.

## Consequences
- The compiler enforces the architecture: a feature cannot reference a repository implementation or another feature.
- Domain and data logic is testable with plain JVM tests and fakes.
- More modules and build files, mitigated by convention plugins.
- Contributors need to judge when a use case is justified; this ADR is the reference.
