package com.mcplugin.mcversion.core.server;

import com.mcplugin.mcversion.api.MinecraftVersion;
import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.ServerSoftware;
import com.mcplugin.mcversion.api.VersionFamily;

public final class DefaultRuntimeServer implements RuntimeServer {
    private final MinecraftVersion minecraftVersion;
    private final String bukkitVersion;
    private final ServerSoftware software;
    private final boolean paper;
    private final boolean folia;
    private final boolean spigot;
    private final VersionFamily family;
    private final String compatLayerName;

    public DefaultRuntimeServer(
            MinecraftVersion minecraftVersion,
            String bukkitVersion,
            ServerSoftware software,
            boolean paper,
            boolean folia,
            boolean spigot,
            VersionFamily family,
            String compatLayerName
    ) {
        this.minecraftVersion = minecraftVersion;
        this.bukkitVersion = bukkitVersion;
        this.software = software;
        this.paper = paper;
        this.folia = folia;
        this.spigot = spigot;
        this.family = family;
        this.compatLayerName = compatLayerName;
    }

    @Override
    public MinecraftVersion minecraftVersion() {
        return minecraftVersion;
    }

    @Override
    public String bukkitVersion() {
        return bukkitVersion;
    }

    @Override
    public ServerSoftware software() {
        return software;
    }

    @Override
    public boolean isPaper() {
        return paper;
    }

    @Override
    public boolean isFolia() {
        return folia;
    }

    @Override
    public boolean isSpigot() {
        return spigot;
    }

    @Override
    public VersionFamily family() {
        return family;
    }

    @Override
    public String compatLayerName() {
        return compatLayerName;
    }

    public DefaultRuntimeServer withCompatLayerName(String compatLayerName) {
        return new DefaultRuntimeServer(
                minecraftVersion,
                bukkitVersion,
                software,
                paper,
                folia,
                spigot,
                family,
                compatLayerName
        );
    }
}
