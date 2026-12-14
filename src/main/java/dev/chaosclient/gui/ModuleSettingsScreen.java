package dev.chaosclient.gui;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.modules.movement.MomentumRollModule;
import dev.chaosclient.modules.movement.WallClingModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ModuleSettingsScreen extends Screen {
    private final Screen parent;

    public ModuleSettingsScreen(Screen parent) {
        super(Component.literal("Chaos Client Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 170;
        int y = height / 2 - 185;
        MomentumRollModule roll = roll();
        WallClingModule wall = wall();

        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Distance  -", "Дистанция  −")), b -> {
            if (roll != null) roll.adjustRollDistance(-0.25);
            refresh();
        }).bounds(x + 8, y + 50, 86, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Distance  +", "Дистанция  +")), b -> {
            if (roll != null) roll.adjustRollDistance(0.25);
            refresh();
        }).bounds(x + 246, y + 50, 86, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Cooldown  -", "Перезарядка  −")), b -> {
            if (roll != null) roll.adjustCooldownTicks(-10);
            refresh();
        }).bounds(x + 8, y + 82, 86, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Cooldown  +", "Перезарядка  +")), b -> {
            if (roll != null) roll.adjustCooldownTicks(10);
            refresh();
        }).bounds(x + 246, y + 82, 86, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Wall kick: ", "Отталкивание: ")
                + (wall != null && wall.isRepulsionEnabled() ? "ON" : "OFF")), b -> {
            if (wall != null) wall.toggleRepulsion();
            refresh();
        }).bounds(x + 8, y + 142, 324, 22).build());

        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("InvMove: ", "Движение: ")
                + onOff(ClientPreferences.isInventoryMovementEnabled())), b -> {
            ClientPreferences.setInventoryMovementEnabled(!ClientPreferences.isInventoryMovementEnabled());
            refresh();
        }).bounds(x + 8, y + 232, 156, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Sneak: ", "Красться: ")
                + ClientPreferences.getInventoryMovementSneakMode().name()), b -> {
            ClientPreferences.cycleInventoryMovementSneakMode();
            refresh();
        }).bounds(x + 176, y + 232, 156, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Modded screens: ", "Мод. экраны: ")
                + onOff(ClientPreferences.isInventoryMovementAllowModdedScreens())), b -> {
            ClientPreferences.setInventoryMovementAllowModdedScreens(!ClientPreferences.isInventoryMovementAllowModdedScreens());
            refresh();
        }).bounds(x + 8, y + 260, 156, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Hide tint: ", "Скрыть фон: ")
                + onOff(ClientPreferences.isInventoryMovementHideBackgroundTint())), b -> {
            ClientPreferences.setInventoryMovementHideBackgroundTint(!ClientPreferences.isInventoryMovementHideBackgroundTint());
            refresh();
        }).bounds(x + 176, y + 260, 156, 22).build());
        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Text guard: ", "Защита ввода: ")
                + onOff(ClientPreferences.isInventoryMovementTextFieldDisablesMovement())), b -> {
            ClientPreferences.setInventoryMovementTextFieldDisablesMovement(!ClientPreferences.isInventoryMovementTextFieldDisablesMovement());
            refresh();
        }).bounds(x + 8, y + 288, 156, 22).build());

        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Back", "Назад")), b -> onClose())
                .bounds(x + 246, y + 340, 86, 20).build());
    }

    private static String onOff(boolean enabled) { return enabled ? "ON" : "OFF"; }
    private MomentumRollModule roll() {
        return ChaosClient.MODULES.getModule("MomentumRoll") instanceof MomentumRollModule m ? m : null;
    }
    private WallClingModule wall() {
        return ChaosClient.MODULES.getModule("WallCling") instanceof WallClingModule m ? m : null;
    }
    private void refresh() { clearWidgets(); init(); }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        int x = width / 2 - 170, y = height / 2 - 185;
        g.fill(x, y, x + 340, y + 370, 0xF0101014);
        g.fill(x, y, x + 340, y + 3, ClientPreferences.getAccent());
        super.extractRenderState(g, mx, my, delta);
        MomentumRollModule r = roll();
        WallClingModule w = wall();
        g.text(font, ClientPreferences.text("MODULE SETTINGS", "НАСТРОЙКИ МОДУЛЕЙ"), x + 12, y + 14, 0xFFFFFFFF, true);
        g.text(font, ClientPreferences.text("MOMENTUM ROLL", "РЫВОК"), x + 12, y + 34, ClientPreferences.getAccent(), true);
        g.text(font, String.format(ClientPreferences.text("Burst strength: %.2f", "Сила рывка: %.2f"),
                r == null ? 0 : r.getRollDistance()), x + 104, y + 56, 0xFFE2E2E8, false);
        g.text(font, String.format(ClientPreferences.text("Cooldown: %.1f s", "Перезарядка: %.1f с"),
                r == null ? 0 : r.getConfiguredCooldownSeconds()), x + 104, y + 88, 0xFFE0E0E0, false);
        g.text(font, ClientPreferences.text("WALL CLING", "ЦЕПЛЯНИЕ ЗА СТЕНУ"), x + 12, y + 122, 0xFFE53945, true);
        g.text(font, ClientPreferences.text("Space = climb; Space + W = optional wall kick",
                "Пробел — подъём; пробел + движение — отталкивание"), x + 12, y + 170, 0xFFB5B5BE, false);
        g.text(font, ClientPreferences.text("Kick: ", "Отталкивание: ")
                + (w != null && w.isRepulsionEnabled() ? "enabled" : "disabled"), x + 12, y + 184, 0xFFB8B8C0, false);
        g.text(font, ClientPreferences.text("INVENTORY MOVEMENT", "ДВИЖЕНИЕ В ИНВЕНТАРЕ"),
                x + 12, y + 214, ClientPreferences.getAccent(), true);
        g.text(font, ClientPreferences.text("WASD, jump, sprint; settings are saved automatically.",
                "WASD, прыжок, бег; настройки сохраняются автоматически."),
                x + 12, y + 318, 0xFFB5B5BE, false);
    }

    @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}