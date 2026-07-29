package com.mcplugin.mcversion.platform.bukkit.nbt;

import com.mcplugin.mcversion.api.EntityBridge;
import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.ItemBridge;
import com.mcplugin.mcversion.api.NbtBridge;
import java.util.Optional;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;

public final class PdcNbtBridge implements NbtBridge {
    private final ItemBridge items;
    private final EntityBridge entities;
    private final FeatureFlags features;

    public PdcNbtBridge(ItemBridge items, EntityBridge entities, FeatureFlags features) {
        this.items = items;
        this.entities = entities;
        this.features = features;
    }

    @Override
    public boolean isAvailable() {
        return features.supportsNbtBridge();
    }

    @Override
    public ItemStack setString(ItemStack item, String key, String value) {
        return isAvailable() ? items.setCustomData(item, key, value) : item;
    }

    @Override
    public Optional<String> getString(ItemStack item, String key) {
        return isAvailable() ? items.getCustomData(item, key) : Optional.empty();
    }

    @Override
    public Entity setString(Entity entity, String key, String value) {
        if (isAvailable()) {
            entities.setEntityPersistentData(entity, key, value);
        }
        return entity;
    }

    @Override
    public Optional<String> getString(Entity entity, String key) {
        return isAvailable() ? entities.getEntityPersistentData(entity, key) : Optional.empty();
    }
}
