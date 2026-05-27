package com.course.response.aggregate;

import java.util.List;

import com.course.response.CourseResponse;
import com.course.response.ChapterResponse;
import com.course.response.ReviewResponse;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class CourseDetailsResponse extends CourseResponse {
	
    private List<ChapterResponse> chapters;
    private List<ReviewResponse> reviews;
}

