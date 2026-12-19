package dev.chaosclient.gui;

import dev.chaosclient.analysis.SeedObservationStore;
import dev.chaosclient.modules.world.MinimapModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class SeedAnalysisScreen extends Screen {
    private final Screen parent;
    private final SeedObservationStore store;
    private SeedObservationStore.StructureType selected = SeedObservationStore.StructureType.IGLOO;
    private EditBox chunkX;
    private EditBox chunkZ;
    private String status = "";
    private boolean confirmClear;
    private int page;

    public SeedAnalysisScreen(Screen parent, SeedObservationStore store) {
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
            selected = SeedObservationStore.StructureType.values()[
                    (selected.ordinal() + 1) % SeedObservationStore.StructureType.values().length];
            b.setMessage(Component.literal("Structure: " + label(selected)));
        }).bounds(left + 18, top + 70, 260, 22).build());

        addRenderableWidget(Button.builder(Component.literal("Add observation"), b -> addObservation())
                .bounds(left + 230, top + 101, 140, 22).build());

        List<SeedObservationStore.Observation> entries = store.observations();
        int pageCount = Math.max(1, (entries.size() + 4) / 5);
        page = Math.min(page, pageCount - 1);
        int start = page * 5;
        int end = Math.min(entries.size(), start + 5);
        if (entries.isEmpty()) graphics.text(font, "No observations yet.", left + 18, top + 158, 0xFFE0E0E0, false);
        for (int i = start; i < end; i++) {
            SeedObservationStore.Observation entry = entries.get(i);
            String source = entry.source() == SeedObservationStore.Source.CLIENT_OBSERVED ? "AUTO" : "MANUAL";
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
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
