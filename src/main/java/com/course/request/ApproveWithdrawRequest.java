package com.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveWithdrawRequest {

    @NotNull(message = "Trạng thái duyệt không được để trống")
    private int status; 

    @NotBlank(message = "Lý do không được để trống")
    private String description; 
    
    private String bankTransactionCode;
}
