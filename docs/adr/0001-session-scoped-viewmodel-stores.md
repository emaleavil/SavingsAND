# 0001 - Session-scoped ViewModel stores

- **Status**: Accepted (amended by [0002](0002-single-activity-viewmodel.md))
- **Date**: 2026-12-10

## Context

Authentication state is reactive: `SessionViewModel` observes the session continuously and
`MainActivity` swaps the navigation graph with `AnimatedContent` when the session changes. There is
no manual authentication navigation anymore.

Navigation 3 keeps **one `ViewModelStore` per navigation entry** inside a parent
`ViewModelStore`, keyed by the entry's `contentKey`, which defaults to `key.toString()` and is
therefore stable for `Home` across sessions. `rememberViewModelStoreNavEntryDecorator()` uses
`LocalViewModelStoreOwner` by default, which is the Activity. Those stores are removed when an entry
is **popped** from the back stack (`removeViewModelStoreOnPop`).

Swapping the graph does not pop entries: `NavDisplay` is disposed while the back stack still holds
its entries. As a result the stores are never removed and the ViewModels of a session outlive it.

Symptoms observed:

- After logout and login, `Home` reopens on the **Transactions** tab instead of **Summary**,
  because the same `HomeViewModel` (whose initial tab is `SUMMARY`) is reused.
- The previous session's data and in-flight work (for example the loading coroutine in
  `HomeViewModel`) survive the logout and are shown to the next session, even if it is a different
  account.
- The regression appeared with reactive session handling: the previous implementation replaced the
  root graph, which popped the entries and cleared the stores.

Requirements the solution must satisfy:

1. Logging out behaves like a **cold start**: no ViewModel, data, or pending work from the previous
   session may be reused.
2. `Home → Settings → back` must preserve `HomeViewModel` state and must not re-animate `Home`.
3. Rotation must preserve state.

## Decision

1. **One `ViewModelStore` per session graph**, held by `SessionStores` inside the Activity's single
   `SessionViewModel`, so it survives configuration changes. `SessionViewModel` exposes
   `ownerFor(state)` and always returns the same owner instance for the same state, which is what
   `rememberViewModelStoreNavEntryDecorator` requires (it keys its `remember` on the owner).
   `Loading` has no graph and therefore no owner.
2. **`NavigationRoot` receives the `ViewModelStoreOwner`** and forwards it to
   `rememberViewModelStoreNavEntryDecorator(viewModelStoreOwner = ...)`. The ambient
   `LocalViewModelStoreOwner` is left untouched, so only the origin of entry stores changes.
3. **The store is cleared when its graph leaves composition, unless it is still the current
   session.** `MainActivity` calls `sessionViewModel.onSessionGraphDisposed(sessionState)` on
   dispose; the ViewModel checks `state.value != sessionState` instead of relying on
   `isChangingConfigurations`:
    - Logout: by the time the outgoing graph is disposed, the state is already
      `Unauthenticated` → the authenticated store is cleared.
    - Login: the login store is cleared the same way, cancelling `LoginViewModel`.
    - Rotation: the state is unchanged → the store and its ViewModels survive.
    - Rotation in the middle of a session transition: the state has already changed → the outgoing
      store is cleared, so it cannot come back dirty.
4. **The session is a lifetime boundary.** Nothing user-scoped may survive a logout, whether in
   memory or on disk. In-memory state dies with the session store; persisted data must be keyed by
   user. See [the architecture guide](../architecture/session-scoped-state.md).

The two stores are also cleared in `SessionViewModel.onCleared()` so that finishing the Activity
releases the entry ViewModels instead of leaking them.

## Session identity

Two different keys are involved, and they are not interchangeable:

| Concept         | Key                                            | Used for                                                                               | Changes on logout → login                                  |
|-----------------|------------------------------------------------|----------------------------------------------------------------------------------------|------------------------------------------------------------|
| **`userId`**    | `User.id` (Firebase `uid`)                     | Isolating **persisted** data (disk, per-user caches) and detecting a different account | No. The `uid` is stable per account for its whole lifetime |
| **`sessionId`** | one login (one composition of a session graph) | Isolating **in-memory** state (ViewModel stores, listeners, RAM caches)                | Yes, always, **even for the same `uid`**                   |

The ViewModel stores are scoped to the **session graph**, not to the `uid`. Keying them by `uid`
would break requirement 1: logging back in with the same account would reuse the previous session's
ViewModels. See the review triggers below.

## Alternatives considered

- **`Activity.recreate()` on logout.** Literally a cold start, but it breaks the session transition
  animation, produces a visible flash, re-runs dependency injection and Firebase initialization, and
  cannot be tested beyond a manual check. It also throws away non-session state for no reason.
- **`rememberSaveable` for the selected tab only.** Fixes the visible symptom while leaving the old
  `HomeViewModel`, its data and its coroutines alive. It hides a data-leak bug.
- **A session-dependent `contentKey` for the entries.** Avoids reusing stores but leaves the old
  ones reachable from the Activity store until the Activity dies, and makes the mechanism implicit.
- **`viewModel(key = sessionId)` at every call site.** Correct only as long as every feature
  remembers to pass the key, and it must be revisited for every new ViewModel.
- **Clear-on-entry with a `lastState` field.** Mutates state during composition and defers the
  release of the outgoing ViewModels until the next login, so their scopes and listeners keep
  running while logged out.

## Consequences

### Positive

- Requirements 1, 2 and 3 are satisfied with a single concept.
- Features need to know nothing: any entry ViewModel is automatically session-scoped.
- The check is a plain state comparison, not a framework heuristic, and it also covers rotation
  during a transition.

### Negative / accepted trade-offs

- Entry ViewModels no longer survive a logout. That is the intent, but it is an implicit contract
  change: code that relied on state surviving a session break will now see a fresh instance.
- At most two stores are alive at a time, and `onCleared()` must keep clearing both.
- Nav-level behaviour cannot be covered by unit tests; `SessionViewModel` and `SessionStores` are
  unit tested and the graph swap requires an instrumented test.
- The dispose callback reads `SessionViewModel.state`, introducing a small ordering assumption: the
  session state must be updated before the outgoing graph is disposed. `AnimatedContent` guarantees
  this because the target state is the one that started the transition.

## Review triggers

- **In-place account switching without a logout** (user A₁ → user A₂). The current key is the
  authentication state, so it would not change. The store would have to be keyed by
  `uid + session generation`, not by `uid` alone.
- **Anonymous authentication.** Every anonymous sign-in creates a new `uid`; treat it as a new
  account when keying persisted data.
- **Keying entry stores by `uid`.** Do not do it: it breaks requirement 1 for the
  same-account case.
- If entry ViewModels ever need to compile against `LocalViewModelStoreOwner` instead of the
  decorator, revisit decision 2.

## References

- `app/src/main/java/com/eeema/android/savings/session/SessionViewModel.kt`
- `app/src/main/java/com/eeema/android/savings/session/SessionStores.kt`
- `app/src/main/java/com/eeema/android/savings/MainActivity.kt`
- `ui/components/src/main/java/com/eeema/android/components/navigation/NavigationRoot.kt`
- `features/home/src/main/java/com/eeema/android/home/HomeViewModel.kt`
- [Session-scoped state](../architecture/session-scoped-state.md)
