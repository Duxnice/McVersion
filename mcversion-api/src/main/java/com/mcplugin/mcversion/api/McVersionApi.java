package com.mcplugin.mcversion.api;

/**
 * Public entry point used by dependent plugins.
 */
public interface McVersionApi {
    RuntimeServer server();

    FeatureFlags features();

    SchedulerBridge scheduler();

    EntityBridge entities();

    ItemBridge items();

    NbtBridge nbt();

    RegistryBridge registries();

    PacketBridge packets();

    Diagnostics diagnostics();
}
