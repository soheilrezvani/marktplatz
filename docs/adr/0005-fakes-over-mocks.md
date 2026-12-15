# 0005 — Fakes instead of mocks

**Status:** Accepted

## Context
ViewModels, use cases and repositories need test doubles for their dependencies. The common choices are
mocking libraries (MockK, Mockito) or hand-written fakes.

## Decision
Use **hand-written fakes** that implement the real interfaces with working in-memory behavior:
`FakeProductRepository`, `FakeFavoritesRepository` (shared in `core:testing`), `FakeProductApi`,
`FakeFavoritesApi` and `FakeTimeProvider`. Where cheap, fakes use real library code — for example,
`FakeProductRepository` builds a real `Pager` over a list, so paging load states behave like production.
Fakes expose simple controls for failure cases (`failNextToggle`, `failWith`) and record calls where a test needs
to check them (`lastSearchQuery`, `requestedSkips`).

## Alternatives considered
- **MockK / Mockito:** quick to set up per test, but tests then describe *calls* (`verify { … }`) rather than
  *behavior*, break when internal call patterns change, and mocked flows easily diverge from real ones.

## Consequences
- Tests read like specifications: "toggle, and the detail shows it as a favorite."
- Fakes are reused across modules; failures are simulated in one line.
- Fakes are code to maintain, and must be kept faithful to the real implementations.
- A real `Pager` in the fake avoided a hang that occurred with hand-built `PagingData.from(...)` in combination
  with `asSnapshot()` — a concrete benefit of fakes that use real library behavior.
