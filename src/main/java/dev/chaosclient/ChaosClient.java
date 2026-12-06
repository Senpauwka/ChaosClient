package dev.chaosclient;

import com.mojang.blaze3d.platform.InputConstants;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleManager;
import dev.chaosclient.gui.ChaosScreen;
import dev.chaosclient.modules.movement.AutoJumpModule;
import dev.chaosclient.modules.movement.AutoSprintModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChaosClient implements ClientModInitializer {
    public static final String MOD_ID = "chaosclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ModuleManager MODULES = new ModuleManager();

    private static KeyMapping openGuiKey;
    private static KeyMapping toggleAutoSprintKey;

    @Override
    public void onInitializeClient() {
        MODULES.register(new AutoSprintModule());
        MODULES.register(new AutoJumpModule());

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );

        openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                category
        ));

        toggleAutoSprintKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_autosprint",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ChaosScreen());
                } else if (client.screen instanceof ChaosScreen) {
                    client.setScreen(null);
                }
            }

            while (toggleAutoSprintKey.consumeClick()) {
                ClientModule module = MODULES.getModule("AutoSprint");
                if (module != null) {
                    module.toggle();
                }
            }

            MODULES.tick(client);
        });

        LOGGER.info("Chaos Client {} initialized", "0.6.0");
    }
}
