package com.mcplugin.mcversion.platform.bukkit.item;

import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.ItemBridge;
import com.mcplugin.mcversion.platform.bukkit.util.KeyFactory;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class BukkitItemBridge implements ItemBridge {
    private final Plugin plugin;
    private final FeatureFlags features;

    public BukkitItemBridge(Plugin plugin, FeatureFlags features) {
        this.plugin = plugin;
        this.features = features;
    }

    @Override
    public ItemStack setDisplayName(ItemStack item, String plainText) {
        return mutateMeta(item, meta -> meta.setDisplayName(plainText));
    }

    @Override
    public ItemStack setLore(ItemStack item, List<String> plainTextLore) {
        return mutateMeta(item, meta -> meta.setLore(
                plainTextLore == null ? null : new ArrayList<>(plainTextLore)
        ));
    }

    @Override
    public ItemStack setCustomData(ItemStack item, String key, String value) {
        if (!features.supportsPersistentDataContainer()) {
            return item;
        }
        NamespacedKey namespacedKey = KeyFactory.pluginKey(plugin, key);
        return mutateMeta(item, meta -> meta.getPersistentDataContainer()
                .set(namespacedKey, PersistentDataType.STRING, value));
    }

    @Override
    public Optional<String> getCustomData(ItemStack item, String key) {
        if (!features.supportsPersistentDataContainer() || item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(meta.getPersistentDataContainer()
                .get(KeyFactory.pluginKey(plugin, key), PersistentDataType.STRING));
    }

    @Override
    public boolean hasCustomData(ItemStack item, String key) {
        if (!features.supportsPersistentDataContainer() || item == null || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer()
                .has(KeyFactory.pluginKey(plugin, key), PersistentDataType.STRING);
    }

    @Override
    public ItemStack setCustomModelDataCompat(ItemStack item, int modelData) {
        return mutateMeta(item, meta -> {
            if (!features.supportsItemComponents() || !setComponentModelData(meta, modelData)) {
                meta.setCustomModelData(modelData);
            }
        });
    }

    @Override
    public boolean supportsItemComponents() {
        return features.supportsItemComponents();
    }

    private ItemStack mutateMeta(ItemStack item, Consumer<ItemMeta> mutator) {
        if (item == null) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        mutator.accept(meta);
        item.setItemMeta(meta);
        return item;
    }

    private boolean setComponentModelData(ItemMeta meta, int modelData) {
        try {
            ClassLoader loader = BukkitItemBridge.class.getClassLoader();
            Class<?> componentType = Class.forName(
                    "org.bukkit.inventory.meta.components.CustomModelDataComponent",
                    false,
                    loader
            );
            Method getComponent = ItemMeta.class.getMethod("getCustomModelDataComponent");
            Method setFloats = componentType.getMethod("setFloats", List.class);
            Method setComponent = ItemMeta.class.getMethod("setCustomModelDataComponent", componentType);

            Object component = getComponent.invoke(meta);
            setFloats.invoke(component, List.of((float) modelData));
            setComponent.invoke(meta, component);
            return true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {
            return false;
        }
    }
}
