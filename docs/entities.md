# Entities

`EntityBridge` supports:

- `refreshAi(Entity)`
- `setAggressive(Mob, boolean)`
- `setEntityPersistentData(Entity, String, String)`
- `getEntityPersistentData(Entity, String)`

`clearGoals(Mob)` and `addMeleeAttackGoal(Mob, double)` are fully supported on Paper-based servers using Paper's Pathfinder API (reflective fallback is used, so no hard NMS dependencies are exposed). On vanilla Spigot servers, these methods will safely return `false` without throwing exceptions.

Use McVersion entity helpers only for cross-version risky behavior. Normal Bukkit entity spawning, events, and metadata can stay in the dependent plugin.
