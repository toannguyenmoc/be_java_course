package com.course.response;

import java.util.Date;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CategoryResponse {
	
	private Integer id;
	private String name;
	private String slug;
	 private Date createdAt; 
	 private Date updatedAt; 
	
}
