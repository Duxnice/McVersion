package com.mcplugin.mcversion.core.version;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mcplugin.mcversion.api.MinecraftVersion;
import com.mcplugin.mcversion.api.VersionFamily;
import org.junit.jupiter.api.Test;

class VersionFamilyResolverTest {
    @Test
    void resolvesOfficialFamilies() {
        assertFamily("1.18.2", VersionFamily.MC_1_18);
        assertFamily("1.19.4", VersionFamily.MC_1_19);
        assertFamily("1.20.1", VersionFamily.MC_1_20_LEGACY);
        assertFamily("1.20.4", VersionFamily.MC_1_20_LEGACY);
        assertFamily("1.20.6", VersionFamily.MC_1_20_MODERN);
        assertFamily("1.21.11", VersionFamily.MC_1_21);
        assertFamily("26.1.2", VersionFamily.MC_26_PLUS);
        assertFamily("26.2", VersionFamily.MC_26_PLUS);
    }

    @Test
    void rejectsUnsupportedFamilies() {
        assertFamily("1.17.1", VersionFamily.UNKNOWN);
        assertFamily("1.18.0", VersionFamily.UNKNOWN);
        assertFamily("1.18.1", VersionFamily.UNKNOWN);
        assertFamily("2.0", VersionFamily.UNKNOWN);
        assertFamily("27.1", VersionFamily.UNKNOWN);
    }

    private static void assertFamily(String raw, VersionFamily expected) {
        assertEquals(expected, VersionFamilyResolver.resolve(MinecraftVersion.parse(raw)));
    }
}
