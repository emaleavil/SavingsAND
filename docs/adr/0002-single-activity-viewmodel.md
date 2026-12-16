# 0002 - Single Activity-scoped ViewModel

- **Status**: Accepted
- **Date**: 2026-12-16
- **Amends**: [0001 - Session-scoped ViewModel stores](0001-session-scoped-viewmodel-stores.md)

## Context

ADR 0001 introduced `SessionScopesViewModel` as an Activity-scoped ViewModel so the per-session
`ViewModelStore`s would survive rotation. `MainActivity` also had `StartupViewModel`, another
Activity-scoped ViewModel, observing authentication and exposing `StartupState`.

Both ViewModels were created with `by viewModel()` in the same Activity. Neither had a shorter or
different lifetime: `SessionScopesViewModel` was a ViewModel only to borrow the Activity's
retained store, and no screen observed it as a state holder. Having two ViewModel facades for one
Activity added indirection without adding a lifecycle boundary.

## Decision

1. `MainActivity` owns **one** Activity-scoped ViewModel: `SessionViewModel`.
2. `SessionViewModel` observes the session (`ObserveSessionUseCase`) and exposes the same
   `StateFlow<StartupState>` as before.
3. The two session stores are held by an internal helper, `SessionStores`, owned by
   `SessionViewModel`. It is **not** a ViewModel and **not** a Koin `single`: its lifetime must
   never outlive the Activity.
4. `SessionViewModel` exposes `ownerFor(state)` and `onSessionGraphDisposed(state)`. The latter
   keeps the "clear only when the session has moved on" rule; `onCleared()` clears both stores.
5. `StartupViewModel` and `SessionScopesViewModel` are removed.

The session boundary itself is unchanged: one store per session graph, stable owner per state,
cold start on logout, state preserved on rotation. Only the owner of that mechanism changed.

## Consequences

### Positive

- One ViewModel per Activity; `MainActivity` talks to a single facade.
- One Koin `viewModel` definition and one `by viewModel()` delegate.
- Session state and session-store cleanup live together, so the dispose check can no longer drift
  away from the state holder.
- `SessionStores` remains independently unit-testable without coroutines or a dispatcher.

### Negative / accepted trade-offs

- `SessionViewModel` has two related responsibilities: session state and session-scoped stores.
  They are kept separate inside the file via `SessionStores`.
- ADR 0001 and the architecture guide need their references updated; the historical decision about
  *why* session stores exist is still valid.

## Alternatives considered

- Keep two ViewModels: legal on Android, but no lifecycle difference in this app.
- Register `SessionStores` as a Koin `single`: rejected, because it would survive the Activity and
  reintroduce cross-session state.
- Move the stores directly into `MainActivity` with a retained non-configuration instance:
  rejected, because it replaces the ViewModel lifecycle with a framework workaround.

## References

- `app/src/main/java/com/eeema/android/savings/MainActivity.kt`
- `app/src/main/java/com/eeema/android/savings/session/SessionViewModel.kt`
- `app/src/main/java/com/eeema/android/savings/session/SessionStores.kt`
- `app/src/main/java/com/eeema/android/savings/di/AppModule.kt`
- [ADR 0001](0001-session-scoped-viewmodel-stores.md)
- [Session-scoped state](../architecture/session-scoped-state.md)
