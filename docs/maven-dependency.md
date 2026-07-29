# Maven Dependency

Dependent plugins compile against `mcversion-api` and must not shade it.

```xml
<dependency>
    <groupId>com.mcplugin.mcversion</groupId>
    <artifactId>mcversion-api</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

The dependent plugin must also declare a hard dependency in `plugin.yml`:

```yaml
depend:
  - McVersion
```

Do not shade `mcversion-api` into dependent plugins. Shading can create duplicate `McVersionApi` classes in separate classloaders and make Bukkit `ServicesManager` provider lookup fail.
