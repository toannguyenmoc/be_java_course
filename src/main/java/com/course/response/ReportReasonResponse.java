package com.course.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReportReasonResponse {

    private Integer id;
    private String reason;
    private Boolean active;
}
