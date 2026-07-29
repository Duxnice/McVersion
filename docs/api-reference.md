# API Reference

## McVersionApi

- `server()`: detected runtime server metadata.
- `features()`: capability flags.
- `scheduler()`: global, entity, and region scheduling bridge.
- `entities()`: entity AI and persistent data helpers.
- `items()`: display name, lore, model data, and custom item data helpers.
- `nbt()`: PDC-backed string metadata bridge for items and entities.
- `registries()`: key, material, and entity type lookup helpers.
- `packets()`: optional packet-oriented facade.
- `diagnostics()`: startup report and feature explanations.

## RuntimeServer

Exposes `MinecraftVersion`, Bukkit version, server software, Paper/Folia/Spigot booleans, selected `VersionFamily`, and compat layer name.

## FeatureFlags

Exposes capability checks for item components, PDC, Adventure components, modern registry API, Folia scheduler, entity scheduler, custom entity goals, packet bridge, and NBT bridge.

## SchedulerBridge

Supports global, entity, and region task execution with immediate, delayed, and repeating variants. Every method returns `ScheduledTaskHandle` for cancellation checks and explicit cancellation. Bukkit/Spigot/Paper use Bukkit scheduler. Folia uses reflective scheduler access and fails closed instead of invoking the unsafe Bukkit scheduler fallback.

## EntityBridge

Supports AI refresh, aggression toggle where available, persistent data get/set, and explicit `false` returns for unimplemented NMS goal operations.

## ItemBridge

Supports display name, lore, PDC custom string data, custom model data, and item component capability reporting.

## NbtBridge

Uses PersistentDataContainer for stable string storage. Deep NMS NBT is intentionally not implemented in the first phase.

## RegistryBridge

Resolves namespaced keys and checks/loads materials and entity types.

## PacketBridge

Basic title/action-bar helper methods are available. True packet-level
operations are currently reported unavailable, and fake entity spawn returns
`false`.

## Diagnostics

Provides startup report text, enabled feature names, disabled feature names, and disabled feature explanations.
