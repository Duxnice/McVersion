package com.mcplugin.mcversion.core.compat;

import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.VersionFamily;
import com.mcplugin.mcversion.api.exception.UnsupportedServerVersionException;
import com.mcplugin.mcversion.core.server.DefaultRuntimeServer;
import com.mcplugin.mcversion.core.server.RuntimeServerDetector;
import java.lang.reflect.Constructor;
import java.util.EnumMap;
import java.util.Map;
import org.bukkit.plugin.java.JavaPlugin;

public final class CompatBootstrap {
    private static final Map<VersionFamily, String> COMPAT_CLASSES = new EnumMap<>(VersionFamily.class);

    static {
        COMPAT_CLASSES.put(VersionFamily.MC_1_18, "com.mcplugin.mcversion.compat.v1_18.Compat_1_18");
        COMPAT_CLASSES.put(VersionFamily.MC_1_19, "com.mcplugin.mcversion.compat.v1_19.Compat_1_19");
        COMPAT_CLASSES.put(VersionFamily.MC_1_20_LEGACY, "com.mcplugin.mcversion.compat.v1_20_legacy.Compat_1_20_Legacy");
        COMPAT_CLASSES.put(VersionFamily.MC_1_20_MODERN, "com.mcplugin.mcversion.compat.v1_20_modern.Compat_1_20_Modern");
        COMPAT_CLASSES.put(VersionFamily.MC_1_21, "com.mcplugin.mcversion.compat.v1_21.Compat_1_21");
        COMPAT_CLASSES.put(VersionFamily.MC_26_PLUS, "com.mcplugin.mcversion.compat.v26.Compat_26");
    }

    private CompatBootstrap() {
    }

    public static CompatLayer load(JavaPlugin plugin) {
        DefaultRuntimeServer detected = RuntimeServerDetector.detect(plugin.getServer());
        String className = COMPAT_CLASSES.get(detected.family());
        if (className == null) {
            throw new UnsupportedServerVersionException(detected);
        }

        RuntimeServer runtime = detected.withCompatLayerName(simpleName(className));
        return instantiate(plugin, runtime, className);
    }

    private static CompatLayer instantiate(JavaPlugin plugin, RuntimeServer runtime, String className) {
        try {
            Class<?> type = Class.forName(className, true, plugin.getClass().getClassLoader());
            Constructor<?> constructor = type.getConstructor(JavaPlugin.class, RuntimeServer.class);
            Object instance = constructor.newInstance(plugin, runtime);
            if (!(instance instanceof CompatLayer compatLayer)) {
                throw new IllegalStateException(className + " does not implement CompatLayer.");
            }
            return compatLayer;
        } catch (ReflectiveOperationException | IllegalStateException ex) {
            String message = "Failed to load McVersion compatibility layer.\n"
                    + "Detected Minecraft: " + runtime.minecraftVersion().raw() + "\n"
                    + "Detected Bukkit version: " + runtime.bukkitVersion() + "\n"
                    + "Detected server software: " + runtime.software() + "\n"
                    + "Selected family: " + runtime.family() + "\n"
                    + "Selected compat class: " + className + "\n"
                    + "Supported families: " + COMPAT_CLASSES.keySet() + "\n"
                    + "Cause: " + ex.getClass().getSimpleName() + ": " + ex.getMessage();
            throw new UnsupportedServerVersionException(message, ex);
        }
    }

    private static String simpleName(String className) {
        int index = className.lastIndexOf('.');
        return index == -1 ? className : className.substring(index + 1);
    }
}
