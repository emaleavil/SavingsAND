# Architecture Decision Records

An ADR records a decision that is **hard to reverse** and **constrains future work**. It captures
the context at the moment of the decision, so that months later nobody has to guess why the code
looks the way it does.

## What belongs here

- Cross-module decisions (`app`, `data`, `domain`, `features`, `ui`).
- Choices where the alternatives were reasonable, so the discarded options need to be remembered.
- Rules future features must comply with.

What does **not** belong here: how to write a Compose screen, naming conventions, or task
instructions. Those go to `docs/architecture/` or next to the code as KDoc.

## Rules

1. **One decision per file**, numbered sequentially: `NNNN-short-slug-in-english.md`.
2. **An accepted ADR is immutable.** Do not edit the decision. If it changes, add a new ADR that
   supersedes it and add `Superseded by [NNNN](NNNN-....md)` to the old one. Its `Status` becomes
   `Superseded`.
3. **Written in English**, like the code.
4. **Merged together with the code it describes**, in the same pull request.
5. If the decision is implemented somewhere specific, reference the files by path.

## Status values

`Proposed` → `Accepted` → (`Superseded` | `Deprecated`)

## Index

| ID                                              | Title                                                  | Status   | Date       |
|-------------------------------------------------|--------------------------------------------------------|----------|------------|
| [0001](0001-session-scoped-viewmodel-stores.md) | Session-scoped ViewModel stores                        | Accepted | 2026-12-10 |
| [0002](0002-transaction-data-model-rtdb.md)     | Transaction data model and Realtime Database structure | Accepted | 2026-12-12 |

## Template

```markdown
# NNNN - Title in sentence case

- **Status**: Proposed | Accepted | Superseded by [NNNN](NNNN-....md)
- **Date**: YYYY-MM-DD

## Context

The forces at play: what the system does today, what broke or is about to break, and the
requirements the decision must satisfy. Facts, not opinions.

## Decision

What we will do, in the present tense, with enough detail that someone can verify the code
against it.

## Alternatives considered

Each alternative and the concrete reason it was rejected.

## Consequences

### Positive

### Negative / accepted trade-offs

## Review triggers

Conditions that would make this decision wrong, and what to do then.

## References

Files, pull requests, related ADRs and guides.
```
