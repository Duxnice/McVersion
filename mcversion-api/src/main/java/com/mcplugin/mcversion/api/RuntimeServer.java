package com.mcplugin.mcversion.api;

public interface RuntimeServer {
    MinecraftVersion minecraftVersion();

    String bukkitVersion();

    ServerSoftware software();

    boolean isPaper();

    boolean isFolia();

    boolean isSpigot();

    VersionFamily family();

    String compatLayerName();
}
