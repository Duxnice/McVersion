# Troubleshooting

## McVersion not found

Install `McVersion.jar` in `plugins/` and restart the server. Dependent plugins must declare `depend: [McVersion]`.

## ServicesManager provider missing

Check that `McVersion` enabled successfully before the dependent plugin. Do not shade `mcversion-api` into the dependent plugin.

## Unsupported server version

Read the startup error. It includes detected Minecraft version, Bukkit version, server software, selected family, selected compat class, and supported families.

## Feature disabled

Use `version.diagnostics().explainDisabledFeature(name)` or read startup diagnostics. Optional features should be checked before use.

## NoClassDefFoundError

Confirm the server provides Bukkit/Spigot/Paper API classes and that no server implementation or NMS dependency was shaded into McVersion.

## ClassCastException from duplicate shaded API

Remove shaded `mcversion-api` from the dependent plugin and use Maven `provided` scope.

## Server refuses to load due api-version

McVersion uses `api-version: '1.18'`. If this value is raised, older supported servers can reject the plugin.

## Packet bridge disabled

Packet-level features are not implemented yet, so
`supportsPacketBridge()` returns `false`. Title and action-bar helpers still
work; the current fake entity spawn method always returns `false`.

## Folia scheduler operation failed

McVersion intentionally does not fall back to `BukkitScheduler` on Folia.
Confirm the server exposes the Folia global, region, and entity scheduler APIs,
and use the scheduler type matching the data touched by the task.
