# Scheduler

`SchedulerBridge` provides:

- `runGlobal`
- `runGlobalLater`
- `runGlobalTimer`
- `runEntity`
- `runEntityLater`
- `runEntityTimer`
- `runRegion`
- `runRegionLater`
- `runRegionTimer`
- `isFolia`

On Bukkit, Spigot, and standard Paper, all methods use Bukkit scheduler.

On Folia, McVersion reflectively calls the global, region, and entity scheduler
APIs. If a required Folia API cannot be invoked, the operation throws a
`CompatOperationException`; it never falls back to `BukkitScheduler`, because
that fallback can execute world or entity work in the wrong thread context.

Every scheduler method returns `ScheduledTaskHandle`. Store this handle when the task needs to be cancelled later:

```java
ScheduledTaskHandle handle = version.scheduler().runGlobalTimer(plugin, task, 20L, 20L);
handle.cancel();
```

Dependent plugins should prefer entity or region scheduling for entity/world-local work.
