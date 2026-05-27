package com.course.controller;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLConnection;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.model.Account;
import com.course.model.Lesson;
import com.course.repository.AccountRepository;
import com.course.repository.CourseRegistrationRepository;
import com.course.repository.LessonRepository;
import com.course.util.S3Util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/media")
public class MediaViewController {

    private final S3Util s3Util;
    private final LessonRepository lessonRepository;
    private final AccountRepository accountRepository;
    private final CourseRegistrationRepository courseRegistrationRepository;

    // -------------------------------
    // Hàm stream chung
    // -------------------------------
    private ResponseEntity<?> streamVideo(String key, String rangeHeader) {
        try {
            GetObjectResponse metadata = s3Util.getObjectStreamWithMeta(key).response();
            String contentType = metadata.contentType();
            if (contentType == null || contentType.isBlank()) {
                contentType = URLConnection.guessContentTypeFromName(key);
                if (contentType == null) contentType = "video/mp4";
            }
            long fileSize = metadata.contentLength();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Accept-Ranges", "bytes");
            headers.setCacheControl("no-store, no-cache, must-revalidate, max-age=0");
            headers.add("Pragma", "no-cache");
            headers.add("Expires", "0");
            headers.setContentType(MediaType.parseMediaType(contentType));

            ResponseInputStream<GetObjectResponse> stream;
            long start = 0;
            long end = fileSize - 1;

            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                String[] ranges = rangeHeader.substring(6).split("-");
                start = Long.parseLong(ranges[0]);
                if (ranges.length > 1 && !ranges[1].isEmpty()) {
                    end = Long.parseLong(ranges[1]);
                }
                long rangeLength = end - start + 1;
                stream = s3Util.getObjectStreamWithRange(key, start, end);

                headers.add("Content-Range", "bytes " + start + "-" + end + "/" + fileSize);
                headers.setContentLength(rangeLength);

                return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                        .headers(headers)
                        .body(new InputStreamResource(stream));
            }

            stream = s3Util.getObjectStreamWithMeta(key);
            headers.setContentLength(fileSize);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(new InputStreamResource(stream));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("Không tìm thấy hoặc không thể đọc media: " + e.getMessage());
        }
    }

    // -------------------------------
    // Stream video từ key trực tiếp
    // -------------------------------
    @GetMapping("/protected")
    public ResponseEntity<?> streamByKey(@RequestParam String key,
                                         @RequestHeader(value = "Range", required = false) String rangeHeader) {
        return streamVideo(key, rangeHeader);
    }

    // -------------------------------
    // Stream video từ lessonId (không check quyền)
    // -------------------------------
    @GetMapping("/lesson")
    public ResponseEntity<?> streamLessonVideo(
            HttpServletRequest request,
            @RequestParam Integer lessonId,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {

        String referer = request.getHeader("Referer");

        if (referer == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Missing referer");
        }
        
        String refererHost;

        try {
            URI uri = new URI(referer);
            refererHost = uri.getHost();
        } catch (URISyntaxException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid referer format");
        }

        // domain backend hiện tại
        String serverHost = request.getServerName();

        // Chỉ cho phép nếu FE và BE cùng domain
        if (!serverHost.equals(refererHost)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid domain: " + refererHost);
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        if (lesson.getVideoKey() == null || lesson.getVideoKey().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lesson chưa có video hoặc video chưa được xác nhận");
        }

        return streamVideo(lesson.getVideoKey(), rangeHeader);
    }


    // -------------------------------
    // Check permission (FE truyền courseId)
    // -------------------------------
    @GetMapping("/check-permission")
    public ResponseEntity<Boolean> checkPermission(
            @RequestParam Integer accountId,
            @RequestParam Integer lessonId,
            @RequestParam(required = false) Integer courseId) {

        Account account = accountRepository.findById(accountId).orElse(null);
        if (account == null) return ResponseEntity.ok(false);

        boolean allowed = false;

      
        if (account.getRole() != null && account.getRole().getId() == 2) {
            allowed = true;
        }
       
        else if (account.getRole() != null && account.getRole().getId() == 1 && courseId != null) {
            allowed = courseRegistrationRepository
                    .existsByAccountIdAndCourseIdAndStatus(accountId, courseId, 1);
        }

        return ResponseEntity.ok(allowed);
    }

    // -------------------------------
    // Stream video từ lessonId với check quyền
    // -------------------------------
    @GetMapping("/lesson-with-permission")
    public ResponseEntity<?> streamLessonVideoWithPermission(
            @RequestParam Integer lessonId,
            @RequestParam Integer accountId,
            @RequestParam(required = false) Integer courseId,
            @RequestHeader(value = "Range", required = false) String rangeHeader) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        boolean allowed = false;

  
        if (account.getRole() != null && account.getRole().getId() == 2) {
            allowed = true;
        }
   
        else if (account.getRole() != null && account.getRole().getId() == 1 && courseId != null) {
            allowed = courseRegistrationRepository
                    .existsByAccountIdAndCourseIdAndStatus(accountId, courseId, 1);
        }

        if (!allowed) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Bạn không có quyền xem bài học này");
        }

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        String videoKey = lesson.getVideoKey();
        if (videoKey == null || videoKey.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Lesson chưa có video hoặc video chưa được xác nhận");
        }

        return streamVideo(videoKey, rangeHeader);
    }

}
