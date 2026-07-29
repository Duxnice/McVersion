package com.mcplugin.mcversion.api;

import java.util.Optional;
import java.util.Objects;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class McVersionProvider {
    private McVersionProvider() {
    }

    public static Optional<McVersionApi> get(JavaPlugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        RegisteredServiceProvider<McVersionApi> registration =
                plugin.getServer().getServicesManager().getRegistration(McVersionApi.class);

        return registration == null
                ? Optional.empty()
                : Optional.of(registration.getProvider());
    }

    public static McVersionApi require(JavaPlugin plugin) {
        return get(plugin).orElseThrow(() ->
                new IllegalStateException("McVersion is required but not loaded."));
    }
}
