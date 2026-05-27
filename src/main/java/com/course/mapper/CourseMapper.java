package com.course.mapper;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;

import com.course.model.Course;
import com.course.model.Discount;
import com.course.model.DiscountCourse;
import com.course.request.CourseRequest;
import com.course.response.CourseResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

	// CourseRequest -> Course (Entity)
	@Mappings({ @Mapping(source = "accountId", target = "account.id"),
			@Mapping(source = "categoryId", target = "category.id") })
	Course toEntity(CourseRequest dto);

	// Course -> CourseResponse (Response DTO)
	@Mappings({ @Mapping(source = "account.id", target = "accountId"),
			@Mapping(source = "account.fullname", target = "fullname"),
			@Mapping(source = "category.id", target = "categoryId"),
			@Mapping(source = "category.name", target = "categoryName"),
			@Mapping(target = "discount", expression = "java(getValidDiscountPercent(course))"),
			@Mapping(target = "discountId", expression = "java(getValidDiscountId(course))"),
			@Mapping(source = "approvedAt", target = "approvedAt"),
			@Mapping(target = "approvalStatusName", expression = "java(mapStatus(course))")

			})
	CourseResponse toResponse(Course course);

	  // lấy label tiếng Việt từ enum
   	default String mapStatus(Course course) {
		return course.getCourseApprovalStatus().getStatusName(); // ví dụ: "Bản nháp", "Đã duyệt", "Từ chối"
	}

	// List mapping
	List<CourseResponse> toResponseList(List<Course> courses);

	List<Course> toEntityList(List<CourseRequest> requests);

	void updateCourseFromRequest(CourseRequest request, @MappingTarget Course entity);

	default Double getValidDiscountPercent(Course course) {
		return getValidDiscount(course).map(Discount::getDiscountPercent).orElse(0.0);
	}

	default Integer getValidDiscountId(Course course) {
		return getDiscount(course).map(Discount::getId).orElse(null);
	}

	// Lọc đúng 1 Discount đang áp dụng từ danh sách DiscountCourse
	default Optional<Discount> getValidDiscount(Course course) {
		Date now = new Date();

		if (course.getDiscountCourses() == null || course.getDiscountCourses().isEmpty()) {
			return Optional.empty();
		}

		return course.getDiscountCourses().stream().filter(dc -> Boolean.TRUE.equals(dc.getActive()))
				.filter(dc -> dc.getStartDate() != null && dc.getEndDate() != null)
				.filter(dc -> !now.before(dc.getStartDate()) && !now.after(dc.getEndDate()))
				.filter(dc -> dc.getQuantity() == null || dc.getUsedCount() < dc.getQuantity())
				.map(DiscountCourse::getDiscount).filter(Objects::nonNull)
				.filter(discount -> Boolean.TRUE.equals(discount.getDefaultDiscount())).findFirst();
	}

	// Lọc đúng 1 Discount đang áp dụng từ danh sách DiscountCourse
	default Optional<Discount> getDiscount(Course course) {
		if (course.getDiscountCourses() == null || course.getDiscountCourses().isEmpty()) {
			return Optional.empty();
		}

		return course.getDiscountCourses().stream().map(DiscountCourse::getDiscount).filter(Objects::nonNull)
				.findFirst();
	}
}
