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
