# Changelog

All notable changes to migratory are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and migratory uses
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.2.0] - 2026-12-08

### Added

- **[mimeo](https://github.com/jwcarman/mimeo) templates hold migratory's tables.** Migratory lists
  its auto-configuration for mimeo's template builds and names `migratory.` as a prefix whose
  properties change what is migrated, so a test context's copy has the libraries' tables, made before
  the application's own changelog, with nothing to configure.

## [0.1.0] - 2026-11-19

### Added

- First release: libraries declare a Liquibase changelog in `META-INF/migratory.properties`, and
  migratory runs every declared changelog in dependency order before the application's own
  Liquibase.
- `migratory.drop-first` rebuilds the whole schema on every start, for development databases;
  `spring.liquibase.drop-first` fails startup while migratory has migrations to run.

### Requirements

- Spring Boot 4.1 or later: built against 4.1.3, and CI also builds and tests on 4.2.0.

[Unreleased]: https://github.com/jwcarman/migratory/compare/0.2.0...HEAD
[0.2.0]: https://github.com/jwcarman/migratory/releases/tag/0.2.0
[0.1.0]: https://github.com/jwcarman/migratory/releases/tag/0.1.0
