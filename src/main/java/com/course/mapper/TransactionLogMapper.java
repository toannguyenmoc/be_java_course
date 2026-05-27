package com.course.mapper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.course.model.CourseRegistration;
import com.course.model.TransactionLog;
import com.course.request.WithdrawRequest;
import com.course.request.ApproveWithdrawRequest;
import com.course.response.TransactionLogResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransactionLogMapper {

    // Request -> Entity (giảng viên tạo yêu cầu)
    @Mapping(source = "accountId", target = "account.id")
    TransactionLog toEntity(WithdrawRequest request);

    // Admin duyệt -> update Entity
    void updateFromApproveRequest(ApproveWithdrawRequest request, @MappingTarget TransactionLog log);

    // Entity -> Response
    @Mapping(target = "statusName", expression = "java(mapStatus(log))") 
    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "fullname", source = "account.fullname")
    @Mapping(target = "courseRegistration", expression = "java(mapCourseRegistration(log))")

    TransactionLogResponse toResponse(TransactionLog log);

    List<TransactionLogResponse> toResponseList(List<TransactionLog> logs);

    List<TransactionLog> toEntityList(List<WithdrawRequest> requests);
    
    // lấy label tiếng Việt từ enum
    default String mapStatus(TransactionLog log) {
        return log.getTransactionStatus().getStatusName();
    }


    default Map<String, Object> mapCourseRegistration(TransactionLog log) {
        if (log.getCourseRegistration() == null) return null;

        Map<String, Object> result = new HashMap<>();
        CourseRegistration courseRegistration = log.getCourseRegistration();

        result.put("id", courseRegistration.getId());
        result.put("orderCode", courseRegistration.getOrderCode());
        result.put("amount", courseRegistration.getAmount());
        result.put("fee", courseRegistration.getFee());
        result.put("discount", courseRegistration.getDiscount());
        result.put("commissionPercent", courseRegistration.getCommissionPercent());
        result.put("paymentMethod", courseRegistration.getPaymentMethod());
        result.put("createdAt", courseRegistration.getCreatedAt());
        result.put("updatedAt", courseRegistration.getUpdatedAt());
        result.put("status", courseRegistration.getStatus());
        result.put("courseId", courseRegistration.getCourse().getId());
        result.put("courseTitle", courseRegistration.getCourse().getTitle());

        if (courseRegistration.getAccount() != null) {
            result.put("accountStudentId", courseRegistration.getAccount().getId());
            result.put("accountStudentFullname", courseRegistration.getAccount().getFullname());
        } else {
            result.put("accountStudentId", null);
            result.put("accountStudentFullname", null);
        }

        return result;
    }

    
}