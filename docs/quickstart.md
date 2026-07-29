# Quickstart

Get the API in your plugin:

```java
public final class MyPlugin extends JavaPlugin {
    private McVersionApi version;

    @Override
    public void onEnable() {
        this.version = McVersionProvider.require(this);
    }
}
```

Run scheduler-safe work:

```java
version.scheduler().runEntity(this, entity, () -> {
    version.entities().refreshAi(entity);
});
```

Store item custom data:

```java
ItemStack item = version.items().setCustomData(itemStack, "dungeon_id", "crypt_01");
```

Use entity helpers:

```java
version.entities().setAggressive(mob, true);
```

Check capabilities before optional behavior:

```java
if (version.features().supportsItemComponents()) {
    version.items().setCustomModelDataCompat(itemStack, 1001);
}
```
