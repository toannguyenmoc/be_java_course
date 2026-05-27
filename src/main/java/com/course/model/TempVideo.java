package com.course.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TempVideo {

	 String key;
	    String previewUrl;
	    long timestamp;
	    String fileName;
	    Integer lessonId; 
}
