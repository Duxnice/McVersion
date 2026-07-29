package com.mcplugin.mcversion.api.exception;

public class CompatOperationException extends McVersionException {
    public CompatOperationException(String message) {
        super(message);
    }

    public CompatOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
