# damgood-spring

[![CI](https://github.com/damgoodsoftware/damgood-spring/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/damgoodsoftware/damgood-spring/actions/workflows/ci.yml)
[![Latest Release](https://img.shields.io/github/v/release/damgoodsoftware/damgood-spring)](https://github.com/damgoodsoftware/damgood-spring/releases/latest)

Gradle multi-project build for DamGood's Spring libraries and starters.

## Modules

- `damgood-subscriber` — subscriber model, service, Spring event, storage contract, and source policy.
- `damgood-email` — transport-neutral email message, sender, and email-source contracts.
- `damgood-email-spring-boot-starter` — `EmailSender` adapters for an available Spring `JavaMailSender` or Google
  `Gmail` client.
- `damgood-subscriber-spring-boot-starter` — Spring Boot configuration, validation, and subscriber store auto-configuration, including Google Sheets persistence when configured.
- `damgood-google-apis-spring-boot-starter` — shared Google credentials plus conditional Gmail and Sheets API client
  auto-configuration using Application Default Credentials (ADC).
- `damgood-spring-bom` — aligns DamGood module releases and the supported Spring Boot and Google client dependency versions.

When signups are enabled, the subscriber starter requires exactly one store. An application-provided `SubscriberStore`
takes precedence; otherwise, the Google Sheets store is selected when a spreadsheet ID is configured and a `Sheets`
client bean is available. The process-local in-memory store is an explicit option enabled with
`damgood.subscribers.in-memory.enabled=true`; it logs a warning at startup and is intended only for local development
and testing because data is lost on restart and is not shared across instances. Startup fails clearly when no store is
configured or multiple store configurations are active. When signups are disabled, a store is not required. The Google
APIs starter provides the reusable `Sheets` client when its API dependency is present; the subscriber starter supplies
the subscriber-specific persistence adapter.

The Boot starter binds settings under `damgood.subscribers` by default. Signups default to enabled; an empty `enabled-sources` list allows any nonblank source, while a non-empty list restricts sources. Applications can use another prefix by providing their own `SubscribersProperties` bean with `@ConfigurationProperties`. Sheets storage is configured under `damgood.subscribers.sheets` by default, including `spreadsheet-id`, `sheet-name`, and configurable header names under `columns`.

`SubscriberPolicy` uses `SubscriberSource` objects for source checks. Register app enums implementing `SubscriberSource` with `@EnableSubscriberSources(MySubscriberSource.class)`; custom source types can be supplied by Spring beans implementing `SubscriberSourceCatalog`. When a catalog is registered, configured `enabled-sources` slugs must match one of its sources or startup fails. Without a catalog, configured slugs are treated as dynamic `SimpleSubscriberSource` values.

The Google APIs starter creates a lazy `GoogleCredentials` bean from ADC by default, unless the application provides
one. It creates a lazy `Sheets` or `Gmail` bean only when that API's client library is present on the classpath; the
starter does not bring those API client libraries in transitively. Add the client library for each API the application
uses. Set `damgood.google.sheets.enabled=false` or `damgood.google.gmail.enabled=false` to opt out of the corresponding
client. Each client application name defaults to `spring.application.name` (or `DamGood` if unset) and can be overridden
with its API-specific `application-name` property.

The Gmail client requests only the Gmail send scope. Add the Gmail API client library and
`damgood-email-spring-boot-starter` to use the Gmail-backed `EmailSender`; alternatively, the email starter uses Spring
Mail when a `JavaMailSender` bean is available. Spring Boot creates `JavaMailSender` from the standard `spring.mail.*`
settings. If both transports are configured, startup fails unless the application provides its own `EmailSender`.
Configure sender identities by `EmailSource` slug under `damgood.email.senders`:

```yaml
damgood:
  email:
    senders:
      welcome:
        from: welcome@example.com
        from-name: Not So Jet Set
        reply-to: replies@example.com
```

Each sender profile defines only its From address, optional From name, and optional Reply-To address; configure
transport credentials separately using the selected transport's settings. The email message uses the matching
`EmailSource` slug (here, `welcome`). Gmail API use requires credentials authorized for Gmail sending; this starter does
not configure Workspace domain-wide delegation.

## Build and test

```shell
./gradlew test
```

On Windows, run `.\gradlew.bat test`.

The modules target Java 21 and share a version through the root project. Import `damgood-spring-bom` in a consuming
application to manage DamGood module versions, Spring Boot 4.2.0 dependencies, Google Libraries BOM 26.93.0, Google
Sheets API `v4-rev20261109-2.9.2`, and Google Gmail API `v1-rev20261005-2.9.2`. The BOM manages library dependencies,
not the Spring Boot Gradle plugin version.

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
