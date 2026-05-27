package com.course.request;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificateRequest {

    @NotBlank(message = "Tên chứng chỉ không được để trống")
    private String name;

    @NotBlank(message = "Hình ảnh chứng chỉ không được để trống")
    private String imageUrl;  
    
    @NotNull()
    private String uuid;

    @NotBlank(message = "Người cấp không được để trống")
    private String issuer;

    @NotNull(message = "Ngày cấp không được để trống")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date issuedAt;   

    @NotNull()
    private Integer courseRegistrationId;  
}
