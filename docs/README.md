# McVersion

McVersion is a Bukkit/Spigot/Paper/Folia plugin library that centralizes server version detection, capability detection, scheduler differences, item/entity metadata, registry lookup, diagnostics, and future compatibility adapters.

Use McVersion when a dependent plugin needs a stable API for operations that change across Minecraft server versions, such as Folia-safe scheduling, item metadata compatibility, entity persistent data, registry/key checks, packet abstractions, or diagnostics.

Do not use McVersion as a replacement for normal Bukkit API calls. A plugin should still directly use normal events, commands, inventories, world spawning, and other stable Bukkit APIs.

The compatibility model is based on meaningful API families, not individual
patch releases. Patch versions share an adapter while capability checks enable
or disable optional functionality. Add a new adapter only when a real API or
behavioral boundary cannot be handled safely in the shared platform layer.

## Architecture

McVersion is a Maven multi-module project:

- `mcversion-api`: public API used by dependent plugins.
- `mcversion-core`: version detection, family resolver, feature flags, diagnostics, and compat loader.
- `mcversion-platform-bukkit`: Bukkit/Paper/Folia bridge implementations.
- `mcversion-compat-*`: family adapters loaded by reflection.
- `mcversion-plugin`: final shaded provider plugin.

The packaged adapters cover Minecraft 1.18, 1.19, both 1.20 API eras, 1.21,
and the year-based 26.x family.

Start with [quickstart.md](quickstart.md), then read [version-support.md](version-support.md) and [feature-flags.md](feature-flags.md).

## Documentation map

| Document | Purpose |
|---|---|
| [Installation](installation.md) | Install the provider plugin |
| [Maven dependency](maven-dependency.md) | Add the API to another plugin |
| [Quickstart](quickstart.md) | Obtain and use `McVersionApi` |
| [API reference](api-reference.md) | Public interfaces and behavior |
| [Version support](version-support.md) | Family boundaries and tested releases |
| [Feature flags](feature-flags.md) | Runtime capability semantics |
| [Scheduler](scheduler.md) | Bukkit/Paper scheduling and Folia ownership |
| [Items](items.md) | Metadata, PDC keys, and model data |
| [Entities](entities.md) | Entity AI, goals, and persistent data |
| [Migration guide](migration-guide.md) | Move version-specific code behind McVersion |
| [Testing matrix](testing-matrix.md) | Automated and live-server validation |
| [Troubleshooting](troubleshooting.md) | Diagnose startup and runtime failures |

## Maintainer and agent orientation

Use the root [README](../README.md) as the authoritative architecture map. In
short, changes flow through these layers:

1. API contract (`mcversion-api`)
2. Detection and selection (`mcversion-core`)
3. Shared server implementation (`mcversion-platform-bukkit`)
4. Family boundary or override (`mcversion-compat-*`)
5. Runtime assembly (`mcversion-plugin`)

Do not move ordinary Bukkit behavior into a compat module and do not create a
module solely for a patch release. Keep public types out of implementation
modules, keep implementation types out of the API, and accompany every family
boundary change with resolver tests and documentation.

## Release readiness

A build is ready for release only when `mvn clean verify` passes, the shaded
plugin JAR is produced, and representative Spigot, Paper, and Folia servers pass
the live checks in the testing matrix. Unit tests alone are not proof of runtime
compatibility.
