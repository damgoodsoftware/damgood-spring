# damgood-spring

[![CI](https://github.com/damgoodsoftware/damgood-spring/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/damgoodsoftware/damgood-spring/actions/workflows/ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/damgoodsoftware/damgood-spring)](https://github.com/damgoodsoftware/damgood-spring/releases/latest)

Gradle multi-project build for DamGood's Spring libraries and starters.

## Modules

- `damgood-subscriber` — subscriber model, service, Spring event, storage contract, and source policy.
- `damgood-subscriber-spring-boot-starter` — Spring Boot configuration, validation, and subscriber store auto-configuration, including Google Sheets persistence when configured.
- `damgood-google-sheets-spring-boot-starter` — Google Sheets API client auto-configuration using Application Default Credentials (ADC).
- `damgood-spring-bom` — aligns DamGood module releases and the supported Spring Boot and Google client dependency versions.

When signups are enabled, the subscriber starter requires exactly one store. An application-provided `SubscriberStore` takes precedence; otherwise, the Google Sheets store is selected when a spreadsheet ID is configured and a `Sheets` client bean is available. The process-local in-memory store is an explicit option enabled with `damgood.subscribers.in-memory.enabled=true`; it logs a warning at startup and is intended only for local development and testing because data is lost on restart and is not shared across instances. Startup fails clearly when no store is configured or multiple store configurations are active. When signups are disabled, a store is not required. The Google Sheets starter provides the reusable `Sheets` API client bean; the subscriber starter supplies the subscriber-specific persistence adapter.

The Boot starter binds settings under `damgood.subscribers` by default. Signups default to enabled; an empty `enabled-sources` list allows any nonblank source, while a non-empty list restricts sources. Applications can use another prefix by providing their own `SubscribersProperties` bean with `@ConfigurationProperties`. Sheets storage is configured under `damgood.subscribers.sheets` by default, including `spreadsheet-id`, `sheet-name`, and configurable header names under `columns`.

`SubscriberPolicy` uses `SubscriberSource` objects for source checks. Register app enums implementing `SubscriberSource` with `@EnableSubscriberSources(MySubscriberSource.class)`; custom source types can be supplied by Spring beans implementing `SubscriberSourceCatalog`. When a catalog is registered, configured `enabled-sources` slugs must match one of its sources or startup fails. Without a catalog, configured slugs are treated as dynamic `SimpleSubscriberSource` values.

The Google Sheets starter creates a lazy `Sheets` bean from ADC by default, unless the application already provides one. Set `damgood.google.sheets.enabled=false` to turn off that auto-configuration. Its application name defaults to `spring.application.name` (or `DamGood` if unset) and can be overridden with `damgood.google.sheets.application-name`.

## Build and test

```shell
./gradlew test
```

On Windows, run `.\gradlew.bat test`.

The modules target Java 21 and share a version through the root project. Import `damgood-spring-bom` in a consuming application to manage DamGood module versions, Spring Boot 4.2.0 dependencies, Google Libraries BOM 26.93.0, and Google Sheets API `v4-rev20261109-2.9.2`. The BOM manages library dependencies, not the Spring Boot Gradle plugin version.

## Formatting

Spotless enforces the project’s formatting: Palantir Java Format for Java code and ktlint for Gradle Kotlin scripts. Run
`./gradlew spotlessApply` to format files, or `./gradlew spotlessCheck` to check formatting without changing files. The
`check` task includes `spotlessCheck`.

## Git hooks

Enable the repository’s formatting hooks once in each clone, from the repository root:

```shell
git config core.hooksPath .githooks
```

The pre-commit hook runs `spotlessApply` for relevant changes and re-stages formatting in fully staged files. It stops
the commit if formatting affects partially staged or unselected files, so you can review them. The pre-push hook runs
`spotlessCheck` and blocks the push if formatting checks fail.
