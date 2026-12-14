package dev.chaosclient.v264;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Independent Minecraft 26.4 entrypoint.
 *
 * Keep version-specific Minecraft/Fabric APIs inside this project.
 * Feature ports are added only after the 26.4 API behavior is verified.
 */
public final class ChaosClient264 implements ClientModInitializer {
    public static final String MOD_ID = "chaosclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Chaos Client 26.4 foundation initialized");
    }
}
