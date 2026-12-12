# Transaction data model (Realtime Database)

Reference for how transactions are stored in Firebase Realtime Database (RTDB), how they map to the
domain, and which rules are mandatory. This is the data contract for the add-entry form and for the
Home month summary.

Companion
ADR: [ADR 0002 - Transaction data model and Realtime Database structure](../adr/0002-transaction-data-model-rtdb.md).

## Storage (RTDB)

- Database: **Firebase Realtime Database**.
- Path:

```text
users/{uid}/months/{yyyy-MM}/transactions/{txId}
```

| Segment        | Meaning                                                                    |
|----------------|----------------------------------------------------------------------------|
| `{uid}`        | Firebase Auth user id (`uid`). Owns the subtree.                           |
| `months`       | Month-grouped container for the user's transactions.                       |
| `{yyyy-MM}`    | Month key derived from the transaction date, e.g. `2026-12` (sortable).    |
| `transactions` | Transactions belonging to that month.                                      |
| `{txId}`       | Transaction id (UUID generated on the client). Node key = source of truth. |

**Read pattern (Home):** read/listen to `users/{uid}/months/{yyyy-MM}/transactions` to load one
month. Do not read higher-level nodes (`users/{uid}` or `users/{uid}/months`) for the list, to avoid
downloading other months.

**Write pattern (Add):** write to `users/{uid}/months/{yyyy-MM}/transactions/{txId}` where
`{yyyy-MM}` is computed from the selected `date.year`/`date.month`.

### Security rules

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

A user can only read/write their own node.

## Transaction schema

Node example (`.../transactions/f3b1c8e2-6d7a-4d2b-9b6f-2f0d9d4a1c10`):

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

Expense example:

```json
{
  "id": "a1b2c3d4-1111-2222-3333-444455556666",
  "description": "Mercadona",
  "date": { "day": 18, "month": 12, "year": 2026 },
  "amount": { "valueMinor": 5340, "currency": "EUR" },
  "type": "expense",
  "createdAt": 1734566400000,
  "updatedAt": 1734566400000
}
```

### Fields

| Field               | Type            | Required | Description                                                                            |
|---------------------|-----------------|----------|----------------------------------------------------------------------------------------|
| `id`                | string          | yes      | Transaction id. Mirrors the node key (`{txId}`), a client-generated UUID.              |
| `description`       | string          | yes      | User-visible title/description (e.g. "Nómina", "Mercadona"). Non-empty.                |
| `date`              | object          | yes      | Transaction date selected in the calendar.                                             |
| `date.day`          | integer         | yes      | Day of month (`1`-`31`), valid for the given month/year.                               |
| `date.month`        | integer         | yes      | Month (`1`-`12`). Must match the `{yyyy-MM}` path month.                               |
| `date.year`         | integer         | yes      | Full year (e.g. `2026`). Must match the `{yyyy-MM}` path year.                         |
| `amount`            | object          | yes      | Monetary amount.                                                                       |
| `amount.valueMinor` | integer (int64) | yes      | Amount in **minor units** (see Money). Stored and summed as an integer.                |
| `amount.currency`   | string          | yes      | ISO 4217 alphabetic currency code (e.g. `EUR`, `USD`). Uppercase.                      |
| `type`              | string          | yes      | `"income"` or `"expense"`.                                                             |
| `createdAt`         | integer (int64) | yes      | Creation timestamp, milliseconds since epoch. Written with `ServerValue.TIMESTAMP`.    |
| `updatedAt`         | integer (int64) | yes      | Last update timestamp, milliseconds since epoch. Written with `ServerValue.TIMESTAMP`. |

Notes:

- `date` and `amount` are nested objects (composite values). Other fields are flat.
- No `precision`/`fractionDigits` field is stored (see Money).
- There is no separate "month" field; the month is the path segment `{yyyy-MM}` and must be
  consistent with `date.year`/`date.month`.

## Money (ISO 4217, mandatory)

Money is represented as **minor units + ISO 4217 currency code**. This is mandatory.

- **`currency`**: ISO 4217 alphabetic code (`EUR`, `USD`, ...). Required on every transaction.
- **`valueMinor`**: integer amount in the currency's minor units. All storage and arithmetic
  (totals,
  remaining, spent percentage) use `valueMinor`. Never use `Float`/`Double` for money.
- **Fraction digits (scale)** are defined by ISO 4217 per currency (examples):

  | Currency | Code  | Fraction digits | Example (`valueMinor` -> display) |
    |----------|-------|-----------------|-----------------------------------|
  | Euro     | EUR   | 2               | `3412` -> `34,12 €` (es-ES)       |
  | US dollar| USD   | 2               | `340`  -> `$3.40` (en-US)         |
  | Yen      | JPY   | 0               | `5000` -> `¥5,000`                |

- The scale is **derived from the currency**; it is **not** stored in the record. Do not add a
  `precision` (e.g. `-2`) or `fractionDigits` field to the transaction.
- **Conversion**: `valueMinor = round(majorAmount * 10^fractionDigits)`. The reverse is used only
  for
  display/formatting.
- **Locale formatting/parsing is a UI responsibility**. The form parses user input according to the
  user's locale (decimal separator `,` or `.`) and the selected currency, then normalizes to
  `valueMinor`. Display formats with the user's locale and currency symbol/code; it does not change
  the stored value.

## Date

- The user selects **day, month, and year** with a calendar (year is required).
- The stored `date` object keeps the full calendar date (`day`, `month`, `year`).
- The path month `{yyyy-MM}` is derived from the same date (`yyyy = date.year`, `MM = date.month`
  zero-padded). The two must always be consistent.
- `createdAt`/`updatedAt` are audit timestamps (millis), not the transaction's calendar date.

## Type

`type` is one of:

- `"income"`  -> domain `TransactionType.INCOME`
- `"expense"` -> domain `TransactionType.EXPENSE`

## Mapping to domain (reference)

Target domain shape (phase 2) aligned with this schema:

- `Transaction(id, description, date, amount, type)`
- `TransactionDate(day, month, year)`
- `MoneyAmount(valueMinor: Long, currency: String /* ISO 4217 */)`
- `TransactionType { INCOME, EXPENSE }`

`Transactions` aggregates (spent, remaining, percentage) are computed over `valueMinor` (integer).
Formatting (locale, currency symbol, decimal separator) is applied in the UI layer, not in the
domain/storage model.

## Validation checklist (write)

- `description` is not blank.
- `amount.currency` is a valid ISO 4217 code.
- `amount.valueMinor` is an integer > 0.
- `type` is `income` or `expense`.
- `date` is a valid calendar date; `date.year/date.month` == `{yyyy-MM}` path segment.
- Write goes to the authenticated user's own `uid` path.
