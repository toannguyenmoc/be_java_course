package com.course.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

import com.course.enums.RegistrationStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstructorRegistrationResponse {
    private Integer id;   
    private RegistrationStatus status;    // PENDING, REJECTED, APPROVED
    private String rejectionReason;      
    private Date createdAt;            
    private String fullname;
    private String idCardNumber;
    private String address;
    private String phone;
    private String email;
    private String avatar;

    private String frontIdCardUrl;
    private String backIdCardUrl;

    private List<CertificateResponse> certificates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CertificateResponse {
        private Integer id;      
        private String name;     
        private String imageUrl;
    }
}