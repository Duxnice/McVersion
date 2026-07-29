# Installation

1. Build the project:

```bash
mvn clean package
```

2. Copy `mcversion-plugin/target/McVersion-1.0.0.jar` into the server `plugins/` directory.

3. Restart the server.

4. Check the startup log for detected version, software, family, compat layer, Folia state, and enabled/disabled features.

McVersion targets `api-version: '1.18'` so it can load on supported 1.18+ servers. Do not raise the McVersion plugin `api-version` unless the minimum supported server also changes.

The JAR is compiled for Java 17. Server runtime requirements still apply:
Minecraft 1.18 through 1.19 uses Java 17, 1.20 through 1.21.11 uses Java 21,
and 26.1 or newer uses Java 25.
