package com.addon.eventplatform.service;

import com.addon.eventplatform.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

/** Stores uploaded images on local disk. File name and extension are generated (never trusted from the client). */
@Service
@Slf4j
public class FileStorageService {
    private static final Map<String, String> ALLOWED = Map.of(
            "image/png", "png", "image/jpeg", "jpg", "image/gif", "gif", "image/webp", "webp");

    private final Path root;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
        try { Files.createDirectories(root); } catch (IOException e) { log.warn("Could not create upload dir {}", root, e); }
    }

    public Path getRoot() { return root; }

    /** @return relative path such as "events/uuid.png", or null when no file was uploaded */
    public String store(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) return null;
        String ext = ALLOWED.get(file.getContentType());
        if (ext == null) throw new BusinessException("Only PNG, JPG, GIF or WEBP images are allowed.");
        try (InputStream in = file.getInputStream()) {
            Path dir = root.resolve(folder).normalize();
            Files.createDirectories(dir);
            String name = UUID.randomUUID() + "." + ext;
            Files.copy(in, dir.resolve(name));
            log.debug("Stored upload {}/{}", folder, name);
            return folder + "/" + name;
        } catch (IOException e) {
            log.error("Could not store upload", e);
            throw new BusinessException("The file could not be saved. Please try again.");
        }
    }

    public void deleteQuietly(String relativePath) {
        if (relativePath == null || relativePath.isBlank()) return;
        try {
            Path p = root.resolve(relativePath).normalize();
            if (p.startsWith(root)) Files.deleteIfExists(p);
        } catch (IOException e) {
            log.warn("Could not delete {}", relativePath, e);
        }
    }
}
