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
    private ButtonWidget inventoryMovementButton;
    private ButtonWidget sneakModeButton;

    public ChaosScreen119() {
        super(Text.literal("Chaos Client"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 100;
        int top = height / 2 - 132;

        sprintButton = addDrawableChild(new ButtonWidget(left, top, 200, 18,
                label("AutoSprint"), button -> toggle("AutoSprint")));
        jumpButton = addDrawableChild(new ButtonWidget(left, top + 20, 200, 18,
                label("AutoJump"), button -> toggle("AutoJump")));
        waterWalkButton = addDrawableChild(new ButtonWidget(left, top + 40, 200, 18,
                label("WaterWalk"), button -> toggle("WaterWalk")));
        coordinatesButton = addDrawableChild(new ButtonWidget(left, top + 60, 200, 18,
                label("Coordinates"), button -> toggle("Coordinates")));
        directionButton = addDrawableChild(new ButtonWidget(left, top + 80, 200, 18,
                label("Direction"), button -> toggle("Direction")));
        toolButton = addDrawableChild(new ButtonWidget(left, top + 100, 200, 18,
                label("AutoTool"), button -> toggle("AutoTool")));
        shulkerPeekButton = addDrawableChild(new ButtonWidget(left, top + 120, 200, 18,
                label("ShulkerPeek"), button -> toggle("ShulkerPeek")));
        chatMacroButton = addDrawableChild(new ButtonWidget(left, top + 140, 200, 18,
                label("ChatMacro"), button -> toggle("ChatMacro")));
        wallClingButton = addDrawableChild(new ButtonWidget(left, top + 160, 200, 18,
                label("WallCling"), button -> toggle("WallCling")));
        momentumRollButton = addDrawableChild(new ButtonWidget(left, top + 180, 200, 18,
                label("MomentumRoll"), button -> toggle("MomentumRoll")));
        scaffoldButton = addDrawableChild(new ButtonWidget(left, top + 200, 200, 18,
                label("Scaffold"), button -> toggle("Scaffold")));
        autoShieldButton = addDrawableChild(new ButtonWidget(left, top + 220, 200, 18,
                label("AutoShield"), button -> toggle("AutoShield")));
        inventoryMovementButton = addDrawableChild(new ButtonWidget(left, top + 240, 200, 18,
                inventoryMovementLabel(), button -> {
                    LegacyConfig119.setInventoryMovementEnabled(
                            !LegacyConfig119.isInventoryMovementEnabled(), ChaosClient119.MODULES);
                    refreshLabels();
                }));
        sneakModeButton = addDrawableChild(new ButtonWidget(left, top + 260, 200, 18,
                sneakModeLabel(), button -> {
                    LegacyConfig119.cycleInventoryMovementSneakMode(ChaosClient119.MODULES);
                    refreshLabels();
                }));

        addDrawableChild(new ButtonWidget(left, top + 284, 200, 18,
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
        return Text.literal("Inventory Movement: "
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
        inventoryMovementButton.setMessage(inventoryMovementLabel());
        sneakModeButton.setMessage(sneakModeLabel());
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("CHAOS CLIENT").asOrderedText(), width / 2, height / 2 - 160, 0xFFFF4655);
        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("Minecraft 1.19.0  |  Right Shift").asOrderedText(),
                width / 2, height / 2 - 143, 0xFFB8B8B8);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
