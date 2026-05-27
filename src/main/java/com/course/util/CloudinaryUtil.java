package com.course.util;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Component
public class CloudinaryUtil {

    @Autowired
    private Cloudinary cloudinary;

    /** 
     * Upload 1 file, tự nhận diện loại file (image/video/raw)
     */
    public String uploadFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }

        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folder != null ? folder : "default",
                            "resource_type", "auto"
                    ));
            return result.get("secure_url").toString();
        } catch (IOException e) {
            throw new RuntimeException("Upload file failed", e);
        }
    }

    /**
     * Batch upload nhiều file
     */
    public List<String> uploadFiles(List<MultipartFile> files, String folder) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            try {
                urls.add(uploadFile(file, folder));
            } catch (Exception e) {
                e.printStackTrace(); // log lỗi từng file
            }
        }
        return urls;
    }

    /**
     * Xóa file
     * @return Map với success và message
     */
    public Map<String, Object> deleteFile(String publicId) {
        Map<String, Object> response = new HashMap<>();
        if (publicId == null || publicId.isEmpty()) {
            response.put("success", false);
            response.put("message", "publicId rỗng");
            return response;
        }

        String[] resourceTypes = {"image", "raw", "video"};
        try {
            for (String type : resourceTypes) {
                Map<?, ?> result = cloudinary.uploader().destroy(publicId,
                        ObjectUtils.asMap("resource_type", type));
                String r = (String) result.get("result");
                if ("ok".equals(r)) {
                    response.put("success", true);
                    response.put("message", "Đã xóa (" + type + ")");
                    return response;
                }
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Lỗi xóa file: " + e.getMessage());
            return response;
        }

        response.put("success", false);
        response.put("message", "Không tìm thấy file trong Cloudinary");
        return response;
    }

    /**
     * Extract publicId từ URL, bỏ folder, version, extension, query params
     */
    public String extractPublicId(String url) {
        if (url == null || !url.contains("/upload/")) return null;
        try {
            String publicId = url.substring(url.indexOf("/upload/") + 8);

            // Bỏ query params
            int qIndex = publicId.indexOf("?");
            if (qIndex > 0) publicId = publicId.substring(0, qIndex);

            // Bỏ version nếu có v\d+/
            if (publicId.matches("^v\\d+/.*")) {
                publicId = publicId.substring(publicId.indexOf("/") + 1);
            }

            // Bỏ extension
            int dotIndex = publicId.lastIndexOf(".");
            if (dotIndex > 0) publicId = publicId.substring(0, dotIndex);

            return publicId;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

