package dev.chaosclient.morph.geometry;

import java.nio.file.Path;
import java.util.List;

/**
 * A loaded custom morph asset. Texture and animation paths are retained for
 * later renderer/animation stages; loading geometry does not require either.
 */
public record MorphModel(
        String id,
        Path source,
        Path texture,
        Path animation,
        List<BedrockGeometry> geometries
) {
    public MorphModel {
        geometries = List.copyOf(geometries);
    }
}
