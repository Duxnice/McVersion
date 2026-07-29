package com.mcplugin.mcversion.platform.bukkit.util;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public final class KeyFactory {
    private KeyFactory() {
    }

    public static NamespacedKey pluginKey(Plugin plugin, String rawKey) {
        Objects.requireNonNull(plugin, "plugin");
        if (rawKey == null || rawKey.isBlank()) {
            throw new IllegalArgumentException("Namespaced key must not be blank.");
        }
        return new NamespacedKey(plugin, sanitizeKey(rawKey));
    }

    public static Optional<NamespacedKey> resolveMinecraftKey(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }

        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        String namespace = "minecraft";
        String key = normalized;
        int separator = normalized.indexOf(':');
        if (separator >= 0) {
            namespace = normalized.substring(0, separator);
            key = normalized.substring(separator + 1);
        }

        namespace = sanitizeNamespace(namespace);
        key = sanitizeKey(key);
        try {
            return Optional.of(new NamespacedKey(namespace, key));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    private static String sanitizeNamespace(String namespace) {
        String sanitized = namespace.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9._-]", "_");
        return sanitized.isBlank() ? "minecraft" : sanitized;
    }

    private static String sanitizeKey(String key) {
        String sanitized = key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_");
        return sanitized.isBlank() ? "value" : sanitized;
    }
}
