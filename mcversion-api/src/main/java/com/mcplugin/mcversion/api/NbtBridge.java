package com.mcplugin.mcversion.api;

import java.util.Optional;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

public interface NbtBridge {
    boolean isAvailable();

    ItemStack setString(ItemStack item, String key, String value);

    Optional<String> getString(ItemStack item, String key);

    Entity setString(Entity entity, String key, String value);

    Optional<String> getString(Entity entity, String key);
}
