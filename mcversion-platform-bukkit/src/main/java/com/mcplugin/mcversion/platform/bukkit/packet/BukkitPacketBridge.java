package com.mcplugin.mcversion.platform.bukkit.packet;

import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.PacketBridge;
import java.lang.reflect.Method;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public final class BukkitPacketBridge implements PacketBridge {
    private final FeatureFlags features;

    public BukkitPacketBridge(FeatureFlags features) {
        this.features = features;
    }

    @Override
    public boolean isAvailable() {
        return features.supportsPacketBridge();
    }

    @Override
    public void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
    }

    @Override
    public boolean sendFakeEntitySpawn(Player viewer, EntityType type, Location location) {

        return false;
    }

    @Override
    public void sendActionBar(Player player, String message) {
        if (sendActionBarAdventure(player, message)) return;
        if (sendActionBarString(player, message)) return;

        player.sendMessage("[" + message + "]");
    }

    private static boolean sendActionBarAdventure(Player player, String message) {
        try {
            Class<?> componentClass = Class.forName(
                    "net.kyori.adventure.text.Component",
                    true, BukkitPacketBridge.class.getClassLoader());

            Method textMethod = componentClass.getMethod("text", String.class);
            Object component = textMethod.invoke(null, message);

            Method sendBar = player.getClass().getMethod("sendActionBar", componentClass);
            sendBar.invoke(player, component);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    private static boolean sendActionBarString(Player player, String message) {
        try {
            Method method = player.getClass().getMethod("sendActionBar", String.class);
            method.invoke(player, message);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
