package com.mcplugin.mcversion.platform.bukkit.scheduler;

import com.mcplugin.mcversion.api.ScheduledTaskHandle;

final class NoopScheduledTaskHandle implements ScheduledTaskHandle {
    static final NoopScheduledTaskHandle INSTANCE = new NoopScheduledTaskHandle();

    private NoopScheduledTaskHandle() {
    }

    @Override
    public void cancel() {
    }

    @Override
    public boolean isCancelled() {
        return true;
    }
}
