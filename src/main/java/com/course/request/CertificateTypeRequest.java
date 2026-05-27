package com.course.request;

import com.course.model.CertificateType;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CertificateTypeRequest {
	@NotBlank(message = "Tên loại chứng chỉ không được để trống")
	@Unique(entity = CertificateType.class, fieldName = "name", message = "Tên loại chứng chỉ này đã tồn tại")
	private String name;

}
