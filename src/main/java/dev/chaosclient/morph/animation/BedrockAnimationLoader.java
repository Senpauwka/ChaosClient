package dev.chaosclient.morph.animation;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses the data-driven Bedrock animation subset used by player morphs.
 * Numeric vector keyframes are supported; Molang expressions are rejected
 * rather than silently producing misleading animation.
 */
public final class BedrockAnimationLoader {
    private BedrockAnimationLoader() {}

    public static List<Clip> load(Path path) throws IOException {
        try (Reader reader = Files.newBufferedReader(path)) {
            return parse(JsonParser.parseReader(reader));
        }
    }

    public static List<Clip> parse(JsonElement root) {
        if (root == null || !root.isJsonObject()) {
            throw new IllegalArgumentException("Animation root must be a JSON object");
        }
        JsonObject animations = root.getAsJsonObject().getAsJsonObject("animations");
        if (animations == null || animations.isEmpty()) {
            throw new IllegalArgumentException("Missing non-empty animations object");
        }
        List<Clip> clips = new ArrayList<>();
        for (Map.Entry<String, JsonElement> entry : animations.entrySet()) {
            if (!entry.getValue().isJsonObject()) continue;
            clips.add(parseClip(entry.getKey(), entry.getValue().getAsJsonObject()));
        }
        if (clips.isEmpty()) throw new IllegalArgumentException("No valid animation clips found");
        return List.copyOf(clips);
    }

    private static Clip parseClip(String id, JsonObject source) {
        float length = number(source, "animation_length", -1);
        if (length < 0 || length > 3600) throw new IllegalArgumentException("Invalid animation length in " + id);
        boolean loop = loop(source.get("loop"));
        Map<String, BoneTrack> bones = new LinkedHashMap<>();
        JsonObject sourceBones = source.getAsJsonObject("bones");
        if (sourceBones != null) {
            for (Map.Entry<String, JsonElement> entry : sourceBones.entrySet()) {
                if (!entry.getValue().isJsonObject()) continue;
                JsonObject bone = entry.getValue().getAsJsonObject();
                Channel rotation = channel(bone.get("rotation"));
                Channel position = channel(bone.get("position"));
                Channel scale = channel(bone.get("scale"));
                if (rotation != null || position != null || scale != null) {
                    bones.put(entry.getKey(), new BoneTrack(rotation, position, scale));
                }
            }
        }
        if (length < 0) {
            length = bones.values().stream()
                    .flatMap(track -> java.util.stream.Stream.of(track.rotation(), track.position(), track.scale()))
                    .filter(java.util.Objects::nonNull)
                    .flatMap(channel -> channel.keyframes().stream())
                    .map(Keyframe::time)
                    .max(Float::compare)
                    .orElse(0.0f);
        }
        return new Clip(id, length, loop, Map.copyOf(bones));
    }

    private static boolean loop(JsonElement value) {
        if (value == null) return false;
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) return value.getAsBoolean();
        if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            String mode = value.getAsString();
            return mode.equals("loop");
        }
        return false;
    }

    private static Channel channel(JsonElement source) {
        if (source == null) return null;
        List<Keyframe> frames = new ArrayList<>();
        if (source.isJsonArray()) {
            frames.add(new Keyframe(0, vector(source), false));
        } else if (source.isJsonObject()) {
            JsonObject keyed = source.getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : keyed.entrySet()) {
                float time;
                try {
                    time = Float.parseFloat(entry.getKey());
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("Invalid animation keyframe time: " + entry.getKey(), exception);
                }
                if (!Float.isFinite(time) || time < 0) throw new IllegalArgumentException("Animation keyframe time must be finite and non-negative");
                JsonElement frameValue = entry.getValue();
                Interpolation interpolation = Interpolation.LINEAR;
                if (frameValue.isJsonObject()) {
                    JsonObject frame = frameValue.getAsJsonObject();
                    JsonElement post = frame.get("post");
                    JsonElement pre = frame.get("pre");
                    frameValue = post != null ? post : pre;
                    JsonElement mode = frame.get("lerp_mode");
                    if (mode != null && mode.isJsonPrimitive()) {
                        String interpolation = mode.getAsString();
                        interpolation = switch (mode.getAsString()) {
                            case "linear" -> Interpolation.LINEAR;
                            case "step" -> Interpolation.STEP;
                            case "catmullrom" -> Interpolation.CATMULLROM;
                            default -> throw new IllegalArgumentException(
                                    "Unsupported Bedrock animation interpolation: " + mode.getAsString());
                        };
                    }
                }
                if (frameValue == null || !frameValue.isJsonArray()) {
                    throw new IllegalArgumentException("Only numeric vector animation keyframes are supported");
                }
                frames.add(new Keyframe(time, vector(frameValue), interpolation));
            }
        } else {
            throw new IllegalArgumentException("Animation channel must be a vector or keyframe object");
        }
        if (frames.isEmpty()) return null;
        frames.sort(Comparator.comparingDouble(Keyframe::time));
        for (int i = 1; i < frames.size(); i++) {
            if (frames.get(i - 1).time() == frames.get(i).time()) {
                throw new IllegalArgumentException("Duplicate animation keyframe time: " + frames.get(i).time());
            }
        }
        return new Channel(List.copyOf(frames));
    }

    private static Vec3 vector(JsonElement source) {
        if (!source.isJsonArray() || source.getAsJsonArray().size() != 3) {
            throw new IllegalArgumentException("Animation vector must contain exactly three numbers");
        }
        JsonArray values = source.getAsJsonArray();
        return new Vec3(finite(values.get(0)), finite(values.get(1)), finite(values.get(2)));
    }

    private static float number(JsonObject object, String key, float fallback) {
        JsonElement value = object.get(key);
        return value == null ? fallback : finite(value);
    }

    private static float finite(JsonElement value) {
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("Animation value must be numeric");
        }
        float number = value.getAsFloat();
        if (!Float.isFinite(number)) throw new IllegalArgumentException("Animation value must be finite");
        return number;
    }

    public record Vec3(float x, float y, float z) {
        public static final Vec3 ZERO = new Vec3(0, 0, 0);
        public static final Vec3 ONE = new Vec3(1, 1, 1);

        static Vec3 lerp(Vec3 a, Vec3 b, float t) {
            return new Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t);
        }

        static Vec3 catmullRom(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, float t) {
            float t2 = t * t;
            float t3 = t2 * t;
            return new Vec3(
                    catmull(p0.x, p1.x, p2.x, p3.x, t, t2, t3),
                    catmull(p0.y, p1.y, p2.y, p3.y, t, t2, t3),
                    catmull(p0.z, p1.z, p2.z, p3.z, t, t2, t3));
        }

        private static float catmull(float p0, float p1, float p2, float p3,
                                     float t, float t2, float t3) {
            return 0.5f * (2 * p1 + (-p0 + p2) * t
                    + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t2
                    + (-p0 + 3 * p1 - 3 * p2 + p3) * t3);
        }
    }

    public enum Interpolation { LINEAR, STEP, CATMULLROM }

    public record Keyframe(float time, Vec3 value, Interpolation interpolation) {}

    public record Channel(List<Keyframe> keyframes) {
        public Channel { keyframes = List.copyOf(keyframes); }

        public Vec3 sample(float time, Vec3 fallback) {
            if (keyframes.isEmpty()) return fallback;
            Keyframe first = keyframes.getFirst();
            if (time <= first.time()) return first.value();
            for (int i = 1; i < keyframes.size(); i++) {
                Keyframe next = keyframes.get(i);
                Keyframe previous = keyframes.get(i - 1);
                if (time <= next.time()) {
                    if (time == next.time()) return next.value();
                    float amount = (time - previous.time()) / (next.time() - previous.time());
                    if (previous.interpolation() == Interpolation.STEP) return previous.value();
                    if (previous.interpolation() == Interpolation.CATMULLROM) {
                        Vec3 before = i >= 2 ? keyframes.get(i - 2).value() : previous.value();
                        Vec3 after = i + 1 < keyframes.size() ? keyframes.get(i + 1).value() : next.value();
                        return Vec3.catmullRom(before, previous.value(), next.value(), after, amount);
                    }
                    return Vec3.lerp(previous.value(), next.value(), amount);
                }
            }
            return keyframes.getLast().value();
        }
    }

    public record BoneTrack(Channel rotation, Channel position, Channel scale) {
        public Pose sample(float time) {
            return new Pose(
                    rotation == null ? Vec3.ZERO : rotation.sample(time, Vec3.ZERO),
                    position == null ? Vec3.ZERO : position.sample(time, Vec3.ZERO),
                    scale == null ? Vec3.ONE : scale.sample(time, Vec3.ONE)
            );
        }
    }

    public record Pose(Vec3 rotation, Vec3 position, Vec3 scale) {}

    public record Clip(String id, float length, boolean loop, Map<String, BoneTrack> bones) {
        public Clip { bones = Map.copyOf(bones); }

        public float normalizeTime(float elapsedSeconds) {
            if (length <= 0) return 0;
            if (loop) return elapsedSeconds % length;
            return Math.min(Math.max(0, elapsedSeconds), length);
        }

        public Pose sample(String bone, float elapsedSeconds) {
            BoneTrack track = bones.get(bone);
            return track == null ? new Pose(Vec3.ZERO, Vec3.ZERO, Vec3.ONE)
                    : track.sample(normalizeTime(elapsedSeconds));
        }
    }
}
