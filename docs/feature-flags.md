# Feature Flags

Feature flags are calculated from version family, server software, class existence, method existence, and optional dependency presence.

- `supportsItemComponents`: true on modern item API servers when item component classes are present.
- `supportsPersistentDataContainer`: true when Bukkit PDC classes are present.
- `supportsAdventureComponents`: true when Adventure `Component` is available.
- `supportsModernRegistryApi`: true on modern families when Bukkit registry classes are present.
- `supportsFoliaScheduler`: true when the runtime is detected as Folia.
- `supportsEntityScheduler`: true when Folia entity scheduler methods are present.
- `supportsCustomEntityGoals`: true when Paper's public Pathfinder goal API is detected.
- `supportsPacketBridge`: false until true packet-level operations are implemented. Title and action-bar helpers remain available.
- `supportsNbtBridge`: true when PDC fallback is available.

Feature flags are not promises that every operation is implemented by NMS. They describe the safe surface available in the current runtime.
