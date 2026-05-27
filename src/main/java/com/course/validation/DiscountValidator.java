package com.course.validation;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.course.request.DiscountCourseRequest;
import com.course.request.DiscountRequest;

@Component
public class DiscountValidator {

    public void validateBulk(List<DiscountRequest> requests) {
        for (int i = 0; i < requests.size(); i++) {
            DiscountRequest request = requests.get(i);    

            Set<Integer> courseIds = new HashSet<>();
            for (DiscountCourseRequest course : request.getDiscountCourses()) {
                if (!courseIds.add(course.getCourseId())) {
                    throw new IllegalArgumentException("Duplicate courseId in discount #" + (i + 1));
                }
            }
        }
    }
}

