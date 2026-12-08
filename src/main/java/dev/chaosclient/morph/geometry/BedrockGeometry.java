package dev.chaosclient.morph.geometry;

import java.util.List;
import java.util.Map;

/**
 * Immutable, renderer-independent representation of a Bedrock geometry file.
 * Coordinates are kept in Bedrock model units (16 units per Minecraft block).
 */
public record BedrockGeometry(
        String identifier,
        int textureWidth,
        int textureHeight,
        float visibleBoundsWidth,
        float visibleBoundsHeight,
        float visibleBoundsOffsetY,
        List<Bone> bones
) {
    public BedrockGeometry {
        bones = List.copyOf(bones);
    }

    public record Bone(
            String name,
            String parent,
            Vec3 pivot,
            Vec3 rotation,
            boolean mirror,
            float inflate,
            List<Cube> cubes
    ) {
        public Bone {
            cubes = List.copyOf(cubes);
        }
    }

    public record Cube(
            Vec3 origin,
            Vec3 size,
            Vec3 pivot,
            Vec3 rotation,
            float inflate,
            boolean mirror,
            Map<String, FaceUv> faceUv
    ) {
        public Cube {
            faceUv = Map.copyOf(faceUv);
        }
    }

    public record FaceUv(float u, float v, float width, float height, int rotation) {
    }

    public record Vec3(float x, float y, float z) {
        public static final Vec3 ZERO = new Vec3(0, 0, 0);
    }
}
