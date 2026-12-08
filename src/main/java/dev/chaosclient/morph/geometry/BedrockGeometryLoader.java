package dev.chaosclient.morph.geometry;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads the stable, commonly used subset of the Bedrock geometry format.
 *
 * Supported in this first pass:
 * - minecraft:geometry arrays and geometry descriptions
 * - bone hierarchy, pivots, rotations and mirror flags
 * - cube origin, size, pivot, rotation and inflate
 * - box UV and per-face UV definitions
 *
 * Animation files and Molang expressions are intentionally handled by a
 * separate layer so malformed animation data cannot invalidate geometry.
 */
public final class BedrockGeometryLoader {
    private BedrockGeometryLoader() {
    }

    public static List<BedrockGeometry> load(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path)) {
            return parse(JsonParser.parseReader(reader));
        }
    }

    public static List<BedrockGeometry> parse(JsonElement root) {
        if (root == null || !root.isJsonObject()) {
            throw new IllegalArgumentException("Bedrock geometry root must be a JSON object");
        }

        JsonArray geometries = root.getAsJsonObject().getAsJsonArray("minecraft:geometry");
        if (geometries == null || geometries.isEmpty()) {
            throw new IllegalArgumentException("Missing non-empty minecraft:geometry array");
        }

        List<BedrockGeometry> result = new ArrayList<>();
        for (JsonElement element : geometries) {
            if (!element.isJsonObject()) continue;
            result.add(parseGeometry(element.getAsJsonObject()));
        }
        if (result.isEmpty()) {
            throw new IllegalArgumentException("No valid geometry definitions were found");
        }
        return List.copyOf(result);
    }

    private static BedrockGeometry parseGeometry(JsonObject geometry) {
        JsonObject description = object(geometry, "description");
        if (description == null) throw new IllegalArgumentException("Geometry is missing its description");
        String identifier = string(description, "identifier", "unknown");
        int textureWidth = integer(description, "texture_width", 64);
        int textureHeight = integer(description, "texture_height", 64);
        if (textureWidth < 1 || textureHeight < 1) {
            throw new IllegalArgumentException("Texture dimensions must be positive for " + identifier);
        }

        JsonArray sourceBones = array(geometry, "bones");
        List<BedrockGeometry.Bone> bones = new ArrayList<>();
        if (sourceBones != null) {
            for (JsonElement element : sourceBones) {
                if (element.isJsonObject()) bones.add(parseBone(element.getAsJsonObject()));
            }
        }
        if (bones.isEmpty()) {
            throw new IllegalArgumentException("Geometry " + identifier + " has no bones");
        }

        return new BedrockGeometry(
                identifier,
                textureWidth,
                textureHeight,
                number(description, "visible_bounds_width", 1.0f),
                number(description, "visible_bounds_height", 1.0f),
                vector(description, "visible_bounds_offset", BedrockGeometry.Vec3.ZERO).y(),
                bones
        );
    }

    private static BedrockGeometry.Bone parseBone(JsonObject bone) {
        List<BedrockGeometry.Cube> cubes = new ArrayList<>();
        JsonArray sourceCubes = array(bone, "cubes");
        if (sourceCubes != null) {
            for (JsonElement element : sourceCubes) {
                if (element.isJsonObject()) cubes.add(parseCube(element.getAsJsonObject()));
            }
        }

        return new BedrockGeometry.Bone(
                string(bone, "name", "unnamed"),
                string(bone, "parent", null),
                vector(bone, "pivot", BedrockGeometry.Vec3.ZERO),
                vector(bone, "rotation", BedrockGeometry.Vec3.ZERO),
                bool(bone, "mirror", false),
                number(bone, "inflate", 0),
                cubes
        );
    }

    private static BedrockGeometry.Cube parseCube(JsonObject cube) {
        JsonElement uvElement = cube.get("uv");
        Map<String, BedrockGeometry.FaceUv> faces = new LinkedHashMap<>();
        if (uvElement != null && uvElement.isJsonArray()) {
            JsonArray boxUv = uvElement.getAsJsonArray();
            JsonArray uvSize = array(cube, "uv_size");
            if (boxUv.size() >= 2 && uvSize != null && uvSize.size() >= 2) {
                faces.put("box", new BedrockGeometry.FaceUv(
                        boxUv.get(0).getAsFloat(), boxUv.get(1).getAsFloat(),
                        uvSize.get(0).getAsFloat(), uvSize.get(1).getAsFloat(), 0
                ));
            }
        } else if (uvElement != null && uvElement.isJsonObject()) {
            JsonObject uv = uvElement.getAsJsonObject();
            for (String face : List.of("north", "south", "east", "west", "up", "down")) {
                JsonElement faceElement = uv.get(face);
                if (faceElement == null || !faceElement.isJsonObject()) continue;
                JsonObject faceUv = faceElement.getAsJsonObject();
                JsonArray facePos = array(faceUv, "uv");
                JsonArray faceSize = array(faceUv, "uv_size");
                if (facePos == null || faceSize == null || facePos.size() < 2 || faceSize.size() < 2) continue;
                faces.put(face, new BedrockGeometry.FaceUv(
                        facePos.get(0).getAsFloat(), facePos.get(1).getAsFloat(),
                        faceSize.get(0).getAsFloat(), faceSize.get(1).getAsFloat(),
                        integer(faceUv, "rotation", 0)
                ));
            }
        }

        return new BedrockGeometry.Cube(
                vector(cube, "origin", BedrockGeometry.Vec3.ZERO),
                vector(cube, "size", BedrockGeometry.Vec3.ZERO),
                vector(cube, "pivot", BedrockGeometry.Vec3.ZERO),
                vector(cube, "rotation", BedrockGeometry.Vec3.ZERO),
                number(cube, "inflate", 0),
                bool(cube, "mirror", false),
                faces
        );
    }

    private static JsonObject object(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : null;
    }

    private static JsonArray array(JsonObject parent, String key) {
        JsonElement value = parent.get(key);
        return value != null && value.isJsonArray() ? value.getAsJsonArray() : null;
    }

    private static String string(JsonObject object, String key, String fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : fallback;
    }

    private static boolean bool(JsonObject object, String key, boolean fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsBoolean() : fallback;
    }

    private static int integer(JsonObject object, String key, int fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsInt() : fallback;
    }

    private static float number(JsonObject object, String key, float fallback) {
        JsonElement value = object.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsFloat() : fallback;
    }

    private static BedrockGeometry.Vec3 vector(JsonObject object, String key, BedrockGeometry.Vec3 fallback) {
        JsonElement value = object.get(key);
        if (value == null || !value.isJsonArray() || value.getAsJsonArray().size() < 3) return fallback;
        JsonArray array = value.getAsJsonArray();
        return new BedrockGeometry.Vec3(array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat());
    }
}
