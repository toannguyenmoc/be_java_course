package com.course.enums;

import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum TransactionLogStatus {
    PENDING(0, "Đang chờ duyệt"),
    APPROVED(1, "Đã duyệt"),
    REJECTED(2, "Bị từ chối"),
    FAILED(3, "Thất bại"),
    CANCELED(4, "Đã huỷ"),
    ENROLLMENT_INCOME(5, "Cộng tiền mua khóa");

    private final int status;
    private final String statusName;

    TransactionLogStatus(int status, String statusName) {
        this.status = status;
        this.statusName = statusName;
    }

    public int getStatus() { return status; }
    public String getStatusName() { return statusName; }

    public static TransactionLogStatus fromStatus(int status) {
        for (TransactionLogStatus s : values()) {
            if (s.status == status) return s;
        }
        throw new IllegalArgumentException("Invalid status code: " + status);
    }
    
    public static List<TransactionLogStatus> getAdminStatuses() {
        return Arrays.asList(APPROVED, REJECTED, FAILED);
    }
}
