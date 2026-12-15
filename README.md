<h1 align="center">Marktplatz 🛒</h1>

<p align="center">
  An offline-first Android shopping app, built to showcase modern Android engineering:<br/>
  <b>Jetpack Compose · multi-module Clean Architecture · Paging 3 with RemoteMediator · screenshot-tested UI · Baseline Profiles</b>
</p>

<p align="center">
  <a href="https://github.com/soheilrezvani/marktplatz/actions/workflows/ci.yml"><img src="https://github.com/soheilrezvani/marktplatz/actions/workflows/ci.yml/badge.svg" alt="CI"/></a>
  <img src="https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose"/>
  <img src="https://img.shields.io/badge/minSdk-26-3DDC84?logo=android&logoColor=white" alt="minSdk 26"/>
  <img src="https://img.shields.io/badge/license-MIT-blue" alt="License"/>
</p>

<p align="center">
  <img src="docs/media/demo.gif" alt="Demo: browsing, searching, opening a product and adding it to favorites" width="300"/>
</p>

> *Marktplatz* is German for *marketplace*.

---

## Contents

- [Highlights](#highlights)
- [Screenshots](#screenshots)
- [Architecture](#architecture)
- [Tech stack](#tech-stack)
- [Performance](#performance)
- [Testing](#testing)
- [Code quality and CI](#code-quality-and-ci)
- [Accessibility](#accessibility)
- [Architecture decisions](#architecture-decisions)
- [Getting started](#getting-started)
- [What's next](#whats-next)

---

## Highlights

| | |
|---|---|
| ⚡ **28% faster cold startup** | Baseline Profile generated from the main user journey, measured with Macrobenchmark |
| 📴 **Offline-first** | Room is the single source of truth; cached products appear instantly and survive failed refreshes |
| 🔎 **Reactive search** | Debounced, cancels outdated requests, restores the query after process death |
| ❤️ **Optimistic favorites** | Instant UI update, server sync afterwards, automatic rollback on failure, race-free under rapid taps |
| 🧪 **Screenshot-tested UI** | Every screen state in light, dark and 150% font size, verified in CI on every pull request |
| 🧱 **Enforced architecture** | 10 modules, convention plugins, feature modules that never depend on each other |

## Screenshots

These are the **reference images of the screenshot test suite** — CI compares against them on every pull request,
so they always show the current UI.

| Product list | Product detail | Dark mode | 150% font size |
|---|---|---|---|
| <img src="feature/productlist/src/test/screenshots/list_products_light.png" width="190"/> | <img src="feature/productdetail/src/test/screenshots/detail_success_light.png" width="190"/> | <img src="feature/productdetail/src/test/screenshots/detail_success_dark.png" width="190"/> | <img src="feature/productdetail/src/test/screenshots/detail_success_large_font.png" width="190"/> |

## Architecture

Marktplatz follows Clean Architecture with **unidirectional data flow (UDF)**: stateless screens send actions to a
ViewModel and render the state it exposes.

```mermaid
flowchart LR
    subgraph UI["UI layer · feature modules"]
        Screen["Stateless Screen"] -- "actions" --> VM["ViewModel"]
        VM -- "StateFlow / PagingData" --> Screen
    end
    subgraph Domain["Domain · pure Kotlin"]
        UC["Use cases"]
        RI["Repository interfaces"]
    end
    subgraph Data["Data layer"]
        Repo["Offline-first repositories"]
        RM["RemoteMediator"]
        DB[("Room · single source of truth")]
        API["Ktor API"]
    end
    VM --> UC --> RI
    VM --> RI
    Repo -. implements .-> RI
    Repo --> DB
    RM --> API
    RM --> DB
```

**Key principles**

- **Room is the single source of truth.** The network only writes into the database; the UI only reads from it.
- **Typed errors end to end.** Failures are mapped once, at the data boundary, into a sealed `AppError`. The UI maps
  every case to a message with an exhaustive `when` — adding an error type fails the build until it is handled.
- **Stateless screens.** Each screen is split into a `Route` (connects to the ViewModel) and a `Screen`
  (state in, events out), so every screen can be previewed and tested without a ViewModel.
- **Use cases only where they add logic.** ViewModels call repositories directly when a use case would only forward
  a call ([ADR 0001](docs/adr/0001-architecture.md)).

### How offline-first paging works

```mermaid
sequenceDiagram
    participant UI as Compose UI
    participant P as Pager
    participant DB as Room
    participant RM as RemoteMediator
    participant API as DummyJSON API

    UI->>P: collect PagingData
    P->>RM: initialize()
    RM-->>P: skip refresh if the cache is younger than 1 hour
    P->>DB: load from PagingSource
    DB-->>UI: cached products, instantly
    Note over UI,DB: the user scrolls to the end of the cached data
    P->>RM: load(APPEND)
    RM->>API: GET /products?limit=20&skip=n
    API-->>RM: next page
    RM->>DB: one transaction: products + remote key
    DB-->>UI: invalidation → new products appear
```

The network call runs **before** the database transaction, so a failed refresh never clears the cached list — the
user keeps their products and sees a short message instead.

### Modules

```mermaid
graph TD
    app[":app"]
    list[":feature:productlist"]
    detail[":feature:productdetail"]
    data[":core:data"]
    network[":core:network"]
    database[":core:database"]
    ui[":core:ui"]
    ds[":core:designsystem"]
    domain[":core:domain"]
    model[":core:model"]

    app --> list & detail & data & network & database & ds
    list & detail --> domain & ui & ds & model
    ui --> domain & ds
    data --> domain & network & database
    domain --> model
```

| Module | Responsibility |
|---|---|
| `app` | Wiring only: Koin setup, navigation, theme |
| `feature:productlist` | Paged product grid, search, favorites |
| `feature:productdetail` | Product detail, image gallery, favorites |
| `core:domain` | Repository interfaces, use cases, `AppError`, `Outcome` — pure Kotlin |
| `core:model` | Domain models (`Product`, `Money`, `ProductId`, …) — pure Kotlin |
| `core:data` | Repository implementations, RemoteMediator, error mapping |
| `core:network` | Ktor client, DTOs, product and favorites APIs |
| `core:database` | Room 3 database, entities, DAOs, schema history |
| `core:designsystem` | Theme, design tokens, stateless components — no module dependencies |
| `core:ui` | Shared domain-aware UI: error messages, price formatting, loading/error/empty views |
| `core:testing` | Fakes, test data builders, `MainDispatcherRule` |
| `build-logic` | Gradle convention plugins shared by all modules |

**Rules enforced by the build:** feature modules never depend on each other (only `app` connects them);
`core:model` and `core:domain` have no Android dependencies; implementations in `core:data` are `internal` and only
reachable as interfaces through dependency injection.

## Tech stack

| Area | Technology |
|---|---|
| Language | Kotlin, Coroutines, Flow |
| UI | Jetpack Compose, Material 3, kotlinx.collections.immutable |
| Navigation | Navigation 3 |
| Paging | Paging 3 with `RemoteMediator` |
| Persistence | Room 3 (driver API, KSP) |
| Networking | Ktor 3 (OkHttp engine), kotlinx.serialization |
| Dependency injection | Koin |
| Images | Coil 3 |
| Testing | JUnit, Truth, Turbine, paging-testing, Ktor `MockEngine`, Robolectric, Compose UI test, Roborazzi |
| Performance | Baseline Profiles, Macrobenchmark, Compose compiler reports |
| Quality | detekt, ktlint (Spotless), Kover, Android Lint, GitHub Actions, Dependabot |
| Build | Gradle convention plugins, version catalog |

Product data comes from the [DummyJSON](https://dummyjson.com) API. DummyJSON has no favorites endpoint, so the
favorites backend is **simulated** (with latency and a configurable failure rate) to demonstrate optimistic updates
with rollback ([ADR 0012](docs/adr/0012-optimistic-favorites.md)).

## Performance

### Startup

A Baseline Profile is generated from the app's main user journey (launch and scroll the product list), so that code
is compiled ahead of time at install instead of being interpreted on first runs.

Measured with **Macrobenchmark**, cold startup (`StartupMode.COLD`), 10 iterations,
on Pixel 9, Pixel 10 emulator, Android 15, 17:

| Compilation mode | `timeToInitialDisplay` (median) |
|---|---|
| No pre-compilation (`CompilationMode.None`) | 612 ms |
| With Baseline Profile (`CompilationMode.Partial`) | 438 ms |
| **Improvement** | **−174 ms (−28%)** |

```bash
./gradlew :app:generateBaselineProfile      # regenerate the profile (device or emulator with API 33+)
```

The benchmarks live in `:baselineprofile` and are run manually on a physical device or emulator, not in CI.

### Compose stability

Compose compiler reports showed that UI state classes were unstable — `UiText` contains a `List`, and domain models
come from a module compiled without the Compose compiler. Using `@Immutable` and a
[stability configuration file](compose_compiler_config.conf), unstable classes in UI modules went from
**5 to 0** ([ADR 0011](docs/adr/0011-compose-stability.md)).

```bash
./gradlew assembleDebug -Pmarkplatz.composeReports=true   # reports in <module>/build/compose-reports
```

## Testing

| Level | What is tested | Tools |
|---|---|---|
| Unit | Models (money rounding, validation), mappers, use cases, error mapping | JUnit, Truth |
| ViewModel | State transitions, retry, search debounce, process-death restore | Turbine, virtual time, fakes |
| Data | RemoteMediator, repositories, DAOs, rollback, concurrent toggles | Robolectric, in-memory Room, `MockEngine` |
| UI | Every screen state, user actions, accessibility descriptions | Compose UI test on Robolectric |
| Screenshot | Every screen state in light, dark and 150% font size | Roborazzi, verified in CI |

All tests run on the JVM — no emulator is needed, locally or in CI. Test doubles are hand-written **fakes**, not
mocks ([ADR 0005](docs/adr/0005-fakes-over-mocks.md)).

```bash
./gradlew test                     # all unit, UI and screenshot tests
./gradlew verifyRoborazziDebug     # compare screenshots with the committed references
./gradlew recordRoborazziDebug     # update the references after an intended UI change
./gradlew koverHtmlReport          # coverage report
```

## Code quality and CI

Every pull request runs:

```
spotlessCheck → detekt → lintDebug → testDebugUnitTest → verifyRoborazziDebug → koverXmlReport
```

If screenshots differ, the difference images are uploaded as a build artifact. `main` is protected: changes go
through pull requests and require a green CI run. Dependabot keeps dependencies and GitHub Actions up to date.

## Accessibility

- Every interactive element has a content description, and toggles announce their state
- Discounted prices are announced as *"Price $8.99, was $9.99"* instead of two unrelated numbers
- The image gallery announces *"Image 2 of 5"*; decorative icons are hidden from screen readers
- Screenshot tests include a 150% font size variant; layouts were checked with TalkBack and Accessibility Scanner
- Touch targets are at least 48 dp; the back arrow mirrors in right-to-left languages

## Architecture decisions

Significant decisions are recorded as [Architecture Decision Records](docs/adr/), each with the alternatives that
were considered and the trade-offs accepted.

| ADR | Decision |
|---|---|
| [0001](docs/adr/0001-architecture.md) | Clean Architecture, UDF and feature modules |
| [0002](docs/adr/0002-paging-data-in-domain.md) | `PagingData` in the domain layer |
| [0003](docs/adr/0003-navigation-3.md) | Navigation 3 instead of Navigation Compose 2 |
| [0004](docs/adr/0004-koin-over-hilt.md) | Koin instead of Hilt |
| [0005](docs/adr/0005-fakes-over-mocks.md) | Fakes instead of mocks |
| [0006](docs/adr/0006-events-as-state.md) | One-off events as state |
| [0007](docs/adr/0007-single-error-boundary.md) | A single error boundary in the data layer |
| [0008](docs/adr/0008-offline-first.md) | Offline-first with Room as the single source of truth |
| [0009](docs/adr/0009-room-3.md) | Room 3 instead of Room 2 |
| [0010](docs/adr/0010-jvm-ui-and-screenshot-tests.md) | UI and screenshot tests on the JVM |
| [0011](docs/adr/0011-compose-stability.md) | Compose stability configuration |
| [0012](docs/adr/0012-optimistic-favorites.md) | Optimistic favorites with rollback |

## Getting started

**Requirements:** a recent Android Studio and JDK 17. No API key is needed.

```bash
git clone https://github.com/soheilrezvani/marktplatz.git
```

Open the project in Android Studio and run the `app` configuration.

<details>
<summary>Project structure</summary>

```
├── app/                      wiring: Koin, navigation, theme
├── baselineprofile/          Baseline Profile generator and startup benchmarks
├── build-logic/convention/   Gradle convention plugins
├── core/
│   ├── data/                 repositories, RemoteMediator, error mapping
│   ├── database/             Room 3, entities, DAOs, schemas/
│   ├── designsystem/         theme, tokens, components
│   ├── domain/               interfaces, use cases, AppError, Outcome
│   ├── model/                domain models
│   ├── network/              Ktor client, DTOs, APIs
│   ├── testing/              fakes, builders, MainDispatcherRule
│   └── ui/                   shared domain-aware UI
├── feature/
│   ├── productdetail/
│   └── productlist/
└── docs/adr/                 architecture decision records
```

</details>

## What's next

- **Kotlin Multiplatform** — share the data layer with an iOS app; Ktor, Room 3 and Koin are already KMP-ready
- **Guaranteed favorite sync** with an application-wide scope or WorkManager, so leaving a screen cannot cancel a request
- **Shared-element transition** from the product card to the detail image
- **Adaptive list-detail layout** for tablets and foldables with Navigation 3 scenes
- **Module graph assertions** in CI, to verify the dependency rules automatically
- **Localization** (German first) — all strings are already in resources

## Acknowledgements

Product data and images by [DummyJSON](https://dummyjson.com). Icons from [Material Symbols](https://fonts.google.com/icons).

## License

MIT — see [LICENSE](LICENSE).
