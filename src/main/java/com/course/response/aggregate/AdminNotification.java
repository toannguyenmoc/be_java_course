package com.course.response.aggregate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import lombok.Data;

@Entity
@Immutable
@Subselect("SELECT * FROM admin_notifications")
@Synchronize({"transaction_logs", "report_courses", "accounts", "courses", "course_registrations"})
@Data
public class AdminNotification {

    @Id
    private String nofiId;       // W123 hoặc R456, duy nhất

    private Integer id;          // ID gốc từ transaction_logs hoặc report_courses
    private String account;     // fullname từ accounts
    private String avatar;       // avatar_url từ accounts
    private String content;      // note/description (NULL cho withdraw)
    private String time;         // created_at
    private String category;     // withdraw/report
    private String courseTitle;  // NULL cho withdraw, title từ courses cho report
}
