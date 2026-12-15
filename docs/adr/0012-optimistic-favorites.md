# 0012 — Optimistic favorites with rollback

**Status:** Accepted

## Context
Tapping the heart should feel instant, but favorites must also be confirmed by a server. DummyJSON has no favorites
endpoint, so the backend is simulated (`SimulatedFavoritesApi`: 400 ms latency and a configurable failure rate,
20% in debug builds, 0% in release builds).

## Decision
The repository implements the update **optimistically**:
1. Write the new state to Room — the UI updates immediately through its `Flow`.
2. Call the server.
3. If the call fails, write the previous state back and return `Outcome.Failure`; the screen shows a message
   ([ADR 0006](0006-events-as-state.md)).

A `Mutex` serializes toggles, so rapid taps cannot both read the same old state (a check-then-act race).
The logic lives in the repository, so every screen gets the same behavior.

## Alternatives considered
- **Pessimistic update** (wait for the server, then update the UI): always consistent, but every tap takes as long
  as the network.
- **Queue writes with WorkManager:** guarantees delivery even if the app is closed, but adds eventual-consistency
  handling that this app does not need yet.
- **A lock per product** instead of one `Mutex`: allows parallel toggles of different products, but adds complexity
  for a rare case.

## Consequences
- Instant feedback, and a visible, explained rollback when the server rejects the change.
- A second tap during a running request waits for the first one to finish.
- Toggles run in `viewModelScope`: leaving the screen during the request cancels it, and the local state may stay
  unconfirmed. Writes that must complete would move to an application-wide scope or WorkManager.
