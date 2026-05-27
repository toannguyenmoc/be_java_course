package com.course.service.filter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.ProgressVideo;

@Service
public class FProgressVideoService {
    
    public static Specification<ProgressVideo> filterSpec(
            Integer accountId,
            List<Integer> lessonVideoId,
            Date startedAt,
            Date completedAt,
            Boolean status,
            Integer minWatchedDuration,
            Integer maxWatchedDuration
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            // lọc theo accountId
            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }

            // lọc theo lessonVideoId
            if (lessonVideoId != null && !lessonVideoId.isEmpty()) {
                predicates.add(root.get("lesson").get("id").in(lessonVideoId));
            }

            // lọc theo khoảng watchedDuration
            if (minWatchedDuration != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("watchedDuration"), minWatchedDuration));
            }
            if (maxWatchedDuration != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("watchedDuration"), maxWatchedDuration));
            }

            // lọc theo ngày bắt đầu (trong cùng ngày)
            if (startedAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(startedAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("startedAt"), startedAt));
                predicates.add(cb.lessThan(root.get("startedAt"), nextDay));
            }

            // lọc theo ngày hoàn thành (trong cùng ngày)
            if (completedAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(completedAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("completedAt"), completedAt));
                predicates.add(cb.lessThan(root.get("completedAt"), nextDay));
            }

            // lọc theo trạng thái
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
