package com.course.response;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ReviewResponse {

    private Integer id;
    private String content;
    private int rating;
    private Date createdAt;
    private Integer parentId;
    private Integer accountId;
    private Integer courseId;
    private String avatarUrl;
    private String fullname;
    private List<ReviewResponse> children;
}
