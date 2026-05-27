package com.course.controller;

import java.net.URL;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.service.TempImageService;
import com.course.util.S3Util;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class UploadImageController {

    private final S3Util s3Util;
    private final TempImageService tempImageService;

    /** Upload tạm */
    @PostMapping("/presigned-upload")
    public ResponseEntity<Map<String,String>> uploadTemp(@RequestBody Map<String,String> body){
        String fileName = body.get("fileName");
        String formId = body.get("formId");
        TempImageService.Visibility visibility = TempImageService.Visibility.valueOf(
                body.getOrDefault("visibility","PUBLIC").toUpperCase()
        );

        String tempKey = "images/temp/" + System.currentTimeMillis() + "_" + fileName;
        URL uploadUrl = s3Util.generatePresignedUrl(tempKey);
        URL previewUrl = s3Util.generatePresignedGetUrl(tempKey);

        tempImageService.prepareNewUpload(formId, fileName, tempKey, previewUrl.toString(), visibility);

        return ResponseEntity.ok(Map.of(
                "uploadUrl", uploadUrl.toString(),
                "previewUrl", previewUrl.toString(),
                "key", tempKey,
                "visibility", visibility.name()
        ));
    }

    /** Lấy presigned GET URL cho PRIVATE */
    @GetMapping("/get-private")
    public ResponseEntity<Map<String,String>> getPrivate(@RequestParam String key){
        URL signedUrl = s3Util.generatePresignedGetUrl(key);
        return ResponseEntity.ok(Map.of("url", signedUrl.toString()));
    }

    /** Hủy temp */
    @PostMapping("/cancel")
    public ResponseEntity<String> cancel(@RequestParam String formId,
                                         @RequestParam String visibility){
        TempImageService.Visibility vis = TempImageService.Visibility.valueOf(visibility.toUpperCase());
        tempImageService.cancel(formId, vis);
        return ResponseEntity.ok("Image temp đã bị xóa");
    }

    /** Xóa image khỏi S3 */
    @DeleteMapping("/delete")
    public ResponseEntity<String> delete(@RequestParam String key){
        s3Util.deleteFile(key);
        return ResponseEntity.ok("Image đã xóa khỏi S3: " + key);
    }
}
