package com.mcplugin.mcversion.platform.bukkit.scheduler;

import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.SchedulerBridge;

public final class SchedulerBridgeFactory {
    private SchedulerBridgeFactory() {
    }

    public static SchedulerBridge create(RuntimeServer runtime) {
        return runtime.isFolia()
                ? new ReflectiveFoliaSchedulerBridge()
                : new BukkitSchedulerBridge();
    }
}
