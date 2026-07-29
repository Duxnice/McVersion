package com.mcplugin.mcversion.api;

import java.util.Optional;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;

public interface EntityBridge {
    void refreshAi(Entity entity);

    void setAggressive(Mob mob, boolean aggressive);

    boolean clearGoals(Mob mob);

    boolean addMeleeAttackGoal(Mob mob, double speed);

    boolean setEntityPersistentData(Entity entity, String key, String value);

    Optional<String> getEntityPersistentData(Entity entity, String key);
}
