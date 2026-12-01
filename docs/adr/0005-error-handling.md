# ADR 0005: Error handling between the network and the UI

- Status: Accepted
- Date: 2026-12-01

## Context
Screens must react differently to a lost connection, an expired session or a rejected
transfer, without knowing anything about HTTP, Retrofit or OkHttp.

## Decision
- A sealed `NexBankError` hierarchy in `core:model` models only the failures the app treats
  differently: `Network`, `SessionExpired`, `NotFound`, `Rejected(reason)` and `Unexpected(traceId)`.
- Data sources and repositories throw `NexBankError`; suspend functions keep a linear happy
  path, and ViewModels decide where to catch.
- `apiCall { }` in `core:network` is the single place that translates transport failures:
  401 → `SessionExpired`, 404 → `NotFound`, 422 → `Rejected` (from the Problem Details `code`),
  anything else (including 400 and 409, which indicate client bugs) → `Unexpected`
  with the backend `traceId` when available. Mapping failures are `Unexpected` too.
- Error bodies are parsed leniently: an unreadable body never replaces the original error.
- `CancellationException` is never caught.

## Consequences
- Transport exceptions never leave `core:network`.
- Support can correlate a user's error with backend traces through the `traceId`.
- New error kinds are added only when the UI needs to handle them differently.
