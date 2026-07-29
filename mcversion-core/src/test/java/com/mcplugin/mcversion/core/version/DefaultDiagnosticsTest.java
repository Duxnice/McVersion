package com.mcplugin.mcversion.core.version;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.MinecraftVersion;
import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.ServerSoftware;
import com.mcplugin.mcversion.api.VersionFamily;
import com.mcplugin.mcversion.core.diagnostics.DefaultDiagnostics;
import org.junit.jupiter.api.Test;

class DefaultDiagnosticsTest {
    @Test
    void explainsOnlyFeaturesThatAreActuallyDisabled() {
        DefaultDiagnostics diagnostics = new DefaultDiagnostics(runtime(), features(false));

        assertTrue(diagnostics.explainDisabledFeature("packet.bridge").isPresent());
        assertTrue(diagnostics.explainDisabledFeature("scheduler.global").isEmpty());
        assertTrue(diagnostics.explainDisabledFeature("unknown").isEmpty());
    }

    @Test
    void reportsTheSelected26CompatibilityLayer() {
        DefaultDiagnostics diagnostics = new DefaultDiagnostics(runtime(), features(true));

        assertTrue(diagnostics.startupReport().contains("Selected family: MC_26_PLUS"));
        assertTrue(diagnostics.startupReport().contains("Selected compat layer: Compat_26"));
        assertEquals(10, diagnostics.enabledFeatures().size());
    }

    private static RuntimeServer runtime() {
        return new RuntimeServer() {
            @Override
            public MinecraftVersion minecraftVersion() {
                return MinecraftVersion.parse("26.2");
            }

            @Override
            public String bukkitVersion() {
                return "26.2.build.84-stable";
            }

            @Override
            public ServerSoftware software() {
                return ServerSoftware.PAPER;
            }

            @Override
            public boolean isPaper() {
                return true;
            }

            @Override
            public boolean isFolia() {
                return false;
            }

            @Override
            public boolean isSpigot() {
                return false;
            }

            @Override
            public VersionFamily family() {
                return VersionFamily.MC_26_PLUS;
            }

            @Override
            public String compatLayerName() {
                return "Compat_26";
            }
        };
    }

    private static FeatureFlags features(boolean enabled) {
        return new FeatureFlags() {
            @Override
            public boolean supportsItemComponents() {
                return enabled;
            }

            @Override
            public boolean supportsPersistentDataContainer() {
                return enabled;
            }

            @Override
            public boolean supportsAdventureComponents() {
                return enabled;
            }

            @Override
            public boolean supportsModernRegistryApi() {
                return enabled;
            }

            @Override
            public boolean supportsFoliaScheduler() {
                return enabled;
            }

            @Override
            public boolean supportsEntityScheduler() {
                return enabled;
            }

            @Override
            public boolean supportsCustomEntityGoals() {
                return enabled;
            }

            @Override
            public boolean supportsPacketBridge() {
                return enabled;
            }

            @Override
            public boolean supportsNbtBridge() {
                return enabled;
            }
        };
    }
}
