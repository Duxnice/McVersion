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
        // Fake entity packet spawning requires either:
        //   (a) ProtocolLib — packet injection at protocol level, or
        //   (b) Paper ClientPackets API (experimental, not stable across Paper versions)
        // Neither is safe to implement here without direct compile-time dependency.
        // If you need fake entity spawning, use ProtocolLib directly in your plugin
        // and check features.supportsPacketBridge() before calling.
        return false;
    }

    // -----------------------------------------------------------------------
    // Action bar — multi-layer fallback
    // -----------------------------------------------------------------------

    /**
     * Send an action bar message to a player.
     *
     * <p>Fallback chain (first success wins):
     * <ol>
     *   <li>Adventure Component API — {@code Player#sendActionBar(Component)} available on
     *       Paper 1.16+ and any server that bundles the Kyori Adventure library.</li>
     *   <li>Plain-string API — {@code Player#sendActionBar(String)} available on
     *       Spigot 1.20+ and Paper.</li>
     *   <li>Chat message — last-resort fallback so the information is never silently lost.</li>
     * </ol>
     */
    @Override
    public void sendActionBar(Player player, String message) {
        if (sendActionBarAdventure(player, message)) return;
        if (sendActionBarString(player, message)) return;
        // Last-resort: deliver as a regular chat message so content is not silently lost
        player.sendMessage("[" + message + "]");
    }

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------

    /**
     * Attempt to send the action bar using the Adventure Component API.
     * Works on Paper 1.16+ and any server that ships Kyori Adventure.
     *
     * <p>Reflection call chain:
     * <pre>
     *   Component text = Component.text(message);
     *   player.sendActionBar(text);         // Paper / Adventure API
     * </pre>
     */
    private static boolean sendActionBarAdventure(Player player, String message) {
        try {
            Class<?> componentClass = Class.forName(
                    "net.kyori.adventure.text.Component",
                    true, BukkitPacketBridge.class.getClassLoader());
            // Component.text(String) -> Component
            Method textMethod = componentClass.getMethod("text", String.class);
            Object component = textMethod.invoke(null, message);

            // Player.sendActionBar(Component) — available on Paper via Adventure API
            Method sendBar = player.getClass().getMethod("sendActionBar", componentClass);
            sendBar.invoke(player, component);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    /**
     * Attempt to send the action bar via the plain-string overload
     * {@code Player#sendActionBar(String)}.
     * Available natively on Spigot/Paper 1.20+ and via Paper's own shim on older builds.
     */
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
