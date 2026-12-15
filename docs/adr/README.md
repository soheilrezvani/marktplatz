# Architecture Decision Records

Each record describes one significant decision: its context, the decision itself, the alternatives that were
considered, and the consequences that were accepted.

| ADR | Decision | Status |
|---|---|---|
| [0001](0001-architecture.md) | Clean Architecture, UDF and feature modules | Accepted |
| [0002](0002-paging-data-in-domain.md) | `PagingData` in the domain layer | Accepted |
| [0003](0003-navigation-3.md) | Navigation 3 instead of Navigation Compose 2 | Accepted |
| [0004](0004-koin-over-hilt.md) | Koin instead of Hilt | Accepted |
| [0005](0005-fakes-over-mocks.md) | Fakes instead of mocks | Accepted |
| [0006](0006-events-as-state.md) | One-off events as state | Accepted |
| [0007](0007-single-error-boundary.md) | A single error boundary in the data layer | Accepted |
| [0008](0008-offline-first.md) | Offline-first with Room as the single source of truth | Accepted |
| [0009](0009-room-3.md) | Room 3 instead of Room 2 | Accepted |
| [0010](0010-jvm-ui-and-screenshot-tests.md) | UI and screenshot tests on the JVM | Accepted |
| [0011](0011-compose-stability.md) | Compose stability configuration | Accepted |
| [0012](0012-optimistic-favorites.md) | Optimistic favorites with rollback | Accepted |

**Adding a decision:** copy [0000-template.md](0000-template.md) with the next number. If a decision changes, write
a new ADR and mark the old one as *Superseded* — records are not rewritten, so the history stays readable.
