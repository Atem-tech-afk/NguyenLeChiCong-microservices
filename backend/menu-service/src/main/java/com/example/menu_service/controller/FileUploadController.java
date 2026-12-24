package com.example.menu_service.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Controller xử lý tải lên tệp hình ảnh cho món ăn/đồ uống trong menu-service.
 */
@RestController
@RequestMapping("/api/uploads")
public class FileUploadController {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");
    private static final Path UPLOAD_DIR = Path.of("uploads").toAbsolutePath().normalize();

    /** Kiểm tra hợp lệ, lưu tệp ảnh lên máy chủ và trả về URL truy cập. */
    @PostMapping(value = "/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImage(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request
    ) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Vui lòng chọn file ảnh để tải lên."));
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of("message", "Chỉ hỗ trợ định dạng ảnh (JPG, PNG, WEBP, GIF)."));
        }

        String originalFilename = file.getOriginalFilename();
        String ext = extractAllowedExtension(originalFilename, contentType);
        if (ext == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Đuôi file ảnh không hợp lệ. Chỉ chấp nhận JPG, PNG, WEBP, GIF."));
        }

        try {
            Files.createDirectories(UPLOAD_DIR);
            String filename = UUID.randomUUID() + ext;
            Path targetPath = UPLOAD_DIR.resolve(filename).normalize();
            if (!targetPath.startsWith(UPLOAD_DIR)) {
                return ResponseEntity.badRequest().body(Map.of("message", "Tên file không hợp lệ."));
            }

            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
            String imageUrl = baseUrl + "/uploads/" + filename;
            return ResponseEntity.ok(Map.of(
                    "url", imageUrl,
                    "filename", filename
            ));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Không thể lưu file ảnh: " + e.getMessage()));
        }
    }

    private String extractAllowedExtension(String originalFilename, String contentType) {
        if (originalFilename != null) {
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0) {
                String ext = originalFilename.substring(dotIndex).toLowerCase();
                if (ALLOWED_EXTENSIONS.contains(ext)) {
                    return ext;
                }
            }
        }
        return switch (contentType.toLowerCase()) {
            case "image/jpeg", "image/jpg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            case "image/gif" -> ".gif";
            default -> null;
        };
    }
}
