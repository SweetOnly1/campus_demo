package com.campus.share.service.storage;

import com.campus.share.exception.ApiException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LocalFileStorageService implements FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    @Value("${app.file-storage.local-dir:uploads/items}")
    private String localDir;

    @Value("${app.file-storage.public-base-path:/uploads/items/}")
    private String publicBasePath;

    @Override
    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String originalName = file.getOriginalFilename();
        String extension = extractExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new ApiException("Only image files are supported: jpg, jpeg, png, gif, webp");
        }

        try {
            Path targetDir = resolveStorageDirectory();
            Files.createDirectories(targetDir);
            String storedName = UUID.randomUUID() + extension;
            Path targetFile = targetDir.resolve(storedName);
            Files.copy(file.getInputStream(), targetFile, StandardCopyOption.REPLACE_EXISTING);
            return normalizePublicBasePath(publicBasePath) + storedName;
        } catch (IOException ex) {
            throw new ApiException("Failed to store image: " + ex.getMessage());
        }
    }

    @Override
    public void deleteByUrl(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }
        String basePath = normalizePublicBasePath(publicBasePath);
        if (!fileUrl.startsWith(basePath)) {
            return;
        }
        String fileName = fileUrl.substring(basePath.length());
        if (fileName.isBlank()) {
            return;
        }
        Path target = resolveStorageDirectory().resolve(fileName);
        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // no-op
        }
    }

    private String extractExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            throw new ApiException("Invalid file name");
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    private String normalizePublicBasePath(String path) {
        String normalized = path == null ? "/uploads/items/" : path.trim();
        if (!normalized.startsWith("/")) {
            normalized = "/" + normalized;
        }
        if (!normalized.endsWith("/")) {
            normalized = normalized + "/";
        }
        return normalized;
    }

    private Path resolveStorageDirectory() {
        Path configured = Paths.get(localDir);
        Path primary = configured.toAbsolutePath().normalize();
        if (configured.isAbsolute()) {
            return primary;
        }

        Path parentFallback = Paths.get("").toAbsolutePath().normalize().resolve("..").resolve(configured).normalize();
        if (Files.exists(parentFallback) && !Files.exists(primary)) {
            return parentFallback;
        }
        return primary;
    }
}
