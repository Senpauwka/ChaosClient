package dev.chaosclient.legacy;

import dev.chaosclient.legacy.analysis.SeedStructureCollector119;
import dev.chaosclient.legacy.config.LegacyConfig119;
import dev.chaosclient.legacy.core.LegacyModule;
import dev.chaosclient.legacy.core.LegacyModuleManager;
import dev.chaosclient.legacy.gui.ChaosScreen119;
import dev.chaosclient.legacy.gui.MapScreen119;
import dev.chaosclient.legacy.gui.ShulkerAccessScreen119;
import dev.chaosclient.legacy.modules.AutoJump119;
import dev.chaosclient.legacy.modules.AutoSprint119;
import dev.chaosclient.legacy.modules.AutoTool119;
import dev.chaosclient.legacy.modules.AutoShield119;
import dev.chaosclient.legacy.modules.ChatMacro119;
import dev.chaosclient.legacy.modules.WaterWalk119;
import dev.chaosclient.legacy.modules.Coordinates119;
import dev.chaosclient.legacy.modules.Direction119;
import dev.chaosclient.legacy.modules.ShulkerPeek119;
import dev.chaosclient.legacy.modules.WallCling119;
import dev.chaosclient.legacy.modules.MomentumRoll119;
import dev.chaosclient.legacy.modules.Scaffold119;
import dev.chaosclient.legacy.modules.TriggerBot119;
import dev.chaosclient.legacy.modules.ProjectileAim119;
import dev.chaosclient.legacy.modules.Freecam119;
import dev.chaosclient.legacy.modules.ContainerTracker119;
import dev.chaosclient.legacy.modules.Minimap119;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.block.Block;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ChaosClient119 implements ClientModInitializer {
    public static final String MOD_ID = "chaosclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final LegacyModuleManager MODULES = new LegacyModuleManager();

    private static KeyBinding openMenu;
    private static KeyBinding toggleSprint;
    private static KeyBinding toggleJump;
    private static KeyBinding toggleCoordinates;
    private static KeyBinding toggleDirection;
    private static KeyBinding toggleAutoTool;
    private static KeyBinding toggleWaterWalk;
    private static KeyBinding toggleShulkerPeek;
    private static KeyBinding toggleWallCling;
    private static KeyBinding performMomentumRoll;
    private static KeyBinding toggleScaffold;
    private static KeyBinding toggleAutoShield;
    private static KeyBinding sendChatMacro;
    private static KeyBinding toggleTriggerBot;
    private static KeyBinding toggleProjectileAim;
    private static KeyBinding toggleFreecam;
    private static KeyBinding openMap;
    private static KeyBinding openShulker;

    @Override
    public void onInitializeClient() {
        SeedStructureCollector119.register();
        MODULES.register(new Freecam119());
        MODULES.register(new ContainerTracker119());
        MODULES.register(new Minimap119());
        MODULES.register(new AutoSprint119());
        MODULES.register(new AutoJump119());
        MODULES.register(new Coordinates119());
        MODULES.register(new Direction119());
        MODULES.register(new AutoTool119());
        MODULES.register(new WaterWalk119());
        MODULES.register(new ShulkerPeek119());
        MODULES.register(new ChatMacro119());
        MODULES.register(new WallCling119());
        MODULES.register(new MomentumRoll119());
        MODULES.register(new Scaffold119());
        MODULES.register(new AutoShield119());
        MODULES.register(new TriggerBot119());
        MODULES.register(new ProjectileAim119());
        LegacyConfig119.load(MODULES);
        LegacyModule rollSettings = MODULES.get("MomentumRoll");
        LegacyModule wallSettings = MODULES.get("WallCling");
        if (wallSettings instanceof WallCling119 wallCling) {
            wallCling.setRepulsionEnabled(LegacyConfig119.isWallClingRepulsionEnabled());
        }
        if (rollSettings instanceof MomentumRoll119 roll) {
            roll.setRollDistance(LegacyConfig119.getMomentumRollDistance());
            roll.setConfiguredCooldownTicks(LegacyConfig119.getMomentumRollCooldownTicks());
        }

        openMenu = registerKey("key.chaosclient.open_gui", GLFW.GLFW_KEY_RIGHT_SHIFT);
        toggleSprint = registerKey("key.chaosclient.toggle_autosprint", GLFW.GLFW_KEY_V);
        toggleJump = registerKey("key.chaosclient.toggle_autojump", GLFW.GLFW_KEY_B);
        toggleCoordinates = registerKey("key.chaosclient.toggle_coordinates", GLFW.GLFW_KEY_N);
        toggleDirection = registerKey("key.chaosclient.toggle_direction", GLFW.GLFW_KEY_M);
        toggleAutoTool = registerKey("key.chaosclient.toggle_autotool", GLFW.GLFW_KEY_F7);
        toggleWaterWalk = registerKey("key.chaosclient.toggle_waterwalk", GLFW.GLFW_KEY_U);
        toggleShulkerPeek = registerKey("key.chaosclient.toggle_shulkerpeek", GLFW.GLFW_KEY_P);
        toggleWallCling = registerKey("key.chaosclient.toggle_wallcling", GLFW.GLFW_KEY_C);
        performMomentumRoll = registerKey("key.chaosclient.momentum_roll", GLFW.GLFW_KEY_R);
        toggleScaffold = registerKey("key.chaosclient.toggle_scaffold", GLFW.GLFW_KEY_G);
        toggleAutoShield = registerKey("key.chaosclient.toggle_autoshield", GLFW.GLFW_KEY_J);
        sendChatMacro = registerKey("key.chaosclient.send_chatmacro", GLFW.GLFW_KEY_H);
        toggleTriggerBot = registerKey("key.chaosclient.toggle_triggerbot", GLFW.GLFW_KEY_K);
        toggleProjectileAim = registerKey("key.chaosclient.toggle_projectileaim", GLFW.GLFW_KEY_F6);
        toggleFreecam = registerKey("key.chaosclient.toggle_freecam", GLFW.GLFW_KEY_F4);
        openMap = registerKey("key.chaosclient.open_map", GLFW.GLFW_KEY_F8);
        openShulker = registerKey("key.chaosclient.open_shulker", GLFW.GLFW_KEY_O);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ChaosScreen119());
                else if (client.currentScreen instanceof ChaosScreen119) client.setScreen(null);
            }
            while (toggleSprint.wasPressed()) toggleModule("AutoSprint");
            while (toggleJump.wasPressed()) toggleModule("AutoJump");
            while (toggleCoordinates.wasPressed()) toggleModule("Coordinates");
            while (toggleDirection.wasPressed()) toggleModule("Direction");
            while (toggleAutoTool.wasPressed()) toggleModule("AutoTool");
            while (toggleWaterWalk.wasPressed()) toggleModule("WaterWalk");
            while (toggleShulkerPeek.wasPressed()) toggleModule("ShulkerPeek");
            while (toggleWallCling.wasPressed()) toggleModule("WallCling");
            while (toggleScaffold.wasPressed()) toggleModule("Scaffold");
            while (toggleAutoShield.wasPressed()) toggleModule("AutoShield");
            while (toggleTriggerBot.wasPressed()) toggleModule("TriggerBot");
            while (toggleProjectileAim.wasPressed()) toggleModule("ProjectileAim");
            while (toggleFreecam.wasPressed()) toggleModule("Freecam");
            while (openShulker.wasPressed()) {
                if (client.player == null || client.world == null) continue;
                if (client.currentScreen != null && !(client.currentScreen instanceof HandledScreen<?>)) continue;
                int shulkerSlot = findShulkerInventorySlot(client);
                if (shulkerSlot >= 0) {
                    client.setScreen(new ShulkerAccessScreen119(shulkerSlot, client.currentScreen));
                }
            }
            while (openMap.wasPressed()) {
                if (client.currentScreen == null) {
                    LegacyModule minimap = MODULES.get("Minimap");
                    if (minimap != null && minimap.isEnabled()) {
                        client.setScreen(new MapScreen119());
                    }
                } else if (client.currentScreen instanceof MapScreen119) {
                    client.setScreen(null);
                }
            }
            while (performMomentumRoll.wasPressed()) {
                LegacyModule roll = MODULES.get("MomentumRoll");
                if (roll instanceof MomentumRoll119 momentumRoll) {
                    momentumRoll.performRoll(client);
                }
            }
            while (sendChatMacro.wasPressed()) {
                LegacyModule macro = MODULES.get("ChatMacro");
                if (macro instanceof ChatMacro119 chatMacro) {
                    chatMacro.sendNextMessage(client);
                }
            }
            MODULES.tick(client);
        });

        HudRenderCallback.EVENT.register((matrices, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;

            LegacyModule coordinates = MODULES.get("Coordinates");
            LegacyModule direction = MODULES.get("Direction");
            int y = 8;

            if (coordinates instanceof Coordinates119 module && module.isEnabled()) {
                client.textRenderer.drawWithShadow(matrices, module.value(client), 8, y, 0xFFE6E6E6);
                y += 12;
            }

            if (direction instanceof Direction119 module && module.isEnabled()) {
                client.textRenderer.drawWithShadow(matrices, module.value(client), 8, y, 0xFFFF4655);
            }

            Minimap119.renderHud(matrices);

            LegacyModule shulkerPeek = MODULES.get("ShulkerPeek");
            if (shulkerPeek instanceof ShulkerPeek119 module) {
                module.render(client, matrices);
            }
        });

        LOGGER.info("Chaos Client 2.3.2 for Minecraft 1.19.0 initialized");
    }

    private static int findShulkerInventorySlot(MinecraftClient client) {
        if (client.player == null) return -1;
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = client.player.getInventory().getStack(slot);
            if (!stack.isEmpty() && Block.getBlockFromItem(stack.getItem()) instanceof ShulkerBoxBlock) {
                return slot;
            }
        }
        return -1;
    }

    private static KeyBinding registerKey(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                keyCode,
                "category.chaosclient.main"
        ));
    }

    public static void toggleModule(String name) {
        LegacyModule module = MODULES.get(name);
        if (module != null) {
            module.toggle();
            LegacyConfig119.save(MODULES);
            LOGGER.info("{}: {}", name, module.isEnabled() ? "enabled" : "disabled");
        }
    }
}
