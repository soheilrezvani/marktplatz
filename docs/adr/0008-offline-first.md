# 0008 — Offline-first with Room as the single source of truth

**Status:** Accepted

## Context
Users should see products instantly on launch, keep seeing them without a connection, and never be left with an
empty screen because a refresh failed.

## Decision
- **Room is the single source of truth.** The UI reads only from the database; the network only writes into it.
- **Paging 3 with a `RemoteMediator`** loads pages from the API into Room. `initialize()` skips the initial
  refresh while the cache is younger than one hour.
- **The network call happens before the database transaction**, and the transaction writes the page and the
  remote key together. A failed refresh therefore never deletes cached data.
- **Favorites are a separate table,** so clearing products on refresh cannot delete them.
- **Search results are not cached.** They are loaded through a network-only `PagingSource`, because caching
  short-lived query results would fill the database with throwaway data.
- The detail screen observes the cached product; if it is not cached (e.g. opened from a deep link), it is loaded
  once from the network.

## Alternatives considered
- **Network-first with an in-memory cache:** simpler, but no offline support and a loading spinner on every launch.
- **Caching search results per query:** works offline for repeated searches, but needs eviction rules and
  increases database size for little benefit.

## Consequences
- Instant start and full offline browsing of previously loaded products, verified by tests and manual checks.
- More moving parts: entities, DAOs, mappers, remote keys and a mediator, each covered by tests.
- Search requires a connection; this is shown as a normal, recoverable error.
