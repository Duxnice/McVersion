package com.mcplugin.mcversion.api;

import java.util.Optional;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;

public interface RegistryBridge {
    Optional<NamespacedKey> resolveKey(String raw);

    boolean materialExists(String key);

    boolean entityTypeExists(String key);

    Optional<Material> material(String key);

    Optional<EntityType> entityType(String key);
}
