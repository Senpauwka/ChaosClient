package dev.chaosclient.morph.render;

import com.mojang.blaze3d.platform.NativeImage;
import dev.chaosclient.morph.geometry.MorphModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class MorphTextureCache {
    private record Entry(Path path, long modified, long size, Identifier texture) {
    }

    private static final Map<String, Entry> TEXTURES = new HashMap<>();
    private static Identifier invisibleTexture;

    private MorphTextureCache() {
    }

    public static Identifier getTexture(MorphModel model, Identifier fallback) {
        Path path = model.texture();
        if (path == null) return fallback;

        try {
            Path normalized = path.toAbsolutePath().normalize();
            long modified = Files.getLastModifiedTime(normalized).toMillis();
            long size = Files.size(normalized);
            Entry cached = TEXTURES.get(model.id());
            if (cached != null && cached.path().equals(normalized)
                    && cached.modified() == modified && cached.size() == size) {
                return cached.texture();
            }
            if (cached != null) {
                Minecraft.getInstance().getTextureManager().release(cached.texture());
            }

            NativeImage image;
            try (InputStream input = Files.newInputStream(normalized)) {
                image = NativeImage.read(input);
            }
            DynamicTexture dynamic = new DynamicTexture(() -> "Chaos Client morph " + model.id(), image);
            Identifier textureId = textureId(model.id());
            Minecraft.getInstance().getTextureManager().register(textureId, dynamic);
            TEXTURES.put(model.id(), new Entry(normalized, modified, size, textureId));
            return textureId;
        } catch (IOException | RuntimeException exception) {
            return fallback;
        }
    }

    public static Identifier getInvisibleTexture() {
        if (invisibleTexture != null) return invisibleTexture;

        NativeImage image = new NativeImage(NativeImage.Format.RGBA, 1, 1, true);
        image.setPixel(0, 0, 0x00000000);
        DynamicTexture dynamic = new DynamicTexture(() -> "Chaos Client invisible avatar", image);
        invisibleTexture = Identifier.fromNamespaceAndPath("chaosclient", "morph/invisible");
        Minecraft.getInstance().getTextureManager().register(invisibleTexture, dynamic);
        return invisibleTexture;
    }

    private static Identifier textureId(String modelId) {
        String safe = modelId.toLowerCase().replaceAll("[^a-z0-9._-]", "_");
        String suffix = Integer.toUnsignedString(modelId.hashCode(), 16);
        return Identifier.fromNamespaceAndPath("chaosclient", "morph/" + safe + "_" + suffix);
    }
}