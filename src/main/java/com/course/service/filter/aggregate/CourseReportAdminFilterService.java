package com.course.service.filter.aggregate;

import com.course.response.aggregate.CourseReportAdminResponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class CourseReportAdminFilterService {

    public static Specification<CourseReportAdminResponse> filterSpec(
            Integer instructorId,
            String instructorName,
            String courseTitle,
            String mainReason,
            Date reportedFrom,
            Date reportedTo,
            Long minTotalReports,
            Long minUnreadReports
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (instructorId != null) {
                predicates.add(cb.equal(root.get("instructorId"), instructorId));
            }

            if (instructorName != null && !instructorName.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("instructorName")),
                        "%" + instructorName.toLowerCase() + "%"));
            }

            if (courseTitle != null && !courseTitle.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("courseTitle")),
                        "%" + courseTitle.toLowerCase() + "%"));
            }

            if (mainReason != null && !mainReason.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("mainReason")),
                        "%" + mainReason.toLowerCase() + "%"));
            }

            if (reportedFrom != null && reportedTo != null) {
                predicates.add(cb.between(root.get("lastReportAt"), reportedFrom, reportedTo));
            } else if (reportedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("lastReportAt"), reportedFrom));
            } else if (reportedTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("lastReportAt"), reportedTo));
            }

            if (minTotalReports != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalReports"), minTotalReports));
            }

            if (minUnreadReports != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("unreadReports"), minUnreadReports));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
