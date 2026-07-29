package com.mcplugin.mcversion.platform.bukkit.scheduler;

import com.mcplugin.mcversion.api.ScheduledTaskHandle;
import org.bukkit.scheduler.BukkitTask;

final class BukkitScheduledTaskHandle implements ScheduledTaskHandle {
    private final BukkitTask task;

    BukkitScheduledTaskHandle(BukkitTask task) {
        this.task = task;
    }

    @Override
    public void cancel() {
        task.cancel();
    }

    @Override
    public boolean isCancelled() {
        return task.isCancelled();
    }
}
