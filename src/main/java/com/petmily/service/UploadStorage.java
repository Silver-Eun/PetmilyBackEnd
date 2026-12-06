package com.petmily.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.Locale;
import java.util.Set;

public final class UploadStorage {
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "gif", "webp");

    private UploadStorage() { }

    public static Path directory() {
        String configured = System.getenv("PETMILY_UPLOAD_DIR");
        if (configured == null || configured.isBlank()) {
            configured = Path.of(System.getProperty("java.io.tmpdir"), "petmily-upload").toString();
        }
        Path directory = Path.of(configured).toAbsolutePath().normalize();
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create upload directory", e);
        }
        return directory;
    }

    public static String safeFilename(MultipartFile file) {
        String original = file.getOriginalFilename();
        if (original == null || original.isBlank()) throw new IllegalArgumentException("Missing upload filename");
        String basename = original.replace('\\', '/');
        basename = basename.substring(basename.lastIndexOf('/') + 1);
        int dot = basename.lastIndexOf('.');
        if (dot <= 0 || dot == basename.length() - 1) throw new IllegalArgumentException("Unsupported image filename");
        String extension = basename.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) throw new IllegalArgumentException("Unsupported image type");
        String name = basename.substring(0, dot).replaceAll("[^A-Za-z0-9가-힣._-]", "_");
        if (name.isBlank() || name.equals(".") || name.equals("..")) name = "upload";
        return name + "." + extension;
    }
}
