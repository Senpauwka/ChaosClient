package dev.chaosclient.morph.geometry;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BedrockGeometryLoaderTest {
    @Test
    void parsesGeometryBonesCubesAndBoxUv() {
        var root = JsonParser.parseString("""
                {
                  "minecraft:geometry": [{
                    "description": {
                      "identifier": "geometry.chaos_test",
                      "texture_width": 128,
                      "texture_height": 64,
                      "visible_bounds_offset": [0, 1.5, 0]
                    },
                    "bones": [{
                      "name": "root",
                      "pivot": [0, 8, 0],
                      "cubes": [{
                        "origin": [-2, 0, -2],
                        "size": [4, 8, 4],
                        "uv": [0, 0],
                        "uv_size": [16, 16]
                      }]
                    }]
                  }]
                }
                """);

        var geometry = BedrockGeometryLoader.parse(root).getFirst();

        assertEquals("geometry.chaos_test", geometry.identifier());
        assertEquals(128, geometry.textureWidth());
        assertEquals(64, geometry.textureHeight());
        assertEquals(1.5f, geometry.visibleBoundsOffsetY(), 0.0001f);
        assertEquals("root", geometry.bones().getFirst().name());
        assertEquals(8, geometry.bones().getFirst().pivot().y(), 0.0001f);
        var cube = geometry.bones().getFirst().cubes().getFirst();
        assertEquals(4, cube.size().x(), 0.0001f);
        assertEquals(16, cube.faceUv().get("box").width(), 0.0001f);
    }

    @Test
    void parsesPerFaceUvAndRotation() {
        var root = JsonParser.parseString("""
                {
                  "minecraft:geometry": [{
                    "description": {"identifier": "geometry.faces"},
                    "bones": [{
                      "name": "root",
                      "cubes": [{
                        "origin": [0, 0, 0],
                        "size": [4, 4, 4],
                        "uv": {
                          "north": {"uv": [1, 2], "uv_size": [3, 4], "rotation": 90},
                          "south": {"uv": [5, 6], "uv_size": [7, 8]}
                        }
                      }]
                    }]
                  }]
                }
                """);

        var cube = BedrockGeometryLoader.parse(root).getFirst().bones().getFirst().cubes().getFirst();

        assertEquals(1, cube.faceUv().get("north").u(), 0.0001f);
        assertEquals(4, cube.faceUv().get("north").height(), 0.0001f);
        assertEquals(90, cube.faceUv().get("north").rotation());
        assertEquals(5, cube.faceUv().get("south").u(), 0.0001f);
    }

    @Test
    void rejectsMissingGeometryDefinitions() {
        assertThrows(IllegalArgumentException.class,
                () -> BedrockGeometryLoader.parse(JsonParser.parseString("{}")));
    }

    @Test
    void rejectsDuplicateBoneNames() {
        assertInvalidGeometry("""
                {"name":"root"},
                {"name":"root"}
                """);
    }

    @Test
    void rejectsMissingBoneParent() {
        assertInvalidGeometry("""
                {"name":"root","parent":"missing"}
                """);
    }

    @Test
    void rejectsBoneParentCycles() {
        assertInvalidGeometry("""
                {"name":"first","parent":"second"},
                {"name":"second","parent":"first"}
                """);
    }

    @Test
    void rejectsNonPositiveCubeDimensions() {
        assertInvalidGeometry("""
                {"name":"root","cubes":[{"origin":[0,0,0],"size":[4,0,4]}]}
                """);
    }

    @Test
    void rejectsNonFiniteGeometryNumbers() {
        assertInvalidGeometry("""
                {"name":"root","pivot":[0,NaN,0]}
                """);
    }

    @Test
    void rejectsUnsupportedUvRotation() {
        assertInvalidGeometry("""
                {"name":"root","cubes":[{"origin":[0,0,0],"size":[2,2,2],
                  "uv":{"north":{"uv":[0,0],"uv_size":[2,2],"rotation":45}}}]}
                """);
    }

    private static void assertInvalidGeometry(String bones) {
        String json = """
                {"minecraft:geometry":[{
                  "description":{"identifier":"geometry.invalid"},
                  "bones":[%s]
                }]}
                """.formatted(bones);
        assertThrows(IllegalArgumentException.class,
                () -> BedrockGeometryLoader.parse(JsonParser.parseString(json)));
    }
}
