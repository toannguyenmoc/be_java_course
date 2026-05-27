package com.course.service.iface;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

import jakarta.servlet.http.HttpServletRequest;

public interface IVietQRService {

    Map<String, Object>createQr(Integer courseId, Integer accountId, String code, String host, HttpServletRequest request);
    String webhook(Map<String, Object> payload);
    CompletableFuture<Map<String, Object>> generateQr(String orderInfo);



}
