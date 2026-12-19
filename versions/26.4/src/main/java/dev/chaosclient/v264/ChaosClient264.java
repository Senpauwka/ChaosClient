package dev.chaosclient.v264;

import dev.chaosclient.v264.analysis.SeedStructureCollector264;
import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleManager264;
import dev.chaosclient.v264.modules.Coordinates264;
import dev.chaosclient.v264.modules.AutoSprint264;
import dev.chaosclient.v264.modules.AutoJump264;
import dev.chaosclient.v264.modules.AutoTool264;
import dev.chaosclient.v264.modules.AutoShield264;
import dev.chaosclient.v264.modules.ProjectileAim264;
import dev.chaosclient.v264.modules.TriggerBot264;
import dev.chaosclient.v264.modules.WaterWalk264;
import dev.chaosclient.v264.modules.WallCling264;
import dev.chaosclient.v264.modules.MomentumRoll264;
import dev.chaosclient.v264.modules.ChatMacro264;
import dev.chaosclient.v264.modules.Scaffold264;
import dev.chaosclient.v264.modules.Direction264;
import dev.chaosclient.v264.modules.Minimap264;
import dev.chaosclient.v264.modules.Freecam264;
import dev.chaosclient.v264.modules.InvMove264;
import dev.chaosclient.v264.modules.ShulkerPeek264;
import dev.chaosclient.v264.modules.ContainerTracker264;
import dev.chaosclient.v264.gui.ShulkerScreen264;
import dev.chaosclient.v264.gui.ChaosScreen264;
import dev.chaosclient.v264.mixin.AbstractContainerScreenAccessor264;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.Slot;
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
    private static final int KEY_RIGHT_SHIFT = 344; // GLFW key code; avoid a direct LWJGL compile dependency.

    private static KeyMapping openGuiKey;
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
    private static KeyMapping shulkerAccessKey;
    private static KeyMapping shulkerPeekKey;
    private static KeyMapping containerTrackerKey;
    private static KeyMapping waterWalkKey;
    private static KeyMapping momentumRollKey;
    private static KeyMapping chatMacroKey;
    private static KeyMapping scaffoldKey;

    @Override
    public void onInitializeClient() {
        SeedStructureCollector264.register();
        MODULES.register(new Coordinates264());
        MODULES.register(new Direction264());
        MODULES.register(new Freecam264());
        MODULES.register(new InvMove264());
        MODULES.register(new AutoSprint264());
        MODULES.register(new AutoJump264());
        MODULES.register(new AutoTool264());
        MODULES.register(new AutoShield264());
        MODULES.register(new ProjectileAim264());
        MODULES.register(new TriggerBot264());
        MODULES.register(new WaterWalk264());
        MODULES.register(new WallCling264());
        MODULES.register(new MomentumRoll264());
        MODULES.register(new ChatMacro264());
        MODULES.register(new Scaffold264());
        MODULES.register(new ShulkerPeek264());
        MODULES.register(new ContainerTracker264());
        Minimap264 minimap = new Minimap264();
        minimap.setEnabled(true);
        MODULES.register(minimap);
        ClientConfig264.load(MODULES);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.open_gui", InputConstants.Type.KEYBOARD,
                KEY_RIGHT_SHIFT, category));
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
                InputConstants.KEY_B, category));
        invMoveModdedKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.invmove_modded_screens", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_V, category));
        invMoveTextGuardKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.invmove_text_guard", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_Y, category));
        invMoveBackgroundKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.invmove_background_tint", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_T, category));
        shulkerAccessKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.shulker_access", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_O, category));
        shulkerPeekKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.shulker_peek", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_P, category));
        containerTrackerKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_container_tracker", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_F6, category));
        waterWalkKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_water_walk", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_U, category));
        momentumRollKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.momentum_roll", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_R, category));
        chatMacroKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.chat_macro", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H, category));
        scaffoldKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.chaosclient.toggle_scaffold", InputConstants.Type.KEYBOARD,
                InputConstants.KEY_L, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.gui.screen() instanceof ChaosScreen264) {
                    client.gui.setScreen(null);
                } else if (client.gui.screen() == null) {
                    client.gui.setScreen(new ChaosScreen264());
                }
            }
            while (coordinatesKey.consumeClick()) toggle("Coordinates");
            while (directionKey.consumeClick()) toggle("Direction");
            while (freecamKey.consumeClick()) toggle("Freecam");
            while (invMoveKey.consumeClick()) toggle("InvMove");
            while (shulkerPeekKey.consumeClick()) toggle("ShulkerPeek");
            while (containerTrackerKey.consumeClick()) toggle("ContainerTracker");
            while (waterWalkKey.consumeClick()) toggle("WaterWalk");
            while (momentumRollKey.consumeClick()) {
                ClientModule264 roll = MODULES.get("MomentumRoll");
                if (roll instanceof MomentumRoll264 momentumRoll) {
                    momentumRoll.performRoll(client);
                }
            }
            while (chatMacroKey.consumeClick()) {
                ClientModule264 macro = MODULES.get("ChatMacro");
                if (macro instanceof ChatMacro264 chatMacro) {
                    chatMacro.sendNextMessage(client);
                }
            }
            while (scaffoldKey.consumeClick()) toggle("Scaffold");
            while (shulkerAccessKey.consumeClick()) openShulkerAccess(client);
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
                    ClientModule264 trackerModule = MODULES.get("ContainerTracker");
                    if (trackerModule instanceof ContainerTracker264 tracker && tracker.isEnabled()) {
                        tracker.renderHud(graphics, client);
                    }
                    ClientModule264 peekModule = MODULES.get("ShulkerPeek");
                    if (peekModule instanceof ShulkerPeek264 peek && peek.isEnabled()) {
                        peek.render(graphics, client);
                    }
                });

        LOGGER.info("Chaos Client 26.4 foundation initialized with Coordinates, Direction, Minimap, Freecam, InvMove, Shulker and Container Tracker modules");
    }


    private static void openShulkerAccess(Minecraft client) {
        if (client.player == null) return;
        int shulkerSlot = -1;
        if (client.gui.screen() instanceof AbstractContainerScreen<?>
                && client.gui.screen() instanceof AbstractContainerScreenAccessor264 accessor) {
            Slot hovered = accessor.chaos$getHoveredSlot();
            if (hovered != null && hovered.getItem().is(ItemTags.SHULKER_BOXES)) {
                for (int slot = 0; slot <= 40; slot++) {
                    if (client.player.getInventory().getItem(slot) == hovered.getItem()) {
                        shulkerSlot = slot;
                        break;
                    }
                }
            }
        }
        if (shulkerSlot < 0 && client.gui.screen() == null
                && client.player.getMainHandItem().is(ItemTags.SHULKER_BOXES)) {
            shulkerSlot = client.player.getInventory().getSelectedSlot();
        }
        if (shulkerSlot < 0 && client.gui.screen() == null
                && client.player.getOffhandItem().is(ItemTags.SHULKER_BOXES)) {
            shulkerSlot = 40;
        }
        if (shulkerSlot >= 0) {
            client.gui.setScreen(new ShulkerScreen264(shulkerSlot, client.gui.screen()));
        }
    }

    private static void toggle(String name) {
        ClientModule264 module = MODULES.get(name);
        if (module == null) return;
        module.toggle();
        ClientConfig264.save(MODULES);
        LOGGER.info("{}: {}", name, module.isEnabled() ? "enabled" : "disabled");
    }
}
