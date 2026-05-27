package com.course.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class ChapterResponse {
    private Integer id;
    private String title;
    private Integer chapterOrder;
    private Boolean active;
    private Date createdAt;
    private Integer accountId;
    private Integer courseId;
    private String titleCourse;
    private int defaultTotalLesson;
    private int totalLessons;
}
