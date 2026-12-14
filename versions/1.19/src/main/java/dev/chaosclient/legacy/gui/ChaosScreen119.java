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
    private ButtonWidget coordinatesButton;
    private ButtonWidget directionButton;
    private ButtonWidget inventoryMovementButton;

    public ChaosScreen119() {
        super(Text.literal("Chaos Client"));
    }

    @Override
    protected void init() {
        int left = width / 2 - 100;
        int top = height / 2 - 66;

        sprintButton = addDrawableChild(new ButtonWidget(left, top, 200, 20,
                label("AutoSprint"), button -> toggle("AutoSprint")));
        jumpButton = addDrawableChild(new ButtonWidget(left, top + 24, 200, 20,
                label("AutoJump"), button -> toggle("AutoJump")));
        coordinatesButton = addDrawableChild(new ButtonWidget(left, top + 48, 200, 20,
                label("Coordinates"), button -> toggle("Coordinates")));
        directionButton = addDrawableChild(new ButtonWidget(left, top + 72, 200, 20,
                label("Direction"), button -> toggle("Direction")));
        inventoryMovementButton = addDrawableChild(new ButtonWidget(left, top + 96, 200, 20,
                inventoryMovementLabel(), button -> {
                    LegacyConfig119.setInventoryMovementEnabled(
                            !LegacyConfig119.isInventoryMovementEnabled(), ChaosClient119.MODULES);
                    refreshLabels();
                }));

        addDrawableChild(new ButtonWidget(left, top + 128, 200, 20,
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

    private void refreshLabels() {
        sprintButton.setMessage(label("AutoSprint"));
        jumpButton.setMessage(label("AutoJump"));
        coordinatesButton.setMessage(label("Coordinates"));
        directionButton.setMessage(label("Direction"));
        inventoryMovementButton.setMessage(inventoryMovementLabel());
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("CHAOS CLIENT").asOrderedText(), width / 2, height / 2 - 100, 0xFFFF4655);
        drawCenteredTextWithShadow(matrices, textRenderer,
                Text.literal("Minecraft 1.19.0  |  Right Shift").asOrderedText(), width / 2, height / 2 - 84, 0xFFB8B8B8);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
