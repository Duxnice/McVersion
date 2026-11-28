package com.mcplugin.mcversion.api;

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
