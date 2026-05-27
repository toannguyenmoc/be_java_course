package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.response.AccountCourseProgressResponse;

public interface IAccountCourseProgressService {
    AccountCourseProgressResponse create(Integer courseRegistrationId, Integer totalVideoCourse);

    AccountCourseProgressResponse update(Integer accountId, Integer lessonId);

    AccountCourseProgressResponse delete(Integer id);

    AccountCourseProgressResponse findById(Integer id);

    PaginationResponse<AccountCourseProgressResponse> findAll(
            Pageable pageable,
            Integer id,
            Integer totalVideoCourse,
            Integer totalVideoCompleted,
            Date updatedAt,
            Integer courseRegistrationId
    );
}
