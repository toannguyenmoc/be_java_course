package com.course.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseRegistrationForCourseFreeRequest {
    @NotNull(message = "accountId is required")
    private Integer accountId;
    @NotNull(message = "courseId is required")
    private Integer courseId;
}
