package com.course.controller.aggregate;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.repository.aggregate.AdminNotificationRepository;
import com.course.response.aggregate.AdminNotification;
import com.course.util.S3Util;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class AdminNotificationController {

    private final AdminNotificationRepository repository;
    private final S3Util s3Util; // Inject S3Util

    // API lấy tất cả thông báo
    @GetMapping("/api/admin/notifications")
    public List<AdminNotification> getNotifications() {
        List<AdminNotification> notifications = repository.findAll(Sort.by(Sort.Direction.ASC, "time"));

        // Map lại hình sang public URL nếu có
        return notifications.stream().map(n -> {
            if (n.getAvatar() != null && !n.getAvatar().isBlank()) {
                String publicUrl = s3Util.generatePresignedGetUrl(n.getAvatar()).toString();
                n.setAvatar(publicUrl);
            }
            return n;
        }).collect(Collectors.toList());
    }
}
