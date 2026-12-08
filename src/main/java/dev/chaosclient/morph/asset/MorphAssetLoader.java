package dev.chaosclient.morph.asset;

import dev.chaosclient.morph.animation.BedrockAnimationLoader;
import dev.chaosclient.morph.geometry.BedrockGeometry;
import dev.chaosclient.morph.geometry.BedrockGeometryLoader;
import dev.chaosclient.morph.geometry.MorphModel;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Imports self-contained morph packs from a directory or ZIP archive.
 *
 * The importer deliberately extracts into a managed directory and rejects
 * path traversal, symbolic links and oversized archives before loading data.
 */
public final class MorphAssetLoader {
    private static final int MAX_ARCHIVE_ENTRIES = 256;
    private static final long MAX_UNPACKED_BYTES = 64L * 1024 * 1024;
    private static final long MAX_GEOMETRY_FILE_BYTES = 8L * 1024 * 1024;
    private static final long MAX_TEXTURE_FILE_BYTES = 16L * 1024 * 1024;
    private static final byte[] PNG_SIGNATURE = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    private MorphAssetLoader() {
    }

    public static MorphModel importFolder(Path source, Path morphRoot, String modelId) throws IOException {
        Path input = source.toAbsolutePath().normalize();
        if (!Files.isDirectory(input, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Selected source is not a directory");
        }

        Path destination = createDestination(morphRoot, modelId);
        long totalBytes = 0;
        int entries = 0;
        try {
            try (var files = Files.walk(input)) {
                var iterator = files.iterator();
                while (iterator.hasNext()) {
                    Path file = iterator.next();
                    if (Files.isSymbolicLink(file)) {
                        throw new IOException("Symbolic links are not allowed in morph packs");
                    }
                    Path relative = input.relativize(file);
                    Path target = destination.resolve(relative).normalize();
                    ensureInside(destination, target);
                    if (Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS)) {
                        Files.createDirectories(target);
                    } else if (Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) {
                        if (++entries > MAX_ARCHIVE_ENTRIES) {
                            throw new IOException("Morph folder contains too many files");
                        }
                        long size = Files.size(file);
                        totalBytes += size;
                        if (totalBytes > MAX_UNPACKED_BYTES) {
                            throw new IOException("Morph folder exceeds the 64 MB import limit");
                        }
                        if (size > MAX_TEXTURE_FILE_BYTES && isPng(file)) {
                            throw new IOException("Texture exceeds the 16 MB import limit");
                        }
                        if (size > MAX_GEOMETRY_FILE_BYTES && isGeometry(file)) {
                            throw new IOException("Geometry JSON exceeds the 8 MB import limit");
                        }
                        Files.createDirectories(target.getParent());
                        Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                    }
                }
            }
            return load(destination, modelId);
        } catch (IOException | RuntimeException exception) {
            deleteTree(destination);
            throw exception;
        }
    }

    public static MorphModel importZip(Path archive, Path morphRoot, String modelId) throws IOException {
        Path zip = archive.toAbsolutePath().normalize();
        if (!Files.isRegularFile(zip)) throw new IOException("Selected ZIP archive does not exist");

        Path destination = createDestination(morphRoot, modelId);
        long totalBytes = 0;
        int entries = 0;
        try (InputStream fileInput = Files.newInputStream(zip);
             ZipInputStream input = new ZipInputStream(fileInput)) {
            ZipEntry entry;
            while ((entry = input.getNextEntry()) != null) {
                if (++entries > MAX_ARCHIVE_ENTRIES) {
                    throw new IOException("Morph archive contains too many files");
                }

                String entryName = entry.getName().replace('\\', '/');
                if (entryName.startsWith("/") || entryName.matches("^[A-Za-z]:.*")) {
                    throw new IOException("Absolute paths are not allowed in morph archives");
                }

                Path relative = Path.of(entryName).normalize();
                if (relative.isAbsolute() || relative.startsWith("..")) {
                    throw new IOException("Archive contains an unsafe path: " + entryName);
                }

                Path target = destination.resolve(relative).normalize();
                ensureInside(destination, target);
                if (entry.isDirectory()) {
                    Files.createDirectories(target);
                    continue;
                }

                Files.createDirectories(target.getParent());
                long written = 0;
                try (var output = Files.newOutputStream(target)) {
                    byte[] buffer = new byte[8192];
                    int read;
                    while ((read = input.read(buffer)) != -1) {
                        written += read;
                        totalBytes += read;
                        if (totalBytes > MAX_UNPACKED_BYTES) {
                            throw new IOException("Morph archive exceeds the 64 MB unpacked limit");
                        }
                        if (written > MAX_TEXTURE_FILE_BYTES && isPng(target)) {
                            throw new IOException("Texture exceeds the 16 MB import limit");
                        }
                        if (written > MAX_GEOMETRY_FILE_BYTES && isGeometry(target)) {
                            throw new IOException("Geometry JSON exceeds the 8 MB import limit");
                        }
                        output.write(buffer, 0, read);
                    }
                }
                input.closeEntry();
            }
            return load(destination, modelId);
        } catch (IOException | RuntimeException exception) {
            deleteTree(destination);
            throw exception;
        }
    }

    public static MorphModel load(Path directory, String modelId) throws IOException {
        Path root = directory.toAbsolutePath().normalize();
        if (Files.isSymbolicLink(root) || !Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Morph directory does not exist or is a symbolic link");
        }

        String mobTypeId = null;
        Path metadata;
        try (var files = Files.walk(root)) {
            metadata = files.filter(file -> Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
                    .filter(file -> file.getFileName().toString().equalsIgnoreCase("morph.json"))
                    .sorted()
                    .findFirst().orElse(null);
        }
        if (metadata != null) {
            if (Files.size(metadata) > 65_536) throw new IOException("morph.json exceeds the 64 KB metadata limit");
            try (var reader = Files.newBufferedReader(metadata)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (!parsed.isJsonObject()) throw new IOException("morph.json must contain a JSON object");
                JsonElement entity = parsed.getAsJsonObject().get("entity");
                if (entity != null) {
                    if (!entity.isJsonPrimitive() || !entity.getAsJsonPrimitive().isString()) {
                        throw new IOException("morph.json entity must be a namespaced entity ID string");
                    }
                    mobTypeId = entity.getAsString().trim();
                    if (!mobTypeId.matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) {
                        throw new IOException("Invalid entity identifier in morph.json: " + mobTypeId);
                    }
                }
            } catch (RuntimeException exception) {
                throw new IOException("Invalid morph.json metadata", exception);
            }
        }

        List<Path> geometryFiles;
        long totalBytes = 0;
        int fileCount = 0;
        try (var files = Files.walk(root)) {
            List<Path> allFiles = files.toList();
            for (Path file : allFiles) {
                if (Files.isSymbolicLink(file)) {
                    throw new IOException("Symbolic links are not allowed in morph libraries");
                }
                if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) continue;
                if (++fileCount > MAX_ARCHIVE_ENTRIES) {
                    throw new IOException("Morph pack contains too many files");
                }
                long size = Files.size(file);
                totalBytes += size;
                if (totalBytes > MAX_UNPACKED_BYTES) {
                    throw new IOException("Morph pack exceeds the 64 MB library limit");
                }
                if (isGeometry(file) && size > MAX_GEOMETRY_FILE_BYTES) {
                    throw new IOException("Geometry JSON exceeds the 8 MB import limit: " + file.getFileName());
                }
                if (isPng(file) && size > MAX_TEXTURE_FILE_BYTES) {
                    throw new IOException("Texture exceeds the 16 MB import limit: " + file.getFileName());
                }
            }
            geometryFiles = allFiles.stream()
                    .filter(file -> Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
                    .filter(MorphAssetLoader::isGeometry)
                    .sorted()
                    .toList();
        }
        if (geometryFiles.isEmpty() && mobTypeId == null) {
            throw new IOException("No Bedrock geometry JSON found. Expected a *.geo.json file or morph.json entity.");
        }

        List<BedrockGeometry> geometries = new ArrayList<>();
        for (Path file : geometryFiles) {
            if (Files.size(file) > MAX_GEOMETRY_FILE_BYTES) {
                throw new IOException("Geometry JSON exceeds the 8 MB import limit: " + file.getFileName());
            }
            try {
                geometries.addAll(BedrockGeometryLoader.load(file));
            } catch (RuntimeException exception) {
                throw new IOException("Invalid Bedrock geometry file: " + file.getFileName(), exception);
            }
        }

        Path texture;
        try (var files = Files.walk(root)) {
            texture = files.filter(Files::isRegularFile)
                    .filter(MorphAssetLoader::isPng)
                    .sorted()
                    .findFirst().orElse(null);
        }
        if (texture != null) validatePng(texture);

        List<Path> animationFiles;
        try (var files = Files.walk(root)) {
            animationFiles = files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".animation.json"))
                    .sorted()
                    .toList();
        }
        Path animation = animationFiles.isEmpty() ? null : animationFiles.getFirst();

        List<BedrockAnimationLoader.Clip> animationClips = new ArrayList<>();
        java.util.Set<String> animationIds = new java.util.HashSet<>();
        for (Path animationFile : animationFiles) {
            try {
                for (BedrockAnimationLoader.Clip clip : BedrockAnimationLoader.load(animationFile)) {
                    if (!animationIds.add(clip.id())) {
                        throw new IOException("Duplicate animation identifier: " + clip.id());
                    }
                    animationClips.add(clip);
                }
            } catch (RuntimeException exception) {
                throw new IOException("Invalid Bedrock animation file: " + animationFile.getFileName(), exception);
            }
        }

        return new MorphModel(modelId, root, texture, animation, geometries, animationClips, mobTypeId);
    }

    private static Path createDestination(Path morphRoot, String modelId) throws IOException {
        if (modelId == null || !modelId.matches("[A-Za-z0-9._-]{1,48}")
                || modelId.equals(".") || modelId.equals("..")) {
            throw new IOException("Model ID may contain only letters, digits, dot, underscore and hyphen");
        }
        Path root = morphRoot.toAbsolutePath().normalize();
        Files.createDirectories(root);
        Path destination = root.resolve(modelId).normalize();
        ensureInside(root, destination);
        if (Files.exists(destination)) throw new IOException("A morph named '" + modelId + "' already exists");
        Files.createDirectories(destination);
        return destination;
    }

    private static void ensureInside(Path root, Path target) throws IOException {
        if (!target.normalize().startsWith(root.normalize())) {
            throw new IOException("Morph asset path escapes its destination");
        }
    }

    private static boolean isGeometry(Path path) {
        String name = path.getFileName().toString().toLowerCase(Locale.ROOT);
        return name.endsWith(".geo.json");
    }

    private static boolean isPng(Path path) {
        return path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png");
    }

    private static void validatePng(Path path) throws IOException {
        if (Files.size(path) < PNG_SIGNATURE.length) throw new IOException("Texture is not a valid PNG: " + path.getFileName());
        try (InputStream input = Files.newInputStream(path)) {
            for (byte expected : PNG_SIGNATURE) {
                if (input.read() != (expected & 0xFF)) {
                    throw new IOException("Texture is not a valid PNG: " + path.getFileName());
                }
            }
        }
    }

    private static void deleteTree(Path root) {
        if (root == null || !Files.exists(root)) return;
        try (var files = Files.walk(root)) {
            files.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}
