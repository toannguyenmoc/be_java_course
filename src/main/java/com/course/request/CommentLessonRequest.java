package com.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentLessonRequest {

    @NotBlank(message = "Comment không được để trống")
    @Size(max = 1000, message = "Comment không được vượt quá 1000 ký tự")
    private String comment;

    // ID comment cha, nullable nếu là comment gốc
    private Integer parentId;

    @NotNull(message = "accountId không được để trống")
    private Integer accountId;

    @NotNull(message = "lessonId không được để trống")
    private Integer lessonId;
}
