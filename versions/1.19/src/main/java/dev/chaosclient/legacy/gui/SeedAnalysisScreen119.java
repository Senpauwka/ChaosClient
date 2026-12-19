package dev.chaosclient.legacy.gui;

import dev.chaosclient.legacy.analysis.SeedObservationStore119;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.util.List;

public final class SeedAnalysisScreen119 extends Screen {
    private final Screen parent;
    private final SeedObservationStore119 store;
    private SeedObservationStore119.StructureType selected = SeedObservationStore119.StructureType.IGLOO;
    private TextFieldWidget chunkX;
    private TextFieldWidget chunkZ;
    private String status = "";
    private boolean confirmClear;
    private int page;

    public SeedAnalysisScreen119(Screen parent, SeedObservationStore119 store) {
        super(Text.literal("Seed Analysis"));
        this.parent = parent;
        this.store = store;
    }

    @Override
    protected void init() {
        int panelWidth = Math.min(500, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(12, (height - 370) / 2);
        chunkX = new TextFieldWidget(textRenderer, left + 18, top + 102, 94, 20, Text.literal("Chunk X"));
        chunkZ = new TextFieldWidget(textRenderer, left + 122, top + 102, 94, 20, Text.literal("Chunk Z"));
        chunkX.setMaxLength(9);
        chunkZ.setMaxLength(9);
        addDrawableChild(chunkX);
        addDrawableChild(chunkZ);
        addDrawableChild(new ButtonWidget(left + 18, top + 70, 260, 22,
                Text.literal("Structure: " + label(selected)), b -> {
            selected = SeedObservationStore119.StructureType.values()[
                    (selected.ordinal() + 1) % SeedObservationStore119.StructureType.values().length];
            b.setMessage(Text.literal("Structure: " + label(selected)));
        }));
        addDrawableChild(new ButtonWidget(left + 230, top + 101, 140, 22,
                Text.literal("Add observation"), b -> addObservation()));

        List<SeedObservationStore119.Observation> entries = store.observations();
        int pageCount = Math.max(1, (entries.size() + 4) / 5);
        page = Math.min(page, pageCount - 1);
        int start = page * 5;
        int end = Math.min(entries.size(), start + 5);
        for (int i = start; i < end; i++) {
            SeedObservationStore119.Observation observation = entries.get(i);
            addDrawableChild(new ButtonWidget(left + panelWidth - 92, top + 153 + (i - start) * 22, 72, 19,
                    Text.literal("Remove"), b -> {
                status = store.remove(observation.id()) ? "Observation removed" : "Could not remove observation";
                refresh();
            }));
        }
        if (page > 0) addDrawableChild(new ButtonWidget(left + 18, top + 260, 82, 20,
                Text.literal("Previous"), b -> { page--; refresh(); }));
        if (page + 1 < pageCount) addDrawableChild(new ButtonWidget(left + 110, top + 260, 82, 20,
                Text.literal("Next"), b -> { page++; refresh(); }));

        addDrawableChild(new ButtonWidget(left + 18, top + 336, 112, 22,
                Text.literal(confirmClear ? "Confirm clear?" : "Clear all"), b -> {
            if (confirmClear) {
                boolean cleared = store.clear();
                status = cleared ? "Observations cleared" : "Could not clear observations";
                confirmClear = false;
                page = 0;
                refresh();
            } else {
                confirmClear = true;
                b.setMessage(Text.literal("Confirm clear?"));
            }
        }));
        addDrawableChild(new ButtonWidget(left + panelWidth - 100, top + 336, 82, 22,
                Text.literal("Back"), b -> close()));
    }

    private void addObservation() {
        try {
            int x = Integer.parseInt(chunkX.getText().trim());
            int z = Integer.parseInt(chunkZ.getText().trim());
            boolean added = store.addManual(selected, x, z);
            status = added ? "Added as UNVERIFIED" : "Not added: duplicate, invalid or storage is read-only";
            confirmClear = false;
            refresh();
        } catch (NumberFormatException exception) {
            status = "Enter valid integer chunk coordinates";
        }
    }

    private void refresh() {
        String x = chunkX == null ? "" : chunkX.getText();
        String z = chunkZ == null ? "" : chunkZ.getText();
        clearChildren();
        init();
        chunkX.setText(x);
        chunkZ.setText(z);
    }

    private static String label(SeedObservationStore119.StructureType type) {
        switch (type) {
            case IGLOO: return "Igloo";
            case DESERT_PYRAMID: return "Desert pyramid";
            case JUNGLE_TEMPLE: return "Jungle temple";
            case SWAMP_HUT: return "Swamp hut";
            case SHIPWRECK: return "Shipwreck";
            case PILLAGER_OUTPOST: return "Pillager outpost";
            case OCEAN_MONUMENT: return "Ocean monument";
            default: return type.name();
        }
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        int panelWidth = Math.min(500, width - 24);
        int left = (width - panelWidth) / 2;
        int top = Math.max(12, (height - 370) / 2);
        fill(matrices, left, top, left + panelWidth, top + 370, 0xF0111118);
        fill(matrices, left, top, left + panelWidth, top + 3, 0xFFFF304F);
        super.render(matrices, mouseX, mouseY, delta);
        textRenderer.drawWithShadow(matrices, "SEED ANALYSIS  /  " + SeedObservationStore119.GAME_VERSION,
                left + 18, top + 16, 0xFFFFFFFF);
        textRenderer.drawWithShadow(matrices, "World: " + store.dimension(), left + 18, top + 37, 0xFFB8B8C0);
        textRenderer.drawWithShadow(matrices, "Structure observations • chunk X / chunk Z",
                left + 18, top + 53, 0xFFB8B8C0);
        textRenderer.drawWithShadow(matrices, store.isReadOnly()
                        ? "STORAGE READ-ONLY — incompatible or damaged file"
                        : "Entries: " + store.size() + " / 4096",
                left + 18, top + 130, store.isReadOnly() ? 0xFFFF6B6B : 0xFF9CCC65);

        List<SeedObservationStore119.Observation> entries = store.observations();
        int pageCount = Math.max(1, (entries.size() + 4) / 5);
        page = Math.min(page, pageCount - 1);
        int start = page * 5;
        int end = Math.min(entries.size(), start + 5);
        if (entries.isEmpty()) textRenderer.drawWithShadow(matrices, "No observations yet.",
                left + 18, top + 158, 0xFFE0E0E0);
        for (int i = start; i < end; i++) {
            SeedObservationStore119.Observation entry = entries.get(i);
            String source = entry.source() == SeedObservationStore119.Source.CLIENT_OBSERVED ? "AUTO" : "MANUAL";
            String line = source + " · " + label(entry.structure()) + " [" + entry.chunkX() + ", " + entry.chunkZ() + "] · " + entry.confidence();
            textRenderer.drawWithShadow(matrices, line, left + 18, top + 157 + (i - start) * 22, 0xFFE2E2E8);
        }
        if (entries.size() > 5) textRenderer.drawWithShadow(matrices, "Page " + (page + 1) + " / " + pageCount,
                left + 205, top + 266, 0xFFB8B8C0);
        if (!status.isEmpty()) textRenderer.drawWithShadow(matrices, status, left + 18, top + 292, 0xFFFFD166);
        textRenderer.drawWithShadow(matrices, "Local only • no seed is calculated at this stage",
                left + 18, top + 310, 0xFF85858F);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
