package com.mcplugin.mcversion.core.server;

import com.mcplugin.mcversion.api.ServerSoftware;
import com.mcplugin.mcversion.api.VersionFamily;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import org.bukkit.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuntimeServerDetectorTest {

    @Test
    void paperSchedulerApisDoNotMakePaperLookLikeFolia() {
        DefaultRuntimeServer runtime = RuntimeServerDetector.detect(server(
                "Paper",
                "Paper version 1.21.11-132 (MC: 1.21.11)",
                "1.21.11-R0.1-SNAPSHOT"
        ));

        assertEquals(ServerSoftware.PAPER, runtime.software());
        assertEquals(VersionFamily.MC_1_21, runtime.family());
        assertTrue(runtime.isPaper());
        assertFalse(runtime.isFolia());
        assertFalse(runtime.isSpigot());
    }

    @Test
    void purpurSchedulerApisDoNotMakePurpurLookLikeFolia() {
        DefaultRuntimeServer runtime = RuntimeServerDetector.detect(server(
                "Purpur",
                "Purpur version 1.21.4-1234 (MC: 1.21.4)",
                "1.21.4-R0.1-SNAPSHOT"
        ));

        assertEquals(ServerSoftware.PURPUR, runtime.software());
        assertTrue(runtime.isPaper());
        assertFalse(runtime.isFolia());
    }

    @Test
    void foliaBrandStillSelectsFoliaRuntime() {
        DefaultRuntimeServer runtime = RuntimeServerDetector.detect(server(
                "Folia",
                "Folia version 1.21.4-55 (MC: 1.21.4)",
                "1.21.4-R0.1-SNAPSHOT"
        ));

        assertEquals(ServerSoftware.FOLIA, runtime.software());
        assertTrue(runtime.isPaper());
        assertTrue(runtime.isFolia());
        assertFalse(runtime.isSpigot());
    }

    private static Server server(String name, String version, String bukkitVersion) {
        InvocationHandler handler = (proxy, method, arguments) -> switch (method.getName()) {
            case "getName" -> name;
            case "getVersion" -> version;
            case "getBukkitVersion" -> bukkitVersion;
            case "getMinecraftVersion" -> bukkitVersion.split("-", 2)[0];
            case "toString" -> name + " test server";
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == (arguments == null ? null : arguments[0]);
            default -> defaultValue(method.getReturnType());
        };
        return (Server) Proxy.newProxyInstance(
                RuntimeServerDetectorTest.class.getClassLoader(),
                new Class<?>[]{SchedulerAwareServer.class},
                handler
        );
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == byte.class) {
            return (byte) 0;
        }
        if (type == short.class) {
            return (short) 0;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == long.class) {
            return 0L;
        }
        if (type == float.class) {
            return 0.0F;
        }
        return 0.0D;
    }

    public interface SchedulerAwareServer extends Server {
        Object getGlobalRegionScheduler();

        Object getRegionScheduler();
    }
}
