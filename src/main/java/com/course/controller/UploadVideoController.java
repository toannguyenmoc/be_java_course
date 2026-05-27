package com.course.controller;

import java.net.URL;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.service.TempVideoService;
import com.course.service.impl.LessonService;
import com.course.util.S3Util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
@Slf4j
public class UploadVideoController {

    private final S3Util s3Util;
    private final TempVideoService tempVideoService;
    private final LessonService lessonService;

    /**
     * 🔹 Tạo presigned URL để upload video tạm
     */
    @PostMapping("/presigned-upload")
    public ResponseEntity<Map<String, String>> generatePresignedUploadUrl(@RequestBody Map<String, String> body) {
        String fileName = body.get("fileName");
        String formId = body.get("formId");
        Integer lessonId = body.containsKey("lessonId") ? Integer.valueOf(body.get("lessonId")) : null;

        if (fileName == null || formId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "fileName hoặc formId không hợp lệ"));
        }

        String key = "videos/temp/" + System.currentTimeMillis() + "_" + fileName;
        URL uploadUrl = s3Util.generatePresignedUrl(key);
        URL previewUrl = s3Util.generatePresignedGetUrl(key);

        tempVideoService.prepareNewUpload(fileName, formId, key, previewUrl.toString(), lessonId);

        return ResponseEntity.ok(Map.of(
                "uploadUrl", uploadUrl.toString(),
                "previewUrl", previewUrl.toString(),
                "key", key
        ));
    }

    @PostMapping("/presigned-upload-new")
    public ResponseEntity<Map<String, String>> generatePresignedUploadUrlNew(@RequestBody Map<String, String> body) {
        String fileName = body.get("fileName");
        if (fileName == null || fileName.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "fileName không hợp lệ"));
        }

        String key = "videos/temp/" + System.currentTimeMillis() + "_" + fileName;
        URL uploadUrl = s3Util.generatePresignedUrl(key);
        URL previewUrl = s3Util.generatePresignedGetUrl(key);

        return ResponseEntity.ok(Map.of(
                "uploadUrl", uploadUrl.toString(),
                "previewUrl", previewUrl.toString(),
                "key", key
        ));
    }

    
    @GetMapping("/presigned-get")
    public ResponseEntity<Map<String, String>> presignedGet(@RequestParam String key) {
        if (key == null || key.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "key không hợp lệ"));
        }

        URL url = s3Util.generatePresignedGetUrl(key);
        return ResponseEntity.ok(Map.of("url", url.toString()));
    }

    /**
     * 🔹 Xác nhận video khi lesson được lưu
     */
    @PostMapping("/confirm")
    public ResponseEntity<String> confirmVideo(@RequestBody Map<String, String> body) {
        log.info("Request confirm video body: {}", body);

        String formId = body.get("formId");
        String tempKey = body.get("tempVideoKey");

        if (formId == null || tempKey == null || formId.isBlank() || tempKey.isBlank()) {
            return ResponseEntity.badRequest().body("formId hoặc tempVideoKey không hợp lệ");
        }

        Integer lessonId = tempVideoService.getLessonIdByFormId(formId);
        if (lessonId == null) {
            return ResponseEntity.badRequest().body("Lesson chưa tồn tại hoặc formId không hợp lệ");
        }

        int underscoreIndex = tempKey.lastIndexOf("_");
        if (underscoreIndex == -1) {
            return ResponseEntity.badRequest().body("tempVideoKey không hợp lệ: " + tempKey);
        }

        String officialKey = "videos/" + lessonId + "/" + tempKey.substring(underscoreIndex + 1);

        try {
            // Copy từ temp → chính thức
            s3Util.copyFile(tempKey, officialKey);
            // Xóa file tạm
            s3Util.deleteFile(tempKey);
            // Cập nhật videoKey của lesson
            lessonService.updateVideoKey(lessonId, officialKey);
            // Xóa video tạm trong TempVideoService
            tempVideoService.confirmVideo(formId, tempKey);
        } catch (Exception e) {
            log.error("Lỗi khi confirm video: ", e);
            return ResponseEntity.status(500).body("❌ Lỗi khi confirm video: " + e.getMessage());
        }

        return ResponseEntity.ok(officialKey);
    }

    /**
     * 🔹 Hủy upload video (xóa video tạm)
     */
    @PostMapping("/cancel")
    public ResponseEntity<String> cancelVideo(@RequestParam String formId) {
        if (formId == null || formId.isBlank()) {
            return ResponseEntity.badRequest().body("formId không hợp lệ");
        }

        tempVideoService.cancelVideo(formId);
        return ResponseEntity.ok("🗑️ Video tạm của formId " + formId + " đã bị xóa");
    }

    /**
     * 🔹 Di chuyển file từ temp → thư mục chính
     */
    @PostMapping("/move")
    public ResponseEntity<String> moveFile(@RequestBody Map<String, String> body) {
        String sourceKey = body.get("sourceKey");
        String destinationKey = body.get("destinationKey");

        if (sourceKey == null || destinationKey == null || sourceKey.isBlank() || destinationKey.isBlank()) {
            return ResponseEntity.badRequest().body("sourceKey hoặc destinationKey không hợp lệ");
        }

        try {
            s3Util.copyFile(sourceKey, destinationKey);
            s3Util.deleteFile(sourceKey);
        } catch (Exception e) {
            log.error("Lỗi khi di chuyển file: ", e);
            return ResponseEntity.status(500).body("❌ Lỗi khi di chuyển file: " + e.getMessage());
        }

        return ResponseEntity.ok("✅ Đã di chuyển file từ " + sourceKey + " → " + destinationKey);
    }

    /**
     * 🔹 Xóa video thật (dùng DELETE đúng REST)
     */
    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteFile(@RequestParam String key) {
        if (key == null || key.isBlank()) {
            return ResponseEntity.badRequest().body("key không hợp lệ");
        }

        try {
            s3Util.deleteFile(key);
        } catch (Exception e) {
            log.error("Lỗi khi xóa file: ", e);
            return ResponseEntity.status(500).body("❌ Lỗi khi xóa file: " + e.getMessage());
        }

        return ResponseEntity.ok("🗑️ Đã xóa video khỏi S3: " + key);
    }
}
