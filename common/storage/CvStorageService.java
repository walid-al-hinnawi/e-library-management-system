package com.testingSecurity.beCareful.common.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class CvStorageService {

    private static final long MAX_SIZE_BYTES = 5L * 1024L * 1024L;
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".doc", ".docx");

    private final Path storageDir;

    public CvStorageService(@Value("${app.storage.cv-dir:uploads/cv}") String dir) {
        this.storageDir = Paths.get(dir).toAbsolutePath().normalize();
    }

    public String storeCv(MultipartFile file) {
        validate(file);
        try {
            Files.createDirectories(storageDir);
            String safeOriginal = sanitize(file.getOriginalFilename());
            String extension = extractExtension(safeOriginal);
            String baseName = safeOriginal.substring(0, safeOriginal.length() - extension.length());
            String fileName = System.currentTimeMillis() + "-" + UUID.randomUUID() + "-" + baseName + extension;
            Path target = storageDir.resolve(fileName).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to store CV file", ex);
        }
    }

    public Resource loadAsResource(String fileName) {
        try {
            String safeFileName = Paths.get(fileName).getFileName().toString();
            Path filePath = storageDir.resolve(safeFileName).normalize();
            if (!filePath.startsWith(storageDir) || !Files.exists(filePath)) {
                return null;
            }
            return new UrlResource(filePath.toUri());
        } catch (MalformedURLException ex) {
            return null;
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("CV file is required");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("CV file is too large. Max size is 5 MB");
        }

        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        String extension = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_MIME_TYPES.contains(contentType) || !ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Only PDF, DOC, DOCX files are allowed");
        }
    }

    private String sanitize(String originalFilename) {
        String fallback = "cv";
        if (originalFilename == null || originalFilename.isBlank()) {
            return fallback + ".pdf";
        }
        String name = originalFilename.replace("\\", "_").replace("/", "_").trim();
        name = name.replaceAll("[^a-zA-Z0-9._-]", "_");
        return name.isBlank() ? fallback + ".pdf" : name;
    }

    private String extractExtension(String name) {
        if (name == null) return "";
        int idx = name.lastIndexOf('.');
        if (idx < 0 || idx == name.length() - 1) {
            return "";
        }
        return name.substring(idx).toLowerCase(Locale.ROOT);
    }
}
