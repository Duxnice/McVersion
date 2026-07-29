package com.mcplugin.mcversion.api;

import java.util.List;
import java.util.Optional;
import org.bukkit.inventory.ItemStack;

public interface ItemBridge {
    ItemStack setDisplayName(ItemStack item, String plainText);

    ItemStack setLore(ItemStack item, List<String> plainTextLore);

    ItemStack setCustomData(ItemStack item, String key, String value);

    Optional<String> getCustomData(ItemStack item, String key);

    boolean hasCustomData(ItemStack item, String key);

    ItemStack setCustomModelDataCompat(ItemStack item, int modelData);

    boolean supportsItemComponents();
}
