# 0007 — A single error boundary in the data layer

**Status:** Accepted

## Context
Failures can come from the network (no connection, timeouts), HTTP (404, 5xx), JSON parsing and the database.
The UI should handle a small, known set of errors, and the app should not crash on unexpected failures.
detekt's `TooGenericExceptionCaught` rule flags `catch (e: Exception)`.

## Decision
- Errors are a sealed `AppError` (`Network`, `NotFound`, `Server(code)`, `Unknown(cause)`) and results an
  `Outcome<T>` (`Success` / `Failure`), both in `core:domain`.
- `core:data` maps exceptions once (`Throwable.toAppError()`) and has **one** generic catch: `outcomeOf { … }`,
  documented as the data layer's error boundary, with the detekt rule suppressed only there.
- `CancellationException` is always rethrown, so cancelled coroutines stop instead of reporting fake errors.
- Paging needs a `Throwable`, so typed errors travel through `LoadState.Error` wrapped in `AppException`
  and are unwrapped in the UI with `asAppError()`.

## Alternatives considered
- **Catch only specific exception types** and let anything else crash: makes programming errors visible early,
  but a new failure type would crash the app for users.
- **Kotlin's `Result`:** carries any `Throwable`, so callers cannot handle errors exhaustively.

## Consequences
- The UI maps every `AppError` to a message with an exhaustive `when`; a new error type fails to compile until it
  is handled.
- Feature modules never see Ktor or SQLite exceptions.
- Unexpected errors are not lost: `AppError.Unknown` keeps the original exception.
- One deliberate, documented exception to a detekt rule.
