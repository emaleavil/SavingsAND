# Session-scoped state

How state is expected to behave across an authentication boundary. Read this before adding a
feature that caches, persists, or holds user data.

Companion decision record: [ADR 0001](../adr/0001-session-scoped-viewmodel-stores.md).

## Why this exists

Logging out must behave like a **cold start**. If any user-scoped state survives it, the next
session shows the previous account's data, keeps stale screens on screen, or keeps work and
listeners running for a user who is no longer there. That is a correctness bug at best and a data
leak at worst.

The first time it happened the culprit was the UI layer: Navigation 3 entry ViewModels outlived the
session graph. That is fixed by scoping entry stores to the session (ADR 0001). The same class of
bug can reappear one layer below, in `data/`, as soon as a repository caches something. This guide
defines the rule so it does not.

## Session identity: two keys, not one

| Concept     | Value                                                     | Identifies                                              | Use it for                                                  |
|-------------|-----------------------------------------------------------|---------------------------------------------------------|-------------------------------------------------------------|
| `userId`    | `User.id` (Firebase `uid`, via `ObserveSessionUseCase()`) | An **account**. Stable for the account's whole lifetime | Persisted data, per-user caches, "is this another account?" |
| `sessionId` | One login (one composition of a session graph)            | A **session instance**                                  | In-memory state: ViewModel stores, listeners, RAM caches    |

Facts about the Firebase `uid` that matter here:

- It does **not** change on logout → login with the same account, on reinstall, on another device,
  or on an email/password change.
- It **does** change when the account is deleted and recreated, when a new anonymous user signs in,
  and between Firebase projects (dev/prod).

So `uid` answers _"who are you?"_, never _"is this a new session?"_. Any in-memory state that must
start clean on every login has to be tied to the session, not to the user.

## What survives a logout

| Where the state lives                                      | Survives logout?                 | What to do                                    |
|------------------------------------------------------------|----------------------------------|-----------------------------------------------|
| Entry `ViewModel` (Navigation 3)                           | No                               | Nothing, it is session-scoped since ADR 0001  |
| Activity `ViewModel`                                       | Yes                              | Only for non-user state (theme, global flags) |
| Koin `single` holding user state                           | Yes, indefinitely                | Pattern 2 or 3 below                          |
| Koin `single` with no state (mapper, stateless repository) | Yes, harmless                    | Nothing                                       |
| Room / DataStore / files                                   | Yes                              | Key by `uid` + define the wipe policy         |
| `SavedStateHandle`                                         | Yes (process death)              | Only non-sensitive, non-user state            |
| Backups (`android:allowBackup`, `dataExtractionRules`)     | Yes, even on another device      | Exclude user data or encrypt it               |
| Process death                                              | Nothing (whole process restarts) | Nothing                                       |

### Where the boundary is enforced today

Entry ViewModel stores are owned by the Activity's `SessionViewModel` (through `SessionStores`) and
handed to `NavigationRoot`. The
store is cleared when its graph leaves composition and the session it belonged to is no longer the
current one ([ADR 0001](../adr/0001-session-scoped-viewmodel-stores.md)). Everything below that
boundary (`data/`, `domain/`) has to enforce the same rule itself, using the patterns and checklist
below.

## Rules

1. **The session is a lifetime boundary.** If a value outlives the session, it must either be
   keyed by `uid` or be discarded when the session ends.
2. **Never hold user data in an unscoped container.** A `MutableStateFlow` of transactions or a
   Firestore listener in a Koin `single` without a session key is the same bug as ADR 0001, one
   layer down.
3. **Every cache answers three questions**: what is the key, who evicts it, and when.
4. **In-memory state is discarded at logout even for the same account.** The next login must not
   see the previous session's RAM data.
5. **Persisted state may be reused by the same account** (stale-while-revalidate), but never by a
   different one.
6. **No user data in `SavedStateHandle`** unless it is non-sensitive and acceptable to restore.

## Patterns

Ordered by preference. Pick the earliest one that works.

### Pattern 1 - No cache (default)

Read through to the source on every request, as `FirebaseAuthRepository` does today. No key, no
eviction, no bug. If there is no measured performance problem, this is the correct answer.

### Pattern 2 - In-memory cache keyed by user, evicted per session

Use it when recomputing or refetching is genuinely expensive but no long-lived listener is needed.
Key the cache by `uid` and evict everything when the `uid` changes **or becomes `null`**, so a
logout wipes it and the next login, even with the same account, starts clean.

```kotlin
package com.eeema.android.data.session

internal class UserScopedCache<T>(
    observeSession: ObserveSessionUseCase,
    scope: CoroutineScope,
) {

    private val entries = mutableMapOf<String, MutableStateFlow<T?>>()

    init {
        scope.launch {
            observeSession()
                .map { user -> user?.id }
                .distinctUntilChanged()
                .collect { uid ->
                    // Evicts every other account, and everything on logout (uid == null).
                    entries.keys.filter { key -> key != uid }.forEach { stale ->
                        entries.remove(stale)?.value = null
                    }
                }
        }
    }

    fun flow(userId: String): StateFlow<T?> = entries.getOrPut(userId) { MutableStateFlow(null) }
}
```

Invariants: no user-data flow without a `uid` key, and the logout path always reaches the eviction.

> Note: the map is keyed by `uid`, and a logout arrives as `uid == null`, which empties it. That is
> what makes "the same account logs in again" start from an empty cache. Do not skip the `null`
> case.

### Pattern 3 - Lifecycle equals the session (live listeners only)

Use it for Firestore snapshot listeners, sync engines, websockets, or anything that keeps
subscribing after the call that created it. The resource must be created on session start and closed
on session end. With Koin, a scope per session is the cheapest way to get that (`Scope` is
`org.koin.core.scope.Scope`):

```kotlin
package com.eeema.android.data.session

internal class SessionLifecycle(
    observeSession: ObserveSessionUseCase,
    private val createScope: (String) -> Scope,
    appScope: CoroutineScope,
) {

    private var sessionScope: Scope? = null

    init {
        appScope.launch {
            observeSession()
                .map { user -> user?.id }
                .distinctUntilChanged()
                .collect { uid ->
                    sessionScope?.close() // cancels listeners and clears session singletons
                    sessionScope = uid?.let(createScope)
                }
        }
    }

    fun scope(): Scope? = sessionScope
}
```

Session-scoped dependencies are resolved from `sessionScope()`; closing the scope is what cancels
their listeners. A single `SessionDataController` with an `onSessionEnd(uid)` callback is an
acceptable equivalent for a smaller surface. What is not acceptable is a `single` holding a listener
that nobody closes.

## Anti-patterns

- `MutableStateFlow` with user data in a Koin `single` and no session key.
- `stateIn(Eagerly)` over user data in a scope that never dies.
- One database, file, or DataStore with several accounts mixed and no `uid` column/filename.
- Caching the authenticated `User`, tokens, or auth `Result`s.
- Using `uid` as the only key for **in-memory** state and assuming it resets per login. It does not.
- Sharing ViewModels between sessions: always use the session `ViewModelStoreOwner` provided by
  `NavigationRoot` (never the Activity's).
- Treating "it is only a cache" as a reason to skip eviction: stale user data is a data leak.

## Checklist: adding a feature

Answer these before opening the pull request. If an answer is "I am not sure", the state is
surviving the session.

1. **Does any state introduced here survive a logout?** Where does it live: ViewModel, Koin
   `single`, disk, `SavedStateHandle`?
2. **If it survives, what is it keyed by?** `sessionId` for RAM, `uid` for disk. Write it down.
3. **What releases it, and when?** `onCleared`, `scope.close()`, `logout()`, a TTL. Everything that
   is created must have an owner.
4. **Is there a live coroutine or listener?** It must be cancelled when the session ends.
5. **Does the session-switch test pass?** See below. It is the cheapest regression net.

## Testing session switches

Three scenarios, in this order. The first one is the one that fails when someone keys state by
`uid` and forgets the logout case.

1. **Same account.** Account A produces in-memory state → logout → login as A again → the state is
   gone, the UI starts on its defaults and reloads.
2. **Different account.** Account A produces data → logout → login as B → B sees nothing from A.
3. **Persisted data.** A persists data → logout → login as B → B sees nothing from A; login as A
   again → A may read its own persisted data (and revalidates).

For a repository, scenario 1 and 2 are unit tests with a fake `AuthenticationRepository` whose
`currentUser` flow can be changed (see `SessionViewModelTest` for the fake). For the navigation
layer, scenario 1 is an instrumented test because it depends on `NavDisplay`.

## Persisted data on disk

When persistence arrives:

- **Room**: a `uid` column on every user-scoped table (`WHERE uid = :uid`), or one database per
  user (`savings_<uid>.db`) that is closed at logout. Choose one and apply it consistently; mixing
  both is how rows end up attributed to the wrong account.
- **DataStore**: one file per user (`prefs_<uid>.preferences_pb`). Never a shared file with keys for
  several accounts.
- **Wipe on logout** as a safety net in addition to keying, and treat a failed wipe as a bug.
- **Backups**: `android:allowBackup` and `dataExtractionRules` must exclude user data, or it will be
  restored on a new device/account. Encrypt sensitive data at rest.
- Reads after a session start should follow **stale-while-revalidate**: show persisted data
  immediately and refresh from the network, which gives a cold-start UI without throwing away valid
  data for the same account.

## Current state of this repository

Verified on 2026-12-10:

- `data/` has no user-scoped cache: `FirebaseAuthRepository` is stateless, and the only singleton is
  `FirebaseAuth` itself (which is authoritative and session-aware).
- `GetTransactionsUseCase` returns static data.
- There is no Room, DataStore, or file persistence.

So the rules above are **preventive**: today, destroying the session ViewModels is enough to make a
logout a cold start. They exist so that the first feature with real data does not reintroduce the
bug in a layer where the ViewModel scoping cannot help.

## Related

- [ADR 0001 - Session-scoped ViewModel stores](../adr/0001-session-scoped-viewmodel-stores.md)
- [
  `SessionViewModel`](../../app/src/main/java/com/eeema/android/savings/session/SessionViewModel.kt)
- [
  `SessionStores`](../../app/src/main/java/com/eeema/android/savings/session/SessionStores.kt)
- [
  `NavigationRoot`](../../ui/components/src/main/java/com/eeema/android/components/navigation/NavigationRoot.kt)
