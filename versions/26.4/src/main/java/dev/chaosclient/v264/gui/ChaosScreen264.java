package dev.chaosclient.v264.gui;

import dev.chaosclient.v264.ChaosClient264;
import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.core.ClientModule264;
import dev.chaosclient.v264.core.ModuleCategory264;
import dev.chaosclient.v264.modules.Minimap264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class ChaosScreen264 extends Screen {
    private static final int MAX_WIDTH = 560;
    private static final int MAX_HEIGHT = 400;
    private ModuleCategory264 selectedCategory = ModuleCategory264.PLAYER;

    public ChaosScreen264() {
        super(Component.literal("Chaos Client"));
    }

    private int panelWidth() {
        return Math.min(MAX_WIDTH, Math.max(360, width - 12));
    }

    private int panelHeight() {
        return Math.min(MAX_HEIGHT, Math.max(320, height - 12));
    }

    @Override
    protected void init() {
        int panelWidth = panelWidth();
        int panelHeight = panelHeight();
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
        ModuleCategory264[] categories = ModuleCategory264.values();
        int categoryWidth = (panelWidth - 24 - 24) / categories.length;

        for (int i = 0; i < categories.length; i++) {
            ModuleCategory264 category = categories[i];
            addRenderableWidget(Button.builder(
                    Component.literal(categoryName(category)),
                    button -> {
                        selectedCategory = category;
                        refresh();
                    }).bounds(left + 12 + i * (categoryWidth + 6), top + 54,
                    categoryWidth, 23).build());
        }

        addRenderableWidget(Button.builder(Component.literal("×"), button -> onClose())
                .bounds(left + panelWidth - 44, top + 12, 30, 24).build());

        List<ClientModule264> modules = modulesIn(selectedCategory);
        int rowStep = Math.min(42, Math.max(27,
                (panelHeight - 166) / Math.max(1, modules.size())));
        int rowY = top + 122;

        for (ClientModule264 module : modules) {
            addRenderableWidget(Button.builder(
                    Component.literal(module.getName() + "  " + (module.isEnabled() ? "ON" : "OFF")),
                    button -> {
                        module.toggle();
                        ClientConfig264.save(ChaosClient264.MODULES);
                        if ("Minimap".equals(module.getName()) && !module.isEnabled()
                                && Minecraft.getInstance().gui.screen() instanceof MapScreen264) {
                            Minecraft.getInstance().gui.setScreen(null);
                        }
                        button.setMessage(Component.literal(
                                module.getName() + "  " + (module.isEnabled() ? "ON" : "OFF")));
                    }).bounds(left + 14, rowY, 158, Math.min(26, rowStep - 3)).build());
            rowY += rowStep;
        }

        if (selectedCategory == ModuleCategory264.MOVEMENT) {
            addRenderableWidget(Button.builder(
                    Component.literal("Module settings"),
                    button -> Minecraft.getInstance().gui.setScreen(new ModuleSettingsScreen264(this)))
                    .bounds(left + 14, top + panelHeight - 38, 150, 24).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(left + panelWidth - 104, top + panelHeight - 38, 90, 24).build());
    }

    private List<ClientModule264> modulesIn(ModuleCategory264 category) {
        List<ClientModule264> result = new ArrayList<>();
        for (ClientModule264 module : ChaosClient264.MODULES.all()) {
            if (module.getCategory() == category) result.add(module);
        }
        return result;
    }

    private static String categoryName(ModuleCategory264 category) {
        return switch (category) {
            case COMBAT -> "Combat";
            case MOVEMENT -> "Movement";
            case WORLD -> "World";
            case PLAYER -> "Player";
            case TROLLING -> "Trolling";
        };
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int panelWidth = panelWidth();
        int panelHeight = panelHeight();
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xF0101016);
        graphics.fill(left, top, left + panelWidth, top + 4, 0xFFFF304F);
        graphics.fill(left + 12, top + 88, left + panelWidth - 12, top + 89, 0xFF35353D);
        super.extractRenderState(graphics);

        graphics.text(font, "CHAOS CLIENT", left + 16, top + 15, 0xFFFFFFFF, true);
        graphics.text(font, "26.4  /  MULTI-VERSION CLIENT", left + 16, top + 33, 0xFFB5B5BE, false);
        graphics.text(font, "CATEGORY: " + categoryName(selectedCategory).toUpperCase(),
                left + 16, top + 101, 0xFFFF4655, true);

        List<ClientModule264> modules = modulesIn(selectedCategory);
        if (modules.isEmpty()) {
            graphics.text(font, "Nothing here yet.", left + 16, top + 126, 0xFFE0E0E0, false);
        } else {
            int rowStep = Math.min(42, Math.max(27,
                    (panelHeight - 166) / Math.max(1, modules.size())));
            int y = top + 122;
            for (ClientModule264 module : modules) {
                String original = module.getDescription();
                String description = original;
                int maxWidth = panelWidth - 204;
                while (font.width(description) > maxWidth && description.length() > 4) {
                    description = description.substring(0, description.length() - 2);
                }
                if (!description.equals(original)) description += "…";
                graphics.text(font, description, left + 184,
                        y + Math.max(4, (rowStep - 9) / 2), 0xFFE2E2E8, false);
                graphics.fill(left + 14, y + rowStep - 2,
                        left + panelWidth - 14, y + rowStep - 1, 0xFF292930);
                y += rowStep;
            }
        }

        graphics.text(font, "Right Shift: open/close", left + 16,
                top + panelHeight - 15, 0xFF85858F, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
