package dev.chaosclient;

import com.mojang.blaze3d.platform.InputConstants;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleManager;
import dev.chaosclient.gui.ChaosScreen;
import dev.chaosclient.gui.MapScreen;
import dev.chaosclient.gui.ClientPreferences;
import dev.chaosclient.gui.ShulkerScreen;
import dev.chaosclient.mixin.client.AbstractContainerScreenAccessor;
import dev.chaosclient.modules.combat.AutoShieldModule;
import dev.chaosclient.modules.combat.ProjectileAimModule;
import dev.chaosclient.modules.combat.TriggerBotModule;
import dev.chaosclient.modules.movement.AutoJumpModule;
import dev.chaosclient.modules.movement.AutoSprintModule;
import dev.chaosclient.modules.movement.MomentumRollModule;
import dev.chaosclient.modules.movement.WallClingModule;
import dev.chaosclient.modules.movement.WaterWalkModule;
import dev.chaosclient.modules.player.ChatMacroModule;
import dev.chaosclient.modules.player.FreecamModule;
import dev.chaosclient.modules.world.AutoToolModule;
import dev.chaosclient.modules.world.CoordinatesModule;
import dev.chaosclient.modules.world.ContainerTrackerModule;
import dev.chaosclient.modules.world.DirectionModule;
import dev.chaosclient.modules.world.MinimapModule;
import dev.chaosclient.modules.world.ScaffoldModule;
import dev.chaosclient.modules.world.ShulkerPeekModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChaosClient implements ClientModInitializer {
    public static final String MOD_ID = "chaosclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ModuleManager MODULES = new ModuleManager();

    private static KeyMapping openGuiKey;
    private static KeyMapping toggleAutoSprintKey;
    private static KeyMapping sendChatMacroKey;
    private static KeyMapping toggleProjectileAimKey;
    private static KeyMapping toggleTriggerBotKey;
    private static KeyMapping toggleScaffoldKey;
    private static KeyMapping toggleWaterWalkKey;
    private static KeyMapping performMomentumRollKey;
    private static KeyMapping toggleShulkerPeekKey;
    private static KeyMapping openShulkerKey;
    private static KeyMapping openMapKey;
    private static KeyMapping toggleFreecamKey;

    private static void useShulkerFromHotbar(Minecraft client, int slot) {
        var player = client.player;
        if (player == null || client.gameMode == null || slot < 0 || slot > 8) return;
        if (player.getInventory().getItem(slot).getCount() != 1) return;
        int previous = player.getInventory().getSelectedSlot();
        try {
            player.getInventory().setSelectedSlot(slot);
            client.getConnection().send(new ServerboundSetCarriedItemPacket(slot));
            client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
        } finally {
            player.getInventory().setSelectedSlot(previous);
            if (previous != slot) client.getConnection().send(new ServerboundSetCarriedItemPacket(previous));
        }
    }

    @Override
    public void onInitializeClient() {
        MODULES.register(new FreecamModule());
        MODULES.register(new ProjectileAimModule());
        MODULES.register(new TriggerBotModule());
        MODULES.register(new AutoShieldModule());
        MODULES.register(new AutoSprintModule());
        MODULES.register(new AutoJumpModule());
        MODULES.register(new WaterWalkModule());
        MODULES.register(new MomentumRollModule());
        MODULES.register(new WallClingModule());
        MODULES.register(new CoordinatesModule());
        MODULES.register(new DirectionModule());
        MODULES.register(new ScaffoldModule());
        MODULES.register(new AutoToolModule());
        MODULES.register(new ShulkerPeekModule());
        MODULES.register(new ChatMacroModule());
        MinimapModule minimapInstance = new MinimapModule();
        minimapInstance.setEnabled(ClientPreferences.isMinimapEnabled());
        MODULES.register(minimapInstance);
        ContainerTrackerModule containerTracker = new ContainerTrackerModule();
        containerTracker.setEnabled(ClientPreferences.isContainerTrackerEnabled());
        MODULES.register(containerTracker);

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

        toggleProjectileAimKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_projectile_aim",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                category
        ));

        toggleTriggerBotKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_triggerbot",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_K,
                category
        ));

        toggleScaffoldKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_scaffold",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_L,
                category
        ));

        toggleWaterWalkKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_waterwalk",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_U,
                category
        ));

        performMomentumRollKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.perform_momentum_roll",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                category
        ));

        toggleShulkerPeekKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_shulkerpeek",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_P,
                category
        ));

        openShulkerKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.open_shulker",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category
        ));

        openMapKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.open_map",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                category
        ));

        toggleFreecamKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_freecam",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F4,
                category
        ));

        sendChatMacroKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.send_chat_macro",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                category
        ));

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "world_info"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    ClientModule coordinatesModule = MODULES.getModule("Coordinates");
                    ClientModule directionModule = MODULES.getModule("Direction");
                    int y = 6;

                    if (coordinatesModule != null && coordinatesModule.isEnabled()) {
                        String coordinates = ((CoordinatesModule) coordinatesModule).getCoordinates(client);
                        if (!coordinates.isEmpty()) {
                            graphics.text(client.font, coordinates, 6, y, ClientPreferences.getAccent(), true);
                            y += 12;
                        }
                    }

                    ClientModule shulkerPeekModule = MODULES.getModule("ShulkerPeek");
                    if (shulkerPeekModule instanceof ShulkerPeekModule shulkerPeek
                            && shulkerPeek.isEnabled()) {
                        shulkerPeek.render(graphics, client);
                    }

                    if (directionModule != null && directionModule.isEnabled()) {
                        String direction = ((DirectionModule) directionModule).getDirection(client);
                        if (!direction.isEmpty()) {
                            graphics.text(client.font, direction, 6, y, 0xFFE53945, true);
                        }
                    }

                    ClientModule minimapModule = MODULES.getModule("Minimap");
                    if (minimapModule instanceof MinimapModule minimapHud && minimapHud.isEnabled()) {
                        minimapHud.renderHud(graphics, client);
                    }
                }
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new ChaosScreen());
                } else if (client.screen instanceof ChaosScreen) {
                    client.setScreen(null);
                }
            }

            while (openMapKey.consumeClick()) {
                ClientModule module = MODULES.getModule("Minimap");
                if (client.screen == null && module instanceof MinimapModule minimapScreen
                        && minimapScreen.isEnabled()) {
                    client.setScreen(new MapScreen(minimapScreen));
                } else if (client.screen instanceof MapScreen) {
                    client.setScreen(null);
                }
            }

            while (toggleFreecamKey.consumeClick()) {
                ClientModule module = MODULES.getModule("Freecam");
                if (module != null) {
                    module.toggle();
                }
            }

            while (toggleAutoSprintKey.consumeClick()) {
                ClientModule module = MODULES.getModule("AutoSprint");
                if (module != null) {
                    module.toggle();
                }
            }

            while (toggleProjectileAimKey.consumeClick()) {
                ClientModule module = MODULES.getModule("ProjectileAim");
                if (module != null) {
                    module.toggle();
                }
            }

            while (toggleTriggerBotKey.consumeClick()) {
                ClientModule module = MODULES.getModule("TriggerBot");
                if (module != null) {
                    module.toggle();
                }
            }

            while (toggleScaffoldKey.consumeClick()) {
                ClientModule module = MODULES.getModule("Scaffold");
                if (module != null) {
                    module.toggle();
                }
            }

            while (toggleWaterWalkKey.consumeClick()) {
                ClientModule module = MODULES.getModule("WaterWalk");
                if (module != null) {
                    module.toggle();
                }
            }

            while (performMomentumRollKey.consumeClick()) {
                ClientModule module = MODULES.getModule("MomentumRoll");
                if (module instanceof MomentumRollModule momentumRoll) {
                    momentumRoll.performRoll(client);
                }
            }

            while (toggleShulkerPeekKey.consumeClick()) {
                ClientModule module = MODULES.getModule("ShulkerPeek");
                if (module != null) {
                    module.toggle();
                }
            }

            while (openShulkerKey.consumeClick()) {
                if (client.player == null || client.gameMode == null || client.getConnection() == null) {
                    continue;
                }

                int shulkerSlot = -1;
                if (client.screen instanceof AbstractContainerScreen<?>
                        && client.screen instanceof AbstractContainerScreenAccessor accessor) {
                    Slot hovered = accessor.chaos$getHoveredSlot();
                    if (hovered != null && hovered.getItem().is(ItemTags.SHULKER_BOXES)) {
                        for (int slot = 0; slot < 9; slot++) {
                            if (client.player.getInventory().getItem(slot) == hovered.getItem()) {
                                shulkerSlot = slot;
                                break;
                            }
                        }

                    }
                }

                if (shulkerSlot >= 0) {
                    useShulkerFromHotbar(client, shulkerSlot);
                } else if (client.screen == null
                        && client.player.getMainHandItem().is(ItemTags.SHULKER_BOXES)) {
                    client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
                } else if (client.screen == null
                        && client.player.getOffhandItem().is(ItemTags.SHULKER_BOXES)) {
                    client.gameMode.useItem(client.player, InteractionHand.OFF_HAND);
                }
            }

            while (sendChatMacroKey.consumeClick()) {
                ClientModule module = MODULES.getModule("ChatMacro");
                if (module instanceof ChatMacroModule chatMacro) {
                    chatMacro.sendNextMessage(client);
                }
            }

            MODULES.tick(client);
        });

        LOGGER.info("Chaos Client {} initialized", "2.2.0");
    }
}
