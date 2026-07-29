package com.mcplugin.mcversion.plugin;

import com.mcplugin.mcversion.api.McVersionApi;
import com.mcplugin.mcversion.api.exception.McVersionException;
import com.mcplugin.mcversion.core.DefaultMcVersionApi;
import com.mcplugin.mcversion.core.compat.CompatBootstrap;
import com.mcplugin.mcversion.core.compat.CompatLayer;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public final class McVersionPlugin extends JavaPlugin {
    private McVersionApi api;

    @Override
    public void onEnable() {
        try {
            CompatLayer compat = CompatBootstrap.load(this);
            this.api = new DefaultMcVersionApi(compat);

            getServer().getServicesManager().register(
                    McVersionApi.class,
                    api,
                    this,
                    ServicePriority.Normal
            );

            logStartupReport();
        } catch (McVersionException ex) {
            getLogger().severe(ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (api != null) {
            getServer().getServicesManager().unregister(McVersionApi.class, api);
            api = null;
        }
    }

    private void logStartupReport() {
        for (String line : api.diagnostics().startupReport().split("\\R")) {
            getLogger().info(line);
        }
    }
}
