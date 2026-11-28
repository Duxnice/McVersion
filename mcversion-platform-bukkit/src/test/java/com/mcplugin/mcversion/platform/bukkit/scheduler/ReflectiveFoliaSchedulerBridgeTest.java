package com.mcplugin.mcversion.platform.bukkit.scheduler;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class ReflectiveFoliaSchedulerBridgeTest {
    @Test
    void selectsAnOverloadByCompatibleTypesNotOnlyArity() {
        Method selected = ReflectiveFoliaSchedulerBridge
                .findMethod(new OverloadedScheduler(), "run", "plugin", 20L)
                .orElseThrow();

        assertEquals(long.class, selected.getParameterTypes()[1]);
    }

    public static final class OverloadedScheduler {
        public void run(String plugin, String task) {
        }

        public void run(String plugin, long delay) {
        }
    }
}
