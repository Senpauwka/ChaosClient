package dev.chaosclient.v264.gui;

import dev.chaosclient.v264.ChaosClient264;
import dev.chaosclient.v264.config.ClientConfig264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClientSettingsScreen264 extends Screen {
    private final Screen parent;

    public ClientSettingsScreen264(Screen parent) {
        super(Component.literal("Chaos Client Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 170;
        int top = height / 2 - 100;

        addRenderableWidget(Button.builder(
                Component.literal(UiText264.text("language") + ": " + ClientConfig264.uiLanguage()),
                button -> {
                    ClientConfig264.cycleUiLanguage(ChaosClient264.MODULES);
                    refresh();
                }).bounds(left + 12, top + 58, 316, 26).build());

        addRenderableWidget(Button.builder(
                Component.literal(UiText264.text("theme") + ": " + themeName()),
                button -> {
                    ClientConfig264.cycleUiTheme(ChaosClient264.MODULES);
                    refresh();
                }).bounds(left + 12, top + 94, 316, 26).build());

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("back")), button -> onClose())
                .bounds(left + 238, top + 154, 90, 24).build());
    }

    private static String themeName() {
        return UiText264.text("theme." + ClientConfig264.uiTheme().toLowerCase(java.util.Locale.ROOT));
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int left = width / 2 - 170;
        int top = height / 2 - 100;
        graphics.fill(left, top, left + 340, top + 200, 0xF0101014);
        graphics.fill(left, top, left + 340, top + 3, ClientConfig264.accentColor());
        super.extractRenderState(graphics);
        graphics.text(font, UiText264.text("settings_title"), left + 14, top + 16,
                0xFFFFFFFF, true);
        graphics.text(font, UiText264.text("language"), left + 14, top + 42,
                ClientConfig264.accentColor(), true);
        graphics.text(font, UiText264.text("theme"), left + 14, top + 78,
                ClientConfig264.accentColor(), true);
        graphics.text(font, UiText264.text("saved"), left + 14, top + 178,
                0xFFB5B5BE, false);
    }

    @Override
    public void onClose() {
        if (parent instanceof ChaosScreen264 chaosScreen) {
            chaosScreen.refreshAfterSettings();
        }
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
