package com.mcplugin.mcversion.platform.bukkit.entity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Mob;

/**
 * Handles Mob AI goal manipulation via Paper's Pathfinder API (reflection-based).
 *
 * <p>Paper exposes {@code mob.getPathfinder()} returning a {@code Pathfinder} object
 * with {@code getRegisteredGoals()}, {@code addGoal(int, PathfinderGoal)}, and
 * {@code removeGoal(PathfinderGoal)}. These are accessed via reflection so this
 * module compiles cleanly against the minimum Spigot 1.18 API.
 *
 * <p>On pure Spigot servers that do not ship Paper's Pathfinder API all methods
 * return {@code false} gracefully — no exception is propagated.
 */
final class GoalHelper {

    private static final Logger LOGGER = Logger.getLogger("McVersion");

    /**
     * Priority used when injecting a melee-attack goal. A lower number means
     * higher priority in Bukkit's goal selector. 2 is safe to use without
     * conflicting with built-in "float" or "open door" goals (priority 0/1).
     */
    private static final int MELEE_GOAL_PRIORITY = 2;

    private GoalHelper() {
    }

    // -----------------------------------------------------------------------
    // Public API
    // -----------------------------------------------------------------------

    /**
     * Remove all registered pathfinder goals from the mob.
     *
     * @param mob the mob whose goals should be cleared
     * @return {@code true} if the goals were cleared successfully
     */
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

    /**
     * Add a standard melee-attack goal to the mob.
     *
     * <p>Uses {@code org.bukkit.entity.ai.goal.MeleeAttackGoal} which is part of
     * Paper's public API. On servers that do not provide this class the method
     * returns {@code false}.
     *
     * @param mob   the mob that should melee-attack its target
     * @param speed the move speed multiplier during the attack chase
     * @return {@code true} if the goal was registered successfully
     */
    static boolean addMeleeAttack(Mob mob, double speed) {
        if (!(mob instanceof Creature creature)) {
            // MeleeAttackGoal only accepts Creature subtypes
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

    // -----------------------------------------------------------------------
    // Internal helpers
    // -----------------------------------------------------------------------

    /**
     * Invoke {@code mob.getPathfinder()} reflectively and return the result,
     * or {@code null} if the method does not exist on this server.
     */
    private static Object getPathfinder(Mob mob) throws ReflectiveOperationException {
        try {
            Method getPathfinder = mob.getClass().getMethod("getPathfinder");
            return getPathfinder.invoke(mob);
        } catch (NoSuchMethodException ex) {
            // Spigot without Paper's Pathfinder API
            return null;
        }
    }

    /**
     * Calls {@code pathfinder.getRegisteredGoals()} and extracts the underlying
     * {@code PathfinderGoal} instance from every {@code PathfinderGoalEntry}.
     *
     * @return list of PathfinderGoal objects, or {@code null} on failure
     */
    private static List<Object> collectGoals(Object pathfinder) throws ReflectiveOperationException {
        Method getRegisteredGoals = findMethod(pathfinder, "getRegisteredGoals", 0);
        if (getRegisteredGoals == null) {
            return null;
        }

        Object goalEntries = getRegisteredGoals.invoke(pathfinder);
        if (!(goalEntries instanceof Iterable<?> iterable)) {
            return null;
        }

        // Each entry is a PathfinderGoalEntry; pull the wrapped PathfinderGoal via getGoal()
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

    /**
     * Find the {@code removeGoal(PathfinderGoal)} method on the pathfinder object.
     */
    private static Method findRemoveGoalMethod(Object pathfinder) {
        return findMethod(pathfinder, "removeGoal", 1);
    }

    /**
     * Instantiate a {@code org.bukkit.entity.ai.goal.MeleeAttackGoal} via
     * reflection. The constructor signature on Paper is:
     * {@code MeleeAttackGoal(Creature entity, double speedModifier, boolean followingTargetEvenIfNotSeen)}.
     *
     * @return a MeleeAttackGoal instance, or {@code null} if the class is absent
     */
    private static Object createMeleeAttackGoal(Creature creature, double speed)
            throws ReflectiveOperationException {
        Class<?> meleeClass;
        try {
            meleeClass = Class.forName("org.bukkit.entity.ai.goal.MeleeAttackGoal",
                    true, GoalHelper.class.getClassLoader());
        } catch (ClassNotFoundException ex) {
            // Paper's goal classes are not available on this server
            return null;
        }

        // Constructor: MeleeAttackGoal(Creature, double, boolean)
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

    /**
     * Call {@code pathfinder.addGoal(priority, goal)} reflectively.
     */
    private static boolean addGoalToPathfinder(Object pathfinder, int priority, Object goal)
            throws ReflectiveOperationException {
        // Find addGoal(int, PathfinderGoal) — 2 parameters
        Method addGoal = findMethod(pathfinder, "addGoal", 2);
        if (addGoal == null) {
            return false;
        }
        addGoal.invoke(pathfinder, priority, goal);
        return true;
    }

    /**
     * Generic helper: find a public method by name and parameter count on the
     * runtime class of {@code target}.
     */
    private static Method findMethod(Object target, String name, int paramCount) {
        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == paramCount) {
                return m;
            }
        }
        return null;
    }
}
