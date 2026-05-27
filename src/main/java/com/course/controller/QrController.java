package com.course.controller;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.service.iface.IVietQRService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/qr")
public class QrController {

    @Autowired
    private IVietQRService iVietQRService;

    @GetMapping("/create")
    public ResponseEntity<Map<String, Object>> createQR(
            @RequestParam(name = "courseId") Integer courseId,
            @RequestParam(name = "accountId") Integer accountId,
            @RequestParam(name = "discountCode", required = false) String discountCode,
            @RequestParam(name = "host", required = false) String host,
            HttpServletRequest request) throws Exception {

        return ResponseEntity.ok().body(iVietQRService.createQr(courseId, accountId, discountCode, host, request));
                
    }

    @GetMapping("/generate")
    public CompletableFuture<ResponseEntity<Map<String, Object>>> generateQr(
            @RequestParam(name = "orderInfo", required = true) String orderInfo) throws Exception {

        return iVietQRService.generateQr(orderInfo)
                .thenApply(ResponseEntity::ok);
    }


    @PostMapping("/callback")
    public ResponseEntity<String> qrCallback(@RequestBody Map<String, Object> payload) {
        String content = iVietQRService.webhook(payload);
        return ResponseEntity.ok(content);
    }

}
