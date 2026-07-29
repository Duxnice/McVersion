package com.mcplugin.mcversion.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MinecraftVersionTest {
    @Test
    void parsesLegacyOneDotVersions() {
        assertVersion("1.18", 1, 18, 0);
        assertVersion("1.18.2", 1, 18, 2);
        assertVersion("1.20.6", 1, 20, 6);
        assertVersion("1.21.11", 1, 21, 11);
    }

    @Test
    void parsesYearBasedVersions() {
        assertVersion("26.1", 26, 1, 0);
        assertVersion("26.1.2", 26, 1, 2);
        assertVersion("26.2-experimental", 26, 2, 0);
    }

    @Test
    void parsesServerVersionSuffixes() {
        assertVersion("1.21.11-R0.1-SNAPSHOT", 1, 21, 11);
        assertVersion("26.2 build 84", 26, 2, 0);
    }

    @Test
    void rejectsMalformedAndOverflowingVersions() {
        assertThrows(IllegalArgumentException.class, () -> MinecraftVersion.parse(null));
        assertThrows(IllegalArgumentException.class, () -> MinecraftVersion.parse(" "));
        assertThrows(IllegalArgumentException.class, () -> MinecraftVersion.parse("release"));
        assertThrows(IllegalArgumentException.class, () -> MinecraftVersion.parse("1.21.11.1"));
        assertThrows(IllegalArgumentException.class, () -> MinecraftVersion.parse("999999999999.1"));
    }

    @Test
    void exposesVersionStyle() {
        assertTrue(MinecraftVersion.parse("1.21.11").isLegacyOneDot());
        assertFalse(MinecraftVersion.parse("1.21.11").isYearBasedVersion());
        assertFalse(MinecraftVersion.parse("26.1").isLegacyOneDot());
        assertTrue(MinecraftVersion.parse("26.1").isYearBasedVersion());
    }

    @Test
    void comparesByNumericParts() {
        assertTrue(MinecraftVersion.parse("1.20.6").isAtLeast(1, 20, 5));
        assertFalse(MinecraftVersion.parse("1.20.4").isAtLeast(1, 20, 5));
        assertTrue(MinecraftVersion.parse("26.1.2").isAtLeast(1, 21, 11));
    }

    private static void assertVersion(String raw, int major, int minor, int patch) {
        MinecraftVersion version = MinecraftVersion.parse(raw);
        assertEquals(major, version.major());
        assertEquals(minor, version.minor());
        assertEquals(patch, version.patch());
        assertEquals(raw, version.raw());
    }
}
