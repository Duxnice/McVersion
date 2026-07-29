package com.mcplugin.mcversion.api;

import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public interface PacketBridge {
    boolean isAvailable();

    void sendActionBar(Player player, String message);

    void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut);

    boolean sendFakeEntitySpawn(Player viewer, EntityType type, Location location);
}
