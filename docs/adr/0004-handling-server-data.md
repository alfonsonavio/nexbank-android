# ADR 0004: Handling data from the backend

- Status: Accepted
- Date: 2026-12-01

## Context
Installed app versions live for months while the backend keeps evolving. The client must
keep working when the API adds fields or enum values, without hiding real contract violations.

## Decision
- JSON is read with kotlinx.serialization, ignoring unknown fields.
- DTOs mirror the JSON exactly, use plain types (enum-like fields as `String`) and stay
  `internal` to `core:network`. Mappers convert them into domain models.
- Unknown enum values map to a safe default: `OTHER` where the value grants nothing,
  the most restrictive value where it grants permissions (unknown account status → `BLOCKED`),
  the most cautious one where it describes a state (unknown transaction status → `PENDING`).
  When no safe default exists (transaction direction), the unknown value is a contract violation.
- Optional, informative fields that are invalid (for example a counterparty IBAN) are dropped
  instead of failing the whole response; essential fields (amounts, direction, dates) are not.
- Values that break the contract (invalid IBAN, malformed amount or date) fail the mapping.
  The error reaches the repository, the refresh fails, and the UI keeps the cached data.
- Wire names are written explicitly in the mappers instead of using `Enum.valueOf`.

## Consequences
- New backend fields and enum values never crash installed versions.
- Every mapper needs tests covering all contract values, unknown values and invalid data.
