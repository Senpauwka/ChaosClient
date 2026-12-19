package dev.chaosclient.legacy.gui;

import dev.chaosclient.legacy.ChaosClient119;
import dev.chaosclient.legacy.config.LegacyConfig119;
import dev.chaosclient.legacy.analysis.SeedObservationStore119;
import dev.chaosclient.legacy.modules.Minimap119;
import net.minecraft.client.MinecraftClient;
import dev.chaosclient.legacy.core.LegacyModule;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

public final class ChaosScreen119 extends Screen {
    private ButtonWidget sprintButton;
    private ButtonWidget jumpButton;
    private ButtonWidget waterWalkButton;
    private ButtonWidget coordinatesButton;
    private ButtonWidget directionButton;
    private ButtonWidget toolButton;
    private ButtonWidget shulkerPeekButton;
    private ButtonWidget chatMacroButton;
    private ButtonWidget freecamButton;
    private ButtonWidget wallClingButton;
    private ButtonWidget momentumRollButton;
    private ButtonWidget rollDistanceButton;
    private ButtonWidget rollCooldownButton;
    private ButtonWidget wallRepulsionButton;
    private ButtonWidget scaffoldButton;
    private ButtonWidget autoShieldButton;
    private ButtonWidget triggerBotButton;
    private ButtonWidget projectileAimButton;
    private ButtonWidget inventoryMovementButton;
    private ButtonWidget sneakModeButton;
    private ButtonWidget moddedScreensButton;
    private ButtonWidget hideBackgroundButton;
    private ButtonWidget textFieldMovementButton;
    private ButtonWidget containerTrackerButton;
    private ButtonWidget minimapButton;

    public ChaosScreen119() {
        super(Text.literal("Chaos Client"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 101;
        int right = width / 2 + 3;
        int top = height / 2 - 104;
        int row = 22;
        int buttonWidth = 98;
        int buttonHeight = 20;

        addDrawableChild(new ButtonWidget(width / 2 - 100, top - 24, 200, 20,
                Text.literal("Seed Analysis"), button -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world != null && client.player != null) {
                String worldIdentity = Minimap119.seedWorldIdentity(client);
                if (worldIdentity != null) {
                    SeedObservationStore119 store = SeedObservationStore119.open(
                            worldIdentity, client.world.getRegistryKey().getValue().toString());
                    client.setScreen(new SeedAnalysisScreen119(this, store));
                }
            }
        }));

        sprintButton = addDrawableChild(new ButtonWidget(left, top, buttonWidth, buttonHeight,
                label("AutoSprint"), button -> toggle("AutoSprint")));
        jumpButton = addDrawableChild(new ButtonWidget(left, top + row, buttonWidth, buttonHeight,
                label("AutoJump"), button -> toggle("AutoJump")));
        waterWalkButton = addDrawableChild(new ButtonWidget(left, top + row * 2, buttonWidth, buttonHeight,
                label("WaterWalk"), button -> toggle("WaterWalk")));
        coordinatesButton = addDrawableChild(new ButtonWidget(left, top + row * 3, buttonWidth, buttonHeight,
                label("Coordinates"), button -> toggle("Coordinates")));
        directionButton = addDrawableChild(new ButtonWidget(left, top + row * 4, buttonWidth, buttonHeight,
                label("Direction"), button -> toggle("Direction")));
        toolButton = addDrawableChild(new ButtonWidget(left, top + row * 5, buttonWidth, buttonHeight,
                label("AutoTool"), button -> toggle("AutoTool")));
        shulkerPeekButton = addDrawableChild(new ButtonWidget(left, top + row * 6, buttonWidth, buttonHeight,
                label("ShulkerPeek"), button -> toggle("ShulkerPeek")));
        chatMacroButton = addDrawableChild(new ButtonWidget(left, top + row * 7, buttonWidth, buttonHeight,
                label("ChatMacro"), button -> toggle("ChatMacro")));
        freecamButton = addDrawableChild(new ButtonWidget(left, top + row * 8, buttonWidth, buttonHeight,
                label("Freecam"), button -> toggle("Freecam")));

        containerTrackerButton = addDrawableChild(new ButtonWidget(left, top + row * 9, buttonWidth, buttonHeight,
                label("ContainerTracker"), button -> toggle("ContainerTracker")));
        minimapButton = addDrawableChild(new ButtonWidget(left, top + row * 10, buttonWidth, buttonHeight,
                label("Minimap"), button -> toggle("Minimap")));

        wallClingButton = addDrawableChild(new ButtonWidget(right, top, buttonWidth, buttonHeight,
                label("WallCling"), button -> toggle("WallCling")));
        momentumRollButton = addDrawableChild(new ButtonWidget(right, top + row, buttonWidth, buttonHeight,
                label("MomentumRoll"), button -> toggle("MomentumRoll")));
        scaffoldButton = addDrawableChild(new ButtonWidget(right, top + row * 2, buttonWidth, buttonHeight,
                label("Scaffold"), button -> toggle("Scaffold")));
        autoShieldButton = addDrawableChild(new ButtonWidget(right, top + row * 3, buttonWidth, buttonHeight,
                label("AutoShield"), button -> toggle("AutoShield")));
        triggerBotButton = addDrawableChild(new ButtonWidget(right, top + row * 4, buttonWidth, buttonHeight,
                label("TriggerBot"), button -> toggle("TriggerBot")));
        projectileAimButton = addDrawableChild(new ButtonWidget(right, top + row * 5, buttonWidth, buttonHeight,
                label("ProjectileAim"), button -> toggle("ProjectileAim")));
        inventoryMovementButton = addDrawableChild(new ButtonWidget(right, top + row * 6, buttonWidth, buttonHeight,
                inventoryMovementLabel(), button -> {
                    LegacyConfig119.setInventoryMovementEnabled(
                            !LegacyConfig119.isInventoryMovementEnabled(), ChaosClient119.MODULES);
                    refreshLabels();
                }));
        sneakModeButton = addDrawableChild(new ButtonWidget(right, top + row * 7, buttonWidth, buttonHeight,
                sneakModeLabel(), button -> {
                    LegacyConfig119.cycleInventoryMovementSneakMode(ChaosClient119.MODULES);
                    refreshLabels();
                }));
        moddedScreensButton = addDrawableChild(new ButtonWidget(right, top + row * 8, buttonWidth, buttonHeight,
                moddedScreensLabel(), button -> {
                    LegacyConfig119.setInventoryMovementAllowModdedScreens(
                            !LegacyConfig119.isInventoryMovementAllowModdedScreens(), ChaosClient119.MODULES);
                    refreshLabels();
                }));
        hideBackgroundButton = addDrawableChild(new ButtonWidget(right, top + row * 9, buttonWidth, buttonHeight,
                hideBackgroundLabel(), button -> {
                    LegacyConfig119.setInventoryMovementHideBackgroundTint(
                            !LegacyConfig119.isInventoryMovementHideBackgroundTint(), ChaosClient119.MODULES);
                    refreshLabels();
                }));

        textFieldMovementButton = addDrawableChild(new ButtonWidget(right, top + row * 10, buttonWidth, buttonHeight,
                textFieldMovementLabel(), button -> {
                    LegacyConfig119.setInventoryMovementTextFieldDisablesMovement(
                            !LegacyConfig119.isInventoryMovementTextFieldDisablesMovement(), ChaosClient119.MODULES);
                    refreshLabels();
                }));

        rollDistanceButton = addDrawableChild(new ButtonWidget(left, top + row * 11, buttonWidth, buttonHeight,
                rollDistanceLabel(), button -> {
                    LegacyModule module = ChaosClient119.MODULES.get("MomentumRoll");
                    if (module instanceof dev.chaosclient.legacy.modules.MomentumRoll119 roll) {
                        double next = roll.getRollDistance() >= 6.0 ? 0.5 : Math.min(6.0, roll.getRollDistance() + 0.25);
                        roll.setRollDistance(next);
                        LegacyConfig119.setMomentumRollDistance(next, ChaosClient119.MODULES);
                        refreshLabels();
                    }
                }));
        rollCooldownButton = addDrawableChild(new ButtonWidget(right, top + row * 11, buttonWidth, buttonHeight,
                rollCooldownLabel(), button -> {
                    LegacyModule module = ChaosClient119.MODULES.get("MomentumRoll");
                    if (module instanceof dev.chaosclient.legacy.modules.MomentumRoll119 roll) {
                        int next = roll.getConfiguredCooldownTicks() >= 200 ? 0 : Math.min(200, roll.getConfiguredCooldownTicks() + 5);
                        roll.setConfiguredCooldownTicks(next);
                        LegacyConfig119.setMomentumRollCooldownTicks(next, ChaosClient119.MODULES);
                        refreshLabels();
                    }
                }));

        wallRepulsionButton = addDrawableChild(new ButtonWidget(left, top + row * 12, buttonWidth, buttonHeight,
                wallRepulsionLabel(), button -> {
                    LegacyModule module = ChaosClient119.MODULES.get("WallCling");
                    if (module instanceof dev.chaosclient.legacy.modules.WallCling119 wall) {
                        boolean enabled = !wall.isRepulsionEnabled();
                        wall.setRepulsionEnabled(enabled);
                        LegacyConfig119.setWallClingRepulsionEnabled(enabled, ChaosClient119.MODULES);
                        refreshLabels();
                    }
                }));

        addDrawableChild(new ButtonWidget(width / 2 - 100, top + row * 13, 200, 20,
                Text.literal("Done"), button -> close()));
    }

    private void toggle(String name) {
        ChaosClient119.toggleModule(name);
        refreshLabels();
    }

    private Text label(String name) {
        LegacyModule module = ChaosClient119.MODULES.get(name);
        String displayName = switch (name) {
            case "AutoSprint" -> "Sprint";
            case "AutoJump" -> "Jump";
            case "WaterWalk" -> "Water";
            case "Coordinates" -> "Coords";
            case "ShulkerPeek" -> "Shulker";
            case "MomentumRoll" -> "Roll";
            case "AutoShield" -> "Shield";
            case "ProjectileAim" -> "ProjAim";
            case "ContainerTracker" -> "Containers";
            case "Minimap" -> "Minimap";
            default -> name;
        };
        String state = module != null && module.isEnabled() ? "ON" : "OFF";
        return Text.literal(displayName + ": " + state);
    }

    private Text wallRepulsionLabel() {
        LegacyModule module = ChaosClient119.MODULES.get("WallCling");
        boolean enabled = module instanceof dev.chaosclient.legacy.modules.WallCling119 wall
                && wall.isRepulsionEnabled();
        return Text.literal("Wall kick: " + (enabled ? "ON" : "OFF"));
    }

    private Text rollDistanceLabel() {
        LegacyModule module = ChaosClient119.MODULES.get("MomentumRoll");
        double value = module instanceof dev.chaosclient.legacy.modules.MomentumRoll119 roll ? roll.getRollDistance() : 2.10;
        return Text.literal(String.format(java.util.Locale.ROOT, "Roll: %.2f", value));
    }

    private Text rollCooldownLabel() {
        LegacyModule module = ChaosClient119.MODULES.get("MomentumRoll");
        int ticks = module instanceof dev.chaosclient.legacy.modules.MomentumRoll119 roll ? roll.getConfiguredCooldownTicks() : 20;
        return Text.literal(String.format(java.util.Locale.ROOT, "Cooldown: %.2fs", ticks / 20.0));
    }

    private Text inventoryMovementLabel() {
        return Text.literal("InvMove: "
                + (LegacyConfig119.isInventoryMovementEnabled() ? "ON" : "OFF"));
    }

    private Text sneakModeLabel() {
        return Text.literal("Sneak: "
                + LegacyConfig119.getInventoryMovementSneakMode().name());
    }

    private Text moddedScreensLabel() {
        return Text.literal("Modded: "
                + (LegacyConfig119.isInventoryMovementAllowModdedScreens() ? "ON" : "OFF"));
    }

    private Text hideBackgroundLabel() {
        return Text.literal("Hide BG: "
                + (LegacyConfig119.isInventoryMovementHideBackgroundTint() ? "ON" : "OFF"));
    }

    private Text textFieldMovementLabel() {
        return Text.literal("Pause typing: "
                + (LegacyConfig119.isInventoryMovementTextFieldDisablesMovement() ? "ON" : "OFF"));
    }

    private void refreshLabels() {
        sprintButton.setMessage(label("AutoSprint"));
        jumpButton.setMessage(label("AutoJump"));
        waterWalkButton.setMessage(label("WaterWalk"));
        coordinatesButton.setMessage(label("Coordinates"));
        directionButton.setMessage(label("Direction"));
        toolButton.setMessage(label("AutoTool"));
        shulkerPeekButton.setMessage(label("ShulkerPeek"));
        chatMacroButton.setMessage(label("ChatMacro"));
        freecamButton.setMessage(label("Freecam"));
        containerTrackerButton.setMessage(label("ContainerTracker"));
        minimapButton.setMessage(label("Minimap"));
        wallClingButton.setMessage(label("WallCling"));
        momentumRollButton.setMessage(label("MomentumRoll"));
        rollDistanceButton.setMessage(rollDistanceLabel());
        rollCooldownButton.setMessage(rollCooldownLabel());
        wallRepulsionButton.setMessage(wallRepulsionLabel());
        scaffoldButton.setMessage(label("Scaffold"));
        autoShieldButton.setMessage(label("AutoShield"));
        triggerBotButton.setMessage(label("TriggerBot"));
        projectileAimButton.setMessage(label("ProjectileAim"));
        inventoryMovementButton.setMessage(inventoryMovementLabel());
        sneakModeButton.setMessage(sneakModeLabel());
        moddedScreensButton.setMessage(moddedScreensLabel());
        hideBackgroundButton.setMessage(hideBackgroundLabel());
        textFieldMovementButton.setMessage(textFieldMovementLabel());
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("CHAOS CLIENT").asOrderedText(), width / 2, height / 2 - 124, 0xFFFF4655);
        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("Minecraft 1.19.0  |  Right Shift").asOrderedText(),
                width / 2, height / 2 - 109, 0xFFB8B8B8);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
