package com.course.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class CourseResponse {

	private Integer id;
	private String title;
	private String slug;
	private String imageUrl;
	private String description;
	private String shortDescription;
	private double price;
	
	private Date createdAt;
	private Date updatedAt;
	private boolean active;

	private Integer accountId;
	private String fullname;
	
	private Integer categoryId;
	private String categoryName;

	private Integer totalStudents; // từ CourseRegistration
	private Integer totalChapters;  // từ Chapter
	private Integer totalLessons;
	private Integer totalQuizes;
	private double avgRating;
	private Integer discountId;
	private Double discount;

	//============
	
	// private int defaultTotalChapter; // số chương mặc định
	//ngay được duyệt
	private Date approvedAt;
	//trạng thái duyệt khóa học
	private int approvalStatus;
	private String approvalStatusName;

	//lý do từ chối
	private String rejectReason;
}
