package com.mcplugin.mcversion.platform.bukkit.entity;

import com.mcplugin.mcversion.api.EntityBridge;
import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.platform.bukkit.util.KeyFactory;
import java.lang.reflect.Method;
import java.util.Optional;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class BukkitEntityBridge implements EntityBridge {
    private final Plugin plugin;
    private final FeatureFlags features;

    public BukkitEntityBridge(Plugin plugin, FeatureFlags features) {
        this.plugin = plugin;
        this.features = features;
    }

    @Override
    public void refreshAi(Entity entity) {
        if (!(entity instanceof Mob mob)) {
            return;
        }
        invokeBooleanMethod(mob, "setAware", false);
        invokeBooleanMethod(mob, "setAware", true);
    }

    @Override
    public void setAggressive(Mob mob, boolean aggressive) {
        if (!invokeBooleanMethod(mob, "setAggressive", aggressive) && !aggressive) {
            mob.setTarget(null);
        }
    }

    @Override
    public boolean clearGoals(Mob mob) {
        if (!features.supportsCustomEntityGoals()) {
            return false;
        }
        return GoalHelper.clearAllGoals(mob);
    }

    @Override
    public boolean addMeleeAttackGoal(Mob mob, double speed) {
        if (!features.supportsCustomEntityGoals()) {
            return false;
        }
        return GoalHelper.addMeleeAttack(mob, speed);
    }

    @Override
    public boolean setEntityPersistentData(Entity entity, String key, String value) {
        if (!features.supportsPersistentDataContainer() || entity == null) {
            return false;
        }
        NamespacedKey namespacedKey = KeyFactory.pluginKey(plugin, key);
        entity.getPersistentDataContainer().set(namespacedKey, PersistentDataType.STRING, value);
        return true;
    }

    @Override
    public Optional<String> getEntityPersistentData(Entity entity, String key) {
        if (!features.supportsPersistentDataContainer() || entity == null) {
            return Optional.empty();
        }
        NamespacedKey namespacedKey = KeyFactory.pluginKey(plugin, key);
        return Optional.ofNullable(entity.getPersistentDataContainer().get(namespacedKey, PersistentDataType.STRING));
    }

    private boolean invokeBooleanMethod(Mob mob, String methodName, boolean value) {
        try {
            Method method = mob.getClass().getMethod(methodName, boolean.class);
            method.invoke(mob, value);
            return true;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
