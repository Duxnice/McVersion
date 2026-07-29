package com.mcplugin.mcversion.core.compat;

import com.mcplugin.mcversion.api.Diagnostics;
import com.mcplugin.mcversion.api.EntityBridge;
import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.ItemBridge;
import com.mcplugin.mcversion.api.NbtBridge;
import com.mcplugin.mcversion.api.PacketBridge;
import com.mcplugin.mcversion.api.RegistryBridge;
import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.SchedulerBridge;

public interface CompatLayer {
    RuntimeServer runtime();

    FeatureFlags features();

    SchedulerBridge scheduler();

    EntityBridge entities();

    ItemBridge items();

    NbtBridge nbt();

    RegistryBridge registries();

    PacketBridge packets();

    Diagnostics diagnostics();

    String name();
}
