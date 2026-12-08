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
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads and validates the stable, commonly used subset of Bedrock geometry.
 * Renderer-specific conversion is deliberately kept outside this class.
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
        validateBoneHierarchy(identifier, bones);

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

    private static void validateBoneHierarchy(String identifier, List<BedrockGeometry.Bone> bones) {
        Map<String, BedrockGeometry.Bone> byName = new HashMap<>();
        for (BedrockGeometry.Bone bone : bones) {
            if (bone.name() == null || bone.name().isBlank()) {
                throw new IllegalArgumentException("Geometry " + identifier + " contains a bone with no name");
            }
            if (byName.putIfAbsent(bone.name(), bone) != null) {
                throw new IllegalArgumentException("Geometry " + identifier + " contains duplicate bone: " + bone.name());
            }
        }

        for (BedrockGeometry.Bone bone : bones) {
            if (bone.parent() != null && !byName.containsKey(bone.parent())) {
                throw new IllegalArgumentException("Bone " + bone.name() + " references missing parent: " + bone.parent());
            }
        }

        Set<String> completed = new HashSet<>();
        for (BedrockGeometry.Bone bone : bones) {
            Set<String> chain = new HashSet<>();
            BedrockGeometry.Bone current = bone;
            while (current != null && current.parent() != null && !completed.contains(current.name())) {
                if (!chain.add(current.name())) {
                    throw new IllegalArgumentException("Geometry " + identifier + " contains a bone-parent cycle at " + current.name());
                }
                current = byName.get(current.parent());
            }
            completed.addAll(chain);
        }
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
                string(bone, "name", ""),
                string(bone, "parent", null),
                vector(bone, "pivot", BedrockGeometry.Vec3.ZERO),
                vector(bone, "rotation", BedrockGeometry.Vec3.ZERO),
                bool(bone, "mirror", false),
                number(bone, "inflate", 0),
                cubes
        );
    }

    private static BedrockGeometry.Cube parseCube(JsonObject cube) {
        BedrockGeometry.Vec3 size = vector(cube, "size", BedrockGeometry.Vec3.ZERO);
        if (size.x() <= 0 || size.y() <= 0 || size.z() <= 0) {
            throw new IllegalArgumentException("Cube dimensions must all be greater than zero");
        }

        JsonElement uvElement = cube.get("uv");
        Map<String, BedrockGeometry.FaceUv> faces = new LinkedHashMap<>();
        if (uvElement != null && uvElement.isJsonArray()) {
            JsonArray boxUv = uvElement.getAsJsonArray();
            JsonArray uvSize = array(cube, "uv_size");
            if (boxUv.size() >= 2 && uvSize != null && uvSize.size() >= 2) {
                faces.put("box", new BedrockGeometry.FaceUv(
                        finite(boxUv.get(0), "box UV u"), finite(boxUv.get(1), "box UV v"),
                        finite(uvSize.get(0), "box UV width"), finite(uvSize.get(1), "box UV height"), 0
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
                int rotation = integer(faceUv, "rotation", 0);
                if (rotation % 90 != 0) {
                    throw new IllegalArgumentException("UV rotation must be a multiple of 90 degrees on face " + face);
                }
                faces.put(face, new BedrockGeometry.FaceUv(
                        finite(facePos.get(0), face + " UV u"), finite(facePos.get(1), face + " UV v"),
                        finite(faceSize.get(0), face + " UV width"), finite(faceSize.get(1), face + " UV height"),
                        rotation
                ));
            }
        }

        return new BedrockGeometry.Cube(
                vector(cube, "origin", BedrockGeometry.Vec3.ZERO),
                size,
                vector(cube, "pivot", BedrockGeometry.Vec3.ZERO),
                vector(cube, "rotation", BedrockGeometry.Vec3.ZERO),
                number(cube, "inflate", 0),
                bool(cube, "mirror", false),
                faces
        );
    }

    private static float finite(JsonElement element, String field) {
        if (element == null || !element.isJsonPrimitive()) {
            throw new IllegalArgumentException(field + " must be a finite number");
        }
        float value;
        try {
            value = element.getAsFloat();
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(field + " must be a finite number", exception);
        }
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException(field + " must be a finite number");
        }
        return value;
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
        if (value == null || !value.isJsonPrimitive()) return fallback;
        try {
            return value.getAsInt();
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException(key + " must be an integer", exception);
        }
    }

    private static float number(JsonObject object, String key, float fallback) {
        JsonElement value = object.get(key);
        return value == null ? fallback : finite(value, key);
    }

    private static BedrockGeometry.Vec3 vector(JsonObject object, String key, BedrockGeometry.Vec3 fallback) {
        JsonElement value = object.get(key);
        if (value == null) return fallback;
        if (!value.isJsonArray() || value.getAsJsonArray().size() < 3) {
            throw new IllegalArgumentException(key + " must be an array of three finite numbers");
        }
        JsonArray array = value.getAsJsonArray();
        return new BedrockGeometry.Vec3(
                finite(array.get(0), key + "[0]"),
                finite(array.get(1), key + "[1]"),
                finite(array.get(2), key + "[2]")
        );
    }
}
