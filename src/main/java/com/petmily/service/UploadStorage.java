package com.petmily.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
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
            throw new IllegalStateException("업로드 폴더를 만들지 못했습니다.", e);
        }
        return directory;
    }

    public static String safeFilename(MultipartFile file) {
        String original = file.getOriginalFilename();
        if (original == null || original.isBlank()) throw new IllegalArgumentException("업로드 파일 이름이 없습니다.");
        String basename = original.replace('\\', '/');
        basename = basename.substring(basename.lastIndexOf('/') + 1);
        int dot = basename.lastIndexOf('.');
        if (dot <= 0 || dot == basename.length() - 1) throw new IllegalArgumentException("지원하지 않는 이미지 파일 이름입니다.");

        String extension = basename.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED_EXTENSIONS.contains(extension)) throw new IllegalArgumentException("지원하지 않는 이미지 형식입니다.");

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new IllegalArgumentException("업로드한 이미지 파일을 읽지 못했습니다.", e);
        }
        if (!hasImageSignature(extension, content)) throw new IllegalArgumentException("파일 내용이 지원되는 이미지 형식과 일치하지 않습니다.");

        String name = basename.substring(0, dot).replaceAll("[^A-Za-z0-9가-힣._-]", "_");
        if (name.isBlank() || name.equals(".") || name.equals("..")) name = "upload";
        try {
            String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content), 0, 8);
            return digest + "_" + name + "." + extension;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("파일 검증 기능을 사용할 수 없습니다.", e);
        }
    }

    private static boolean hasImageSignature(String extension, byte[] content) {
        return switch (extension) {
            case "jpg", "jpeg" -> content.length >= 3
                    && (content[0] & 0xff) == 0xff && (content[1] & 0xff) == 0xd8 && (content[2] & 0xff) == 0xff;
            case "png" -> content.length >= 8
                    && (content[0] & 0xff) == 0x89 && content[1] == 'P' && content[2] == 'N' && content[3] == 'G'
                    && content[4] == 0x0d && content[5] == 0x0a && content[6] == 0x1a && content[7] == 0x0a;
            case "gif" -> content.length >= 6
                    && content[0] == 'G' && content[1] == 'I' && content[2] == 'F' && content[3] == '8'
                    && (content[4] == '7' || content[4] == '9') && content[5] == 'a';
            case "webp" -> content.length >= 12
                    && content[0] == 'R' && content[1] == 'I' && content[2] == 'F' && content[3] == 'F'
                    && content[8] == 'W' && content[9] == 'E' && content[10] == 'B' && content[11] == 'P';
            default -> false;
        };
    }
}
