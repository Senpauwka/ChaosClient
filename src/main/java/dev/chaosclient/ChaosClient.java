package dev.chaosclient;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChaosClient implements ClientModInitializer {
    public static final String MOD_ID = "chaosclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Chaos Client {} initialized", "0.1.0");
    }
}
