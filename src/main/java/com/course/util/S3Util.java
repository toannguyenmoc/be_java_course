package com.course.util;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CopyObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.GetUrlRequest;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Component
@RequiredArgsConstructor
public class S3Util {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${aws.bucket-name}")
    private String bucketName;

    @Value("${aws.region}")
    private String region;

    // ---------------------------
    // Upload file trực tiếp qua backend
    public void uploadFile(String key, byte[] fileData) {
        String contentType = guessContentType(key);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .build();

        s3Client.putObject(request, software.amazon.awssdk.core.sync.RequestBody.fromBytes(fileData));
    }

    // ---------------------------
    // Xóa file (chấp nhận cả key hoặc URL)
    public void deleteFile(String keyOrUrl) {
        try {
            String key = extractKeyFromUrl(keyOrUrl);

            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            s3Client.deleteObject(deleteRequest);
            System.out.println("🗑️ Đã xóa file S3: " + key);

        } catch (Exception e) {
            System.err.println("⚠️ Lỗi khi xóa file trên S3: " + e.getMessage());
        }
    }

    // ---------------------------
    // Trích xuất key từ URL (public)
    public String extractKeyFromUrl(String urlOrKey) {
        if (urlOrKey == null || urlOrKey.isBlank()) {
            throw new IllegalArgumentException("Key không hợp lệ hoặc rỗng");
        }

        if (urlOrKey.contains(".amazonaws.com/")) {
            // Ví dụ: https://my-course-image.s3.ap-southeast-1.amazonaws.com/videos/temp/abc.mp4
            return urlOrKey.substring(urlOrKey.indexOf(".amazonaws.com/") + ".amazonaws.com/".length());
        }

        // Nếu chỉ là key
        return urlOrKey;
    }

    // ---------------------------
    // Lấy URL public (sử dụng cho video thật)
    public String getFileUrl(String key) {
        if (key == null || key.isBlank()) return null;
        return String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, key);
    }

    // ---------------------------
    // Tạo presigned URL để FE upload trực tiếp lên S3
    public URL generatePresignedUrl(String key) {
        String contentType = guessContentType(key);

        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(20))
                .putObjectRequest(putObjectRequest)
                .build();

        return s3Presigner.presignPutObject(presignRequest).url();
    }

    // ---------------------------
    // Tạo presigned URL để xem/tải file
    public URL generatePresignedGetUrl(String key) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofHours(24)) // link GET hợp lệ 1h
                .getObjectRequest(getRequest)
                .build();

        return s3Presigner.presignGetObject(presignRequest).url();
    }

    // ---------------------------
    // Copy file từ key nguồn sang key đích
    public void copyFile(String sourceKey, String destinationKey) {
        CopyObjectRequest copyReq = CopyObjectRequest.builder()
                .sourceBucket(bucketName)
                .sourceKey(sourceKey)
                .destinationBucket(bucketName)
                .destinationKey(destinationKey)
                .build();

        s3Client.copyObject(copyReq);
    }

    // ---------------------------
    // Gợi ý Content-Type theo đuôi file
    private String guessContentType(String key) {
        if (key == null || key.isBlank()) return "application/octet-stream";

        try {
            String contentType = Files.probeContentType(Paths.get(key));
            if (contentType != null) return contentType;
        } catch (Exception e) {
            // ignore
        }

        // fallback
        key = key.toLowerCase();
        if (key.endsWith(".mp4")) return "video/mp4";
        if (key.endsWith(".avi")) return "video/x-msvideo";
        if (key.endsWith(".wmv")) return "video/x-ms-wmv";
        if (key.endsWith(".mov")) return "video/quicktime";
        if (key.endsWith(".mkv")) return "video/x-matroska";
        if (key.endsWith(".webm")) return "video/webm";

        return "application/octet-stream";
    }
    
    // ---------------------------
    // Upload ảnh public (cho ảnh khóa học, banner, v.v.)
    public void uploadPublicFile(String key, byte[] fileData) {
        String contentType = guessContentType(key);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .acl("public-read") // Ảnh public luôn
                .build();

        s3Client.putObject(request, software.amazon.awssdk.core.sync.RequestBody.fromBytes(fileData));
    }

    // ---------------------------
    // Lấy URL public của ảnh
    public String getPublicUrl(String key) {
    	if (key == null || key.isBlank()) { return ""; }
        return s3Client.utilities().getUrl(GetUrlRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build()).toString();
    }
    
    public byte[] getFileBytes(String key) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(getObjectRequest);
            return objectBytes.asByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Lấy file từ S3 thất bại: " + key, e);
        }
    }
    
    public void uploadFile(InputStream inputStream, long length, String key, String contentType) {
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .build();

        s3Client.putObject(putRequest, software.amazon.awssdk.core.sync.RequestBody.fromInputStream(inputStream, length));
    }
    public ResponseInputStream<GetObjectResponse> getObjectStreamWithMeta(String key) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            return s3Client.getObject(request);

        } catch (Exception e) {
            throw new RuntimeException("Không thể đọc file S3: " + key, e);
        }
    }
 // Thêm vào S3Util
    public ResponseInputStream<GetObjectResponse> getObjectStreamWithRange(String key, long start, long end) {
        try {
            GetObjectRequest request = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .range("bytes=" + start + "-" + end)
                    .build();
            return s3Client.getObject(request);
        } catch (Exception e) {
            throw new RuntimeException("Không thể đọc file S3 với range: " + key, e);
        }
    }

    
    public URL generatePresignedPutPublicRead(String key, String contentType) {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType(contentType)
                .acl(ObjectCannedACL.PUBLIC_READ) // file upload lên sẽ public
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(20)) // link upload có hiệu lực 20 phút
                .putObjectRequest(putObjectRequest)
                .build();

        return s3Presigner.presignPutObject(presignRequest).url();
    }

}
