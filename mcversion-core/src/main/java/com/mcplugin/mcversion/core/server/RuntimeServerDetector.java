package com.mcplugin.mcversion.core.server;

import com.mcplugin.mcversion.api.MinecraftVersion;
import com.mcplugin.mcversion.api.ServerSoftware;
import com.mcplugin.mcversion.api.VersionFamily;
import com.mcplugin.mcversion.core.util.ClassCapabilities;
import com.mcplugin.mcversion.core.version.VersionFamilyResolver;
import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Server;

public final class RuntimeServerDetector {
    private static final Pattern MC_VERSION_PATTERN = Pattern.compile("\\(MC:\\s*([^\\)]+)\\)");
    private static final Pattern CRAFTBUKKIT_PACKAGE_PATTERN = Pattern.compile("v(\\d+)_(\\d+)_R\\d+");
    private static final Pattern LEADING_VERSION_PATTERN = Pattern.compile("^(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?.*");

    private RuntimeServerDetector() {
    }

    public static DefaultRuntimeServer detect(Server server) {
        String bukkitVersion = safe(server.getBukkitVersion());
        String rawMinecraftVersion = detectMinecraftVersion(server)
                .orElseGet(() -> parseFromBukkitVersion(bukkitVersion).orElse("0.0.0"));

        MinecraftVersion minecraftVersion = MinecraftVersion.parse(rawMinecraftVersion);
        VersionFamily family = VersionFamilyResolver.resolve(minecraftVersion);
        ServerSoftware software = detectSoftware(server);
        boolean folia = software == ServerSoftware.FOLIA || hasFoliaRuntime();
        boolean paper = folia
                || software == ServerSoftware.PAPER
                || software == ServerSoftware.PURPUR
                || ClassCapabilities.hasClass("com.destroystokyo.paper.PaperConfig")
                || ClassCapabilities.hasClass("io.papermc.paper.configuration.Configuration");
        boolean spigot = !paper && (software == ServerSoftware.SPIGOT || software == ServerSoftware.BUKKIT);

        return new DefaultRuntimeServer(
                minecraftVersion,
                bukkitVersion,
                software,
                paper,
                folia,
                spigot,
                family,
                "unselected"
        );
    }

    private static Optional<String> detectMinecraftVersion(Server server) {
        return tryCallGetMinecraftVersion(server)
                .or(() -> parseFromServerVersion(server.getVersion()))
                .or(() -> parseFromBukkitVersion(server.getBukkitVersion()))
                .or(() -> parseFromCraftBukkitPackage(server));
    }

    private static Optional<String> tryCallGetMinecraftVersion(Server server) {
        try {
            Method method = server.getClass().getMethod("getMinecraftVersion");
            Object value = method.invoke(server);
            return value instanceof String text && !text.isBlank()
                    ? Optional.of(text.trim())
                    : Optional.empty();
        } catch (ReflectiveOperationException ignored) {
            return Optional.empty();
        }
    }

    private static Optional<String> parseFromServerVersion(String version) {
        if (version == null) {
            return Optional.empty();
        }
        Matcher matcher = MC_VERSION_PATTERN.matcher(version);
        return matcher.find() ? Optional.of(matcher.group(1).trim()) : Optional.empty();
    }

    private static Optional<String> parseFromBukkitVersion(String bukkitVersion) {
        if (bukkitVersion == null) {
            return Optional.empty();
        }
        String candidate = bukkitVersion.split("-", 2)[0].trim();
        return LEADING_VERSION_PATTERN.matcher(candidate).matches()
                ? Optional.of(candidate)
                : Optional.empty();
    }

    private static Optional<String> parseFromCraftBukkitPackage(Server server) {
        Package serverPackage = server.getClass().getPackage();
        if (serverPackage == null) {
            return Optional.empty();
        }
        Matcher matcher = CRAFTBUKKIT_PACKAGE_PATTERN.matcher(serverPackage.getName());
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(matcher.group(1) + "." + matcher.group(2));
    }

    private static ServerSoftware detectSoftware(Server server) {
        String name = safe(server.getName()).toLowerCase(Locale.ROOT);
        String version = safe(server.getVersion()).toLowerCase(Locale.ROOT);
        String combined = name + " " + version;

        if (combined.contains("folia")) {
            return ServerSoftware.FOLIA;
        }
        if (combined.contains("purpur")) {
            return ServerSoftware.PURPUR;
        }
        if (combined.contains("paper")) {
            return ServerSoftware.PAPER;
        }
        if (combined.contains("spigot")) {
            return ServerSoftware.SPIGOT;
        }
        if (combined.contains("bukkit")) {
            return ServerSoftware.BUKKIT;
        }
        return ServerSoftware.UNKNOWN;
    }

    private static boolean hasFoliaRuntime() {
        // Paper exposes Folia-compatible scheduler methods as safe fallbacks.
        // Their presence is an API capability, not proof of regionised ticking.
        return ClassCapabilities.hasClass("io.papermc.paper.threadedregions.RegionizedServer");
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }
}
