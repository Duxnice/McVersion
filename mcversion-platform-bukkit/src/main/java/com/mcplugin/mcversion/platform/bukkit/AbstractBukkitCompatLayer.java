package com.mcplugin.mcversion.platform.bukkit;

import com.mcplugin.mcversion.api.Diagnostics;
import com.mcplugin.mcversion.api.EntityBridge;
import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.ItemBridge;
import com.mcplugin.mcversion.api.NbtBridge;
import com.mcplugin.mcversion.api.PacketBridge;
import com.mcplugin.mcversion.api.RegistryBridge;
import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.SchedulerBridge;
import com.mcplugin.mcversion.core.compat.CompatLayer;
import com.mcplugin.mcversion.core.diagnostics.DefaultDiagnostics;
import com.mcplugin.mcversion.core.feature.DefaultFeatureFlags;
import com.mcplugin.mcversion.platform.bukkit.entity.BukkitEntityBridge;
import com.mcplugin.mcversion.platform.bukkit.item.BukkitItemBridge;
import com.mcplugin.mcversion.platform.bukkit.nbt.PdcNbtBridge;
import com.mcplugin.mcversion.platform.bukkit.packet.BukkitPacketBridge;
import com.mcplugin.mcversion.platform.bukkit.registry.BukkitRegistryBridge;
import com.mcplugin.mcversion.platform.bukkit.scheduler.SchedulerBridgeFactory;
import org.bukkit.plugin.java.JavaPlugin;

public abstract class AbstractBukkitCompatLayer implements CompatLayer {
    private final RuntimeServer runtime;
    private final FeatureFlags features;
    private final SchedulerBridge scheduler;
    private final EntityBridge entities;
    private final ItemBridge items;
    private final NbtBridge nbt;
    private final RegistryBridge registries;
    private final PacketBridge packets;
    private final Diagnostics diagnostics;

    protected AbstractBukkitCompatLayer(JavaPlugin plugin, RuntimeServer runtime) {
        this.runtime = runtime;
        this.features = DefaultFeatureFlags.detect(runtime);
        this.scheduler = SchedulerBridgeFactory.create(runtime);
        this.items = new BukkitItemBridge(plugin, features);
        this.entities = new BukkitEntityBridge(plugin, features);
        this.nbt = new PdcNbtBridge(items, entities, features);
        this.registries = new BukkitRegistryBridge();
        this.packets = new BukkitPacketBridge(features);
        this.diagnostics = new DefaultDiagnostics(runtime, features);
    }

    @Override
    public RuntimeServer runtime() {
        return runtime;
    }

    @Override
    public FeatureFlags features() {
        return features;
    }

    @Override
    public SchedulerBridge scheduler() {
        return scheduler;
    }

    @Override
    public EntityBridge entities() {
        return entities;
    }

    @Override
    public ItemBridge items() {
        return items;
    }

    @Override
    public NbtBridge nbt() {
        return nbt;
    }

    @Override
    public RegistryBridge registries() {
        return registries;
    }

    @Override
    public PacketBridge packets() {
        return packets;
    }

    @Override
    public Diagnostics diagnostics() {
        return diagnostics;
    }

    @Override
    public String name() {
        return runtime.compatLayerName();
    }
}
