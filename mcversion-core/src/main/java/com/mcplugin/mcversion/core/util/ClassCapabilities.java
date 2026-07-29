package com.mcplugin.mcversion.core.util;

import java.lang.reflect.Method;

public final class ClassCapabilities {
    private ClassCapabilities() {
    }

    public static boolean hasClass(String className) {
        try {
            Class.forName(className, false, ClassCapabilities.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError | SecurityException ignored) {
            return false;
        }
    }

    public static boolean hasMethod(String className, String methodName) {
        try {
            return hasMethod(Class.forName(className, false, ClassCapabilities.class.getClassLoader()), methodName);
        } catch (ClassNotFoundException | LinkageError | SecurityException ignored) {
            return false;
        }
    }

    public static boolean hasMethod(Class<?> type, String methodName) {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(methodName)) {
                return true;
            }
        }
        return false;
    }
}
