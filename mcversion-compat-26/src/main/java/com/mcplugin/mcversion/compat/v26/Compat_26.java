package com.mcplugin.mcversion.compat.v26;

import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.platform.bukkit.AbstractBukkitCompatLayer;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Compatibility layer for Minecraft's year-based 26.x release family.
 *
 * <p>The shared Bukkit bridge uses runtime capability checks so it remains
 * compatible with Bukkit derivatives while enabling Paper and Folia features
 * only when their APIs are actually present.
 */
public final class Compat_26 extends AbstractBukkitCompatLayer {
    public Compat_26(JavaPlugin plugin, RuntimeServer runtime) {
        super(plugin, runtime);
    }
}
