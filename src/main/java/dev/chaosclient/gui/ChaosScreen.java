package dev.chaosclient.gui;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.core.ClientModule;
import dev.chaosclient.core.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ChaosScreen extends Screen {
    private static final int RED = 0xFFE53945;
    private static final int MUTED = 0xFF9A9A9A;
    private ModuleCategory selectedCategory = ModuleCategory.PLAYER;

    public ChaosScreen() {
        super(Component.literal("Chaos Client"));
    }

    @Override
    protected void init() {
        int left = this.width / 2 - 170;
        int top = this.height / 2 - 150;

        ModuleCategory[] categories = ModuleCategory.values();
        for (int i = 0; i < categories.length; i++) {
            addRenderableWidget(categoryButton(categories[i], left + 12 + i * 64, top + 48));
        }

        List<ClientModule> modules = ChaosClient.MODULES.getModules(selectedCategory);
        int moduleY = top + 132;
        for (ClientModule module : modules) {
            addRenderableWidget(Button.builder(moduleLabel(module), button -> {
                module.toggle();
                button.setMessage(moduleLabel(module));
            }).bounds(left + 14, moduleY, 142, 22).build());
            moduleY += 26;
        }

        addRenderableWidget(Button.builder(Component.literal("Module settings"), button ->
                Minecraft.getInstance().setScreen(new ModuleSettingsScreen(this)))
                .bounds(left + 14, top + 270, 120, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(left + 250, top + 270, 76, 20)
                .build());
    }

    private Button categoryButton(ModuleCategory category, int x, int y) {
        return Button.builder(Component.literal(category.getDisplayName()), button -> {
            selectedCategory = category;
            clearWidgets();
            init();
        }).bounds(x, y, 60, 20).build();
    }

    private Component moduleLabel(ClientModule module) {
        return Component.literal(module.getName() + ": " + (module.isEnabled() ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int left = this.width / 2 - 170;
        int top = this.height / 2 - 150;

        graphics.fill(left, top, left + 340, top + 300, 0xF0101014);
        graphics.fill(left, top, left + 340, top + 3, RED);
        graphics.fill(left + 12, top + 82, left + 328, top + 83, 0xFF34343A);

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(this.font, "CHAOS CLIENT", left + 14, top + 14, 0xFFFFFFFF, true);
        graphics.text(this.font, "2.1.0  /  WORLD & PLAYER INTERACTIONS", left + 14, top + 29, MUTED, false);
        graphics.text(this.font, "CATEGORY: " + selectedCategory.getDisplayName().toUpperCase(), left + 14, top + 101, RED, true);

        List<ClientModule> modules = ChaosClient.MODULES.getModules(selectedCategory);
        if (modules.isEmpty()) {
            graphics.text(this.font, "No modules in this category yet.", left + 14, top + 116, 0xFFE0E0E0, false);
        } else {
            int descriptionY = top + 138;
            for (ClientModule module : modules) {
                graphics.text(this.font, module.getDescription(), left + 164, descriptionY, 0xFFE0E0E0, false);
                descriptionY += 26;
            }
        }

        graphics.text(this.font, "Right Shift: GUI  |  V: AutoSprint  |  J: ProjectileAim  |  K: TriggerBot  |  L: Scaffold  |  P: ShulkerPeek  |  O: Open Shulker", left + 14, top + 285, MUTED, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
