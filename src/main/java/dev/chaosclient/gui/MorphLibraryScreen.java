package dev.chaosclient.gui;

import dev.chaosclient.ChaosClient;
import dev.chaosclient.morph.geometry.MorphModel;
import dev.chaosclient.morph.network.MorphClientNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class MorphLibraryScreen extends Screen {
    private final Screen parent;
    private int page;
    private static final int PAGE_SIZE = 5;
    private static final int PANEL_WIDTH = 430;
    private static final int PANEL_HEIGHT = 330;

    public MorphLibraryScreen(Screen parent) {
        super(Component.literal("Chaos Client — Morph Library"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;

        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Reload library", "Обновить библиотеку")), button -> {
            ChaosClient.MORPHS.reload();
            refresh();
        }).bounds(left + 14, top + 48, 132, 23).build());

        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Disable morph", "Отключить морф")), button -> {
            ChaosClient.MORPHS.select(null);
            refresh();
        }).bounds(left + 154, top + 48, 126, 23).build());

        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Import ZIPs", "Импорт ZIP")), button -> {
            try {
                ChaosClient.MORPHS.importPendingArchives();
                ChaosClient.MORPHS.reload();
            } catch (java.io.IOException exception) {
                ChaosClient.LOGGER.warn("Morph ZIP import scan failed", exception);
            }
            refresh();
        }).bounds(left + 288, top + 48, 128, 23).build());

        addRenderableWidget(Button.builder(
                Component.literal("Scale: " + ChaosClient.MORPHS.getVisualScale() + "x"),
                button -> {
                    ChaosClient.MORPHS.cycleVisualScale();
                    refresh();
                }).bounds(left + 14, top + 78, 98, 22).build());

        addRenderableWidget(Button.builder(
                Component.literal(ClientPreferences.text("Animation: ", "Анимация: ")
                        + ChaosClient.MORPHS.getActiveAnimationName()),
                button -> {
                    ChaosClient.MORPHS.cycleAnimation();
                    refresh();
                }).bounds(left + 120, top + 78, 170, 22).build());

        addRenderableWidget(Button.builder(
                Component.literal("View: " + (ChaosClient.MORPHS.isSharedVisibility()
                        ? (MorphClientNetworking.canShare() ? "Shared" : "Shared*")
                        : MorphClientNetworking.canShare() ? "Local" : "Local*")),
                button -> {
                    ChaosClient.MORPHS.cycleVisibility();
                    refresh();
                }).bounds(left + 298, top + 78, 118, 22).build());

        List<MorphModel> models = new ArrayList<>(ChaosClient.MORPHS.getModels().values());
        int pageCount = Math.max(1, (models.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pageCount - 1));
        int first = page * PAGE_SIZE;
        int last = Math.min(first + PAGE_SIZE, models.size());
        int rowY = top + 110;
        int rowHeight = 27;
        for (int i = first; i < last; i++) {
            MorphModel model = models.get(i);
            boolean selected = model.id().equals(ChaosClient.MORPHS.getActiveModelId());
            String label = (selected ? "✓  " : "   ") + model.id();
            addRenderableWidget(Button.builder(Component.literal(label), button -> {
                ChaosClient.MORPHS.select(model.id());
                refresh();
            }).bounds(left + 14, rowY, 190, 23).build());
            rowY += rowHeight;
        }
        Button previous = Button.builder(Component.literal("<"), button -> {
            page = Math.max(0, page - 1);
            refresh();
        }).bounds(left + 320, top + 245, 34, 20).build();
        previous.active = page > 0;
        addRenderableWidget(previous);
        Button next = Button.builder(Component.literal(">"), button -> {
            page = Math.min(pageCount - 1, page + 1);
            refresh();
        }).bounds(left + 360, top + 245, 34, 20).build();
        next.active = page < pageCount - 1;
        addRenderableWidget(next);

        addRenderableWidget(Button.builder(Component.literal(ClientPreferences.text("Back", "Назад")), button -> onClose())
                .bounds(left + PANEL_WIDTH - 104, top + PANEL_HEIGHT - 36, 90, 22).build());
    }

    private void refresh() {
        clearWidgets();
        init();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        int accent = ClientPreferences.getAccent();
        List<MorphModel> models = new ArrayList<>(ChaosClient.MORPHS.getModels().values());

        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0111117);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 3, accent);
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(font, "MORPH LIBRARY", left + 14, top + 14, 0xFFFFFFFF, true);
        graphics.text(font, ClientPreferences.text("LOCAL MODELS", "ЛОКАЛЬНЫЕ МОДЕЛИ"), left + 14, top + 31, 0xFFB8B8C0, false);

        if (models.isEmpty()) {
            graphics.text(font, ClientPreferences.text("No models found yet.", "Модели пока не найдены."), left + 16, top + 94, 0xFFE0E0E0, false);
        } else {
            int pageCount = Math.max(1, (models.size() + PAGE_SIZE - 1) / PAGE_SIZE);
            page = Math.max(0, Math.min(page, pageCount - 1));
            int first = page * PAGE_SIZE;
            int last = Math.min(first + PAGE_SIZE, models.size());
            int y = top + 112;
            for (int i = first; i < last; i++) {
                MorphModel model = models.get(i);
                boolean selected = model.id().equals(ChaosClient.MORPHS.getActiveModelId());
                graphics.text(font, model.mobTypeId() != null
                                ? "vanilla mob  /  " + model.mobTypeId()
                                : model.geometries().size() + " geometry  /  "
                                    + (model.texture() == null ? "no texture" : "texture")
                                    + "  /  " + (model.animation() == null ? "no animation" : "animation"),
                        left + 218, y + 6, selected ? accent : 0xFFB8B8C0, false);
                y += 29;
            }
            graphics.text(font, (page + 1) + " / " + pageCount + "    "
                            + (first + 1) + "-" + last + " / " + models.size(),
                    left + 218, top + 252, 0xFF85858F, false);
        }

        String active = ChaosClient.MORPHS.getActiveModelId();
        graphics.text(font, ClientPreferences.text("ACTIVE: ", "АКТИВНАЯ: ")
                        + (active == null ? ClientPreferences.text("none", "нет") : active),
                left + 14, top + PANEL_HEIGHT - 61, accent, true);
        graphics.text(font, ClientPreferences.text("Drop model folders into:", "Помести папки моделей сюда:"),
                left + 14, top + PANEL_HEIGHT - 47, 0xFFB8B8C0, false);
        graphics.text(font, ChaosClient.MORPHS.getLibraryDirectory().toString()
                        + ClientPreferences.text("  (ZIPs: imports)", "  (ZIP: imports)"),
                left + 14, top + PANEL_HEIGHT - 34, 0xFF85858F, false);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
