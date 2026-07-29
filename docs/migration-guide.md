# Migration Guide

Before McVersion, a plugin might contain scattered version checks:

```java
if (bukkitVersion.startsWith("1.20")) {
    // custom item behavior
}
```

After migration, depend on `mcversion-api` and ask for capabilities:

```java
McVersionApi version = McVersionProvider.require(this);

if (version.features().supportsItemComponents()) {
    version.items().setCustomModelDataCompat(itemStack, 1001);
}
```

Before:

```java
if (isFolia) {
    // region scheduler
} else {
    Bukkit.getScheduler().runTask(plugin, task);
}
```

After:

```java
version.scheduler().runRegion(plugin, location, task);
```

Keep normal Bukkit usage in the dependent plugin. Move only version-risky behavior to McVersion.
