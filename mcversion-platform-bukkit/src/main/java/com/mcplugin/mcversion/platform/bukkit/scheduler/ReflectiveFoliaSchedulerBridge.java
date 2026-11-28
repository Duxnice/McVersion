package com.mcplugin.mcversion.platform.bukkit.scheduler;

import com.mcplugin.mcversion.api.ScheduledTaskHandle;
import com.mcplugin.mcversion.api.SchedulerBridge;
import com.mcplugin.mcversion.api.exception.CompatOperationException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.java.JavaPlugin;

public final class ReflectiveFoliaSchedulerBridge implements SchedulerBridge {
    @Override
    public ScheduledTaskHandle runGlobal(JavaPlugin plugin, Runnable task) {
        return invokeGlobal(plugin, "run", task, null, null)
                .orElseThrow(() -> unavailable("global run"));
    }

    @Override
    public ScheduledTaskHandle runGlobalLater(JavaPlugin plugin, Runnable task, long delayTicks) {
        return invokeGlobal(plugin, "runDelayed", task, delayTicks, null)
                .orElseThrow(() -> unavailable("delayed global run"));
    }

    @Override
    public ScheduledTaskHandle runGlobalTimer(JavaPlugin plugin, Runnable task, long delayTicks, long periodTicks) {
        return invokeGlobal(plugin, "runAtFixedRate", task, delayTicks, periodTicks)
                .orElseThrow(() -> unavailable("repeating global run"));
    }

    @Override
    public ScheduledTaskHandle runEntity(JavaPlugin plugin, Entity entity, Runnable task) {
        return invokeEntity(plugin, entity, "run", task, null, null)
                .orElseThrow(() -> unavailable("entity run"));
    }

    @Override
    public ScheduledTaskHandle runEntityLater(JavaPlugin plugin, Entity entity, Runnable task, long delayTicks) {
        return invokeEntity(plugin, entity, "runDelayed", task, delayTicks, null)
                .orElseThrow(() -> unavailable("delayed entity run"));
    }

    @Override
    public ScheduledTaskHandle runEntityTimer(JavaPlugin plugin, Entity entity, Runnable task, long delayTicks, long periodTicks) {
        return invokeEntity(plugin, entity, "runAtFixedRate", task, delayTicks, periodTicks)
                .orElseThrow(() -> unavailable("repeating entity run"));
    }

    @Override
    public ScheduledTaskHandle runRegion(JavaPlugin plugin, Location location, Runnable task) {
        return invokeRegion(plugin, location, "run", task, null, null)
                .orElseThrow(() -> unavailable("region run"));
    }

    @Override
    public ScheduledTaskHandle runRegionLater(JavaPlugin plugin, Location location, Runnable task, long delayTicks) {
        return invokeRegion(plugin, location, "runDelayed", task, delayTicks, null)
                .orElseThrow(() -> unavailable("delayed region run"));
    }

    @Override
    public ScheduledTaskHandle runRegionTimer(JavaPlugin plugin, Location location, Runnable task, long delayTicks, long periodTicks) {
        return invokeRegion(plugin, location, "runAtFixedRate", task, delayTicks, periodTicks)
                .orElseThrow(() -> unavailable("repeating region run"));
    }

    @Override
    public boolean isFolia() {
        return true;
    }

    private Optional<ScheduledTaskHandle> invokeGlobal(JavaPlugin plugin, String methodName, Runnable task, Long delayTicks, Long periodTicks) {
        try {
            Server server = plugin.getServer();
            Object scheduler = server.getClass().getMethod("getGlobalRegionScheduler").invoke(server);
            Consumer<Object> consumer = ignored -> task.run();
            if (periodTicks != null) {
                return invokeCompatible(scheduler, methodName, plugin, consumer, delayTicks, periodTicks);
            }
            return delayTicks == null
                    ? invokeCompatible(scheduler, methodName, plugin, consumer)
                    : invokeCompatible(scheduler, methodName, plugin, consumer, delayTicks);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            warn(plugin, methodName, ex);
            return Optional.empty();
        }
    }

    private Optional<ScheduledTaskHandle> invokeRegion(JavaPlugin plugin, Location location, String methodName, Runnable task, Long delayTicks, Long periodTicks) {
        try {
            Server server = plugin.getServer();
            Object scheduler = server.getClass().getMethod("getRegionScheduler").invoke(server);
            Consumer<Object> consumer = ignored -> task.run();
            if (periodTicks != null) {
                return invokeCompatible(scheduler, methodName, plugin, location, consumer, delayTicks, periodTicks);
            }
            return delayTicks == null
                    ? invokeCompatible(scheduler, methodName, plugin, location, consumer)
                    : invokeCompatible(scheduler, methodName, plugin, location, consumer, delayTicks);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            warn(plugin, methodName, ex);
            return Optional.empty();
        }
    }

    private Optional<ScheduledTaskHandle> invokeEntity(JavaPlugin plugin, Entity entity, String methodName, Runnable task, Long delayTicks, Long periodTicks) {
        try {
            Object scheduler = entity.getClass().getMethod("getScheduler").invoke(entity);
            Consumer<Object> consumer = ignored -> task.run();
            Runnable retired = () -> plugin.getLogger().fine("Folia entity task retired before execution.");
            if (periodTicks != null) {
                return invokeCompatible(scheduler, methodName, plugin, consumer, retired, delayTicks, periodTicks);
            }
            return delayTicks == null
                    ? invokeCompatible(scheduler, methodName, plugin, consumer, retired)
                    : invokeCompatible(scheduler, methodName, plugin, consumer, retired, delayTicks);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            warn(plugin, methodName, ex);
            return Optional.empty();
        }
    }

    private Optional<ScheduledTaskHandle> invokeCompatible(Object target, String methodName, Object... args)
            throws InvocationTargetException, IllegalAccessException {
        Optional<Method> method = findMethod(target, methodName, args);
        if (method.isEmpty()) {
            return Optional.empty();
        }
        Object task = method.get().invoke(target, args);
        return Optional.of(task == null ? NoopScheduledTaskHandle.INSTANCE : new ReflectiveScheduledTaskHandle(task));
    }

    static Optional<Method> findMethod(Object target, String methodName, Object... args) {
        for (Method method : target.getClass().getMethods()) {
            if (method.getName().equals(methodName) && parametersAccept(method.getParameterTypes(), args)) {
                method.trySetAccessible();
                return Optional.of(method);
            }
        }
        return Optional.empty();
    }

    private static boolean parametersAccept(Class<?>[] parameterTypes, Object[] args) {
        if (parameterTypes.length != args.length) {
            return false;
        }
        for (int index = 0; index < parameterTypes.length; index++) {
            if (args[index] == null) {
                if (parameterTypes[index].isPrimitive()) {
                    return false;
                }
            } else if (!boxed(parameterTypes[index]).isInstance(args[index])) {
                return false;
            }
        }
        return true;
    }

    private static Class<?> boxed(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == long.class) return Long.class;
        if (type == int.class) return Integer.class;
        if (type == boolean.class) return Boolean.class;
        if (type == double.class) return Double.class;
        if (type == float.class) return Float.class;
        if (type == byte.class) return Byte.class;
        if (type == short.class) return Short.class;
        if (type == char.class) return Character.class;
        return type;
    }

    private void warn(JavaPlugin plugin, String operation, Exception ex) {
        plugin.getLogger().warning("Folia scheduler operation failed for " + operation
                + "; the task was not scheduled. Cause: " + ex.getClass().getSimpleName()
                + ": " + ex.getMessage());
    }

    private CompatOperationException unavailable(String operation) {
        return new CompatOperationException(
                "Folia " + operation + " is unavailable. "
                        + "McVersion will not use BukkitScheduler as an unsafe fallback on Folia."
        );
    }
}
