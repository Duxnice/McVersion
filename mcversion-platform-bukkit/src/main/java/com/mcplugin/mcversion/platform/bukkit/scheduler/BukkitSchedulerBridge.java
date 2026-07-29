package com.mcplugin.mcversion.platform.bukkit.scheduler;

import com.mcplugin.mcversion.api.ScheduledTaskHandle;
import com.mcplugin.mcversion.api.SchedulerBridge;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

public class BukkitSchedulerBridge implements SchedulerBridge {
    @Override
    public ScheduledTaskHandle runGlobal(JavaPlugin plugin, Runnable task) {
        return new BukkitScheduledTaskHandle(plugin.getServer().getScheduler().runTask(plugin, task));
    }

    @Override
    public ScheduledTaskHandle runGlobalLater(JavaPlugin plugin, Runnable task, long delayTicks) {
        return new BukkitScheduledTaskHandle(plugin.getServer().getScheduler().runTaskLater(plugin, task, delayTicks));
    }

    @Override
    public ScheduledTaskHandle runGlobalTimer(JavaPlugin plugin, Runnable task, long delayTicks, long periodTicks) {
        return new BukkitScheduledTaskHandle(plugin.getServer().getScheduler().runTaskTimer(plugin, task, delayTicks, periodTicks));
    }

    @Override
    public ScheduledTaskHandle runEntity(JavaPlugin plugin, Entity entity, Runnable task) {
        return runGlobal(plugin, task);
    }

    @Override
    public ScheduledTaskHandle runEntityLater(JavaPlugin plugin, Entity entity, Runnable task, long delayTicks) {
        return runGlobalLater(plugin, task, delayTicks);
    }

    @Override
    public ScheduledTaskHandle runEntityTimer(JavaPlugin plugin, Entity entity, Runnable task, long delayTicks, long periodTicks) {
        return runGlobalTimer(plugin, task, delayTicks, periodTicks);
    }

    @Override
    public ScheduledTaskHandle runRegion(JavaPlugin plugin, Location location, Runnable task) {
        return runGlobal(plugin, task);
    }

    @Override
    public ScheduledTaskHandle runRegionLater(JavaPlugin plugin, Location location, Runnable task, long delayTicks) {
        return runGlobalLater(plugin, task, delayTicks);
    }

    @Override
    public ScheduledTaskHandle runRegionTimer(JavaPlugin plugin, Location location, Runnable task, long delayTicks, long periodTicks) {
        return runGlobalTimer(plugin, task, delayTicks, periodTicks);
    }

    @Override
    public boolean isFolia() {
        return false;
    }
}
