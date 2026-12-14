package dev.chaosclient.legacy.gui;

import dev.chaosclient.legacy.ChaosClient119;
import dev.chaosclient.legacy.config.LegacyConfig119;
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
    private ButtonWidget wallClingButton;
    private ButtonWidget momentumRollButton;
    private ButtonWidget scaffoldButton;
    private ButtonWidget autoShieldButton;
    private ButtonWidget triggerBotButton;
    private ButtonWidget projectileAimButton;
    private ButtonWidget inventoryMovementButton;
    private ButtonWidget sneakModeButton;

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

        addDrawableChild(new ButtonWidget(width / 2 - 100, top + row * 8 + 4, 200, 20,
                Text.literal("Done"), button -> close()));
    }

    private void toggle(String name) {
        ChaosClient119.toggleModule(name);
        refreshLabels();
    }

    private Text label(String name) {
        LegacyModule module = ChaosClient119.MODULES.get(name);
        String state = module != null && module.isEnabled() ? "ON" : "OFF";
        return Text.literal(name + ": " + state);
    }

    private Text inventoryMovementLabel() {
        return Text.literal("Inventory Move: "
                + (LegacyConfig119.isInventoryMovementEnabled() ? "ON" : "OFF"));
    }

    private Text sneakModeLabel() {
        return Text.literal("Inventory Sneak: "
                + LegacyConfig119.getInventoryMovementSneakMode().name());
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
        wallClingButton.setMessage(label("WallCling"));
        momentumRollButton.setMessage(label("MomentumRoll"));
        scaffoldButton.setMessage(label("Scaffold"));
        autoShieldButton.setMessage(label("AutoShield"));
        triggerBotButton.setMessage(label("TriggerBot"));
        projectileAimButton.setMessage(label("ProjectileAim"));
        inventoryMovementButton.setMessage(inventoryMovementLabel());
        sneakModeButton.setMessage(sneakModeLabel());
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
