package com.mcplugin.mcversion.platform.bukkit.entity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Mob;

final class GoalHelper {

    private static final Logger LOGGER = Logger.getLogger("McVersion");

    private static final int MELEE_GOAL_PRIORITY = 2;

    private GoalHelper() {
    }

    static boolean clearAllGoals(Mob mob) {
        try {
            Object pathfinder = getPathfinder(mob);
            if (pathfinder == null) {
                return false;
            }

            List<Object> goals = collectGoals(pathfinder);
            if (goals == null) {
                return false;
            }

            Method removeGoal = findRemoveGoalMethod(pathfinder);
            if (removeGoal == null) {
                return false;
            }

            boolean anyRemoved = false;
            for (Object goal : goals) {
                try {
                    removeGoal.invoke(pathfinder, goal);
                    anyRemoved = true;
                } catch (ReflectiveOperationException ex) {
                    LOGGER.log(Level.FINE, "McVersion: could not remove individual goal via Pathfinder API", ex);
                }
            }
            return anyRemoved;
        } catch (ReflectiveOperationException ex) {
            LOGGER.log(Level.FINE, "McVersion: clearGoals not supported on this server (Spigot without Paper Pathfinder API)", ex);
            return false;
        }
    }

    static boolean addMeleeAttack(Mob mob, double speed) {
        if (!(mob instanceof Creature creature)) {

            return false;
        }

        try {
            Object pathfinder = getPathfinder(mob);
            if (pathfinder == null) {
                return false;
            }

            Object meleeGoal = createMeleeAttackGoal(creature, speed);
            if (meleeGoal == null) {
                return false;
            }

            return addGoalToPathfinder(pathfinder, MELEE_GOAL_PRIORITY, meleeGoal);
        } catch (ReflectiveOperationException ex) {
            LOGGER.log(Level.FINE, "McVersion: addMeleeAttackGoal not supported on this server", ex);
            return false;
        }
    }

    private static Object getPathfinder(Mob mob) throws ReflectiveOperationException {
        try {
            Method getPathfinder = mob.getClass().getMethod("getPathfinder");
            return getPathfinder.invoke(mob);
        } catch (NoSuchMethodException ex) {

            return null;
        }
    }

    private static List<Object> collectGoals(Object pathfinder) throws ReflectiveOperationException {
        Method getRegisteredGoals = findMethod(pathfinder, "getRegisteredGoals", 0);
        if (getRegisteredGoals == null) {
            return null;
        }

        Object goalEntries = getRegisteredGoals.invoke(pathfinder);
        if (!(goalEntries instanceof Iterable<?> iterable)) {
            return null;
        }

        List<Object> goals = new ArrayList<>();
        for (Object entry : iterable) {
            Method getGoal = findMethod(entry, "getGoal", 0);
            if (getGoal != null) {
                Object goal = getGoal.invoke(entry);
                if (goal != null) {
                    goals.add(goal);
                }
            }
        }
        return goals;
    }

    private static Method findRemoveGoalMethod(Object pathfinder) {
        return findMethod(pathfinder, "removeGoal", 1);
    }

    private static Object createMeleeAttackGoal(Creature creature, double speed)
            throws ReflectiveOperationException {
        Class<?> meleeClass;
        try {
            meleeClass = Class.forName("org.bukkit.entity.ai.goal.MeleeAttackGoal",
                    true, GoalHelper.class.getClassLoader());
        } catch (ClassNotFoundException ex) {

            return null;
        }

        for (Constructor<?> ctor : meleeClass.getConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 3
                    && params[0].isAssignableFrom(creature.getClass())
                    && params[1] == double.class
                    && params[2] == boolean.class) {
                return ctor.newInstance(creature, speed, true);
            }
        }
        return null;
    }

    private static boolean addGoalToPathfinder(Object pathfinder, int priority, Object goal)
            throws ReflectiveOperationException {

        Method addGoal = findMethod(pathfinder, "addGoal", 2);
        if (addGoal == null) {
            return false;
        }
        addGoal.invoke(pathfinder, priority, goal);
        return true;
    }

    private static Method findMethod(Object target, String name, int paramCount) {
        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == paramCount) {
                return m;
            }
        }
        return null;
    }
}
