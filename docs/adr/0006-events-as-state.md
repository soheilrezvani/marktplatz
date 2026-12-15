# 0006 — One-off events as state

**Status:** Accepted

## Context
Some outcomes must be shown to the user once, for example "Couldn't update favorites" after a rollback.
Common options are a `SharedFlow`, a `Channel`, or modeling the message as state.

## Decision
Model messages as **state**: the ViewModel holds `userMessage: UiText?`. The screen shows it in a snackbar and
then sends `UserMessageShown`, which clears it. A shared `UserMessageEffect` composable in `core:ui` implements the
UI side for all screens. On the list screen the message is part of `ProductListUiState`; on the detail screen,
whose content state is sealed, it is a separate `StateFlow`.

## Alternatives considered
| Option | Problem |
|---|---|
| `SharedFlow` (replay = 0) | Lost if nobody collects at that moment — e.g. during rotation or in the background |
| `SharedFlow` (replay = 1) | Shown again after every rotation |
| `Channel` | Delivered to one collector, but can still be lost in lifecycle edge cases |

## Consequences
- Messages are never lost and never shown twice; they survive configuration changes.
- Easy to test: assert on state, then send `UserMessageShown` and assert it is cleared.
- The UI must acknowledge each message — a small amount of extra code per screen, centralized in
  `UserMessageEffect`.
- Follows Google's guidance on UI events.
