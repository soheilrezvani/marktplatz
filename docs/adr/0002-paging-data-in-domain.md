# 0002 — `PagingData` in the domain layer

**Status:** Accepted

## Context
The product list and search are paged. The repository interfaces live in the pure-Kotlin domain layer.
Strict Clean Architecture would keep library types like `PagingData` out of the domain entirely.

## Decision
Repository interfaces return `Flow<PagingData<Product>>`. `core:domain` depends on `androidx.paging:paging-common`
(as `api`, because the type appears in public signatures).

## Alternatives considered
- **A custom paging abstraction in the domain** (e.g. `Page<T>` plus a loader interface), converted to
  `PagingData` in the UI layer. Fully "pure", but it re-implements what Paging already provides
  (load states, retries, invalidation) and adds a conversion layer that must be kept correct.
- **Paging only in the data and UI layers, exposing plain lists from the domain.** Loses incremental loading,
  which is the point of paging.

## Consequences
- `paging-common` is a pure Kotlin (multiplatform) artifact with no Android dependencies, so the domain stays
  JVM-testable and KMP-compatible.
- Tests can use `paging-testing` (`asPagingSourceFactory`, `asSnapshot`) directly.
- The domain is coupled to the Paging library. Replacing Paging would require changing domain interfaces —
  an acceptable trade-off for a library that is the de facto standard on Android.
