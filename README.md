# McVersion

McVersion is a compatibility API for Minecraft server development. It provides a stable interface for version-dependent behavior such as runtime detection, scheduler execution, item metadata, entity operations, registry access, packet abstractions, diagnostics, and capability checks.

The project isolates platform-specific logic behind one API so developers can maintain a single codebase across supported server versions.

[Download the latest release](https://github.com/Duxnice/McVersion/releases/latest)

## Features

- Detects the active Minecraft version, server software, compatibility family, and Folia runtime.
- Provides scheduler-safe global, region, entity, async, and delayed task execution.
- Handles item metadata and custom data through version-aware bridges.
- Provides entity, registry, NBT, packet, and diagnostics abstractions.
- Uses capability checks for features that are not available on every server version.
- Loads family-specific compatibility adapters at runtime.
- Ships as one shaded provider JAR.

## Requirements

| Component | Requirement |
|---|---|
| Minecraft | 1.18.2 or newer |
| Server software | Bukkit-compatible server such as Spigot, Paper, or Folia |
| Plugin bytecode | Java 17 |
| Server runtime | Java version required by the selected Minecraft server build |

Typical server runtime requirements:

| Minecraft family | Typical Java runtime |
|---|---:|
| 1.18 to 1.19 | Java 17 |
| 1.20 to 1.21.11 | Java 21 |
| 26.1 or newer | Java 25 |

Always follow the Java requirement published by your server software.

## Supported Version Families

| Compatibility family | Representative versions | Status |
|---|---|---|
| `MC_1_18` | 1.18.2 | Supported |
| `MC_1_19` | 1.19.4 | Supported |
| `MC_1_20_LEGACY` | 1.20.1 and 1.20.4 | Supported |
| `MC_1_20_MODERN` | 1.20.6 | Supported |
| `MC_1_21` | 1.21.11 | Supported |
| `MC_26_PLUS` | 26.1.x and 26.2 | Supported |

McVersion resolves compatibility by version family and runtime capabilities. Patch releases in a supported family work when the required capabilities are available.

## Installation

1. Download `McVersion-1.0.0.jar` from the [latest GitHub Release](https://github.com/Duxnice/McVersion/releases/latest).
2. Stop the Minecraft server.
3. Copy the JAR into the server's `plugins/` directory.
4. Start the server.
5. Check the startup log for the detected version, server software, compatibility adapter, scheduler type, and enabled features.

McVersion loads during the server startup phase and registers its API through Bukkit's service manager.

## API Quickstart

Add the API dependency:

```xml
<dependency>
    <groupId>com.mcplugin.mcversion</groupId>
    <artifactId>mcversion-api</artifactId>
    <version>1.0.0</version>
    <scope>provided</scope>
</dependency>
```

Declare McVersion as a dependency in `plugin.yml`:

```yaml
depend:
  - McVersion
```

Obtain the API during startup:

```java
import com.mcplugin.mcversion.api.McVersionApi;
import com.mcplugin.mcversion.api.McVersionProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class ExamplePlugin extends JavaPlugin {
    private McVersionApi mcVersion;

    @Override
    public void onEnable() {
        this.mcVersion = McVersionProvider.require(this);
    }
}
```

Run scheduler-safe entity work:

```java
mcVersion.scheduler().runEntity(this, entity, () -> {
    mcVersion.entities().refreshAi(entity);
});
```

Store custom item data:

```java
ItemStack updated = mcVersion.items()
        .setCustomData(itemStack, "content_id", "example_01");
```

Guard optional behavior with a capability check:

```java
if (mcVersion.features().supportsItemComponents()) {
    mcVersion.items().setCustomModelDataCompat(itemStack, 1001);
}
```

## Build from Source

Prerequisites:

- Git
- JDK 17 or newer
- Maven 3.9 or newer

Build and run the test suite:

```bash
mvn clean verify
```

The distributable plugin is generated at:

```text
mcversion-plugin/target/McVersion-1.0.0.jar
```

Install all Maven modules into the local repository:

```bash
mvn clean install
```

## Project Structure

| Module | Purpose |
|---|---|
| `mcversion-api` | Public interfaces and provider access |
| `mcversion-core` | Version resolution, capabilities, diagnostics, and adapter loading |
| `mcversion-platform-bukkit` | Bukkit, Paper, and Folia platform bridges |
| `mcversion-compat-*` | Version-family compatibility adapters |
| `mcversion-plugin` | Final shaded provider plugin |
| `docs` | Installation, API, migration, testing, and troubleshooting guides |

## Documentation

- [Documentation index](docs/README.md)
- [Installation](docs/installation.md)
- [Quickstart](docs/quickstart.md)
- [API reference](docs/api-reference.md)
- [Version support](docs/version-support.md)
- [Scheduler guide](docs/scheduler.md)
- [Item compatibility](docs/items.md)
- [Entity compatibility](docs/entities.md)
- [Feature flags](docs/feature-flags.md)
- [Migration guide](docs/migration-guide.md)
- [Testing matrix](docs/testing-matrix.md)
- [Troubleshooting](docs/troubleshooting.md)

## Release Workflow

1. Update the project version and documentation.
2. Run `mvn clean verify`.
3. Test the generated JAR on representative supported server versions.
4. Commit and push the release changes.
5. Create a Git tag such as `v1.0.0`.
6. Create a GitHub Release from that tag.
7. Upload `mcversion-plugin/target/McVersion-1.0.0.jar` as the release asset.
8. Publish the release and verify the download.

Do not upload `original-McVersion-1.0.0.jar`. The distributable file is the shaded `McVersion-1.0.0.jar`.

## Troubleshooting

- If the plugin does not load, verify the server version and required Java runtime.
- If a capability is unavailable, inspect startup diagnostics before assuming the server family is unsupported.
- If Maven cannot resolve dependencies, verify access to the configured Spigot and Paper repositories.
- If another project cannot resolve `mcversion-api`, run `mvn clean install` locally or publish the API artifact to a Maven repository.

## Website

Visit [mcplugin.store](https://mcplugin.store) for project information.
