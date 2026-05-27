package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;

import com.course.response.aggregate.AdminNotification;

public interface AdminNotificationRepository extends JpaRepository<AdminNotification, String> {

}
