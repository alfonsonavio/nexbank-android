# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- Gradle convention plugins in `build-logic` for application, library, Compose and JVM modules.
- GitHub Actions CI: formatting check, debug build, unit tests and Android Lint on every pull request.
- Spotless with ktlint and compose-rules, shared with the IDE through `.editorconfig`.
- README, MIT license, architecture decision records and the OpenAPI contract.
- Changelog.
- `core:model` module with the `Money` value type.
- Domain models in `core:model`: `Iban` (with mod-97 validation), `Account`, `Transaction`,
  `Transfer` with a sealed `TransferStatus`, and `NewTransfer` with the contract's input limits.
- `core:designsystem` module with the NexBank Material 3 theme: full light and dark brand
  colour schemes generated from the brand seed `#0B4F8A`.
- `core:domain` module: offline-first `AccountRepository`, use case for the accounts that can
  send a transfer, and transfer validation (operational account, currency, available funds,
  same account) before reaching the backend.
- `Money.isPositive`.
- `core:network` module with kotlinx.serialization: account DTOs and mapping to the domain,
  tolerant of unknown fields and values (ADR 0004).
- `AccountType.OTHER` for account types the app does not know yet.
- Retrofit 3 and OkHttp 5 in `core:network`: `AccountNetworkDataSource` fetches the user's
  accounts from `GET /api/v1/accounts`, tested end to end with MockWebServer.
- `NexBankError`: domain errors (network, session expired, not found, rejected, unexpected),
  translated from HTTP and Problem Details responses in `core:network` (ADR 0005).
- Transaction DTO and mapping in `core:network`; `TransactionCategory.OTHER` for categories
  the app does not know yet.

### Changed
- IDE configuration (`.idea/`) is no longer tracked.
- CI runs unit tests with `./gradlew test`, so pure JVM modules are covered.
- Enable parallel Gradle sync in Android Studio (`org.gradle.tooling.parallel`).
- `app` uses the theme from `core:designsystem`; dynamic colour is no longer applied.
