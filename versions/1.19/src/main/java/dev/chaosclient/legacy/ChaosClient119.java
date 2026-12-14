package dev.chaosclient.legacy;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Minecraft 1.19.0 entrypoint.
 *
 * Keep this adapter isolated from the 26.1.2 entrypoint: Minecraft and Fabric
 * APIs differ substantially between these releases.
 */
public final class ChaosClient119 implements ClientModInitializer {
    public static final String MOD_ID = "chaosclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Chaos Client 2.3.0 for Minecraft 1.19.0 initialized");
    }
}
