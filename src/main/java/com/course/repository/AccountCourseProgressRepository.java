package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.course.model.AccountCourseProgress;

public interface AccountCourseProgressRepository
        extends JpaRepository<AccountCourseProgress, Integer>, JpaSpecificationExecutor<AccountCourseProgress> {
    AccountCourseProgress findByCourseRegistrationId(Integer courseRegistrationId);

}
