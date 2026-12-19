package dev.chaosclient.v264.gui;

import dev.chaosclient.v264.analysis.SeedObservationStore264;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class SeedAnalysisScreen264 extends Screen {
    private final Screen parent;
    private final SeedObservationStore264 store;
    private SeedObservationStore264.StructureType selected = SeedObservationStore264.StructureType.IGLOO;
    private EditBox chunkX;
    private EditBox chunkZ;
    private String status = "";
    private boolean confirmClear;
    private int page;

    public SeedAnalysisScreen264(Screen parent, SeedObservationStore264 store) {
        super(Component.literal("Seed Analysis"));
        this.parent = parent;
        this.store = store;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(500, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(12, (height - 370) / 2);

        chunkX = new EditBox(font, left + 18, top + 102, 94, 20, Component.literal("Chunk X"));
        chunkX.setHint(Component.literal("Chunk X"));
        chunkZ = new EditBox(font, left + 122, top + 102, 94, 20, Component.literal("Chunk Z"));
        chunkZ.setHint(Component.literal("Chunk Z"));
        chunkX.setMaxLength(9);
        chunkZ.setMaxLength(9);
        addRenderableWidget(chunkX);
        addRenderableWidget(chunkZ);

        addRenderableWidget(Button.builder(Component.literal("Structure: " + label(selected)), b -> {
            selected = SeedObservationStore264.StructureType.values()[
                    (selected.ordinal() + 1) % SeedObservationStore264.StructureType.values().length];
            b.setMessage(Component.literal("Structure: " + label(selected)));
        }).bounds(left + 18, top + 70, 260, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Add observation"), b -> addObservation())
                .bounds(left + 230, top + 101, 140, 22).build());

        List<SeedObservationStore264.Observation> entries = store.observations();
        int pageCount = Math.max(1, (entries.size() + 4) / 5);
        page = Math.min(page, pageCount - 1);
        int start = page * 5;
        int end = Math.min(entries.size(), start + 5);
        for (int i = start; i < end; i++) {
            SeedObservationStore264.Observation observation = entries.get(i);
            addRenderableWidget(Button.builder(Component.literal("Remove"), b -> {
                status = store.remove(observation.id()) ? "Observation removed" : "Could not remove observation";
                refresh();
            }).bounds(left + panelWidth - 92, top + 153 + (i - start) * 22, 72, 19).build());
        }
        if (page > 0) addRenderableWidget(Button.builder(Component.literal("Previous"), b -> {
            page--; refresh();
        }).bounds(left + 18, top + 260, 82, 20).build());
        if (page + 1 < pageCount) addRenderableWidget(Button.builder(Component.literal("Next"), b -> {
            page++; refresh();
        }).bounds(left + 110, top + 260, 82, 20).build());

        addRenderableWidget(Button.builder(Component.literal(confirmClear ? "Confirm clear?" : "Clear all"), b -> {
            if (confirmClear) {
                boolean cleared = store.clear();
                status = cleared ? "Observations cleared" : "Could not clear observations";
                confirmClear = false;
                page = 0;
                refresh();
            } else {
                confirmClear = true;
                b.setMessage(Component.literal("Confirm clear?"));
            }
        }).bounds(left + 18, top + 336, 112, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
                .bounds(left + panelWidth - 100, top + 336, 82, 22).build());
    }

    private void addObservation() {
        try {
            int x = Integer.parseInt(chunkX.getValue().trim());
            int z = Integer.parseInt(chunkZ.getValue().trim());
            boolean added = store.addManual(selected, x, z);
            status = added ? "Added as UNVERIFIED" : "Not added: duplicate, invalid or storage is read-only";
            confirmClear = false;
            refresh();
        } catch (NumberFormatException exception) {
            status = "Enter valid integer chunk coordinates";
        }
    }

    private void refresh() {
        String x = chunkX == null ? "" : chunkX.getValue();
        String z = chunkZ == null ? "" : chunkZ.getValue();
        clearWidgets();
        init();
        chunkX.setValue(x);
        chunkZ.setValue(z);
    }

    private static String label(SeedObservationStore264.StructureType type) {
        return switch (type) {
            case IGLOO -> "Igloo";
            case DESERT_PYRAMID -> "Desert pyramid";
            case JUNGLE_TEMPLE -> "Jungle temple";
            case SWAMP_HUT -> "Swamp hut";
            case SHIPWRECK -> "Shipwreck";
            case PILLAGER_OUTPOST -> "Pillager outpost";
            case OCEAN_MONUMENT -> "Ocean monument";
        };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int panelWidth = Math.min(500, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(12, (height - 370) / 2);
        graphics.fill(0, 0, width, height, 0xD9000000);
        graphics.fill(left, top, left + panelWidth, top + 370, 0xF0111118);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFFFF304F);
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        graphics.text(font, "SEED ANALYSIS  /  " + SeedObservationStore264.GAME_VERSION,
                left + 18, top + 16, 0xFFFFFFFF, true);
        graphics.text(font, "World: " + store.dimension(), left + 18, top + 37, 0xFFB8B8C0, false);
        graphics.text(font, "Structure observations • chunk X / chunk Z",
                left + 18, top + 53, 0xFFB8B8C0, false);
        graphics.text(font, store.isReadOnly() ? "STORAGE READ-ONLY — incompatible or damaged file"
                        : "Entries: " + store.size() + " / 4096",
                left + 18, top + 130, store.isReadOnly() ? 0xFFFF6B6B : 0xFF9CCC65, true);

        List<SeedObservationStore264.Observation> entries = store.observations();
        int pageCount = Math.max(1, (entries.size() + 4) / 5);
        page = Math.min(page, pageCount - 1);
        int start = page * 5;
        int end = Math.min(entries.size(), start + 5);
        if (entries.isEmpty()) graphics.text(font, "No observations yet.", left + 18, top + 158, 0xFFE0E0E0, false);
        for (int i = start; i < end; i++) {
            SeedObservationStore264.Observation entry = entries.get(i);
            String source = entry.source() == SeedObservationStore264.Source.CLIENT_OBSERVED ? "AUTO" : "MANUAL";
            String line = source + " · " + label(entry.structure()) + " [" + entry.chunkX() + ", " + entry.chunkZ() + "] · " + entry.confidence();
            graphics.text(font, line, left + 18, top + 157 + (i - start) * 22, 0xFFE2E2E8, false);
        }
        if (entries.size() > 5) graphics.text(font, "Page " + (page + 1) + " / " + pageCount,
                left + 205, top + 266, 0xFFB8B8C0, false);
        if (!status.isEmpty()) graphics.text(font, status, left + 18, top + 292, 0xFFFFD166, false);
        graphics.text(font, "Local only • no seed is calculated at this stage",
                left + 18, top + 310, 0xFF85858F, false);
    }

    @Override
    public void onClose() { Minecraft.getInstance().gui.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
