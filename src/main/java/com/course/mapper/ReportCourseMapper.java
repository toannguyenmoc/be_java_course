package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.course.model.CourseRegistration;
import com.course.model.ReportCourse;
import com.course.model.ReportReason;
import com.course.request.ReportCourseRequest;
import com.course.response.ReportCourseResponse;

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReportCourseMapper {

    // Request -> Entity
    @Mappings({
        @Mapping(source = "reportReasonId", target = "reportReason", qualifiedByName = "mapReportReason"),
        @Mapping(source = "courseRegistrationId", target = "courseRegistration", qualifiedByName = "mapCourseRegistration"),
    })
    ReportCourse toEntity(ReportCourseRequest request);

    @Named("mapReportReason")
    default ReportReason mapReportReason(Integer reportReasonId){
        if(reportReasonId == null) return null;
        ReportReason reportReason = new ReportReason();
        reportReason.setId(reportReasonId);
        return reportReason;
    }
    @Named("mapCourseRegistration")
    default CourseRegistration mapCourseRegistration(Integer courseRegistrationId){
        if(courseRegistrationId == null) return null;
        CourseRegistration courseRegistration = new CourseRegistration();
        courseRegistration.setId(courseRegistrationId);
        return courseRegistration;
    }



    // Entity -> Response
    @Mappings({
        @Mapping(source = "reportReason.id", target = "reportReasonId"),
        @Mapping(source = "reportReason.reason", target = "reason"),
        @Mapping(source = "courseRegistration.account.id", target = "accountId"),
        @Mapping(source = "courseRegistration.account.fullname", target = "fullname"),
        @Mapping(source = "courseRegistration.account.email", target = "email"),
        @Mapping(source = "courseRegistration.course.id", target = "courseId"),
        @Mapping(source = "courseRegistration.course.title", target = "courseTitle")
    })
    ReportCourseResponse toResponse(ReportCourse entity);

 // List mapping
    List<ReportCourseResponse> toResponseList(List<ReportCourse> entities);

    List<ReportCourse> toEntityList(List<ReportCourseRequest> requests);
    
}
