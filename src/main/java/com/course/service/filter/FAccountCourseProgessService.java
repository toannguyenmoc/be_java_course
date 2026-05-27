package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.AccountCourseProgress;

import jakarta.persistence.criteria.Predicate;

@Service
public class FAccountCourseProgessService {

    public static Specification<AccountCourseProgress> filterSpec (
        Integer id,
        Integer totalVideoCourse, 
        Integer totalVideoCompleted, 
        Date updatedAt, 
        Integer courseRegistrationId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if(id != null){
                predicates.add(cb.equal(root.get("id"), id));
            }

            if(totalVideoCourse != null){
                predicates.add(cb.equal(root.get("totalVideoCourse"), totalVideoCourse));
            }

            if(totalVideoCompleted != null) {
                predicates.add(cb.equal(root.get("totalVideoCompleted"), totalVideoCompleted));
            }

            if(updatedAt != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("updatedAt"), updatedAt));
            }

            if(courseRegistrationId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("id"), courseRegistrationId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        }; 
    }
}
