# Documentation

Architecture decisions and living conventions for the Savings app.

## Map

| Folder                           | Contents                                                                | Nature                                               |
|----------------------------------|-------------------------------------------------------------------------|------------------------------------------------------|
| [`adr/`](adr/)                   | Architecture Decision Records: the _why_ behind cross-cutting decisions | Immutable once accepted. Superseded, never rewritten |
| [`architecture/`](architecture/) | Living guides: how things are built today                               | Updated as the codebase evolves                      |

## Where to look

- **Why does state need to reset on
  logout?** → [ADR 0001](adr/0001-session-scoped-viewmodel-stores.md)
- **Where should this new piece of state
  live?** → [Session-scoped state](architecture/session-scoped-state.md)
- **I am adding a feature that caches or persists
  data** → [the checklist](architecture/session-scoped-state.md#checklist-adding-a-feature)
- **I am proposing an architectural change** → [how to write an ADR](adr/README.md)
