package dev.chaosclient.gui;

import dev.chaosclient.modules.movement.AutoSprintModule;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ChaosScreen extends Screen {
    private static final int RED = 0xFFE53945;
    private static final int MUTED = 0xFF9A9A9A;
    private String selectedCategory = "Movement";

    public ChaosScreen() {
        super(Component.literal("Chaos Client"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 170;
        int top = this.height / 2 - 105;

        addRenderableWidget(categoryButton("Combat", left + 14, top + 48, "Combat"));
        addRenderableWidget(categoryButton("Movement", left + 96, top + 48, "Movement"));
        addRenderableWidget(categoryButton("World", left + 178, top + 48, "World"));
        addRenderableWidget(categoryButton("Trolling", left + 260, top + 48, "Trolling"));

        Button sprintButton = Button.builder(sprintLabel(), button -> {
            AutoSprintModule.toggle();
            button.setMessage(sprintLabel());
        }).bounds(left + 14, top + 132, 150, 22).build();
        addRenderableWidget(sprintButton);

        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(left + 250, top + 174, 76, 20)
                .build());
    }

    private Component sprintLabel() {
        return Component.literal("AutoSprint: " + (AutoSprintModule.isEnabled() ? "ON" : "OFF"));
    }

    private Button categoryButton(String label, int x, int y, String category) {
        return Button.builder(Component.literal(label), button -> {
            selectedCategory = category;
        }).bounds(x, y, 78, 20).build();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int left = this.width / 2 - 170;
        int top = this.height / 2 - 105;

        graphics.fill(left, top, left + 340, top + 205, 0xF0101014);
        graphics.fill(left, top, left + 340, top + 3, RED);
        graphics.fill(left + 12, top + 82, left + 328, top + 83, 0xFF34343A);

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(this.font, "CHAOS CLIENT", left + 14, top + 14, 0xFFFFFFFF, true);
        graphics.text(this.font, "0.3.0  /  CLIENT BUILD", left + 14, top + 29, MUTED, false);
        graphics.text(this.font, "CATEGORY: " + selectedCategory.toUpperCase(), left + 14, top + 101, RED, true);

        if ("Movement".equals(selectedCategory)) {
            graphics.text(this.font, "AutoSprint - sprint while moving forward", left + 14, top + 116, 0xFFE0E0E0, false);
        } else {
            graphics.text(this.font, "Modules for this category are coming next.", left + 14, top + 116, 0xFFE0E0E0, false);
        }

        graphics.text(this.font, "Right Shift  -  toggle interface", left + 14, top + 187, MUTED, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
