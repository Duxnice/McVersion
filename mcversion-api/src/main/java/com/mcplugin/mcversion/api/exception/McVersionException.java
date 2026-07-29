package com.mcplugin.mcversion.api.exception;

public class McVersionException extends RuntimeException {
    public McVersionException(String message) {
        super(message);
    }

    public McVersionException(String message, Throwable cause) {
        super(message, cause);
    }
}
