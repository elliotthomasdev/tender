# Changelog
All notable changes to this project will be documented in this file.

## [Unreleased]

### Added
- card-service: `GET /hello` endpoint.
- card-service: PostgreSQL via Docker Compose, Flyway migrations, `cards` table (V1).
- Integration test that boots the full app against a Testcontainers Postgres.
- README, issue and PR templates.
- card-service: `POST /cards` to issue a gift card with an initial balance and currency.

### Changed
- card-service: error responses now use Problem Details (RFC 9457, `application/problem+json`).
  - Invalid requests return 400 with an `errors` list of `{field, message}`.
  - Malformed JSON returns 400 with a generic detail and no `errors`.
  - Unexpected errors return 500 with a generic detail; the cause is only logged on the server.
