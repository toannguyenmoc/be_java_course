package com.course.request;

// import java.util.Date;

// import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProgressVideoRequest {
    
    @Min(value = 0, message = "Thời lượng đã xem phải >= 0")
    private int watchedDuration;

    // @FutureOrPresent(message = "Thời gian hoàn thành phải là hiện tại hoặc tương lai")
    // private Date completedAt = null;

    // private boolean status = false;

    @NotNull(message = "accountId không được để trống")
    private Integer accountId;

    @NotNull(message = "lessonId không được để trống")
    private Integer lessonId; 
}
