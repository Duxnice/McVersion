package com.mcplugin.mcversion.core.feature;

import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.RuntimeServer;
import com.mcplugin.mcversion.api.VersionFamily;
import com.mcplugin.mcversion.core.util.ClassCapabilities;

public final class DefaultFeatureFlags implements FeatureFlags {
    private final boolean itemComponents;
    private final boolean persistentDataContainer;
    private final boolean adventureComponents;
    private final boolean modernRegistryApi;
    private final boolean foliaScheduler;
    private final boolean entityScheduler;
    private final boolean customEntityGoals;
    private final boolean packetBridge;
    private final boolean nbtBridge;

    private DefaultFeatureFlags(
            boolean itemComponents,
            boolean persistentDataContainer,
            boolean adventureComponents,
            boolean modernRegistryApi,
            boolean foliaScheduler,
            boolean entityScheduler,
            boolean customEntityGoals,
            boolean packetBridge,
            boolean nbtBridge
    ) {
        this.itemComponents = itemComponents;
        this.persistentDataContainer = persistentDataContainer;
        this.adventureComponents = adventureComponents;
        this.modernRegistryApi = modernRegistryApi;
        this.foliaScheduler = foliaScheduler;
        this.entityScheduler = entityScheduler;
        this.customEntityGoals = customEntityGoals;
        this.packetBridge = packetBridge;
        this.nbtBridge = nbtBridge;
    }

    public static DefaultFeatureFlags detect(RuntimeServer runtime) {
        boolean pdc = ClassCapabilities.hasClass("org.bukkit.persistence.PersistentDataContainer");
        boolean itemComponents = isModernItemVersion(runtime)
                && ClassCapabilities.hasClass("org.bukkit.inventory.meta.components.CustomModelDataComponent");
        boolean adventure = ClassCapabilities.hasClass("net.kyori.adventure.text.Component");
        boolean modernRegistry = isModernRegistryVersion(runtime) && ClassCapabilities.hasClass("org.bukkit.Registry");
        boolean foliaScheduler = runtime.isFolia();
        boolean entityScheduler = foliaScheduler && ClassCapabilities.hasMethod("org.bukkit.entity.Entity", "getScheduler");
        // The facade can always deliver titles/action bars, but true packet-level
        // operations (for example fake entity spawning) are not implemented yet.
        boolean packetBridge = false;

        // Paper Pathfinder API: requires both MeleeAttackGoal (Paper goal class) and
        // getPathfinder() method on Mob (available on Paper 1.13+).
        // On pure Spigot neither of these classes/methods is present.
        boolean customEntityGoals =
                ClassCapabilities.hasClass("org.bukkit.entity.ai.goal.MeleeAttackGoal")
                && ClassCapabilities.hasMethod("org.bukkit.entity.Mob", "getPathfinder");

        return new DefaultFeatureFlags(
                itemComponents,
                pdc,
                adventure,
                modernRegistry,
                foliaScheduler,
                entityScheduler,
                customEntityGoals,
                packetBridge,
                pdc
        );
    }

    private static boolean isModernItemVersion(RuntimeServer runtime) {
        return runtime.family() == VersionFamily.MC_1_20_MODERN
                || runtime.family() == VersionFamily.MC_1_21
                || runtime.family() == VersionFamily.MC_26_PLUS
                || runtime.minecraftVersion().isAtLeast(1, 20, 5);
    }

    private static boolean isModernRegistryVersion(RuntimeServer runtime) {
        return runtime.family() == VersionFamily.MC_1_20_MODERN
                || runtime.family() == VersionFamily.MC_1_21
                || runtime.family() == VersionFamily.MC_26_PLUS;
    }

    @Override
    public boolean supportsItemComponents() {
        return itemComponents;
    }

    @Override
    public boolean supportsPersistentDataContainer() {
        return persistentDataContainer;
    }

    @Override
    public boolean supportsAdventureComponents() {
        return adventureComponents;
    }

    @Override
    public boolean supportsModernRegistryApi() {
        return modernRegistryApi;
    }

    @Override
    public boolean supportsFoliaScheduler() {
        return foliaScheduler;
    }

    @Override
    public boolean supportsEntityScheduler() {
        return entityScheduler;
    }

    @Override
    public boolean supportsCustomEntityGoals() {
        return customEntityGoals;
    }

    @Override
    public boolean supportsPacketBridge() {
        return packetBridge;
    }

    @Override
    public boolean supportsNbtBridge() {
        return nbtBridge;
    }
}
