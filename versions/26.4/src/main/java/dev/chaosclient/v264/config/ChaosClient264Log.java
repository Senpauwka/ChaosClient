package dev.chaosclient.v264.config;

import dev.chaosclient.v264.ChaosClient264;

public final class ChaosClient264Log {
    private ChaosClient264Log() {}
    public static void warn(String message, Object... args) {
        ChaosClient264.LOGGER.warn(message, args);
    }
}
