# Version Support

McVersion supports version families, not every patch as a separate adapter.

| Family | Tested representative | Support status |
|---|---:|---|
| `MC_1_18` | `1.18.2` | supported |
| `MC_1_19` | `1.19.4` | supported |
| `MC_1_20_LEGACY` | `1.20.1` / `1.20.4` | supported |
| `MC_1_20_MODERN` | `1.20.6` | supported |
| `MC_1_21` | `1.21.11` | supported |
| `MC_26_PLUS` | `26.1.x` / `26.2` | supported |

Patch versions in the same family are supported when capability checks pass. McVersion disables or falls back for missing optional features instead of hard-crashing dependent plugins.

The supported range starts at `1.18.2`. Year-based releases are accepted only
within the tested `26.x` family; a future major family requires an explicit
resolver update even if its capabilities appear similar.

## Maven artifact notes

The build compiles against `org.spigotmc:spigot-api:1.18.2-R0.1-SNAPSHOT` as the Java 17 baseline.

The following representative releases are covered by the family resolver and
runtime capability checks:

- `org.spigotmc:spigot-api:1.19.4-R0.1-SNAPSHOT`
- `io.papermc.paper:paper-api:1.20.1-R0.1-SNAPSHOT`
- `io.papermc.paper:paper-api:1.20.6-R0.1-SNAPSHOT`
- `io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT`
- `io.papermc.paper:paper-api:26.2.build.84-stable`

Minecraft 26.x uses a new Paper artifact version format and requires Java 25
at server runtime. McVersion itself is still compiled to Java 17 bytecode so
the same JAR can load on the older supported server families.
