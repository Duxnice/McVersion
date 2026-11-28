package com.mcplugin.mcversion.platform.bukkit.registry;

import com.mcplugin.mcversion.api.RegistryBridge;
import com.mcplugin.mcversion.platform.bukkit.util.KeyFactory;
import java.util.Locale;
import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;

public final class BukkitRegistryBridge implements RegistryBridge {
    @Override
    public Optional<NamespacedKey> resolveKey(String raw) {
        return KeyFactory.resolveMinecraftKey(raw);
    }

    @Override
    public boolean materialExists(String key) {
        return material(key).isPresent();
    }

    @Override
    public boolean entityTypeExists(String key) {
        return entityType(key).isPresent();
    }

    @Override
    public Optional<Material> material(String key) {
        if (key == null || key.isBlank()) {
            return Optional.empty();
        }
        Material direct = Material.matchMaterial(key);
        if (direct != null) {
            return Optional.of(direct);
        }
        return resolveKey(key)
                .map(NamespacedKey::getKey)
                .map(rawKey -> Material.matchMaterial(rawKey.toUpperCase(Locale.ROOT)));
    }

    @Override
    public Optional<EntityType> entityType(String key) {
        Optional<NamespacedKey> resolved = resolveKey(key);
        if (resolved.isEmpty()) {
            return Optional.empty();
        }
        NamespacedKey namespacedKey = resolved.get();
        for (EntityType type : EntityType.values()) {
            if (type == EntityType.UNKNOWN) {
                continue;
            }
            if (type.getKey().equals(namespacedKey)
                    || type.name().equalsIgnoreCase(namespacedKey.getKey())) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
