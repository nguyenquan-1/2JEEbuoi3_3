package com.example.quanlysp.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.*;
import java.util.UUID;

@Service
public class StorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    public Path uploadPath() {
        return Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String saveImage(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) return null;

        String original = StringUtils.cleanPath(file.getOriginalFilename() == null ? "" : file.getOriginalFilename());

        // theo đề: tên hình ảnh không quá 200 kí tự
        if (original.length() > 200) {
            throw new IllegalArgumentException("Tên hình ảnh không quá 200 kí tự");
        }

        // chặn file không phải ảnh
        String lower = original.toLowerCase();
        boolean ok = lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg")
                || lower.endsWith(".gif") || lower.endsWith(".webp");
        if (!ok) throw new IllegalArgumentException("Chỉ cho phép file ảnh (png/jpg/jpeg/gif/webp)");

        Files.createDirectories(uploadPath());

        // chống trùng tên
        String stored = UUID.randomUUID() + "_" + original;
        Files.copy(file.getInputStream(), uploadPath().resolve(stored), StandardCopyOption.REPLACE_EXISTING);

        return stored;
    }

    public void deleteIfExists(String fileName) {
        try {
            if (fileName == null || fileName.isBlank()) return;
            Files.deleteIfExists(uploadPath().resolve(fileName));
        } catch (Exception ignored) {}
    }
}

