package dev.chaosclient.morph.asset;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class MorphAssetLoaderTest {
    @TempDir
    Path temporaryDirectory;

    private static final String GEOMETRY = """
            {
              "minecraft:geometry": [{
                "description": {"identifier": "geometry.import_test"},
                "bones": [{"name": "root", "cubes": [{
                  "origin": [0, 0, 0], "size": [2, 2, 2], "uv": [0, 0], "uv_size": [4, 4]
                }]}]
              }]
            }
            """;

    @Test
    void importsModelFromFolder() throws IOException {
        Path source = Files.createDirectory(temporaryDirectory.resolve("source"));
        Files.writeString(source.resolve("test.geo.json"), GEOMETRY);

        var model = MorphAssetLoader.importFolder(
                source, temporaryDirectory.resolve("morphs"), "folder_test");

        assertEquals("folder_test", model.id());
        assertEquals(1, model.geometries().size());
        assertTrue(Files.isRegularFile(model.source().resolve("test.geo.json")));
    }

    @Test
    void importsModelFromZip() throws IOException {
        Path archive = temporaryDirectory.resolve("model.zip");
        try (ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(archive))) {
            output.putNextEntry(new ZipEntry("pack/test.geo.json"));
            output.write(GEOMETRY.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            output.closeEntry();
        }

        var model = MorphAssetLoader.importZip(
                archive, temporaryDirectory.resolve("morphs"), "zip_test");

        assertEquals("zip_test", model.id());
        assertEquals(1, model.geometries().size());
        assertTrue(Files.isRegularFile(model.source().resolve("pack/test.geo.json")));
    }

    @Test
    void importsMetadataOnlyVanillaMobMorphs() throws IOException {
        Path source = Files.createDirectory(temporaryDirectory.resolve("pig_source"));
        Files.writeString(source.resolve("morph.json"), """
                {"entity":"minecraft:pig"}
                """);

        var model = MorphAssetLoader.importFolder(
                source, temporaryDirectory.resolve("morphs"), "pig");

        assertEquals("minecraft:pig", model.mobTypeId());
        assertTrue(model.geometries().isEmpty());
    }

    @Test
    void findsMobMetadataInsideWrappedFolder() throws IOException {
        Path wrapper = Files.createDirectory(temporaryDirectory.resolve("wrapped"));
        Path pack = Files.createDirectory(wrapper.resolve("pack"));
        Files.writeString(pack.resolve("morph.json"), """
                {"entity":"minecraft:zombie"}
                """);

        var model = MorphAssetLoader.importFolder(
                wrapper, temporaryDirectory.resolve("morphs"), "wrapped");

        assertEquals("minecraft:zombie", model.mobTypeId());
        assertTrue(model.geometries().isEmpty());
    }

    @Test
    void loadsClipsFromMultipleAnimationFiles() throws IOException {
        Path source = Files.createDirectory(temporaryDirectory.resolve("animated_source"));
        Files.writeString(source.resolve("test.geo.json"), GEOMETRY);
        Path animations = Files.createDirectory(source.resolve("animations"));
        Files.writeString(animations.resolve("idle.animation.json"), """
                {"animations":{"animation.test.idle":{"animation_length":1,
                  "bones":{"root":{"rotation":[0,0,0]}}}}}
                """);
        Files.writeString(animations.resolve("walk.animation.json"), """
                {"animations":{"animation.test.walk":{"animation_length":1,
                  "bones":{"root":{"rotation":[0,10,0]}}}}}
                """);

        var model = MorphAssetLoader.importFolder(
                source, temporaryDirectory.resolve("morphs"), "animated_test");

        assertEquals(2, model.animationClips().size());
        assertTrue(model.animationClips().stream().anyMatch(clip -> clip.id().equals("animation.test.idle")));
        assertTrue(model.animationClips().stream().anyMatch(clip -> clip.id().equals("animation.test.walk")));
    }

    @Test
    void rejectsZipPathTraversalAndCleansPartialImport() throws IOException {
        Path archive = temporaryDirectory.resolve("unsafe.zip");
        try (ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(archive))) {
            output.putNextEntry(new ZipEntry("../outside.geo.json"));
            output.write(GEOMETRY.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            output.closeEntry();
        }

        Path morphRoot = temporaryDirectory.resolve("morphs");
        assertThrows(IOException.class,
                () -> MorphAssetLoader.importZip(archive, morphRoot, "unsafe"));
        assertFalse(Files.exists(temporaryDirectory.resolve("outside.geo.json")));
        assertFalse(Files.exists(morphRoot.resolve("unsafe")));
    }
}
