package com.course.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OcrResultDTO {
	private String name;
    private String idCardNumber;
    private String address;
}