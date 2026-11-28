package com.mcplugin.mcversion.platform.bukkit.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class KeyFactoryTest {
    @Test
    void resolvesValidKeysWithoutChangingTheirIdentity() {
        assertEquals("minecraft:diamond_sword", KeyFactory.resolveMinecraftKey("DIAMOND_SWORD").orElseThrow().toString());
        assertEquals("example:path/to.key", KeyFactory.resolveMinecraftKey("example:path/to.key").orElseThrow().toString());
    }

    @Test
    void rejectsInvalidKeysInsteadOfCreatingCollisions() {
        assertTrue(KeyFactory.resolveMinecraftKey("player@rank").isEmpty());
        assertTrue(KeyFactory.resolveMinecraftKey("player#rank").isEmpty());
        assertTrue(KeyFactory.resolveMinecraftKey(":").isEmpty());
        assertTrue(KeyFactory.resolveMinecraftKey("bad namespace:key").isEmpty());
    }
}
