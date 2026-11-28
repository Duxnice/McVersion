package com.mcplugin.mcversion.platform.bukkit.util;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public final class KeyFactory {
    private static final Pattern VALID_NAMESPACE = Pattern.compile("[a-z0-9._-]+");
    private static final Pattern VALID_KEY = Pattern.compile("[a-z0-9/._-]+");

    private KeyFactory() {
    }

    public static NamespacedKey pluginKey(Plugin plugin, String rawKey) {
        Objects.requireNonNull(plugin, "plugin");
        if (rawKey == null || rawKey.isBlank()) {
            throw new IllegalArgumentException("Namespaced key must not be blank.");
        }
        String normalized = rawKey.trim().toLowerCase(Locale.ROOT);
        if (!VALID_KEY.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Invalid namespaced key: " + rawKey);
        }
        return new NamespacedKey(plugin, normalized);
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

        if (!VALID_NAMESPACE.matcher(namespace).matches() || !VALID_KEY.matcher(key).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new NamespacedKey(namespace, key));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

}
