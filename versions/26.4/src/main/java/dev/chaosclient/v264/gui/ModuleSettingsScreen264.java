package dev.chaosclient.v264.gui;

import dev.chaosclient.v264.ChaosClient264;
import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.core.ClientModule264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ModuleSettingsScreen264 extends Screen {
    private final Screen parent;

    public ModuleSettingsScreen264(Screen parent) {
        super(Component.literal("Chaos Client Module Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 170;
        int top = height / 2 - 150;

        addRenderableWidget(Button.builder(Component.literal("InvMove: " + onOff(invMoveEnabled())),
                button -> {
                    ClientModule264 module = ChaosClient264.MODULES.get("InvMove");
                    if (module != null) {
                        module.toggle();
                        ClientConfig264.save(ChaosClient264.MODULES);
                    }
                    refresh();
                }).bounds(left + 10, top + 48, 320, 24).build());

        addRenderableWidget(Button.builder(Component.literal("Sneak mode: " + ClientConfig264.invMoveSneakMode()),
                button -> {
                    ClientConfig264.cycleInvMoveSneakMode(ChaosClient264.MODULES);
                    refresh();
                }).bounds(left + 10, top + 80, 320, 24).build());

        addRenderableWidget(Button.builder(Component.literal("Allow modded screens: "
                + onOff(ClientConfig264.invMoveAllowModdedScreens())), button -> {
            ClientConfig264.setInvMoveAllowModdedScreens(
                    !ClientConfig264.invMoveAllowModdedScreens(), ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 112, 320, 24).build());

        addRenderableWidget(Button.builder(Component.literal("Text field guard: "
                + onOff(ClientConfig264.invMoveTextFieldGuard())), button -> {
            ClientConfig264.setInvMoveTextFieldGuard(
                    !ClientConfig264.invMoveTextFieldGuard(), ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 144, 320, 24).build());

        addRenderableWidget(Button.builder(Component.literal("Hide background tint: "
                + onOff(ClientConfig264.invMoveHideBackgroundTint())), button -> {
            ClientConfig264.setInvMoveHideBackgroundTint(
                    !ClientConfig264.invMoveHideBackgroundTint(), ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 176, 320, 24).build());

        addRenderableWidget(Button.builder(Component.literal("Back"), button -> onClose())
                .bounds(left + 244, top + 242, 86, 22).build());
    }

    private static boolean invMoveEnabled() {
        ClientModule264 module = ChaosClient264.MODULES.get("InvMove");
        return module != null && module.isEnabled();
    }

    private static String onOff(boolean enabled) {
        return enabled ? "ON" : "OFF";
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int left = width / 2 - 170;
        int top = height / 2 - 150;
        graphics.fill(left, top, left + 340, top + 280, 0xF0101014);
        graphics.fill(left, top, left + 340, top + 3, 0xFFFF304F);
        super.extractRenderState(graphics);
        graphics.text(font, "MODULE SETTINGS", left + 12, top + 14, 0xFFFFFFFF, true);
        graphics.text(font, "INVENTORY MOVEMENT", left + 12, top + 30, 0xFFFF4655, true);
        graphics.text(font, "Changes are saved automatically.", left + 12,
                top + 214, 0xFFB5B5BE, false);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
