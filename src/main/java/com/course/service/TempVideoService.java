package com.course.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.course.model.TempVideo;
import com.course.util.S3Util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Request;
import software.amazon.awssdk.services.s3.model.ListObjectsV2Response;
import software.amazon.awssdk.services.s3.model.S3Object;

@Service
@RequiredArgsConstructor
@Slf4j
public class TempVideoService {

    private final S3Client s3Client;
    private final S3Util s3Util;
    private final String bucketName = "my-course-image";

    // formId -> 1 TempVideo duy nhất
    private final Map<String, TempVideo> tempVideos = new ConcurrentHashMap<>();

    /** Khi FE chuẩn bị upload video mới → xóa video cũ nếu có */
    public void prepareNewUpload(String fileName, String formId, String key, String previewUrl, Integer lessonId) {
        // Xóa video cũ nếu có
        TempVideo old = tempVideos.remove(formId);
        if (old != null) {
            try {
                s3Util.deleteFile(old.getKey());
                log.info("🗑️ Đã xóa video cũ: {}", old.getKey());
            } catch (Exception e) {
                log.error("❌ Lỗi khi xóa video cũ: {}", e.getMessage(), e);
            }
        }

        // Lưu video mới
        TempVideo temp = new TempVideo(key, previewUrl, System.currentTimeMillis(), fileName, lessonId);
        tempVideos.put(formId, temp);
        log.info("📦 Đã chuẩn bị video mới cho formId {}", formId);
    }
    /** Lấy lessonId từ formId */
    public Integer getLessonIdByFormId(String formId) {
        TempVideo temp = tempVideos.get(formId);
        if (temp != null) {
            return temp.getLessonId(); // dựa trên field lessonId trong TempVideo
        }
        return null;
    }

    /** Lấy video tạm hiện tại của form */
    public Optional<TempVideo> getTempVideo(String formId) {
        return Optional.ofNullable(tempVideos.get(formId));
    }

    /** ✅ Xác nhận video (dọn map & chỉ xóa file temp) */
    public void confirmVideo(String formId, String tempKey) {
        if (formId == null || formId.isBlank()) {
            log.warn("formId null hoặc rỗng, không thể confirm video");
            return;
        }

        TempVideo temp = tempVideos.get(formId);
        if (temp == null) {
            log.warn("Không tìm thấy temp video với formId: {}", formId);
            return;
        }

        if (tempKey == null || tempKey.isBlank()) {
            log.warn("tempKey null hoặc rỗng, không xóa file tạm");
        } else {
            try {
                if (tempKey.contains("/temp/")) {
                    s3Util.deleteFile(tempKey);
                    log.info("🧹 Đã xóa video tạm: {}", tempKey);
                } else {
                    log.debug("Video không phải tạm, không cần xóa: {}", tempKey);
                }
            } catch (Exception e) {
                log.error("❌ Lỗi khi xóa video tạm: {}", e.getMessage(), e);
            }
        }

        tempVideos.remove(formId);
    }


    /** ✅ Chuyển video tạm sang video chính thức */
    public String convertTempKeyToOfficial(String tempKey) {
        if (tempKey == null || tempKey.isBlank()) {
            return null;
        }

        // Chỉ xử lý nếu là video tạm
        if (tempKey.startsWith("videos/temp/")) {
            String newKey = tempKey.replaceFirst("videos/temp/", "videos/");
            try {
                s3Util.copyFile(tempKey, newKey);
                log.info("📤 Đã copy video từ temp sang official: {}", newKey);
                return newKey;
            } catch (Exception e) {
                log.error("❌ Lỗi khi copy video từ temp sang official: {}", e.getMessage(), e);
                return tempKey; // fallback nếu lỗi
            }
        }

        // Không phải temp thì trả về nguyên
        return tempKey;
    }

    /** Hủy video tạm theo formId */
    public void cancelVideo(String formId) {
        TempVideo temp = tempVideos.remove(formId);
        if (temp != null) {
            try {
                s3Util.deleteFile(temp.getKey());
                log.info("🗑️ Đã hủy video tạm: {}", temp.getKey());
            } catch (Exception e) {
                log.error("❌ Lỗi khi xóa video tạm: {}", e.getMessage(), e);
            }
        }
    }

    /** Dọn dẹp video tạm quá 2 phút trên S3 */
    @Scheduled(fixedDelay = 24 * 60 *60 * 1000)
    public void cleanupTempVideos() {
        log.info("🧹 Dọn dẹp video tạm...");

        try {
            ListObjectsV2Request listRequest = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .prefix("videos/temp/")
                    .build();

            ListObjectsV2Response listResponse = s3Client.listObjectsV2(listRequest);
            List<S3Object> all = listResponse.contents();

            Instant now = Instant.now();
            List<S3Object> oldObjects = all.stream()
                    .filter(obj -> obj.lastModified().isBefore(now.minus(2, ChronoUnit.MINUTES)))
                    .collect(Collectors.toList());

            for (S3Object obj : oldObjects) {
                try {
                    s3Client.deleteObject(DeleteObjectRequest.builder()
                            .bucket(bucketName)
                            .key(obj.key())
                            .build());
                    log.info("🧺 Đã xóa file quá hạn: {}", obj.key());
                } catch (Exception e) {
                    log.error("⚠️ Lỗi khi xóa {}: {}", obj.key(), e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("❌ Lỗi khi cleanup: {}", e.getMessage(), e);
        }
    }
}
