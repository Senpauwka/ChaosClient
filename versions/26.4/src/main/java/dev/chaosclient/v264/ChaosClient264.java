package dev.chaosclient.v264;

import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleManager264;
import dev.chaosclient.v264.modules.Coordinates264;
import dev.chaosclient.v264.modules.Direction264;
import dev.chaosclient.v264.modules.Minimap264;
import dev.chaosclient.v264.modules.Freecam264;
import dev.chaosclient.v264.modules.InvMove264;
import dev.chaosclient.v264.gui.MapScreen264;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChaosClient264 implements ClientModInitializer {
    public static final String MOD_ID = "chaosclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ModuleManager264 MODULES = new ModuleManager264();

    private static KeyMapping coordinatesKey;
    private static KeyMapping directionKey;
    private static KeyMapping toggleMinimapKey;
    private static KeyMapping openMapKey;
    private static KeyMapping freecamKey;
    private static KeyMapping invMoveKey;
    private static KeyMapping invMoveSneakKey;
    private static KeyMapping invMoveModdedKey;
    private static KeyMapping invMoveTextGuardKey;
    private static KeyMapping invMoveBackgroundKey;

    @Override
    public void onInitializeClient() {
        MODULES.register(new Coordinates264());
        MODULES.register(new Direction264());
        MODULES.register(new Freecam264());
        MODULES.register(new InvMove264());
        Minimap264 minimap = new Minimap264();
        minimap.setEnabled(true);
        MODULES.register(minimap);
        ClientConfig264.load(MODULES);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        coordinatesKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_coordinates", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_N, category));
        directionKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_direction", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_M, category));
        toggleMinimapKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_minimap", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_F7, category));
        openMapKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.open_map", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_F8, category));
        freecamKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_freecam", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_F4, category));
        invMoveKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_invmove", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_I, category));
        invMoveSneakKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.invmove_sneak_mode", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_U, category));
        invMoveModdedKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.invmove_modded_screens", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_O, category));
        invMoveTextGuardKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.invmove_text_guard", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_P, category));
        invMoveBackgroundKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.invmove_background_tint", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_L, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (coordinatesKey.consumeClick()) toggle("Coordinates");
            while (directionKey.consumeClick()) toggle("Direction");
            while (freecamKey.consumeClick()) toggle("Freecam");
            while (invMoveKey.consumeClick()) toggle("InvMove");
            while (invMoveSneakKey.consumeClick()) ClientConfig264.cycleInvMoveSneakMode(MODULES);
            while (invMoveModdedKey.consumeClick()) ClientConfig264.setInvMoveAllowModdedScreens(
                    !ClientConfig264.invMoveAllowModdedScreens(), MODULES);
            while (invMoveTextGuardKey.consumeClick()) ClientConfig264.setInvMoveTextFieldGuard(
                    !ClientConfig264.invMoveTextFieldGuard(), MODULES);
            while (invMoveBackgroundKey.consumeClick()) ClientConfig264.setInvMoveHideBackgroundTint(
                    !ClientConfig264.invMoveHideBackgroundTint(), MODULES);
            while (toggleMinimapKey.consumeClick()) {
                toggle("Minimap");
                ClientModule264 minimapState = MODULES.get("Minimap");
                if (minimapState != null && !minimapState.isEnabled()
                        && client.gui.screen() instanceof MapScreen264) client.gui.setScreen(null);
            }
            while (openMapKey.consumeClick()) {
                ClientModule264 module = MODULES.get("Minimap");
                if (client.gui.screen() == null && module instanceof Minimap264 enabled && enabled.isEnabled()) {
                    client.gui.setScreen(new MapScreen264(enabled));
                } else if (client.gui.screen() instanceof MapScreen264) {
                    client.gui.setScreen(null);
                }
            }
            MODULES.tick(client);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "world_info"),
                graphics -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null) return;
                    ClientModule264 coordinates = MODULES.get("Coordinates");
                    ClientModule264 direction = MODULES.get("Direction");
                    int y = 6;
                    if (coordinates instanceof Coordinates264 module && module.isEnabled()) {
                        String value = module.value(client);
                        if (!value.isEmpty()) {
                            graphics.text(client.font, value, 6, y, 0xFFE6E6E6, true);
                            y += 12;
                        }
                    }
                    if (direction instanceof Direction264 module && module.isEnabled()) {
                        String value = module.value(client);
                        if (!value.isEmpty()) graphics.text(client.font, value, 6, y, 0xFFFF4655, true);
                    }
                    ClientModule264 minimapModule = MODULES.get("Minimap");
                    if (minimapModule instanceof Minimap264 minimapHud && minimapHud.isEnabled()) {
                        minimapHud.renderHud(graphics, client);
                    }
                });

        LOGGER.info("Chaos Client 26.4 foundation initialized with Coordinates, Direction, Minimap, Freecam and InvMove modules");
    }

    private static void toggle(String name) {
        ClientModule264 module = MODULES.get(name);
        if (module == null) return;
        module.toggle();
        ClientConfig264.save(MODULES);
        LOGGER.info("{}: {}", name, module.isEnabled() ? "enabled" : "disabled");
    }
}
