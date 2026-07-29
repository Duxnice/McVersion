package com.mcplugin.mcversion.api.exception;

import com.mcplugin.mcversion.api.RuntimeServer;

public class UnsupportedServerVersionException extends McVersionException {
    public UnsupportedServerVersionException(RuntimeServer runtime) {
        super("Unsupported Minecraft server version "
                + runtime.minecraftVersion().raw()
                + " (family=" + runtime.family()
                + ", software=" + runtime.software()
                + "). Supported families: MC_1_18, MC_1_19, MC_1_20_LEGACY, "
                + "MC_1_20_MODERN, MC_1_21, MC_26_PLUS.");
    }

    public UnsupportedServerVersionException(String message, Throwable cause) {
        super(message, cause);
    }
}
