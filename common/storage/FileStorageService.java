package com.testingSecurity.beCareful.common.storage;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

@Service
public class FileStorageService {

    private static final String BOOK_COVER_PUBLIC_BASE = "/uploads/book-covers/";
    private static final long MAX_COVER_SIZE_BYTES = 5L * 1024L * 1024L;
    private final Path coverStorageDir;

    public FileStorageService() {
        this.coverStorageDir = Paths.get("uploads", "book-covers").toAbsolutePath().normalize();
    }

    public String saveBookCover(String bookId, MultipartFile file) {
        validateCover(file);

        try {
            ensureCoverDirectory();

            String extension = extractExtension(file.getOriginalFilename());
            String fileName = bookId + "-" + System.currentTimeMillis() + "." + extension;
            Path filePath = coverStorageDir.resolve(fileName).normalize();
            if (!filePath.startsWith(coverStorageDir)) {
                throw new IllegalArgumentException("Invalid cover file path.");
            }
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            return BOOK_COVER_PUBLIC_BASE + fileName;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to store book cover. Ensure backend can write to: " + coverStorageDir,
                    e
            );
        }
    }

    private void ensureCoverDirectory() throws IOException {
        if (Files.exists(coverStorageDir) && !Files.isDirectory(coverStorageDir)) {
            // Some repos keep "book-covers" as an empty placeholder file.
            // Convert it to a real directory so uploads can be written.
            if (Files.size(coverStorageDir) == 0L) {
                Files.delete(coverStorageDir);
            } else {
                throw new IOException("Cover storage path exists as a file: " + coverStorageDir);
            }
        }
        Files.createDirectories(coverStorageDir);
    }

    private void validateCover(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cover image file is required.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            throw new IllegalArgumentException("Invalid cover image type.");
        }
        if (file.getSize() > MAX_COVER_SIZE_BYTES) {
            throw new IllegalArgumentException("Cover image is too large. Max size is 5 MB.");
        }
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "png";
        }
        String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT).trim();
        if (ext.isBlank()) return "png";
        if (!ext.matches("^[a-z0-9]+$")) {
            throw new IllegalArgumentException("Invalid image file extension.");
        }
        return ext;
    }
}
