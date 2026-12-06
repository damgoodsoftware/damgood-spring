# Use Configuration Properties for Starter Settings

- Status: Accepted
- Date: 2026-11-29

## Context

Starter auto-configuration needs application and library settings, including defaults that may refer to other Spring
properties. Reading those values directly from `Environment` in bean factory methods duplicates binding logic and makes
configuration less visible through the starter's typed properties API.

## Decision

Use typed `@ConfigurationProperties` classes for settings owned by DamGood starters, including defaults and
placeholder-based fallbacks. Avoid direct `Environment` lookups in auto-configuration bean methods unless a value is
genuinely dynamic or cannot reasonably be represented as a configuration property.

Prefer Java records for configuration-properties types when constructor binding can represent their defaults and nested
settings clearly. Use mutable JavaBean-style classes when records make a particular binding shape or configuration
behavior less clear; records are a preference, not a requirement.

## Consequences

Configuration defaults are discoverable, type-safe, and testable through the properties object. For example, Google API
client application names use `${spring.application.name:DamGood}` as the `@DefaultValue`, allowing an
application-specific override while retaining a stable fallback. Record-based properties are immutable after binding and
make their configured values explicit in the constructor; JavaBean-style properties remain appropriate when that model
does not fit cleanly.
