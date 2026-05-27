package com.course.service.filter;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.CourseRegistration;

import jakarta.persistence.criteria.Predicate;

@Service
public class FCourseRegistrationService {

    public static Specification<CourseRegistration> filterSpec(
        
            Date fromDate,
            Date toDate,
            Integer accountIdMyCourse,
            Integer status,

            //Loc theo course
            String keyword,
            String title,
            String slug,
            Double minPrice,
            Double maxPrice,
            List<Integer> accountIds,
            List<Integer> categoryIds,
            Date createdAt,
            Date updatedAt
            ) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Lọc từ ngày bắt đầu (từ 00:00:00)
            if (fromDate != null) {
                LocalDateTime startOfDay = fromDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .atStartOfDay();
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startOfDay));
            }

            // Lọc đến ngày cuối cùng (đến 23:59:59)
            if (toDate != null) {
                LocalDateTime endOfDay = toDate.toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                        .atTime(LocalTime.MAX);
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endOfDay));
            }

            if (accountIdMyCourse != null){
                predicates.add(cb.equal(root.get("account").get("id"), accountIdMyCourse));
            }
            //status cua registration
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            
            // Lọc theo title
            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("course").get("title")), "%" + title.toLowerCase() + "%"));
            }

            // Tìm kiếm slug chính xác
            if (slug != null && !slug.isBlank()) {
                predicates.add(
                    cb.equal(
                        cb.lower(root.get("course").get("slug")),
                        slug.toLowerCase()
                    )
                );
            }

            // Lọc theo keyword (title, description, shortDescription)
            if (keyword != null && !keyword.isBlank()) {
                Predicate titlePredicate = cb.like(cb.lower(root.get("course").get("title")), "%" + keyword.toLowerCase() + "%");
                Predicate descPredicate = cb.like(cb.lower(root.get("course").get("description")), "%" + keyword.toLowerCase() + "%");
                Predicate shortDescPredicate = cb.like(cb.lower(root.get("course").get("shortDescription")), "%" + keyword.toLowerCase() + "%");
                predicates.add(cb.or(titlePredicate, descPredicate, shortDescPredicate));
            }

            // Lọc theo khoảng giá
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("course").get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("course").get("price"), maxPrice));
            }
            
            if (categoryIds != null && !categoryIds.isEmpty()) {
                predicates.add(root.get("course").get("category").get("id").in(categoryIds));
            }
            
            if (accountIds != null && !accountIds.isEmpty()) {
                predicates.add(root.get("course").get("account").get("id").in(accountIds));
            }

            // Lọc theo ngày tạo (trong cùng ngày)
            if (createdAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(createdAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("course").get("createdAt"), createdAt));
                predicates.add(cb.lessThan(root.get("course").get("createdAt"), nextDay));
            }

            // Lọc theo ngày cập nhật (trong cùng ngày)
            if (updatedAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(updatedAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("course").get("updatedAt"), updatedAt));
                predicates.add(cb.lessThan(root.get("course").get("updatedAt"), nextDay));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
