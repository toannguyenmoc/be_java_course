package com.course.mapper;

import java.util.List;

import org.mapstruct.*;

import com.course.model.CourseRegistration;
import com.course.model.Review;
import com.course.request.ReviewRequest;
import com.course.response.ReviewResponse;
import com.course.util.S3Util;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReviewMapper {

    // Request -> Entity
    @Mapping(source = "parentId", target = "parent", qualifiedByName = "mapParent")
    @Mapping(source = "courseRegistrationId", target = "courseRegistration", qualifiedByName = "mapCourseRegistration")
    Review toEntity(ReviewRequest request);

    @Named("mapParent")
    default Review mapParent(Integer parentId){
        if(parentId == null) return null;
        Review review = new Review();
        review.setId(parentId);
        return review;
    }

    @Named("mapCourseRegistration")
    default CourseRegistration mapCourseRegistration(Integer courseRegistrationId){
        if(courseRegistrationId != null){
            CourseRegistration registration = new CourseRegistration();
            registration.setId(courseRegistrationId);
            return registration;
        }
        return null;
    }

    // Entity -> Response
    @Mapping(source = "parent.id", target = "parentId")
    @Mapping(source = "courseRegistration.account.id", target = "accountId")
    @Mapping(source = "courseRegistration.course.id", target = "courseId")
    @Mapping(target = "children", qualifiedByName = "mapChildren")
    @Mapping(source = "courseRegistration.account.avatarUrl", target = "avatarUrl", qualifiedByName = "mapAvatarUrl")
    @Mapping(source = "courseRegistration.account.fullname", target = "fullname")


    ReviewResponse toResponse(Review review, @Context S3Util s3Util);
    
    @Named("mapAvatarUrl")
    default String mapAvatarUrl(String avatarUrl, @Context S3Util s3Util) {
        if (avatarUrl != null && !avatarUrl.isBlank()) { // kiểm tra null và rỗng
            return s3Util.generatePresignedGetUrl(avatarUrl).toString();
        }
        return null; // hoặc trả về default avatar
    }



    List<ReviewResponse> toResponseList(List<Review> reviews, @Context S3Util s3Util);

    List<Review> toEntityList(List<ReviewRequest> requests);

    // Custom map đệ quy tránh vòng lặp
    @Named("mapChildren")
    default List<ReviewResponse> mapChildren(List<Review> children) {
        if (children == null) return null;
        return children.stream().map(child -> ReviewResponse.builder()
                .id(child.getId())
                .content(child.getContent())
                .rating(child.getRating())
                .createdAt(child.getCreatedAt())
                .parentId(child.getParent() != null ? child.getParent().getId() : null)
                .accountId(child.getCourseRegistration().getAccount() != null ? child.getCourseRegistration().getAccount().getId() : null)
                .courseId(child.getCourseRegistration().getCourse() != null ? child.getCourseRegistration().getCourse().getId() : null)
                .children(mapChildren(child.getChildren()))
                .build()
        ).toList();
    }
}
