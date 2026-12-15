# 0003 — Navigation 3 instead of Navigation Compose 2

**Status:** Accepted

## Context
The app needs type-safe navigation between independent feature modules, per-screen ViewModel scopes, and saved
state across process death.

## Decision
Use **Navigation 3**:
- The back stack is a plain list of `@Serializable` `NavKey`s that the app owns (`rememberNavBackStack`).
- Each feature exposes only its key and an entry function (`EntryProviderScope<NavKey>.productListEntry(...)`);
  the `app` module registers all entries and connects them.
- `rememberViewModelStoreNavEntryDecorator()` gives each screen its own ViewModel scope;
  `rememberSaveableStateHolderNavEntryDecorator()` keeps per-screen saved state.
- Keys carry primitive arguments (`ProductDetailKey(productId: Int)`), converted to domain types
  (`ProductId`) at the edge of the feature, so `core:model` does not need serialization.

## Alternatives considered
- **Navigation Compose 2 with type-safe routes:** mature and widely used, but the back stack is internal state
  of the `NavController`, which makes it harder to observe and test, and adaptive multi-pane layouts are more
  work.
- **A hand-written back stack:** possible, but would re-implement state saving and ViewModel scoping.

## Consequences
- Navigation is easy to reason about: opening a screen adds a key, going back removes the last one.
- Features stay decoupled; changing what a tap opens is a one-line change in `app`.
- Adaptive list-detail layouts (Navigation 3 scenes) are a straightforward future step.
- Navigation 3 is newer, so there are fewer community examples than for Navigation 2.
