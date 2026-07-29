package com.mcplugin.mcversion.api;

public interface ScheduledTaskHandle {
    void cancel();

    boolean isCancelled();
}
