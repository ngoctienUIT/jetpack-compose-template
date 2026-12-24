# Contributing

Use JDK 17 and the Android SDK declared by the build. Run `make verify` before
opening a pull request. Changes should follow the existing unidirectional data-flow
contracts and preserve feature-module boundaries. Create new features with `make gen-feature NAME=OrderHistory` so they all look the same.

Use Conventional Commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`). Add
tests with production behavior, include screenshots for UI changes, and explain
rollout or migration risk in the pull request. Never commit local environment,
Firebase, signing, user, or production service credentials.

Public API changes require an ADR under `docs/decisions/` and compatibility
notes. Security issues must follow `SECURITY.md`, not a public issue.
