package dev.chaosclient.v264.gui;

import dev.chaosclient.v264.ChaosClient264;
import dev.chaosclient.v264.config.ClientConfig264;
import dev.chaosclient.v264.core.ClientModule264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

public final class ModuleSettingsScreen264 extends Screen {
    private final Screen parent;

    public ModuleSettingsScreen264(Screen parent) {
        super(Component.literal("Chaos Client Module Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = width / 2 - 190;
        int top = height / 2 - 190;

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("invmove") + ": " + onOff(invMoveEnabled())),
                button -> {
                    ClientModule264 module = ChaosClient264.MODULES.get("InvMove");
                    if (module != null) {
                        module.toggle();
                        ClientConfig264.save(ChaosClient264.MODULES);
                    }
                    refresh();
                }).bounds(left + 10, top + 48, 360, 22).build());

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("sneak_mode") + ": " + UiText264.text("sneak." + ClientConfig264.invMoveSneakMode().name())),
                button -> {
                    ClientConfig264.cycleInvMoveSneakMode(ChaosClient264.MODULES);
                    refresh();
                }).bounds(left + 10, top + 76, 360, 22).build());

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("modded_screens") + ": "
                + onOff(ClientConfig264.invMoveAllowModdedScreens())), button -> {
            ClientConfig264.setInvMoveAllowModdedScreens(
                    !ClientConfig264.invMoveAllowModdedScreens(), ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 104, 360, 22).build());

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("text_guard") + ": "
                + onOff(ClientConfig264.invMoveTextFieldGuard())), button -> {
            ClientConfig264.setInvMoveTextFieldGuard(
                    !ClientConfig264.invMoveTextFieldGuard(), ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 132, 360, 22).build());

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("background_tint") + ": "
                + onOff(ClientConfig264.invMoveHideBackgroundTint())), button -> {
            ClientConfig264.setInvMoveHideBackgroundTint(
                    !ClientConfig264.invMoveHideBackgroundTint(), ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 160, 360, 22).build());

        addRenderableWidget(Button.builder(Component.literal("−"), button -> {
            ClientConfig264.adjustMomentumRollDistance(-0.25D, ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 188, 38, 22).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> {
            ClientConfig264.adjustMomentumRollDistance(0.25D, ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 52, top + 188, 38, 22).build());

        addRenderableWidget(Button.builder(Component.literal("−"), button -> {
            ClientConfig264.adjustMomentumRollCooldownTicks(-4, ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 216, 38, 22).build());
        addRenderableWidget(Button.builder(Component.literal("+"), button -> {
            ClientConfig264.adjustMomentumRollCooldownTicks(4, ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 52, top + 216, 38, 22).build());

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("wall_repulsion") + ": "
                + onOff(ClientConfig264.wallClingRepulsion())), button -> {
            ClientConfig264.setWallClingRepulsion(
                    !ClientConfig264.wallClingRepulsion(), ChaosClient264.MODULES);
            refresh();
        }).bounds(left + 10, top + 244, 360, 22).build());

        addRenderableWidget(Button.builder(Component.literal(UiText264.text("back")), button -> onClose())
                .bounds(left + 274, top + 350, 96, 22).build());
    }

    private static boolean invMoveEnabled() {
        ClientModule264 module = ChaosClient264.MODULES.get("InvMove");
        return module != null && module.isEnabled();
    }

    private static String onOff(boolean enabled) {
        return UiText264.text(enabled ? "state.on" : "state.off");
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int left = width / 2 - 190;
        int top = height / 2 - 190;
        graphics.fill(left, top, left + 380, top + 380, 0xF0101014);
        graphics.fill(left, top, left + 380, top + 3, ClientConfig264.accentColor());
        super.extractRenderState(graphics);
        graphics.text(font, UiText264.text("module_settings_title"), left + 12, top + 14, 0xFFFFFFFF, true);
        graphics.text(font, UiText264.text("inventory_movement"), left + 12, top + 32, ClientConfig264.accentColor(), true);
        graphics.text(font, UiText264.text("momentum_roll"), left + 12, top + 178, ClientConfig264.accentColor(), true);
        graphics.text(font, UiText264.text("roll_distance") + ": " + String.format(Locale.ROOT, "%.2f",
                ClientConfig264.momentumRollDistance()), left + 104, top + 195, 0xFFE2E2E8, false);
        graphics.text(font, UiText264.text("roll_cooldown") + ": " + String.format(Locale.ROOT, "%.2f s",
                ClientConfig264.momentumRollCooldownTicks() / 20.0D),
                left + 104, top + 223, 0xFFE2E2E8, false);
        graphics.text(font, UiText264.text("wall_cling"), left + 12, top + 234, 0xFFFF4655, true);
        graphics.text(font, UiText264.text("saved"), left + 12,
                top + 326, 0xFFB5B5BE, false);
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
