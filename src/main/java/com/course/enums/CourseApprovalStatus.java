package com.course.enums;

public enum CourseApprovalStatus {
    DRAFT(0, "Bản nháp"),
    PENDING(1, "Chờ duyệt"),
    APPROVED(2, "Đã duyệt"),
    REJECTED(3, "Bị từ chối");

    private final int status;
    private final String statusName;

    CourseApprovalStatus(int status, String statusName) {
        this.status = status;
        this.statusName = statusName;
    }

    public int getStatus() {
        return status;
    }

    public String getStatusName() {
        return statusName;
    }

    public static CourseApprovalStatus fromCode(int code) {
        for (CourseApprovalStatus status : values()) {
            if (status.status == code) return status;
        }
        throw new IllegalArgumentException("Invalid status code: " + code);
    }
}
