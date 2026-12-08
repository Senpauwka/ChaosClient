package dev.chaosclient.morph.geometry;

import dev.chaosclient.morph.animation.BedrockAnimationLoader;

import java.nio.file.Path;
import java.util.List;

/** A loaded Bedrock morph pack with geometry, texture and parsed animation clips. */
public record MorphModel(
        String id,
        Path source,
        Path texture,
        Path animation,
        List<BedrockGeometry> geometries,
        List<BedrockAnimationLoader.Clip> animationClips,
        String mobTypeId
) {
    public MorphModel {
        geometries = List.copyOf(geometries);
        animationClips = List.copyOf(animationClips);
    }
}
