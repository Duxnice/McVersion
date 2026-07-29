package com.mcplugin.mcversion.core;

import com.mcplugin.mcversion.api.Diagnostics;
import com.mcplugin.mcversion.api.EntityBridge;
import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.ItemBridge;
import com.mcplugin.mcversion.api.McVersionApi;
import com.mcplugin.mcversion.api.NbtBridge;
import com.mcplugin.mcversion.api.PacketBridge;
import com.mcplugin.mcversion.api.RegistryBridge;
import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.SchedulerBridge;
import com.mcplugin.mcversion.core.compat.CompatLayer;

public final class DefaultMcVersionApi implements McVersionApi {
    private final CompatLayer compat;

    public DefaultMcVersionApi(CompatLayer compat) {
        this.compat = compat;
    }

    @Override
    public RuntimeServer server() {
        return compat.runtime();
    }

    @Override
    public FeatureFlags features() {
        return compat.features();
    }

    @Override
    public SchedulerBridge scheduler() {
        return compat.scheduler();
    }

    @Override
    public EntityBridge entities() {
        return compat.entities();
    }

    @Override
    public ItemBridge items() {
        return compat.items();
    }

    @Override
    public NbtBridge nbt() {
        return compat.nbt();
    }

    @Override
    public RegistryBridge registries() {
        return compat.registries();
    }

    @Override
    public PacketBridge packets() {
        return compat.packets();
    }

    @Override
    public Diagnostics diagnostics() {
        return compat.diagnostics();
    }
}
