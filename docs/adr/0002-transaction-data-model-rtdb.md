# 0002 - Transaction data model and Realtime Database structure

- **Status**: Accepted
- **Date**: 2026-12-12

## Context

The app needs to persist user transactions (income and expenses). The add-entry form
(`features/add/src/main/java/com/eeema/android/add/AddScreen.kt`) will collect:

- Description / title (for example "Nómina", "Mercadona", "Netflix").
- Date selected with a calendar: **day, month, year**. Year is required.
- Amount with **two-decimal precision**, formatted according to the user's locale and currency
  (comma in `es-ES`, dot in `en-US`).
- Type: `income` or `expense`.

Home needs to load the transactions of a given month and compute, from them, the spent
percentage, the spent amount, and the remaining amount, as well as list the month's entries.

The current domain model is not suitable for persistence or for money:

- `Transaction.amount` is a `Float` (binary floating point, not safe for money).
- `Transaction.createdAt` is a `String` with ambiguous semantics (ISO instant in the static data).
- There is no user ownership and no month grouping.
- There is no transaction persistence layer in `data/` (only Firebase Authentication exists today).

The project already uses Firebase Authentication. The chosen database is **Firebase Realtime
Database (RTDB)** (not Firestore).

## Decision

### 1. Database: Realtime Database

Transactions are stored in Firebase Realtime Database. RTDB is acceptable for this domain:

- Small, per-user dataset with simple CRUD.
- Reads are scoped to a single month (the Home screen's main query).
- Monthly summary is a sum over that month's entries.
- Realtime sync is useful: Home can refresh when an entry is added.

Firestore advantages (considered, not chosen): richer compound queries and pagination, a
document/collection model, native `Timestamp`/typed fields, and generally stronger offline behavior
at scale. These are not decisive for this app today. The RTDB constraint that matters is structural:
data must be segmented so a read never downloads a user's whole history (see structure below).

### 2. Data ownership and path

Each user owns their data exclusively. Records are organized by user and by month:

```text
users/{uid}/months/{yyyy-MM}/transactions/{txId}
```

- `{uid}`: `FirebaseAuth.currentUser.uid` (the same session identity already used by the app).
  This isolates data per account and makes security rules straightforward.
- `{yyyy-MM}`: the month the transaction belongs to, derived from the selected date (for example
  `2026-12`). Lexicographically sortable and aligned with Home's "current/selected month" query.
- `{txId}`: a UUID generated on the client (idempotent and offline-friendly). The node key is the
  source of truth; the `id` field inside the object is kept for convenient mapping.

Home reads a single node: `users/{uid}/months/{yyyy-MM}/transactions` (one month only).

### 3. Transaction JSON schema

Node: `users/{uid}/months/2026-12/transactions/{txId}`

```json
{
  "id": "f3b1c8e2-6d7a-4d2b-9b6f-2f0d9d4a1c10",
  "description": "Nómina",
  "date": {
    "day": 7,
    "month": 12,
    "year": 2026
  },
  "amount": {
    "valueMinor": 250000,
    "currency": "EUR"
  },
  "type": "income",
  "createdAt": 1733961600000,
  "updatedAt": 1733961600000
}
```

Field rules:

- `id` (`string`): transaction identifier (mirrors the node key).
- `description` (`string`): user-entered title/description.
- `date` (`object`, required): the transaction date chosen in the calendar.
    - `day` (`int`, 1-31), `month` (`int`, 1-12), `year` (`int`, full year).
    - `date.month` and `date.year` **must** correspond to the `{yyyy-MM}` path segment.
- `amount` (`object`, required): the monetary value.
    - `valueMinor` (`integer`, minor units): the amount in the currency's minor units. This is the
      value used for storage and for all arithmetic. It is a JSON integer (mapped to `Long` in the
      domain). Examples: `250000` = 2500.00 EUR, `3412` = 34.12 EUR, `340` = 3.40 USD.
    - `currency` (`string`, ISO 4217, required): the alphabetic currency code (for example `EUR`,
      `USD`). It is mandatory.
    - A `precision`/`fractionDigits` field is **not** stored. The number of fraction digits is
      defined
      by the currency (ISO 4217) and must be derived from it, never stored per record (storing it
      would
      be redundant and can desynchronize sums).
- `type` (`string`): `"income"` or `"expense"` (maps to `TransactionType`).
- `createdAt` / `updatedAt` (`number`, millis): audit timestamps. RTDB has no native timestamp type;
  writes use `ServerValue.TIMESTAMP` (millis since epoch).

Composite values (`date`, `amount`) are nested objects; the rest are flat fields. Nested objects
keep
fields that travel together cohesive and map cleanly to Kotlin types, without affecting reads (the
query is the month node).

### 4. Money representation (ISO 4217)

- Money is represented as **minor units + ISO 4217 currency code**. This is the canonical
  representation; no floating-point (`Float`/`Double`) is used for stored or aggregated money.
- `currency` must be a valid ISO 4217 alphabetic code.
- The fraction digits (scale) come from ISO 4217 (for example EUR=2, USD=2, JPY=0, KWD=3) and are
  used for parsing/formatting and for converting between major and minor units. The scale is **not**
  persisted.
- Parsing and formatting are UI responsibilities and must respect the user's locale (decimal
  separator comma or dot) and the currency. The UI normalizes input to `valueMinor` before saving.

### 5. Security rules

Data is readable and writable only by its owner:

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "auth != null && auth.uid == $uid",
        ".write": "auth != null && auth.uid == $uid"
      }
    }
  }
}
```

The `auth.uid == $uid` check binds every read/write under a user's node to the authenticated user.

## Consequences

### Positive

- User data is isolated by `uid` and by month; Home reads exactly one month's node.
- Money is exact (integer minor units) and currency is explicit (ISO 4217).
- The schema maps directly to the add form (description, calendar date, amount, type) and to Home's
  monthly summary.
- Realtime listeners can keep Home in sync after writes.

### Negative / trade-offs

- RTDB queries are limited (single `orderBy`); the design relies on path-based segmentation (by
  month) rather than ad-hoc queries. This is sufficient for the current scope.
- RTDB stores JSON primitives (numbers/strings), not rich types: timestamps are millis and there is
  no native decimal type, which is why minor units are used.
- The domain model must migrate from `Float`/`String createdAt` to minor units + structured date,
  touching mappers, use cases, and Home formatting (planned in phase 2).
- `currency` is stored per transaction. A future user-level default currency is compatible (it would
  feed the form default) but is not defined here.

## Implementation plan (phased)

1. **Phase 1 (this ADR)**: document the data model and RTDB structure.
2. **Phase 2**: update the domain model, static data, and Home mapping/formatting to the new model.
3. **Phase 3**: add-entry form, use case, and repository/datasource signatures (no implementation).
4. **Phase 4**: RTDB implementation (datasource, repository, Koin wiring, rules, Home reads by
   month).

## References

- `features/add/src/main/java/com/eeema/android/add/AddScreen.kt`
- `domain/src/main/java/com/eeema/android/domain/model/Transaction.kt`
- `domain/src/main/java/com/eeema/android/domain/model/Transactions.kt`
- `domain/src/main/java/com/eeema/android/domain/model/TransactionType.kt`
- `docs/architecture/transaction-data-model.md`
- `docs/architecture/session-scoped-state.md`
- `docs/adr/0001-session-scoped-viewmodel-stores.md`
