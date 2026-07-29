package com.mcplugin.mcversion.api;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

public interface SchedulerBridge {
    ScheduledTaskHandle runGlobal(JavaPlugin plugin, Runnable task);

    ScheduledTaskHandle runGlobalLater(JavaPlugin plugin, Runnable task, long delayTicks);

    ScheduledTaskHandle runGlobalTimer(JavaPlugin plugin, Runnable task, long delayTicks, long periodTicks);

    ScheduledTaskHandle runEntity(JavaPlugin plugin, Entity entity, Runnable task);

    ScheduledTaskHandle runEntityLater(JavaPlugin plugin, Entity entity, Runnable task, long delayTicks);

    ScheduledTaskHandle runEntityTimer(JavaPlugin plugin, Entity entity, Runnable task, long delayTicks, long periodTicks);

    ScheduledTaskHandle runRegion(JavaPlugin plugin, Location location, Runnable task);

    ScheduledTaskHandle runRegionLater(JavaPlugin plugin, Location location, Runnable task, long delayTicks);

    ScheduledTaskHandle runRegionTimer(JavaPlugin plugin, Location location, Runnable task, long delayTicks, long periodTicks);

    boolean isFolia();
}
