package com.course.response.aggregate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CloudinarySignResponse {
	
	private String cloud_name;
    private String api_key;
    private long timestamp;
    private String signature;
}
