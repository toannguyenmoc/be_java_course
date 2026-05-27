package com.course.controller.aggregate;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.course.util.S3Util;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/excel")
@RequiredArgsConstructor
public class ExcelUploadController {

    private final S3Util s3Util;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadExcel(
            @RequestParam("file") MultipartFile file
    ) throws Exception {

        // 1️⃣ Tạo key lưu file
        String key = "quiz-imports/"
                + System.currentTimeMillis()
                + "_" + file.getOriginalFilename();

        // 2️⃣ Upload lên S3
        s3Util.uploadFile(
                file.getInputStream(),
                file.getSize(),
                key,
                file.getContentType()
        );

        // 3️⃣ Trả về URL
        return ResponseEntity.ok(Map.of(
                "key", key,
                "url", s3Util.getFileUrl(key)
        ));
    }
}
