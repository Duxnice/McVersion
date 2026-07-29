package com.mcplugin.mcversion.api;

public interface FeatureFlags {
    boolean supportsItemComponents();

    boolean supportsPersistentDataContainer();

    boolean supportsAdventureComponents();

    boolean supportsModernRegistryApi();

    boolean supportsFoliaScheduler();

    boolean supportsEntityScheduler();

    boolean supportsCustomEntityGoals();

    boolean supportsPacketBridge();

    boolean supportsNbtBridge();
}
