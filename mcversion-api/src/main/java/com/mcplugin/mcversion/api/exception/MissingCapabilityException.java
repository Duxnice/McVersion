package com.mcplugin.mcversion.api.exception;

public class MissingCapabilityException extends McVersionException {
    public MissingCapabilityException(String featureName) {
        super("McVersion capability is not available: " + featureName);
    }
}
