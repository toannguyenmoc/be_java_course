package com.course.response;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CccdResponse {
	private String name;
    private String idNumber;
    private String dob;
    private String gender;
    private String address;
}
