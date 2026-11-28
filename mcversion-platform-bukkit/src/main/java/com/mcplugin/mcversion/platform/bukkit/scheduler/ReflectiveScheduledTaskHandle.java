package com.mcplugin.mcversion.platform.bukkit.scheduler;

import com.mcplugin.mcversion.api.ScheduledTaskHandle;
import java.lang.reflect.Method;

final class ReflectiveScheduledTaskHandle implements ScheduledTaskHandle {
    private final Object task;
    private volatile boolean cancelled;

    ReflectiveScheduledTaskHandle(Object task) {
        this.task = task;
    }

    @Override
    public void cancel() {
        cancelled = true;
        invokeVoid("cancel");
    }

    @Override
    public boolean isCancelled() {
        Object result = invoke("isCancelled");
        return result instanceof Boolean value ? value : cancelled;
    }

    private void invokeVoid(String methodName) {
        invoke(methodName);
    }

    private Object invoke(String methodName) {
        if (task == null) {
            return null;
        }
        try {
            Method method = resolveMethod(task.getClass(), methodName);
            method.trySetAccessible();
            return method.invoke(task);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Method resolveMethod(Class<?> type, String methodName) throws NoSuchMethodException {
        for (Class<?> iface : type.getInterfaces()) {
            try {
                return iface.getMethod(methodName);
            } catch (NoSuchMethodException ignored) {
            }
        }
        return type.getMethod(methodName);
    }
}
