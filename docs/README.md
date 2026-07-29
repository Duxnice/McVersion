# McVersion

McVersion is a Bukkit/Spigot/Paper/Folia plugin library that centralizes server version detection, capability detection, scheduler differences, item/entity metadata, registry lookup, diagnostics, and future compatibility adapters.

Use McVersion when a dependent plugin needs a stable API for operations that change across Minecraft server versions, such as Folia-safe scheduling, item metadata compatibility, entity persistent data, registry/key checks, packet abstractions, or diagnostics.

Do not use McVersion as a replacement for normal Bukkit API calls. A plugin should still directly use normal events, commands, inventories, world spawning, and other stable Bukkit APIs.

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
