package com.course.response;

import java.util.Date;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class CertificateResponse {

    private Integer id;
    private String name;
    private String imageUrl;
    private String uuid;
    private String issuer;
    private Date issuedAt;
    private Date expiredAt;
    private Date createdAt;
    private Date updatedAt;

    private Integer accountId;   

    private Integer courseId;    
}
