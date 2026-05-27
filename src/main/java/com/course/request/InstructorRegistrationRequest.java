package com.course.request;

import java.util.List;
import lombok.Data;

@Data
public class InstructorRegistrationRequest {
	private String phone;
    private String idCardNumber;
    private String address; 
    private String fullname;
    private String frontIdCardUrl;
    private String backIdCardUrl;
    
    private List<CertificateDTO> certificates;

    @Data
    public static class CertificateDTO {
    	private Integer id;
        private String name;
        private String imageUrl;
    }
}
