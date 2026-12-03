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
- card-service: invalid requests now return Problem Details with field errors.
- card-service: Malformed JSON returns Problem Details with generic detail and no errors.
- card-service: unexpected errors now return a 500 Problem Details with a generic detail; the cause is only logged on the server.
