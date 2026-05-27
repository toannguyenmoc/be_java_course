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

import com.course.util.S3Util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class TempImageService {

    private final S3Util s3Util;
    

    // formId + visibility -> TempImage
    private final Map<String, TempImage> tempImages = new ConcurrentHashMap<>();

    @Data
    @AllArgsConstructor
    public static class TempImage {
        private String key;
        private String previewUrl;
        private long createdAt;
        private String fileName;
        private Visibility visibility;
    }

    public enum Visibility { PUBLIC, PRIVATE }
    
   
    /** Chuẩn bị upload mới: xóa ảnh tạm cũ nếu có */
    public void prepareNewUpload(String formId, String fileName, String key, String previewUrl, Visibility visibility) {
        String mapKey = buildMapKey(formId, visibility);
        TempImage old = tempImages.remove(mapKey);

        if (old != null) {
            try {
                s3Util.deleteFile(old.getKey());
                log.info("Đã xóa ảnh tạm cũ: {}", old.getKey());
            } catch (Exception e) {
                log.warn("Lỗi khi xóa ảnh tạm cũ: {}", e.getMessage());
            }
        }

        TempImage temp = new TempImage(
                key,
                Optional.ofNullable(previewUrl).orElse(""),
                System.currentTimeMillis(),
                Optional.ofNullable(fileName).orElse("unknown"),
                visibility
        );
        tempImages.put(mapKey, temp);
        log.info("Đã chuẩn bị ảnh mới cho formId {} ({})", formId, visibility);
    }

    /** Lấy ảnh tạm */
    public Optional<TempImage> getTempImage(String formId, Visibility visibility) {
        return Optional.ofNullable(tempImages.get(buildMapKey(formId, visibility)));
    }

    /** Chuyển ảnh tạm sang official */
    public String convertTempKeyToOfficial(String tempKey, Visibility visibility) {
        if (tempKey == null || tempKey.isBlank()) return null;
        if (!tempKey.startsWith("images/temp/")) return tempKey;

        String folder = (visibility == Visibility.PUBLIC)
                ? "images/public/"
                : "images/private/";

        String newKey = tempKey.replaceFirst("images/temp/", folder);

        try {
            s3Util.copyFile(tempKey, newKey);
            log.info("Đã copy ảnh từ temp sang official: {}", newKey);
            return newKey;
        } catch (Exception e) {
            log.error("Lỗi khi copy ảnh temp → official: {}", e.getMessage());
            return null;
        }
    }

    /** Xác nhận ảnh: chuyển sang official và xóa ảnh tạm */
    public String confirmImage(String formId, String tempKey, Visibility visibility) {
        String mapKey = buildMapKey(formId, visibility);
        TempImage temp = tempImages.remove(mapKey);

        String keyToConvert = (temp != null) ? temp.getKey() : tempKey;
        if (keyToConvert == null || keyToConvert.isBlank()) return null;

        if (!keyToConvert.startsWith("images/temp/")) return keyToConvert;

        String officialKey = convertTempKeyToOfficial(keyToConvert, visibility);
        if (officialKey != null) {
            try {
                s3Util.deleteFile(keyToConvert);
                log.info("Đã xóa ảnh tạm sau khi xác nhận: {}", keyToConvert);
            } catch (Exception e) {
                log.warn("Lỗi khi xóa ảnh tạm: {}", e.getMessage());
            }
        }

        return Optional.ofNullable(officialKey).orElse(keyToConvert);
    }

    /** Hủy ảnh tạm */
    public void cancel(String formId, Visibility visibility) {
        String mapKey = buildMapKey(formId, visibility);
        TempImage temp = tempImages.remove(mapKey);
        if (temp != null) {
            try {
                s3Util.deleteFile(temp.getKey());
                log.info("Đã hủy ảnh tạm: {}", temp.getKey());
            } catch (Exception e) {
                log.warn("Lỗi khi xóa ảnh tạm: {}", e.getMessage());
            }
        }
    }

    /** Dọn ảnh tạm quá hạn (10 phút) — chạy mỗi giờ */
    @Scheduled(fixedDelay = 60 * 60 * 1000)
    public void cleanupTempImages() {
        log.info("Bắt đầu dọn ảnh tạm...");
        Instant now = Instant.now();

        List<String> expiredKeys = tempImages.values().stream()
                .filter(img -> Instant.ofEpochMilli(img.getCreatedAt())
                        .isBefore(now.minus(10, ChronoUnit.MINUTES)))
                .map(TempImage::getKey)
                .collect(Collectors.toList());

        for (String key : expiredKeys) {
            try {
                s3Util.deleteFile(key);
                log.info("Đã xóa ảnh tạm quá hạn: {}", key);
            } catch (Exception e) {
                log.warn("Lỗi khi xóa ảnh quá hạn: {}", e.getMessage());
            }
        }

        tempImages.values().removeIf(img -> expiredKeys.contains(img.getKey()));
    }

    /** Tạo key duy nhất cho map */
    private String buildMapKey(String formId, Visibility visibility) {
        return formId + "_" + visibility;
    }
}
