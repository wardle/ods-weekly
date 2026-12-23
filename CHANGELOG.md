# CHANGES

## [v1.0.61] - 2026-12-23

* Pathom is no longer a dependency. To use `com.eldrix.odsweekly.graph`, add
`com.wsscode/pathom3` to your own project
* Update dependencies, including SQLite to 3.55.0, for security fixes

## [v1.0.55] - 2025-01-25

* Avoid concurrent use of a single Connection by using an opaque service handle
with a DataSource instead

## [v1.0.54] - 2024-02-21

* Switch to SQLite for backing database

## [v0.1.43] - 2022-02-13

* Switch to using external zip file utility library

## [v0.1.36] - 2022-02-13

* Add graph API

## [v0.1.30] - 2022-02-13

* Include metadata in database

## [v0.1.10] - 2022-02-06

* Initial release